package app.twicast.tv.data.repository

/**
 * A live stream's preview keeps one address while Twitch redraws the picture behind it every few minutes, and the
 * image cache keys by address: a card showed the same old frame for good. A time mark that changes every
 * [LivePreviewRefreshMillis] gives each new frame an address of its own; within that time the cached one is used.
 */
internal fun freshLivePreview(template: String, nowMillis: Long = System.currentTimeMillis()): String {
    if (template.isBlank()) return template
    val separator = if ('?' in template) '&' else '?'
    return "$template${separator}t=${nowMillis / LivePreviewRefreshMillis}"
}

internal const val LivePreviewRefreshMillis = 5 * 60_000L
