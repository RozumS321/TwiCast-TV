package app.twicast.tv.core.designsystem.component

import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import app.twicast.tv.R
import app.twicast.tv.core.designsystem.theme.TwiDimens
import app.twicast.tv.core.designsystem.theme.TwiMotion
import app.twicast.tv.core.designsystem.theme.TwiTheme
import app.twicast.tv.core.designsystem.theme.TwiThemeConfig
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Immutable
data class SidebarItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
    /** A red count (live channels in "Подписки"): on the icon when collapsed, at the row's end when expanded. 0: none. */
    val badgeCount: Int = 0,
)

/** Expansion progress of the sidebar. Values are read only in draw-phase lambdas. */
@Stable
/** A focus shorter than this is a screen taking its first focus, not the viewer opening the menu. */
private const val ExpandDelayMillis = 220L

class SidebarState internal constructor(private val scope: CoroutineScope) {
    private val expansion = Animatable(0f)
    private val labels = Animatable(0f)

    val expandProgress: Float get() = expansion.value
    val labelAlpha: Float get() = labels.value

    private var pending: Job? = null

    /** Open (or opening): what is only worth drawing when the menu is out — the flowing logo, its wordmark. */
    var expanded by mutableStateOf(false)
        private set

    internal fun onFocusChanged(hasFocus: Boolean) {
        pending?.cancel()
        pending = scope.launch {
            // Opening a screen hands the focus to the sidebar for a moment until the screen's own first card is
            // ready: open only when the focus stays, so passing through never flashes the menu open and shut.
            if (hasFocus) delay(ExpandDelayMillis)
            val target = if (hasFocus) 1f else 0f
            expanded = hasFocus
            launch { expansion.animateTo(target, TwiMotion.sidebar()) }
            launch { labels.animateTo(target, if (hasFocus) TwiMotion.sidebarLabelIn() else TwiMotion.sidebarLabelOut()) }
        }
    }
}

@Composable
fun rememberSidebarState(): SidebarState {
    val scope = rememberCoroutineScope()
    return remember(scope) { SidebarState(scope) }
}

/**
 * Screen shell: content offset by the collapsed rail (88), the sidebar drawn on top.
 * The sidebar expands to 264 over the content with a scrim — content width never changes, so no relayout.
 */
/** The sidebar's current section, for screens that send focus to it themselves; null where it is hidden. */
val LocalSidebarFocus = staticCompositionLocalOf<FocusRequester?> { null }

/** In a grid row of [perRow] items, whether item [index] (counted from the section start) is the leftmost. */
fun isFirstInRow(index: Int, perRow: Int): Boolean = perRow > 0 && index % perRow == 0

/**
 * "Влево" from a grid's first column goes to the sidebar. A lazy grid otherwise moves to the previous item by
 * index — the end of the row above, or (scrolled down) a card somewhere above — instead of leaving the grid.
 */
fun Modifier.leftToSidebar(sidebar: FocusRequester?, firstColumn: Boolean): Modifier =
    if (sidebar != null && firstColumn) focusProperties { left = sidebar } else this

@Composable
fun SidebarLayout(
    items: ImmutableList<SidebarItem>,
    bottomItem: SidebarItem,
    selectedKey: String,
    onItemClick: (SidebarItem) -> Unit,
    modifier: Modifier = Modifier,
    showSidebar: Boolean = true,
    content: @Composable () -> Unit,
) {
    val state = rememberSidebarState()
    val selectedRequester = remember { FocusRequester() }
    val scrimColor = TwiTheme.colors.scrim
    Box(modifier.fillMaxSize()) {
        // Full-screen screens (player) hide the sidebar; content then takes the whole width.
        val contentStart = if (showSidebar) TwiDimens.SidebarCollapsedWidth else 0.dp
        Box(Modifier.fillMaxSize().padding(start = contentStart)) {
            CompositionLocalProvider(LocalSidebarFocus provides selectedRequester.takeIf { showSidebar }, content = content)
        }
        if (!showSidebar) return@Box
        Box(
            Modifier.fillMaxSize().drawBehind {
                val fraction = state.expandProgress
                if (fraction > 0f) drawRect(scrimColor, alpha = fraction)
            },
        )
        Sidebar(items, bottomItem, selectedKey, onItemClick, state, selectedRequester)
    }
}

