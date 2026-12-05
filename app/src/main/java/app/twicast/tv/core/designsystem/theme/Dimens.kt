package app.twicast.tv.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Sizes and spacing from DESIGN.md, in design units (1 unit = 1px of the 1280×720 mockup). */
object TwiDimens {
    val SidebarCollapsedWidth = 88.dp
    val SidebarExpandedWidth = 264.dp
    val SidebarHorizontalPadding = 18.dp
    val SidebarTopPadding = 28.dp
    val SidebarBottomPadding = 24.dp
    val SidebarItemHeight = 52.dp
    val SidebarItemSpacing = 6.dp
    val SidebarIndicatorWidth = 4.dp
    val SidebarIndicatorVerticalInset = 14.dp
    val SidebarEdgeShadowWidth = 24.dp
    val NavigationIconSize = 22.dp
    val NavigationLabelGap = 12.dp
    val NavigationItemRadius = TwiThemeConfig.radius.button
    val SidebarLogoBottomSpacing = 20.dp
    val LogoMarkSize = 36.dp
    /** Room for the New Year garland: the dip, the lamps and their glow. */
    val GarlandHeight = 60.dp

    val ContentStartPadding = 40.dp
    val ContentEndPadding = 40.dp
    val ScreenTopPadding = 30.dp
    val HomeTopPadding = 56.dp
    val SectionSpacing = 26.dp
    val SectionTitleSpacing = 14.dp

    val CardSpacing = 24.dp
    val CardContentSpacing = 10.dp
    val CardContentSpacingDense = 8.dp
    val CardTextHorizontalPadding = 4.dp
    val CardBottomPadding = 10.dp
    /** Room around a row so a 1.06× focused card and its shadow are not clipped. */
    val FocusOverflowPadding = 24.dp

    val StreamCardWidth = 240.dp
    // Home cards: wide enough to read as landscape with their two text lines (feedback: they looked tall).
    val StreamCardDenseWidth = 256.dp
    /** 4-column grid on the category streams screen. */
    val StreamCardGridWidth = 258.dp
    /** 6-column grid on the Categories screen. */
    val CategoryCardWidth = 167.dp
    val CardTextSpacing = 2.dp
    val CategoryTextHorizontalPadding = 2.dp
    val RankInset = 8.dp
    val AvatarSmall = 32.dp
    val AvatarSmallDense = 30.dp
    val AvatarRingWidth = 2.dp
    val BadgeInset = 10.dp
    val LiveLampSize = 8.dp
    val LiveLampRim = 2.dp
    val StatusLabelGap = 8.dp
    val TimeBadgeHorizontalPadding = 6.dp
    val TimeBadgeVerticalPadding = 2.dp
    /** Between the category and the viewers under a card. */
    val CardMetaGap = 6.dp

    val FocusBorderWidth = TwiThemeConfig.focus.ringWidth
    val FocusShadowElevation = 18.dp
    val OutlineWidth = 1.dp

