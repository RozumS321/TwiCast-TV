package app.twicast.tv.feature.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.Text
import app.twicast.tv.R
import app.twicast.tv.core.designsystem.component.LiveLabel
import app.twicast.tv.core.designsystem.component.StatusLabel
import app.twicast.tv.core.designsystem.theme.TwiDimens
import app.twicast.tv.core.designsystem.theme.TwiTheme

private const val TitleMaxLines = 2

/**
 * Mockup "Плеер · панель управления": the stream's title over the top of the video while the controls are up,
 * on a dark fade so any picture keeps it readable. "В эфире" with the lamp for a broadcast, "Запись" for a recording, above the title.
 */
@Composable
fun PlayerTitleBar(title: String, live: Boolean, modifier: Modifier = Modifier) {
    val colors = TwiTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(TwiDimens.PlayerTitleGap),
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(colors.overlay, colors.overlay.copy(alpha = 0f))))
            .padding(
                start = TwiDimens.PlayerOverlayPadding,
                end = TwiDimens.PlayerOverlayPadding,
                top = TwiDimens.PlayerTitleTopPadding,
                bottom = TwiDimens.PlayerTitleBottomPadding,
            ),
    ) {
        if (live) {
            LiveLabel(color = colors.onOverlayVariant)
        } else {
            StatusLabel(stringResource(R.string.player_recording_badge), colors.onOverlayVariant)
        }
        Text(
            title,
            style = TwiTheme.typography.heroTitle,
            color = colors.onOverlay,
            maxLines = TitleMaxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = TwiDimens.PlayerTitleMaxWidth),
        )
    }
}

