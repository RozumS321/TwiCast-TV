package app.twicast.tv.feature.home.components

import app.twicast.tv.data.model.Stream

/** A live card on the home screen: the stream's title, or the channel when the streamer left it empty. */
internal fun Stream.cardTitle(): String = title.ifBlank { channelName }

/** Under the title: the channel and its category, "channel · category". */
internal fun Stream.cardSubtitle(): String =
    listOf(channelName, categoryName).filter { it.isNotBlank() }.joinToString(" · ")