    val ButtonHeight = 52.dp
    val ButtonHorizontalPadding = 26.dp
    val ButtonIconSize = 16.dp
    val ButtonIconGap = 10.dp
    val ButtonRestShadowElevation = 10.dp
    val ButtonShadowElevation = 12.dp
    val SecondaryButtonHorizontalPadding = 22.dp
    val ButtonSpacing = 12.dp
    val ChipSpacing = 10.dp
    val TagSpacing = 8.dp
    val IconButtonSize = 48.dp
    val IconButtonIconSize = 20.dp
    val ChipHeight = 40.dp
    val ChipHorizontalPadding = 18.dp
    val TagHorizontalPadding = 11.dp
    val TagVerticalPadding = 5.dp
    val TagDenseHorizontalPadding = 10.dp
    val TagDenseVerticalPadding = 4.dp
    val BadgeHorizontalPadding = 7.dp
    val BadgeVerticalPadding = 3.dp
    val BadgeLargeHorizontalPadding = 9.dp
    val BadgeLargeVerticalPadding = 4.dp
    val CountHorizontalPadding = 8.dp
    val CountLargeHorizontalPadding = 10.dp
    val RankVerticalPadding = 2.dp
    val SkeletonLineHeight = 14.dp
    val SkeletonCaptionHeight = 12.dp
    val SkeletonLineSpacing = 6.dp
    val MessageMaxWidth = 560.dp
    val PlayerOverlayPadding = 40.dp
    /** Chat panel next to the TwiCast player (mockup "Плеер · чат"). */
    val PlayerChatWidth = 384.dp
    val PlayerChatHorizontalPadding = 24.dp
    val PlayerChatVerticalPadding = 28.dp
    val PlayerChatSpacing = 14.dp
    val SettingsRadioSize = 22.dp
    val SettingsRadioBorder = 2.dp
    val SettingsRadioDot = 10.dp
    val SettingsSectionsSpacing = 40.dp
    val SettingsMenuWidth = 240.dp
    val SettingsMenuItemHeight = 64.dp
    val SettingsMenuItemPadding = 16.dp
    val SettingsMenuItemSpacing = 6.dp
    val SettingsContentSpacing = 24.dp
    val SettingsToggleWidth = 560.dp
    val SettingsWideToggleWidth = 760.dp
    val SettingsToggleHorizontalPadding = 20.dp
    val SettingsToggleVerticalPadding = 16.dp
    val SettingsSwitchWidth = 48.dp
    val SettingsSwitchHeight = 28.dp
    val SettingsSwitchKnob = 22.dp
    val SettingsSwitchKnobInset = 3.dp
    val PlayerPlateHorizontalPadding = 20.dp
    val PlayerPlateVerticalPadding = 14.dp
    val PlayerControlsInset = 40.dp
    val PlayerControlsHorizontalPadding = 24.dp
    val PlayerControlsVerticalPadding = 20.dp
    val PlayerControlsSpacing = 16.dp
    val PlayerAvatarSize = 48.dp
    /** The stream's title over the video (mockup "Плеер · панель управления"). */
    val PlayerTitleGap = 8.dp
    val PlayerTitleTopPadding = 30.dp
    val PlayerTitleBottomPadding = 64.dp
    val PlayerTitleMaxWidth = 980.dp
    val PlayerChannelPadding = 6.dp
    /** Live count on "Подписки" in the sidebar (mockup "Сайдбар · эфиры в подписках"). */
    val SidebarCountMinSize = 20.dp
    val SidebarCountHorizontalPadding = 6.dp
    val SidebarCountEndPadding = 14.dp
    /** An off-air channel's avatar in the middle of its card's preview (canvas "Главная · полировка", 4). */
    val OfflineAvatarSize = 64.dp
    /** Recording seek bar (mockups "Плеер · запись, …"). */
    val SeekBarHeight = 28.dp
    val WatchedStripHeight = 5.dp
    val SeekTrackHeight = 8.dp
    val SeekThumbSize = 24.dp
    val SeekThumbRing = 4.dp
    val SeekBubbleWidth = 96.dp
    val SeekBubbleRise = 44.dp
    val SeekBubbleVerticalPadding = 6.dp
    val SeekPanelSpacing = 18.dp
    val SeekHintSpacing = 10.dp
    val QualityPanelWidth = 400.dp
    val QualityPanelHorizontalPadding = 28.dp
    val QualityPanelVerticalPadding = 40.dp
    val QualityRowHeight = 52.dp
    val QualityRowPadding = 18.dp
    val QualityRowSpacing = 6.dp

    val GridFocusInset = 8.dp

    /**
     * Room a row or grid leaves around its cards for the focus glow (FocusShadowElevation spreads ~30dp, a hard edge shows on the light theme): the list
     * starts this much earlier and pads its content back, so cards stay in place and the glow is not cut off.
     */
    val CardGlowInset = ContentStartPadding
    val GridTopPadding = 20.dp
    val GridVerticalSpacing = 22.dp
    val CategoryGridHorizontalSpacing = 20.dp
    val StreamGridHorizontalSpacing = 24.dp
    val CategoryHeaderSpacing = 22.dp
    val CategoryHeaderCoverWidth = 72.dp
    val CategoryHeaderCoverHeight = 96.dp

