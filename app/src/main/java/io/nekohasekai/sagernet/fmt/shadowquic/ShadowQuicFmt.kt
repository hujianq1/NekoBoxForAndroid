package io.nekohasekai.sagernet.fmt.shadowquic

import moe.matsuri.nb4a.utils.Util
import java.net.URLDecoder
import java.net.URLEncoder

/*
 * Share link (URL style, compatible with the common shadowquic:// scheme):
 *   shadowquic://username:password@host:port?sni=xxx&cc=bbr&zrtt=1&uds=0#name
 * username/password may be percent-encoded or base64url (try percent first).
 */

private fun b64e(s: String): String = Util.b64EncodeUrlSafe(s)
private fun b64d(s: String?): String {
    if (s.isNullOrEmpty()) return ""
    return try {
        String(Util.b64Decode(s))
    } catch (e: Exception) {
        ""
    }
}

private fun dec(s: String): String = try {
    URLDecoder.decode(s, "UTF-8")
} catch (e: Exception) {
    s
}

fun parseShadowQuic(url: String): ShadowQuicBean {
    if (!url.startsWith("shadowquic://")) error("not a shadowquic link")
    val rest = url.substringAfter("shadowquic://")
    // userinfo@host:port?params#frag
    val body = rest.substringBefore("#")
    val frag = rest.substringAfter("#", missingDelimiterValue = "")
    val userinfo = body.substringBefore("@", missingDelimiterValue = "")
    val hostPort = if (userinfo.isEmpty()) body else body.substringAfter("@")
    if (hostPort.isEmpty()) error("invalid shadowquic link $url")

    val params = hostPort.substringAfter("?", missingDelimiterValue = "")
    val hp = hostPort.substringBefore("?")
    val host = hp.substringBeforeLast(":")
    val port = hp.substringAfterLast(":").toIntOrNull()
        ?: error("invalid port in shadowquic link $url")

    val map = HashMap<String, String>()
    for (part in params.split('&')) {
        if (part.isEmpty()) continue
        val kv = part.split('=', limit = 2)
        if (kv.size == 2) map[kv[0]] = kv[1]
    }

    var username = ""
    var password = ""
    if (userinfo.isNotEmpty()) {
        val sep = userinfo.indexOf(':')
        if (sep >= 0) {
            username = userinfo.substring(0, sep)
            password = userinfo.substring(sep + 1)
        } else {
            username = userinfo
        }
        // base64url fallback when percent-decoding yields binary/empty
        username = dec(username).let { if (it.isEmpty()) b64d(username) else it }
        password = dec(password).let { if (it.isEmpty()) b64d(password) else it }
    }

    val bean = ShadowQuicBean()
    bean.serverAddress = host
    bean.serverPort = port
    bean.username = username
    bean.password = password
    bean.name = dec(frag).ifEmpty { map["remarks"]?.let { dec(it) } ?: "" }
    bean.serverName = dec(map["sni"] ?: map["server-name"] ?: map["serverName"] ?: "")
    bean.congestionControl = dec(map["cc"] ?: map["congestion-control"] ?: "").ifEmpty { "bbr" }
    bean.zeroRtt = (map["zrtt"] ?: map["zero-rtt"] ?: "1") !in listOf("0", "false")
    bean.overStream = (map["uds"] ?: map["over-stream"] ?: "0") in listOf("1", "true")
    return bean
}

fun ShadowQuicBean.toUri(): String {
    fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    val sb = StringBuilder("shadowquic://")
    if (username.isNotEmpty() || password.isNotEmpty()) {
        sb.append(enc(username)).append(':').append(enc(password)).append('@')
    }
    sb.append(serverAddress).append(':').append(serverPort)
    val q = ArrayList<String>()
    if (serverName.isNotBlank()) q.add("sni=" + enc(serverName))
    if (congestionControl.isNotBlank() && congestionControl != "bbr") q.add("cc=" + enc(congestionControl))
    if (!zeroRtt) q.add("zrtt=0")
    if (overStream) q.add("uds=1")
    if (q.isNotEmpty()) sb.append('?').append(q.joinToString("&"))
    sb.append('#').append(enc(if (name.isEmpty()) displayName() else name))
    return sb.toString()
}

// Config file for `shadowquic -c <file>` (v0.4.x YAML): socks inbound for
// the sing-box socks outbound, shadowquic outbound to the real server.
fun ShadowQuicBean.buildShadowQuicConfig(port: Int): String {
    fun yq(s: String): String = "'" + s.replace("'", "''") + "'"
    val sni = serverName.ifBlank { serverAddress }
    val sb = StringBuilder()
    sb.append("inbounds:\n")
    sb.append("  - tag: socks-in\n")
    sb.append("    type: socks\n")
    sb.append("    bind-addr: \"127.0.0.1:").append(port).append("\"\n")
    sb.append("outbounds:\n")
    sb.append("  - tag: proxy-out\n")
    sb.append("    type: shadowquic\n")
    sb.append("    addr: \"").append(finalAddress).append(":").append(finalPort).append("\"\n")
    sb.append("    username: ").append(yq(username)).append("\n")
    sb.append("    password: ").append(yq(password)).append("\n")
    sb.append("    server-name: ").append(yq(sni)).append("\n")
    if (congestionControl.isNotBlank() && congestionControl != "bbr") {
        sb.append("    congestion-control: ").append(yq(congestionControl)).append("\n")
    }
    sb.append("    zero-rtt: ").append(zeroRtt).append("\n")
    sb.append("    over-stream: ").append(overStream).append("\n")
    sb.append("router:\n")
    sb.append("  default-outbound: proxy-out\n")
    sb.append("log-level: warn\n")
    return sb.toString()
}