@Composable
private fun Sidebar(
    items: ImmutableList<SidebarItem>,
    bottomItem: SidebarItem,
    selectedKey: String,
    onItemClick: (SidebarItem) -> Unit,
    state: SidebarState,
    selectedRequester: FocusRequester,
) {
    Box(
        modifier = Modifier
            .width(TwiDimens.SidebarExpandedWidth)
            .fillMaxHeight()
            .onFocusChanged { state.onFocusChanged(it.hasFocus) }
            // Entering from the content always lands on the current section, not the geometrically nearest item.
            .focusProperties { onEnter = { selectedRequester.requestFocus() } }
            .focusGroup(),
    ) {
        SidebarPanelBackground(state)
        Column(
            verticalArrangement = Arrangement.spacedBy(TwiDimens.SidebarItemSpacing),
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = TwiDimens.SidebarHorizontalPadding,
                    end = TwiDimens.SidebarHorizontalPadding,
                    top = TwiDimens.SidebarTopPadding,
                    bottom = TwiDimens.SidebarBottomPadding,
                ),
        ) {
            SidebarLogo(state, Modifier.padding(bottom = TwiDimens.SidebarLogoBottomSpacing))
            items.forEach { item ->
                SidebarItemRow(item, item.key == selectedKey, state, selectedRequester, onItemClick)
            }
            Spacer(Modifier.weight(1f))
            SidebarItemRow(bottomItem, bottomItem.key == selectedKey, state, selectedRequester, onItemClick)
        }
    }
}

/** Panel surface: always 264 wide, slid left by translationX so only the 88 rail shows when collapsed. */
@Composable
private fun SidebarPanelBackground(state: SidebarState) {
    val colors = TwiTheme.colors
    val effects = TwiTheme.effects
    val isDarkTheme = TwiTheme.colors.isDark
    val shadowColor = colors.shadow
    // Frosted glass is matte: the same film grain as the background, inside the panel.
    val grainBrush = remember { ShaderBrush(ImageShader(grainBitmap(), TileMode.Repeated, TileMode.Repeated)) }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val hiddenWidth = (TwiDimens.SidebarExpandedWidth - TwiDimens.SidebarCollapsedWidth).toPx()
                translationX = -hiddenWidth * (1f - state.expandProgress)
            }
            .then(if (effects) Modifier.backdropSlice(RectangleShape) else Modifier)
            .drawBehind {
                // Light effects: white frosted glass, not the dark tint of the dark storm.
                val glassTint = if (isDarkTheme) SidebarGlass else Color.White
                val fraction = state.expandProgress
                val lineWidth = TwiDimens.OutlineWidth.toPx()
                if (effects) {
                    // Glass (canvas: "Стекло"): the light shows through the rail; opened over the screen it gets
                    // denser so the content below does not compete with the labels. Grain and a hairline rim.
                    if (isDarkTheme) {
                        drawRect(Color.White.copy(alpha = SidebarFrostAlpha))
                        if (fraction > 0f) drawRect(glassTint.copy(alpha = SidebarGlassOpenAlpha * fraction))
                    } else {
                        // Light storm: a thin white film, so the lavender clouds behind still show through.
                        val film = SidebarLightFilmAlpha + (SidebarLightFilmOpenAlpha - SidebarLightFilmAlpha) * fraction
                        drawRect(Color.White.copy(alpha = film))
                    }
                    drawRect(grainBrush, alpha = SidebarGrainAlpha)
                    val rim = if (isDarkTheme) Color.White.copy(alpha = SidebarRimAlpha) else Color.Black.copy(alpha = SidebarLightRimAlpha)
                    drawRect(rim, Offset(size.width - lineWidth, 0f), Size(lineWidth, size.height))
                } else {
                    drawRect(colors.surface)
                    drawRect(colors.outlineVariant, Offset(size.width - lineWidth, 0f), Size(lineWidth, size.height))
                }
                if (fraction > 0f && TwiThemeConfig.focus.shadows) {
                    // Cheap edge shadow: a short gradient instead of a blurred shadow.
                    val shadowWidth = TwiDimens.SidebarEdgeShadowWidth.toPx()
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(shadowColor.copy(alpha = EdgeShadowAlpha), Color.Transparent),
                            startX = size.width,
                            endX = size.width + shadowWidth,
                        ),
                        topLeft = Offset(size.width, 0f),
                        size = Size(shadowWidth, size.height),
                        alpha = fraction,
                    )
                }
            },
    )
}

