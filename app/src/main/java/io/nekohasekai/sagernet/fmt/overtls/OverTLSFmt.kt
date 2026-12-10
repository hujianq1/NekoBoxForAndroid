package io.nekohasekai.sagernet.fmt.overtls

import io.nekohasekai.sagernet.ktx.toStringPretty
import moe.matsuri.nb4a.utils.Util
import org.json.JSONObject

/*
 * Official share link (SSR style, base64url no padding):
 *   ssr://b64(host:port:origin:none:plain:b64(password)/?remarks=b64(name)&ot_enable=1
 *            &ot_domain=b64(domain)&ot_path=b64(path)&ot_cert=b64(cert)&dangerous_mode=true)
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

fun parseOverTLS(url: String): OverTLSBean {
    if (!url.startsWith("ssr://")) error("not an overtls link")
    val decoded = b64d(url.substringAfter("ssr://"))
    if (decoded.isEmpty()) error("invalid overtls link $url")
    if (!decoded.contains("ot_enable=1")) error("not an overtls link (plain ssr)")

    val main = decoded.substringBefore("/?")
    val params = decoded.substringAfter("/?", missingDelimiterValue = "")
    val seg = main.split(":").toMutableList()
    if (seg.size < 6) error("invalid overtls link $url")
    val host = seg.removeAt(0)
    val port = seg.removeAt(0).toIntOrNull() ?: error("invalid port in overtls link $url")
    val protocol = seg.removeAt(0)
    val method = seg.removeAt(0)
    val obfs = seg.removeAt(0)
    if (protocol != "origin" || method != "none" || obfs != "plain") {
        error("not an overtls link $url")
    }
    val password = b64d(seg.removeAt(0))

    val map = HashMap<String, String>()
    for (part in params.split('&')) {
        val kv = part.split('=', limit = 2)
        if (kv.size == 2) map[kv[0]] = kv[1]
    }
    val otPath = b64d(map["ot_path"])
    if (otPath.isEmpty()) error("ot_path is not set in overtls link $url")

    val bean = OverTLSBean()
    bean.serverAddress = host
    bean.serverPort = port
    bean.password = password
    bean.name = b64d(map["remarks"])
    bean.urlPath = otPath
    bean.serverDomain = b64d(map["ot_domain"])
    bean.certificate = b64d(map["ot_cert"])
    bean.dangerousMode = map["dangerous_mode"] == "true"
    return bean
}

fun OverTLSBean.toUri(): String {
    val password = b64e(this.password)
    val remarks = b64e(if (name.isEmpty()) "remarks" else name)
    val domain = b64e(serverDomain)
    val tunnelPath = b64e(urlPath)
    var inner = "$serverAddress:$serverPort:origin:none:plain:$password/?remarks=$remarks&ot_enable=1"
    inner += "&ot_domain=$domain&ot_path=$tunnelPath"
    if (!dangerousMode && certificate.isNotEmpty()) {
        inner += "&ot_cert=${b64e(certificate)}"
    }
    if (dangerousMode) {
        inner += "&dangerous_mode=true"
    }
    return "ssr://" + b64e(inner)
}

// Config file for `overtls-bin -c <file>`; server_host points to the
// sing-box mapping inbound (127.0.0.1) while server_domain carries the
// real TLS SNI / Host header.
fun OverTLSBean.buildOverTLSConfig(port: Int): String {
    val tunnelPath = urlPath.let {
        var p = it.trim()
        if (!p.startsWith("/")) p = "/$p"
        if (!p.endsWith("/")) p = "$p/"
        p
    }
    val client = JSONObject()
    client.put("server_host", finalAddress)
    client.put("server_port", finalPort)
    // TLS SNI / Host: fall back to the real server address. The mapping
    // inbound (127.0.0.1) must never leak into the TLS layer.
    val sni = serverDomain.ifBlank { serverAddress }
    if (sni.isNotBlank()) client.put("server_domain", sni)
    if (certificate.isNotBlank()) client.put("cafile", certificate)
    if (dangerousMode) client.put("dangerous_mode", true)
    client.put("listen", "mixed://127.0.0.1:$port")
    return JSONObject().apply {
        put("remarks", displayName())
        put("password", password)
        put("tunnel_path", tunnelPath)
        put("client_settings", client)
    }.toStringPretty()
}