    val SearchPanelWidth = 392.dp
    val SearchColumnSpacing = 36.dp
    val SearchBlockSpacing = 16.dp
    val QueryFieldHeight = 60.dp
    val QueryFieldPadding = 18.dp
    val QueryFieldIconSize = 22.dp
    val QueryFieldRing = 2.dp
    val QueryCaretWidth = 2.dp
    val QueryCaretHeight = 26.dp
    val KeyHeight = 46.dp
    val KeySpacing = 8.dp
    val ActionKeyHeight = 48.dp
    val EraseKeyWidth = 64.dp
    val LayoutKeyWidth = 76.dp
    val ActionKeyIconSize = 20.dp
    val ChannelRowHeight = 68.dp
    val ChannelRowPadding = 16.dp
    val ChannelRowSpacing = 8.dp
    val ChannelRowGap = 14.dp
    val SearchAvatarSize = 44.dp
    val SearchCategoryWidth = 110.dp
    val SearchCategorySpacing = 18.dp
    val SearchSectionSpacing = 26.dp

    val SegmentedPadding = 6.dp
    val SegmentedTabHeight = 42.dp
    val SegmentedTabPadding = 20.dp
    val ChannelCardTopPadding = 18.dp
    val ChannelCardSidePadding = 12.dp
    val ChannelCardBottomPadding = 16.dp
    val ChannelCardSpacing = 6.dp
    val ChannelAvatarSize = 84.dp
    val ChannelAvatarRing = 3.dp
    val ChannelGridSpacing = 20.dp
    val ChannelCardCompactTopPadding = 14.dp
    val ChannelCardCompactSidePadding = 8.dp
    val ChannelCardCompactBottomPadding = 12.dp
    val ChannelCardCompactSpacing = 4.dp
    val ChannelAvatarCompactSize = 60.dp
    val FollowingSectionSpacing = 22.dp
    val LiveDotSize = 8.dp
    val ProfilePanelWidth = 560.dp
    val ProfilePanelTopPadding = 44.dp
    val ProfilePanelBottomPadding = 40.dp
    val ProfileSpacing = 18.dp
    val ProfileAvatarSize = 128.dp
    val ProfileAvatarHalo = 6.dp
    val ProfileStatPadding = 14.dp
    val ProfileStatSidePadding = 16.dp
    val ProfileButtonHeight = 56.dp
    val ProfileFooterSpacing = 28.dp

    val ChannelBannerHeight = 220.dp
    val ChannelBannerHorizontalPadding = 32.dp
    val ChannelBannerBottomPadding = 26.dp
    val ChannelHeaderSpacing = 22.dp
    val ChannelInfoSpacing = 6.dp
    val ChannelLargeAvatarSize = 112.dp
    val ChannelLargeAvatarRing = 4.dp
    val ChannelAboutMaxWidth = 900.dp
    val ChannelAboutPadding = 24.dp
    val ChannelAboutSpacing = 8.dp
    val ChannelSectionSpacing = 22.dp
    val ChannelTagHeight = 40.dp

    val UpdatePanelWidth = 880.dp
    val UpdatePanelScreenMargin = 32.dp
    val UpdatePanelHorizontalPadding = 48.dp
    val UpdatePanelVerticalPadding = 40.dp
    val UpdatePanelSpacing = 22.dp
    val UpdateHeaderSpacing = 18.dp
    val UpdateLogoSize = 56.dp
    val NotesCardSpacing = 18.dp
    val NotesCardHorizontalPadding = 20.dp
    val NotesCardVerticalPadding = 18.dp
    val NotesItemSpacing = 10.dp
    val NotesBadgeSize = 26.dp
    val NotesBadgeIconSize = 16.dp
    val NotesSectionSpacing = 18.dp
    val NotesBulletSize = 6.dp
    val NotesBulletTop = 8.dp
    val NotesFadeHeight = 36.dp
    val NotesScrollStep = 120.dp
    val ProgressHeight = 10.dp
    val BadgePillHorizontalPadding = 14.dp
    val BadgePillVerticalPadding = 8.dp
    val SkeletonTitleHeight = 22.dp
    val SkeletonGreetingWidth = 420.dp
    val SkeletonRowTitleWidth = 220.dp