private const val EdgeShadowAlpha = 0.12f

private val SidebarGlass = Color(0xFF1C1B1F)
/** Collapsed: frost the background's light passes through. */
private const val SidebarFrostAlpha = 0.09f
private const val SidebarLightFilmAlpha = 0.12f
private const val SidebarLightFilmOpenAlpha = 0.32f
private const val SidebarLightRimAlpha = 0.1f
/** Opened over the screen: darker, so the labels read over whatever is below. */
private const val SidebarGlassOpenAlpha = 0.45f
private const val SidebarRimAlpha = 0.10f
private const val SidebarGrainAlpha = 0.06f

private val NavigationItemShape = RoundedCornerShape(TwiDimens.NavigationItemRadius)

/** Aurora mark in the icon column; the wordmark fades in with the item labels, flowing with the mark. Not focusable. */
@Composable
private fun SidebarLogo(state: SidebarState, modifier: Modifier = Modifier) {
    val colors = TwiTheme.colors
    // The mark flows only while the menu is open: collapsed it is a still frame, so a screen at rest draws
    // nothing at all (it redrew 20 times a second on every screen, competing with scrolling on weak TVs).
    val auroraSeconds = rememberAuroraSeconds(animated = state.expanded)
    val wordStart = stringResource(R.string.brand_word_start)
    val wordEnd = stringResource(R.string.brand_word_end)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TwiDimens.NavigationLabelGap),
        modifier = modifier.height(TwiDimens.SidebarItemHeight),
    ) {
        Box(Modifier.size(TwiDimens.SidebarItemHeight), contentAlignment = Alignment.Center) {
            AuroraLogo(Modifier.size(TwiDimens.LogoMarkSize), seconds = auroraSeconds)
        }
        Text(
            // The wordmark flows with the same colour as the mark (canvas: "Логотип · Aurora").
            text = wordStart + wordEnd,
            style = TwiTheme.typography.logo,
            color = colors.onSurface,
            maxLines = 1,
            // The wordmark's offscreen colour layer only while it can be seen.
            modifier = Modifier.graphicsLayer { alpha = state.labelAlpha }.then(if (state.expanded) Modifier.auroraText(auroraSeconds) else Modifier),
        )
    }
}

private const val MaxShownCount = 99

