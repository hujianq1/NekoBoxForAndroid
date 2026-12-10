package io.nekohasekai.sagernet.fmt.brook

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

// Official format from `brook link`:
// brook://server?name=Brook&password=xxx&server=1.2.3.4%3A9999
// Also accepts brook://1.2.3.4:9999 (server part as authority).
fun parseBrookLink(url: String): BrookBean {
    if (!url.startsWith("brook://")) error("not a brook link")
    val bean = BrookBean()
    val rest = url.substringAfter("brook://")
    if (rest.contains("?")) {
        val link = ("https://" + rest).toHttpUrlOrNull() ?: error("invalid brook link $url")
        val server = link.queryParameter("server") ?: error("missing server in brook link $url")
        val host = server.substringBeforeLast(":")
        val port = server.substringAfterLast(":")
        if (host.isEmpty() || port.toIntOrNull() == null) error("invalid server in brook link $url")
        bean.serverAddress = host
        bean.serverPort = port.toInt()
        bean.password = link.queryParameter("password") ?: ""
        bean.name = link.queryParameter("name") ?: ""
    } else {
        val server = rest.substringBefore("/")
        val host = server.substringBeforeLast(":")
        val port = server.substringAfterLast(":")
        if (host.isEmpty() || port.toIntOrNull() == null) error("invalid brook link $url")
        bean.serverAddress = host
        bean.serverPort = port.toInt()
    }
    return bean
}

fun BrookBean.toUri(): String {
    var link = "brook://server"
    link += "?password=" + android.net.Uri.encode(password)
    link += "&server=" + android.net.Uri.encode("$serverAddress:$serverPort")
    if (name.isNotEmpty()) link += "&name=" + android.net.Uri.encode(name)
    return link
}

// Config file for brook's own config-file mechanism (argv[1], must be absolute path;
// content is parsed as command line arguments: skip # lines, join lines, strip quotes).
fun BrookBean.buildBrookConfig(port: Int): String {
    if (password.contains(' ') || password.contains('"') || password.contains('\'') || password.contains('\\')) {
        error("brook password must not contain space, quote or backslash")
    }
    val sb = StringBuilder()
    sb.append("client -s ").append(finalAddress).append(":").append(finalPort)
    sb.append(" -p ").append(password)
    sb.append(" --socks5 127.0.0.1:").append(port)
    sb.append("\n")
    return sb.toString()
}