    val HomeSectionSpacing = 22.dp
    /** Between the hero (the stream in focus) and the first row. */
    val ScrollEdgeMargin = 140.dp
    val HomeRowTitleSpacing = 12.dp
    val HomeCardSpacing = 22.dp
    val HomeHeaderSpacing = 14.dp
    val RowHintSpacing = 10.dp

    val LoginPanelWidth = 960.dp
    val LoginPanelHorizontalPadding = 48.dp
    val LoginPanelVerticalPadding = 44.dp
    val LoginPanelSpacing = 48.dp
    val LoginPanelShadowElevation = 12.dp
    val LoginBlockSpacing = 22.dp
    val LoginHeaderSpacing = 8.dp
    val LoginStepSpacing = 14.dp
    val LoginStepBadgeSize = 32.dp
    val LoginStatusSpacing = 16.dp
    val LoginGuestPadding = 14.dp
    /** Mockup "Главная · гость": the sign-in banner. */
    val SignInBannerHorizontalPadding = 20.dp
    val SignInBannerVerticalPadding = 14.dp
    val SignInBannerIconBox = 40.dp
    val CodeCellWidth = 48.dp
    val CodeCellHeight = 60.dp
    val CodeCellSpacing = 8.dp
    val CodeSeparatorPadding = 2.dp
    val StatusDotSize = 10.dp
    val StatusDotRing = 5.dp
    val StatusDotSpacing = 10.dp
    val QrSize = 264.dp
    val QrPadding = 18.dp
    val QrCaptionSpacing = 12.dp
    val QrShadowElevation = 12.dp
    /** Mockup "Канал · подписка через QR". */
    val FollowDialogWidth = 860.dp
    val FollowQrSize = 232.dp
    /** Mockup "Что нового · история обновлений". */
    val ChangelogCardSpacing = 12.dp
    val ChangelogDaySpacing = 10.dp
    val ChangelogCardGap = 20.dp
    val ChangelogCardHorizontalPadding = 20.dp
    val ChangelogCardVerticalPadding = 16.dp
    val ChangelogVersionWidth = 150.dp
    val ChangelogSectionSpacing = 8.dp
    val ChangelogIndicatorWidth = 4.dp
    val ChangelogIndicatorGap = 12.dp
    val ChangelogSkeletonHeight = 96.dp
    /** Mockup "Канал · расписание". */
    val ScheduleCardWidth = 200.dp
    val ScheduleCardSpacing = 4.dp
    val ScheduleCardHorizontalPadding = 16.dp
    val ScheduleCardVerticalPadding = 14.dp
}

/** Corner radii, all from [TwiThemeConfig]: controls 10, cards 14, panels 20 — not everything is a pill. */
object TwiShapes {
    private val r = TwiThemeConfig.radius
    val Card = RoundedCornerShape(r.card)
    val Thumbnail = RoundedCornerShape(r.thumbnail)
    val Cover = RoundedCornerShape(r.thumbnail)
    val Hero = RoundedCornerShape(r.card)
    val Button = RoundedCornerShape(r.button)
    val Chip = RoundedCornerShape(r.button)
    val Badge = RoundedCornerShape(r.badge)
    val BadgeLarge = RoundedCornerShape(r.badge)
    val Panel = RoundedCornerShape(r.panel)
    val Pill = RoundedCornerShape(percent = 50)
    val SkeletonLine = RoundedCornerShape(r.badge)
    val CodeCell = RoundedCornerShape(r.button)
    val Qr = RoundedCornerShape(r.card)
    val QueryField = RoundedCornerShape(r.button)
    val Key = RoundedCornerShape(r.badge)
    val NotesCard = RoundedCornerShape(r.card)
    val Segmented = RoundedCornerShape(r.button)
    val SegmentedTab = RoundedCornerShape(r.badge)
    val ChannelCard = RoundedCornerShape(r.card)
    val Banner = RoundedCornerShape(r.card)
    val SettingsToggle = RoundedCornerShape(r.card)
}

object TwiAspect {
    const val Thumbnail = 16f / 9f
    const val Cover = 3f / 4f
}

object TwiScale {
    val CardFocused = TwiThemeConfig.focus.cardScale
    val ButtonFocused = TwiThemeConfig.focus.buttonScale
}