@Composable
private fun SidebarItemRow(
    item: SidebarItem,
    isSelected: Boolean,
    state: SidebarState,
    selectedRequester: FocusRequester,
    onItemClick: (SidebarItem) -> Unit,
) {
    val colors = TwiTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    // Focus: a light pill with dark text; the current section: a raised surface plus the accent bar.
    val pillColor = when {
        isFocused -> colors.inverseSurface
        isSelected -> colors.surfaceVariant
        else -> Color.Transparent
    }
    val iconColor = when {
        isFocused -> colors.inverseOnSurface
        isSelected -> colors.onSurface
        else -> colors.onSurfaceVariant
    }
    val labelColor = when {
        isFocused -> colors.inverseOnSurface
        else -> colors.onSurface
    }
    val showIndicator = isSelected && !isFocused

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TwiDimens.NavigationLabelGap),
        modifier = Modifier
            .fillMaxWidth()
            .height(TwiDimens.SidebarItemHeight)
            .graphicsLayer {
                // A soft shadow under the focused pill only where the theme allows shadows at all.
                shape = NavigationItemShape
                shadowElevation = if (isFocused && TwiThemeConfig.focus.shadows) TwiDimens.ButtonShadowElevation.toPx() * state.expandProgress else 0f
            }
            .drawBehind {
                // Pill grows from the icon square (52) to the full row width in the draw phase only.
                val collapsedWidth = TwiDimens.SidebarItemHeight.toPx()
                val pillWidth = collapsedWidth + (size.width - collapsedWidth) * state.expandProgress
                val radius = CornerRadius(TwiDimens.NavigationItemRadius.toPx())
                drawRoundRect(pillColor, size = Size(pillWidth, size.height), cornerRadius = radius)
                if (showIndicator) {
                    val inset = TwiDimens.SidebarIndicatorVerticalInset.toPx()
                    val barWidth = TwiDimens.SidebarIndicatorWidth.toPx()
                    drawRoundRect(
                        color = colors.primary,
                        topLeft = Offset(-TwiDimens.SidebarHorizontalPadding.toPx() + barWidth, inset),
                        size = Size(barWidth, size.height - inset * 2),
                        cornerRadius = CornerRadius(barWidth),
                    )
                }
            }
            .then(if (isSelected) Modifier.focusRequester(selectedRequester) else Modifier)
            .clickable(interactionSource = interactionSource, indication = null) { onItemClick(item) },
    ) {
        Box(Modifier.size(TwiDimens.SidebarItemHeight), contentAlignment = Alignment.Center) {
            Icon(item.icon, contentDescription = item.label, tint = iconColor, modifier = Modifier.size(TwiDimens.NavigationIconSize))
            if (item.badgeCount > 0) {
                // Collapsed only: just the live lamp at the icon's corner (a numbered capsule sat over the heart);
                // it fades out as the label and the row-end count fade in.
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .offset(x = TwiDimens.NavigationIconSize / 2, y = -TwiDimens.NavigationIconSize / 2 + CollapsedLampLift)
                        .graphicsLayer { alpha = 1f - state.labelAlpha }
                        .size(CollapsedLampSize)
                        .border(CollapsedLampRim, CountCapsule, CircleShape)
                        .padding(CollapsedLampRim)
                        .background(colors.live, CircleShape),
                )
            }
        }
        Text(
            text = item.label,
            style = if (isFocused || isSelected) TwiTheme.typography.navigationLabelActive else TwiTheme.typography.navigationLabel,
            color = labelColor,
            maxLines = 1,
            modifier = Modifier.graphicsLayer { alpha = state.labelAlpha },
        )
        if (item.badgeCount > 0) {
            Spacer(Modifier.weight(1f))
            SidebarCount(
                item.badgeCount,
                color = if (isFocused) colors.inverseOnSurface else colors.onSurfaceVariant,
                modifier = Modifier.padding(end = TwiDimens.SidebarCountEndPadding).graphicsLayer { alpha = state.labelAlpha },
            )
        }
    }
}

/** "● 4" at the end of an expanded row: the live lamp and how many follows are on air, quiet text; "99+" beyond. */
@Composable
private fun SidebarCount(count: Int, color: Color, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CountLampGap),
        modifier = modifier,
    ) {
        Box(Modifier.size(CountLampSize).background(TwiTheme.colors.live, CircleShape))
        Text(
            text = if (count > MaxShownCount) "$MaxShownCount+" else count.toString(),
            style = TwiTheme.typography.count.copy(
                fontWeight = FontWeight.Medium,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
            ),
            color = color,
            maxLines = 1,
        )
    }
}

/** The collapsed lamp's rim: fixed, it must part the lamp from the icon on the rail, a light focused pill and glass. */
private val CountCapsule = Color(0xE6141415)
private val CountLampSize = 8.dp
private val CountLampGap = 6.dp
private val CollapsedLampSize = 12.dp
private val CollapsedLampRim = 2.dp
private val CollapsedLampLift = 2.dp

