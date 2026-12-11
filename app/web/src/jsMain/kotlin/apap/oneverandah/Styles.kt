package apap.oneverandah

import kotlinx.browser.document
import org.w3c.dom.HTMLStyleElement

/**
 * Centralised styling for the app.
 *
 * Rather than fight the typed Compose HTML [org.jetbrains.compose.web.css.StyleSheet]
 * DSL (which makes CSS custom properties, `@media (prefers-color-scheme)`,
 * keyframes and `@import` awkward), we keep one authoritative stylesheet here as
 * raw CSS and inject it once into the document `<head>`.
 *
 * Class names are exposed as constants so the Composable code references them in
 * a type-safe-ish way ([Styles.card], [Styles.btnPrimary], ...).
 */
object Styles {
    // App chrome
    const val appShell = "app-shell"
    const val appFrame = "app-frame"
    const val appBody = "app-body"
    const val appMain = "app-main"
    const val sidebar = "sidebar"
    const val layoutDesktop = "layout-desktop"
    const val layoutMobile = "layout-mobile"
    const val layoutFullscreen = "layout-fullscreen"
    const val fullscreenExit = "fullscreen-exit"
    const val appBar = "app-bar"
    const val appBarIcon = "app-bar-icon"
    const val appBarTitle = "app-bar-title"
    const val langToggle = "lang-toggle"

    // Banner
    const val banner = "banner"

    // Spacer
    const val spacer = "spacer"

    // Content
    const val content = "content"
    const val contentHasBanner = "content-has-banner"
    const val homePrompt = "home-prompt"
    const val homePromptLarge = "home-prompt-lg"

    // Home grid
    const val grid = "grid"
    const val card = "card"
    const val cardLabel = "card-label"
    // Generated cover images
    const val cardCovered = "card-covered"
    // Reusable async-preloaded, fade-in background image layer
    const val coverImage = "cover-image"
    const val coverImageLoaded = "cover-image-loaded"
    // Cover-image variant that dims the photo with a 50% surface veil
    const val coverImageVeiled = "cover-image-veiled"

    // Services list
    const val listCard = "list-card"
    const val listIcon = "list-icon"
    const val listCover = "list-cover"
    const val listDetails = "list-details"

    // Offer / booking details
    const val providerHeader = "provider-header"
    const val avatar = "avatar"
    const val avatarSmall = "avatar-small"
    const val rating = "rating"
    const val sectionTitle = "section-title"
    const val superCategoryTitle = "super-category-title"
    const val chipGroup = "chip-group"
    const val chip = "chip"
    const val chipActive = "active"
    const val bodyMap = "body-map"
    const val figure = "figure"
    const val hotspot = "hotspot"
    const val bodyMapLabel = "body-map-label"
    const val textField = "text-field"
    const val textArea = "text-area"
    const val textLabel = "text-label"
    const val textHint = "text-hint"

    // Footer / primary button
    const val footer = "footer"
    const val btnPrimary = "btn-primary"
    const val btnSecondary = "btn-secondary"

    // Material icon helper
    const val materialSymbols = "material-symbols-outlined"

    // Success animation
    const val successOverlay = "success-overlay"
    const val successVisible = "visible"
    const val successCircle = "success-circle"
    const val successCheck = "success-check"
    const val successTitle = "success-title"
    const val successMessage = "success-message"

    // Fullscreen photo viewer
    const val photoDialog = "photo-dialog"
    const val photoDialogVisible = "visible"
    const val photoDialogImage = "photo-dialog-image"
    const val photoDialogClose = "photo-dialog-close"
    const val photoDialogNav = "photo-dialog-nav"
    const val photoDialogNavPrev = "photo-dialog-nav-prev"
    const val photoDialogNavNext = "photo-dialog-nav-next"
    const val photoThumbButton = "photo-thumb-button"
    const val photoScroller = "photo-scroller"
    const val photoScrollerViewport = "photo-scroller-viewport"
    const val photoScrollerTrack = "photo-scroller-track"
    const val photoScrollerDragging = "dragging"
    const val photoScrollerSlide = "photo-scroller-slide"
    const val photoScrollerImage = "photo-scroller-image"
    const val photoScrollerNav = "photo-scroller-nav"
    const val photoScrollerNavPrev = "photo-scroller-nav-prev"
    const val photoScrollerNavNext = "photo-scroller-nav-next"
    const val photoScrollerDots = "photo-scroller-dots"
    const val photoScrollerDot = "photo-scroller-dot"
    const val photoScrollerDotActive = "active"
    const val photoScrollerThumbs = "photo-scroller-thumbs"
    const val photoScrollerThumb = "photo-scroller-thumb"
    const val photoScrollerThumbActive = "active"

    // Language flag
    const val langFlag = "lang-flag"

    // Navigation drawer
    const val scrim = "scrim"
    const val scrimVisible = "visible"
    const val drawer = "drawer"
    const val drawerOpen = "open"
    const val drawerHeader = "drawer-header"
    const val drawerTitle = "drawer-title"
    const val drawerItem = "drawer-item"
    const val drawerItemActive = "active"
    const val drawerSection = "drawer-section"
    const val drawerDivider = "drawer-divider"
    const val drawerNote = "drawer-note"
    const val langOption = "lang-option"
    const val langOptionActive = "active"

    // Service list "from" price
    const val listPrice = "list-price"

    // Counter / stepper
    const val counter = "counter"
    const val counterBtn = "counter-btn"
    const val counterValue = "counter-value"
    const val counterUnit = "counter-unit"
    const val counterInput = "counter-input"

    // Option price hint
    const val chipPrice = "chip-price"

    // SVG body map
    const val bodyMapSvg = "body-map-svg"
    const val bodyRegion = "body-region"
    const val bodyRegionActive = "active"
    const val bodyMapHint = "body-map-hint"
    const val bodyMapLegend = "body-map-legend"
    const val bodySilhouette = "body-silhouette"
    const val bodySilhouetteDetail = "body-silhouette-detail"
    const val bodyControlLeft = "body-control-left"
    const val bodyControlRight = "body-control-right"
    const val bodyControlBtn = "body-control-btn"
    const val bodyControlBtnActive = "body-control-btn-active"

    // Reviews
    const val reviewList = "review-list"
    const val reviewCard = "review-card"
    const val reviewHead = "review-head"
    const val reviewAuthor = "review-author"
    const val reviewStars = "review-stars"
    const val reviewBody = "review-body"

    // Info cards (non-clickable)
    const val infoList = "info-list"
    const val infoCard = "info-card"
    const val infoIcon = "info-icon"
    const val infoText = "info-text"

    // Provider skills
    const val skillSection = "skill-section"
    const val skillGrid = "skill-grid"
    const val skillCard = "skill-card"
    const val skillEmoji = "skill-emoji"
    const val skillBody = "skill-body"
    const val skillName = "skill-name"
    const val skillMeter = "skill-meter"
    const val skillPip = "skill-pip"
    const val skillPipFilled = "filled"
    const val skillLevelLabel = "skill-level-label"

    // Price summary
    const val priceSummary = "price-summary"
    const val priceLine = "price-line"
    const val priceLineAmount = "price-line-amount"
    const val priceTotal = "price-total"

    // Booking dialog (modal bottom sheet)
    const val dialogScrim = "dialog-scrim"
    const val dialogScrimOpaque = "dialog-scrim-opaque"
    const val dialogScrimVisible = "visible"
    const val dialogSheet = "dialog-sheet"
    const val dialogSheetVisible = "visible"
    /** Tall sheets that should open at max height and scroll internally. */
    const val dialogSheetExpanded = "dialog-sheet-expanded"
    const val dialogGrip = "dialog-grip"
    const val dialogHandle = "dialog-handle"
    const val dialogContent = "dialog-content"
    const val dialogContentWithFooter = "dialog-content-with-footer"
    const val dialogFooter = "dialog-footer"
    const val dialogHeader = "dialog-header"
    const val dialogTitle = "dialog-title"
    const val dialogService = "dialog-service"
    const val dialogBody = "dialog-body"
    const val dialogActions = "dialog-actions"
    const val textInput = "text-input"
    const val textError = "text-error"

    // Chat-style input (text field with a send button that appears when typing)
    const val chatInput = "chat-input"
    const val chatInputListening = "chat-input-listening"
    const val chatInputConnecting = "chat-input-connecting"
    const val chatInputHighlighted = "chat-input-highlighted"
    const val chatInputField = "chat-input-field"
    const val chatInputFieldMultiline = "chat-input-field-multiline"
    const val chatInputFieldFilled = "chat-input-field-filled"
    const val chatSend = "chat-send"
    const val chatVoiceIndicator = "chat-voice-indicator"
    const val btnText = "btn-text"
    const val contentLocked = "content-locked"

    // AI chat and integrated mini apps
    const val aiChat = "ai-chat"
    const val chatMessageRow = "chat-message-row"
    const val chatMessageRowYou = "chat-message-row-you"
    const val chatMessageMeta = "chat-message-meta"
    const val chatBubble = "chat-bubble"
    const val chatBubbleYou = "chat-bubble-you"
    const val chatStatus = "chat-status"
    const val chatError = "chat-error"
    const val chatEmptyState = "chat-empty-state"
    const val chatEmptyIcon = "chat-empty-icon"
    const val chatSuggestion = "chat-suggestion"
    const val chatFollowUps = "chat-follow-ups"
    const val chatFollowUp = "chat-follow-up"
    const val miniAppCard = "mini-app-card"
    const val languageStudyCard = "language-study-card"
    const val languageSentence = "language-sentence"
    const val languageToken = "language-token"
    const val languageTokenSelected = "language-token-selected"
    const val sentencePlay = "sentence-play"
    const val wordDefinition = "word-definition"
    const val wordDefinitionTitle = "word-definition-title"
    const val wordDefinitionLabel = "word-definition-label"
    const val residentChatCard = "resident-chat-card"
    const val residentChatAvatar = "resident-chat-avatar"
    const val residentChatBody = "resident-chat-body"
    const val residentChatName = "resident-chat-name"
    const val residentChatAction = "resident-chat-action"
    const val factCard = "fact-card"
    const val factIcon = "fact-icon"
    const val factBody = "fact-body"
    const val factTitle = "fact-title"

    // Offer toolbar (Save / Share)
    const val offerToolbar = "offer-toolbar"
    const val toolbarBtn = "toolbar-btn"
    const val toolbarBtnActive = "toolbar-btn-active"

    // Toast notification
    const val toast = "toast"
    const val toastVisible = "visible"

    // Home "Pinned & Recent" section
    const val pinnedSection = "pinned-section"
    const val pinnedHeader = "pinned-header"
    const val pinnedTitle = "pinned-title"
    const val pinnedClear = "pinned-clear"
    const val pinnedRow = "pinned-row"
    const val pinnedRowWrap = "pinned-row-wrap"
    const val pinnedCard = "pinned-card"
    const val pinnedCardCovered = "pinned-card-covered"
    const val pinnedCardIcon = "pinned-card-icon"
    const val pinnedCardLabel = "pinned-card-label"
    const val pinnedBadge = "pinned-badge"
    const val pinnedEmpty = "pinned-empty"

    // Home chat explore shortcuts (compact)
    const val homeExploreActions = "home-explore-actions"
    const val homeExploreCard = "home-explore-card"
    const val homeExploreTitle = "home-explore-title"
    const val homeExploreSub = "home-explore-sub"

    // Home services feed / category toggle
    const val homeBrowseToggle = "home-browse-toggle"
    const val serviceFeed = "service-feed"
    const val serviceFeedSentinel = "service-feed-sentinel"
    const val serviceFeedLoading = "service-feed-loading"
    const val serviceCard = "service-card"
    const val serviceCardCover = "service-card-cover"
    const val serviceCardCovered = "service-card-covered"
    const val serviceCardCoverFallback = "service-card-cover-fallback"
    const val serviceCardBody = "service-card-body"
    const val serviceCardTitle = "service-card-title"
    const val serviceCardPrice = "service-card-price"
    const val serviceCardProvider = "service-card-provider"
    const val serviceCardProviderLabel = "service-card-provider-label"
    const val serviceCardProviderName = "service-card-provider-name"
    const val serviceCardDescription = "service-card-description"
    const val serviceCardRating = "service-card-rating"
    const val serviceCardAction = "service-card-action"

    // Phrases / Earth-Mystical Parlance
    const val phraseCard = "phrase-card"
    const val phraseCardCovered = "phrase-card-covered"
    const val phraseCardBody = "phrase-card-body"
    const val phraseLocationHeader = "phrase-location-header"
    const val phraseLocationTag = "phrase-location-tag"
    const val phraseLocationIcon = "phrase-location-icon"
    const val phraseSpoken = "phrase-spoken"
    const val phraseRawAsk = "phrase-raw-ask"
    const val phraseVerse = "phrase-verse"
    const val phraseVerseBlock = "phrase-verse-block"
    const val phraseExpandHint = "phrase-expand-hint"
    const val phraseReactions = "phrase-reactions"
    const val phraseReactionBtn = "phrase-reaction-btn"

    // Admin portal
    const val adminToolbar = "admin-toolbar"
    const val adminActions = "admin-actions"
    const val adminRowActions = "admin-row-actions"
    const val adminPhotoCard = "admin-photo-card"
    const val adminChallengeRow = "admin-challenge-row"
    const val adminChallengeVideo = "admin-challenge-video"
    const val adminPhotoThumb = "admin-photo-thumb"
    const val adminUploadBlock = "admin-upload-block"
    const val adminCoverCard = "admin-cover-card"
    const val adminCoverPreview = "admin-cover-preview"
    const val adminPhraseThumb = "admin-phrase-thumb"
    const val adminLocationSuggestions = "admin-location-suggestions"
    const val adminIconField = "admin-icon-field"
    const val adminIconInput = "admin-icon-input"
    const val adminIconPreview = "admin-icon-preview"
    const val adminRefGrid = "admin-ref-grid"
    const val adminRefTile = "admin-ref-tile"
    const val adminRefTileSelected = "selected"
    const val adminRefThumb = "admin-ref-thumb"
    const val adminStatsCards = "admin-stats-cards"
    const val adminStatsCard = "admin-stats-card"
    const val adminStatsCardLabel = "admin-stats-card-label"
    const val adminStatsCardValue = "admin-stats-card-value"
    const val adminStatsCardHint = "admin-stats-card-hint"
    const val adminStatsTimezone = "admin-stats-timezone"
    const val adminStatsChart = "admin-stats-chart"
    const val adminStatsSvg = "admin-stats-svg"
    const val adminStatsBar = "admin-stats-bar"
    const val adminStatsBarActive = "admin-stats-bar-active"
    const val adminStatsAxis = "admin-stats-axis"
    const val adminStatsAxisLabel = "admin-stats-axis-label"
    const val adminStatsAxisLabelActive = "admin-stats-axis-label-active"
    const val adminStatsAxisLabelHidden = "admin-stats-axis-label-hidden"
    const val adminStatsLegend = "admin-stats-legend"
    const val adminStatsLegendVisitors = "admin-stats-legend-visitors"
    const val adminStatsLegendVisits = "admin-stats-legend-visits"
    const val adminStatsSelected = "admin-stats-selected"
    const val phraseSpokenLabel = "phrase-spoken-label"
    const val phrasesOriginStory = "phrases-origin-story"
    const val phraseInstructions = "phrase-instructions"
    const val phraseInstructionsLabel = "phrase-instructions-label"
    const val chatEmptyLead = "chat-empty-lead"
    const val chatEmptyActions = "chat-empty-actions"
    const val chatEmptyOr = "chat-empty-or"
    const val chatExploreCard = "chat-explore-card"
    const val chatExploreTitle = "chat-explore-title"
    const val chatExploreSub = "chat-explore-sub"
    const val chatBookmarkBtn = "chat-bookmark-btn"
    const val savedPanelBody = "saved-panel-body"
    const val studyExactRow = "study-exact-row"
    const val studyExactLabel = "study-exact-label"
    const val studyInputHint = "study-input-hint"
    const val studyLanguageBubbles = "study-language-bubbles"
    const val savedPanelEmpty = "saved-panel-empty"
    const val savedItem = "saved-item"
    const val savedItemSender = "saved-item-sender"
    const val savedItemText = "saved-item-text"
    const val savedItemActions = "saved-item-actions"
    const val savedItemAction = "saved-item-action"
    const val savedItemActionIconOnly = "saved-item-action-icon-only"
    const val savedItemActionDanger = "saved-item-action-danger"
    const val studySessionPhraseRow = "study-session-phrase-row"
    const val studySessionPhraseImage = "study-session-phrase-image"
    const val studySessionCard = "study-session-card"
    const val studySessionCardTitle = "study-session-card-title"
    const val studySessionExamGradeBadge = "study-session-exam-grade-badge"
    const val studySessionHeaderExamGradeBadge = "study-session-header-exam-grade-badge"
    const val studyExamResult = "study-exam-result"
    const val studyExamHero = "study-exam-hero"
    const val studyExamGradeMark = "study-exam-grade-mark"
    const val studyExamGradeValue = "study-exam-grade-value"
    const val studyExamGradeNumber = "study-exam-grade-number"
    const val studyExamGradeOutOf = "study-exam-grade-out-of"
    const val studyExamHeroCopy = "study-exam-hero-copy"
    const val studyExamLevel = "study-exam-level"
    const val studyExamCheer = "study-exam-cheer"
    const val studyExamSkills = "study-exam-skills"
    const val studyExamSkill = "study-exam-skill"
    const val studyExamSkillTrack = "study-exam-skill-track"
    const val studyExamSkillFill = "study-exam-skill-fill"
    const val studyExamSkillPips = "study-exam-skill-pips"
    const val studyExamSkillPip = "study-exam-skill-pip"
    const val studyExamSkillPipOn = "study-exam-skill-pip-on"
    const val studyExamSkillScore = "study-exam-skill-score"
    const val studyExamMoments = "study-exam-moments"
    const val studyExamMoment = "study-exam-moment"
    const val studyExamMomentPoints = "study-exam-moment-points"
    const val studyExamBriefing = "study-exam-briefing"
    const val studyExamOutlineTitle = "study-exam-outline-title"
    const val studyExamOutline = "study-exam-outline"
    const val studyExamOutlineItem = "study-exam-outline-item"
    const val studyExamOutlineIndex = "study-exam-outline-index"
    const val studyExamStart = "study-exam-start"
    const val studySessionCardActions = "study-session-card-actions"
    const val studySessionSectionTitle = "study-session-section-title"
    const val studyWordsGrid = "study-words-grid"
    const val studyWordsCard = "study-words-card"
    const val studyWordsPhoto = "study-words-photo"
    const val studyWordsPhotoImage = "study-words-photo-image"
    const val studyWordsCardContent = "study-words-card-content"
    const val studyWordsCardWord = "study-words-card-word"
    const val studyWordsMeaning = "study-words-meaning"
    const val studyWordsEmojiRow = "study-words-emoji-row"
    const val studyWordsMeaningLine = "study-words-meaning-line"
    const val studyWordsContextMeaning = "study-words-context-meaning"
    const val studyWordsTable = "study-words-table"
    const val studyWordsWord = "study-words-word"
    const val studyWordsReveal = "study-words-reveal"
    const val studyWordsRevealed = "study-words-revealed"
    const val studySessionRemoveBtn = "study-session-remove-btn"
    const val studySessionBody = "study-session-body"
    const val studySessionHint = "study-session-hint"
    const val studySessionHintRow = "study-session-hint-row"
    const val studySessionHintBold = "study-session-hint-bold"
    const val studySessionError = "study-session-error"
    const val studyCreationProgress = "study-creation-progress"
    const val studyCreationProgressHeader = "study-creation-progress-header"
    const val studyCreationProgressTitle = "study-creation-progress-title"
    const val studyCreationProgressPercent = "study-creation-progress-percent"
    const val studyCreationProgressBar = "study-creation-progress-bar"
    const val studyCreationProgressFill = "study-creation-progress-fill"
    const val studyCreationProgressSteps = "study-creation-progress-steps"
    const val studyCreationProgressStep = "study-creation-progress-step"
    const val studyCreationProgressStepRunning = "study-creation-progress-step-running"
    const val studyCreationProgressStepDone = "study-creation-progress-step-done"
    const val studyCreationProgressStepUpcoming = "study-creation-progress-step-upcoming"
    const val studyCreationProgressStepLabel = "study-creation-progress-step-label"
    const val studyCreationProgressStepCount = "study-creation-progress-step-count"
    const val studyModeTabs = "study-mode-tabs"
    const val studyWorksheetPrint = "study-worksheet-print"
    const val studySearchToggle = "study-search-toggle"
    const val studySearchPanel = "study-search-panel"
    const val studySearchFields = "study-search-fields"
    const val studySearchField = "study-search-field"
    const val studyReadBlock = "study-read-block"
    const val studyReadSentence = "study-read-sentence"
    const val studyReadBreak = "study-read-break"
    const val studyReadPlay = "study-read-play"
    const val studyWriteBlock = "study-write-block"
    const val studyWritePrompt = "study-write-prompt"
    const val studyWritePromptDim = "study-write-prompt-dim"
    const val studyWriteCorrect = "study-write-correct"
    const val studyWriteFeedback = "study-write-feedback"
    const val studyWriteChecking = "study-write-checking"
    const val studyWriteKeyboard = "study-write-keyboard"
    const val studyWriteThreadStage = "study-write-thread-stage"
    const val studyWriteThreadViewport = "study-write-thread-viewport"
    const val studyWriteThreadRow = "study-write-thread-row"
    const val studyWriteThreadGrapheme = "study-write-thread-grapheme"
    const val studyWriteThreadTyped = "study-write-thread-typed"
    const val studyWriteThreadCurrent = "study-write-thread-current"
    const val studyWriteThreadPending = "study-write-thread-pending"
    const val studyWriteThreadSpace = "study-write-thread-space"
    const val studyWriteThreadWrong = "study-write-thread-wrong"
    const val studyWriteThreadInput = "study-write-thread-input"
    const val studyWriteThreadDone = "study-write-thread-done"
    const val studyPracticeInputRow = "study-practice-input-row"
    const val studyPracticeRevealButton = "study-practice-reveal-button"
    const val studyPracticeHint = "study-practice-hint"
    const val studyPracticeHintParts = "study-practice-hint-parts"
    const val studyPracticeHintPart = "study-practice-hint-part"
    const val studyPracticeHintWord = "study-practice-hint-word"
    const val studyPracticeHintWordText = "study-practice-hint-word-text"
    const val studyPracticeHintWordTextVisible = "study-practice-hint-word-text-visible"
    const val studyPracticeHintMeaning = "study-practice-hint-meaning"
    const val studySpeakBlock = "study-speak-block"
    const val studySpeakPrompt = "study-speak-prompt"
    const val studyActBlock = "study-act-block"
    const val studyActPrompt = "study-act-prompt"
    const val studyActProgress = "study-act-progress"
    const val studyActCues = "study-act-cues"
    const val studyActCue = "study-act-cue"
    const val studyActCueEmoji = "study-act-cue-emoji"
    const val studyActCueText = "study-act-cue-text"
    const val studySpeakPhases = "study-speak-phases"
    const val studySpeakPhase = "study-speak-phase"
    const val studySpeakPhaseActive = "study-speak-phase-active"
    const val studySpeakRound = "study-speak-round"
    const val studySpeakActions = "study-speak-actions"
    const val studySpeakAttempts = "study-speak-attempts"
    const val studySpeakAttemptButton = "study-speak-attempt-button"
    const val studyRecallShell = "study-recall-shell"
    const val studyRecallFullscreen = "study-recall-fullscreen"
    const val studyRecallHeader = "study-recall-header"
    const val studyRecallIconButton = "study-recall-icon-button"
    const val studyRecallTitle = "study-recall-title"
    const val studyRecallBlock = "study-recall-block"
    const val studyRecallImage = "study-recall-image"
    const val studyRecallPrompt = "study-recall-prompt"
    const val studyRecallSource = "study-recall-source"
    const val studyRecallTimer = "study-recall-timer"
    const val studyRecallAnswerLabel = "study-recall-answer-label"
    const val studyRecallAnswer = "study-recall-answer"
    const val studyRecallActions = "study-recall-actions"
    const val studyRecallButton = "study-recall-button"
    const val studyRecallCorrect = "study-recall-correct"
    const val studyRecallIncorrect = "study-recall-incorrect"
    const val studyRecallTimeUp = "study-recall-time-up"
    const val studyRecallProgress = "study-recall-progress"
    const val studyRecallScore = "study-recall-score"
    const val studyRecallCueEnter = "study-recall-cue-enter"
    const val studyCuesShell = "study-cues-shell"
    const val studyCuesHeader = "study-cues-header"
    const val studyCuesTitle = "study-cues-title"
    const val studyCuesProgress = "study-cues-progress"
    const val studyCuesNotice = "study-cues-notice"
    const val studyCuesStage = "study-cues-stage"
    const val studyCuesSentence = "study-cues-sentence"
    const val studyCuesBlank = "study-cues-blank"
    const val studyCuesRevealed = "study-cues-revealed"
    const val studyCuesMeaning = "study-cues-meaning"
    const val studyCuesArrow = "study-cues-arrow"
    const val studyCuesButton = "study-cues-button"
    const val studyCuesComplete = "study-cues-complete"
    const val studyCheckShell = "study-check-shell"
    const val studyCheckList = "study-check-list"
    const val studyCheckSentence = "study-check-sentence"
    const val studyCheckWords = "study-check-words"
    const val studyCheckWord = "study-check-word"
    const val studyCheckBlank = "study-check-blank"
    const val studyCheckRevealFade = "study-check-reveal-fade"
    const val studyCheckPlain = "study-check-plain"
    const val studyCheckPhoto = "study-check-photo"
    const val studyCheckPhotoImage = "study-check-photo-image"
    const val studyCheckEmojiRow = "study-check-emoji-row"
    const val studyCheckMeaning = "study-check-meaning"
    const val studyCheckMeaningLine = "study-check-meaning-line"
    const val studyCheckContextMeaning = "study-check-context-meaning"
    const val studyCheckNext = "study-check-next"
    const val studyPairsShell = "study-pairs-shell"
    const val studyPairsHeader = "study-pairs-header"
    const val studyPairsTitle = "study-pairs-title"
    const val studyPairsProgress = "study-pairs-progress"
    const val studyPairsStage = "study-pairs-stage"
    const val studyPairsWord = "study-pairs-word"
    const val studyPairsOptions = "study-pairs-options"
    const val studyPairsOption = "study-pairs-option"
    const val studyPairsOptionEmojis = "study-pairs-option-emojis"
    const val studyPairsOptionWrong = "study-pairs-option-wrong"
    const val studyPairsComplete = "study-pairs-complete"
    const val studyPairsCelebration = "study-pairs-celebration"
    const val studyPairsCompleteText = "study-pairs-complete-text"
    const val studyExploreShell = "study-explore-shell"
    const val studyExploreFullscreen = "study-explore-fullscreen"
    const val studyExploreHeader = "study-explore-header"
    const val studyExploreTitle = "study-explore-title"
    const val studyExploreIconButton = "study-explore-icon-button"
    const val studyExploreLegend = "study-explore-legend"
    const val studyExploreLegendSwatch = "study-explore-legend-swatch"
    const val studyExploreField = "study-explore-field"
    const val studyExploreWorld = "study-explore-world"
    const val studyExploreDot = "study-explore-dot"
    const val studyExploreDotWord = "study-explore-dot-word"
    const val studyExploreDotPhrase = "study-explore-dot-phrase"
    const val studyExploreDotActive = "study-explore-dot-active"
    const val studyExploreParticle = "study-explore-particle"
    const val studyExploreParticleEmoji = "study-explore-particle-emoji"
    const val studyExploreParticleMeaning = "study-explore-particle-meaning"
    const val studyExploreParticleText = "study-explore-particle-text"
    const val studyVisualizeShell = "study-visualize-shell"
    const val studyVisualizeFullscreen = "study-visualize-fullscreen"
    const val studyVisualizeHeader = "study-visualize-header"
    const val studyVisualizeIconButton = "study-visualize-icon-button"
    const val studyVisualizeTitle = "study-visualize-title"
    const val studyVisualizeProgress = "study-visualize-progress"
    const val studyVisualizeNotice = "study-visualize-notice"
    const val studyVisualizeWelcome = "study-visualize-welcome"
    const val studyVisualizeHint = "study-visualize-hint"
    const val studyVisualizePrimary = "study-visualize-primary"
    const val studyVisualizeStage = "study-visualize-stage"
    const val studyVisualizeImageLayer = "study-visualize-image-layer"
    const val studyVisualizeImageDriftX = "study-visualize-image-drift-x"
    const val studyVisualizeImageDriftY = "study-visualize-image-drift-y"
    const val studyVisualizeBackground = "study-visualize-background"
    const val studyVisualizeBackgroundOutgoing = "study-visualize-background-outgoing"
    const val studyVisualizeVignette = "study-visualize-vignette"
    const val studyVisualizeSceneLoading = "study-visualize-scene-loading"
    const val studyVisualizeChoice = "study-visualize-choice"
    const val studyVisualizeChoiceLeaving = "study-visualize-choice-leaving"
    const val studyVisualizeChoiceCorrect = "study-visualize-choice-correct"
    const val studyVisualizeChoiceText = "study-visualize-choice-text"
    const val studyVisualizeComplete = "study-visualize-complete"
    const val studyVisualizeCompleteTitle = "study-visualize-complete-title"
    const val studyVisualizeGallery = "study-visualize-gallery"
    const val studyVisualizeGalleryCard = "study-visualize-gallery-card"
    const val studyVisualizeGalleryImage = "study-visualize-gallery-image"
    const val studyVisualizeGalleryPlaceholder = "study-visualize-gallery-placeholder"
    const val studyVisualizeGalleryWord = "study-visualize-gallery-word"
    const val studyIdentifyShell = "study-identify-shell"
    const val studyIdentifyFullscreen = "study-identify-fullscreen"
    const val studyIdentifyHeader = "study-identify-header"
    const val studyIdentifyIconButton = "study-identify-icon-button"
    const val studyIdentifyTitle = "study-identify-title"
    const val studyIdentifyProgress = "study-identify-progress"
    const val studyIdentifyHint = "study-identify-hint"
    const val studyIdentifyNotice = "study-identify-notice"
    const val studyIdentifyStage = "study-identify-stage"
    const val studyIdentifyCanvas = "study-identify-canvas"
    const val studyIdentifyCoin = "study-identify-coin"
    const val studyIdentifyCoinInner = "study-identify-coin-inner"
    const val studyIdentifyFlipped = "study-identify-flipped"
    const val studyIdentifyActive = "study-identify-active"
    const val studyIdentifyCoinFace = "study-identify-coin-face"
    const val studyIdentifyCoinPhoto = "study-identify-coin-photo"
    const val studyIdentifyCoinImage = "study-identify-coin-image"
    const val studyIdentifyCoinPlaceholder = "study-identify-coin-placeholder"
    const val studyIdentifyCoinEmojis = "study-identify-coin-emojis"
    const val studyIdentifyCoinWord = "study-identify-coin-word"
    const val studyIdentifyFooter = "study-identify-footer"
    const val studyIdentifyPrimary = "study-identify-primary"
    const val studyBubblesShell = "study-bubbles-shell"
    const val studyBubblesLowFps = "study-bubbles-low-fps"
    const val studyBubblesFullscreen = "study-bubbles-fullscreen"
    const val studyBubblesHeader = "study-bubbles-header"
    const val studyBubblesTitle = "study-bubbles-title"
    const val studyBubblesHud = "study-bubbles-hud"
    const val studyBubblesBadge = "study-bubbles-badge"
    const val studyBubblesLives = "study-bubbles-lives"
    const val studyBubblesLivesHurt = "study-bubbles-lives-hurt"
    const val studyBubblesHeart = "study-bubbles-heart"
    const val studyBubblesHeartLost = "study-bubbles-heart-lost"
    const val studyBubblesIconButton = "study-bubbles-icon-button"
    const val studyBubblesStage = "study-bubbles-stage"
    const val studyBubblesStageHurt = "study-bubbles-stage-hurt"
    const val studyBubblesStageHurtAlt = "study-bubbles-stage-hurt-alt"
    const val studyBubblesSky = "study-bubbles-sky"
    const val studyBubblesSkyHurtFlash = "study-bubbles-sky-hurt-flash"
    const val studyBubblesMoon = "study-bubbles-moon"
    const val studyBubblesStar = "study-bubbles-star"
    const val studyBubblesItem = "study-bubbles-item"
    const val studyBubblesItemText = "study-bubbles-item-text"
    const val studyBubblesItemPopping = "study-bubbles-item-popping"
    const val studyBubblesItemWrong = "study-bubbles-item-wrong"
    const val studyBubblesPopRing = "study-bubbles-pop-ring"
    const val studyBubblesPopDroplet = "study-bubbles-pop-droplet"
    const val studyBubblesGround = "study-bubbles-ground"
    const val studyBubblesGrassHills = "study-bubbles-grass-hills"
    const val studyBubblesGrassBlades = "study-bubbles-grass-blades"
    const val studyBubblesPromptCard = "study-bubbles-prompt-card"
    const val studyBubblesPromptText = "study-bubbles-prompt-text"
    const val studyBubblesPromptDots = "study-bubbles-prompt-dots"
    const val studyBubblesPromptDot = "study-bubbles-prompt-dot"
    const val studyBubblesPromptDotDone = "study-bubbles-prompt-dot-done"
    const val studyBubblesOverlay = "study-bubbles-overlay"
    const val studyBubblesOverlayCard = "study-bubbles-overlay-card"
    const val studyBubblesOverlayTitle = "study-bubbles-overlay-title"
    const val studyBubblesOverlayHint = "study-bubbles-overlay-hint"
    const val studyBubblesPrimary = "study-bubbles-primary"
    const val studyBubblesLifeToast = "study-bubbles-life-toast"
    const val studyGardenShell = "study-garden-shell"
    const val studyGardenStatus = "study-garden-status"
    const val studyGardenHeading = "study-garden-heading"
    const val studyGardenEyebrow = "study-garden-eyebrow"
    const val studyGardenTitle = "study-garden-title"
    const val studyGardenActions = "study-garden-actions"
    const val studyGardenModeSwitch = "study-garden-mode-switch"
    const val studyGardenModeButton = "study-garden-mode-button"
    const val studyGardenModeButtonActive = "study-garden-mode-button-active"
    const val studyGardenProgress = "study-garden-progress"
    const val studyGardenRemaining = "study-garden-remaining"
    const val studyGardenMusic = "study-garden-music"
    const val studyGardenStage = "study-garden-stage"
    const val studyGardenCanvas = "study-garden-canvas"
    const val studyGardenTextStage = "study-garden-text-stage"
    const val studyGardenTextWorld = "study-garden-text-world"
    const val studyGardenTextGarden = "study-garden-text-garden"
    const val studyGardenTextGardenTitle = "study-garden-text-garden-title"
    const val studyGardenTextTholoi = "study-garden-text-tholoi"
    const val studyGardenTextTholos = "study-garden-text-tholos"
    const val studyGardenTextTholosButton = "study-garden-text-tholos-button"
    const val studyGardenTextEmojis = "study-garden-text-emojis"
    const val studyGardenTextPhrase = "study-garden-text-phrase"
    const val studyGardenTextConfirm = "study-garden-text-confirm"
    const val studyGardenTextGardenComplete = "study-garden-text-garden-complete"
    const val studyGardenCanvasActions = "study-garden-canvas-actions"
    const val studyGardenFullscreen = "study-garden-fullscreen"
    const val studyGardenPhraseCard = "study-garden-phrase-card"
    const val studyGardenPhrase = "study-garden-phrase"
    const val studyGardenQuestion = "study-garden-question"
    const val studyGardenHint = "study-garden-hint"
    const val studyGardenComplete = "study-garden-complete"
    const val studyGardenAnnouncement = "study-garden-announcement"
    const val studyScenesShell = "study-scenes-shell"
    const val studyScenesHeading = "study-scenes-heading"
    const val studyScenesEyebrow = "study-scenes-eyebrow"
    const val studyScenesTitle = "study-scenes-title"
    const val studyScenesHint = "study-scenes-hint"
    const val studyScenesList = "study-scenes-list"
    const val studyScenesCard = "study-scenes-card"
    const val studyScenesCardHeading = "study-scenes-card-heading"
    const val studyScenesSceneTitle = "study-scenes-scene-title"
    const val studyScenesSceneCount = "study-scenes-scene-count"
    const val studyScenesStage = "study-scenes-stage"
    const val studyScenesImage = "study-scenes-image"
    const val studyScenesOverlay = "study-scenes-overlay"
    const val studyScenesBubble = "study-scenes-bubble"
    const val studyScenesBubbleActive = "study-scenes-bubble-active"
    const val studyScenesBubbleMarker = "study-scenes-bubble-marker"
    const val studyScenesBubbleText = "study-scenes-bubble-text"
    const val studyScenesReplay = "study-scenes-replay"
    const val studyScenesPlaceholder = "study-scenes-placeholder"
    const val studyScenesStatus = "study-scenes-status"
    const val studyScenesRetry = "study-scenes-retry"
    const val studyScenesPreparing = "study-scenes-preparing"
    const val studyMeshShell = "study-mesh-shell"
    const val studyMeshHeading = "study-mesh-heading"
    const val studyMeshEyebrow = "study-mesh-eyebrow"
    const val studyMeshTitle = "study-mesh-title"
    const val studyMeshHint = "study-mesh-hint"
    const val studyMeshSky = "study-mesh-sky"
    const val studyMeshCanvas = "study-mesh-canvas"
    const val studyMeshStar = "study-mesh-star"
    const val studyMeshStarInert = "study-mesh-star-inert"
    const val studyMeshStarPreview = "study-mesh-star-preview"
    const val studyMeshStudySet = "study-mesh-study-set"
    const val studyMeshSeedChip = "study-mesh-seed-chip"
    const val studyMeshSeedChipActive = "study-mesh-seed-chip-active"
    const val studyMeshSpecimen = "study-mesh-specimen"
    const val studyMeshReading = "study-mesh-reading"
    const val studyMeshGloss = "study-mesh-gloss"
    const val studyMeshGlossPartial = "study-mesh-gloss-partial"
    const val studyMeshTags = "study-mesh-tags"
    const val studyMeshTag = "study-mesh-tag"
    const val studyMeshTagNegative = "study-mesh-tag-negative"
    const val studyMeshXray = "study-mesh-xray"
    const val studyMeshChunk = "study-mesh-chunk"
    const val studyMeshRoleTime = "study-mesh-role-time"
    const val studyMeshRoleSubject = "study-mesh-role-subject"
    const val studyMeshRoleVerb = "study-mesh-role-verb"
    const val studyMeshRoleObject = "study-mesh-role-object"
    const val studyMeshRoleModal = "study-mesh-role-modal"
    const val studyMeshRoleParticle = "study-mesh-role-particle"
    const val studyMeshRolePunct = "study-mesh-role-punct"
    const val studyMeshDeck = "study-mesh-deck"
    const val studyMeshDeckGroup = "study-mesh-deck-group"
    const val studyMeshDeckLabel = "study-mesh-deck-label"
    const val studyMeshDeckChips = "study-mesh-deck-chips"
    const val studyMeshChip = "study-mesh-chip"
    const val studyMeshChipAdd = "study-mesh-chip-add"
    const val studyMeshChipRemove = "study-mesh-chip-remove"
    const val studyMeshChipReplace = "study-mesh-chip-replace"
    const val studyMeshChipPreview = "study-mesh-chip-preview"
    const val studyMeshChipSelected = "study-mesh-chip-selected"
    const val studyMeshPiece = "study-mesh-piece"
    const val studyMeshPieceEnter = "study-mesh-piece-enter"
    const val studyMeshPieceExit = "study-mesh-piece-exit"
    const val studyMeshChunkEnter = "study-mesh-chunk-enter"
    const val studyMeshChunkReplace = "study-mesh-chunk-replace"
    const val studyMeshChunkExit = "study-mesh-chunk-exit"
    const val studyMeshChipLabel = "study-mesh-chip-label"
    const val studyMeshChipSublabel = "study-mesh-chip-sublabel"
    const val studyMeshControls = "study-mesh-controls"
    const val studyMeshControl = "study-mesh-control"
    const val studyMeshControlActive = "study-mesh-control-active"
    const val studyMeshTrail = "study-mesh-trail"
    const val studyMeshTrailStep = "study-mesh-trail-step"
    const val studyMeshTrailStepCurrent = "study-mesh-trail-step-current"
    const val studyMeshCoverage = "study-mesh-coverage"
    const val studyMeshStatus = "study-mesh-status"
    const val studyMeshRetry = "study-mesh-retry"
    const val studyMeshPartial = "study-mesh-partial"
    const val studyPlayBlock = "study-play-block"
    const val studyPlayDescription = "study-play-description"
    const val studyPlayLine = "study-play-line"
    const val studyPlayLineYou = "study-play-line-you"
    const val studyPlayLineOther = "study-play-line-other"
    const val studyPlaySpeaker = "study-play-speaker"
    const val studyPlayStatus = "study-play-status"
    const val studyTalkBlock = "study-talk-block"
    const val studyTalkShell = "study-talk-shell"
    const val studyTalkFullscreen = "study-talk-fullscreen"
    const val studyTalkHeader = "study-talk-header"
    const val studyTalkIconButton = "study-talk-icon-button"
    const val studyTalkTitle = "study-talk-title"
    const val studyTalkProgress = "study-talk-progress"
    const val studyTalkStage = "study-talk-stage"
    const val studyTalkBackground = "study-talk-background"
    const val studyTalkBackgroundVisible = "study-talk-background-visible"
    const val studyTalkVignette = "study-talk-vignette"
    const val studyTalkHud = "study-talk-hud"
    const val studyTalkCharacterButton = "study-talk-character-button"
    const val studyTalkCharacter = "study-talk-character"
    const val studyTalkCharacterVisible = "study-talk-character-visible"
    const val studyTalkCharacterEntering = "study-talk-character-entering"
    const val studyTalkCharacterTapped = "study-talk-character-tapped"
    const val studyTalkIntent = "study-talk-intent"
    const val studyTalkAnswer = "study-talk-answer"
    const val studyTalkActions = "study-talk-actions"
    const val studyTalkActionsIconOnly = "study-talk-actions-icon-only"
    const val studyTalkStatus = "study-talk-status"
    const val studyTalkBuildHeader = "study-talk-build-header"
    const val studyTalkBuildProgress = "study-talk-build-progress"
    const val studyTalkProgressBar = "study-talk-progress-bar"
    const val studyTalkProgressFill = "study-talk-progress-fill"
    const val studyTalkProgressBreakdown = "study-talk-progress-breakdown"
    const val studyTalkPreparationSteps = "study-talk-preparation-steps"
    const val studyTalkPreparationStep = "study-talk-preparation-step"
    const val studyTalkPreparationStepStatus = "study-talk-preparation-step-status"
    const val studyTalkPreparationComplete = "study-talk-preparation-complete"
    const val studyTalkPreparationRunning = "study-talk-preparation-running"
    const val studyTalkPreparationFailed = "study-talk-preparation-failed"
    const val studyTalkPreparationUpcoming = "study-talk-preparation-upcoming"
    const val studyTalkJournal = "study-talk-journal"
    const val studyTalkJournalTitle = "study-talk-journal-title"
    const val studyTalkJournalEmpty = "study-talk-journal-empty"
    const val studyTalkJournalEntries = "study-talk-journal-entries"
    const val studyTalkJournalEntry = "study-talk-journal-entry"
    const val studyTalkJournalEntryHeading = "study-talk-journal-entry-heading"
    const val studyTalkJournalOutcome = "study-talk-journal-outcome"
    const val studyTalkJournalMetadata = "study-talk-journal-metadata"
    const val studyTalkJournalDetail = "study-talk-journal-detail"
    const val studyTalkComplete = "study-talk-complete"
    const val studyTalkRecap = "study-talk-recap"
    const val studyTalkRecapHero = "study-talk-recap-hero"
    const val studyTalkRecapSparkles = "study-talk-recap-sparkles"
    const val studyTalkRecapSparkle = "study-talk-recap-sparkle"
    const val studyTalkRecapBadge = "study-talk-recap-badge"
    const val studyTalkRecapTitle = "study-talk-recap-title"
    const val studyTalkRecapScenes = "study-talk-recap-scenes"
    const val studyTalkRecapScene = "study-talk-recap-scene"
    const val studyTalkRecapBackdrop = "study-talk-recap-backdrop"
    const val studyTalkRecapBackdropImage = "study-talk-recap-backdrop-image"
    const val studyTalkRecapSceneHeading = "study-talk-recap-scene-heading"
    const val studyTalkRecapSceneTitle = "study-talk-recap-scene-title"
    const val studyTalkRecapSceneProgress = "study-talk-recap-scene-progress"
    const val studyTalkRecapLines = "study-talk-recap-lines"
    const val studyTalkRecapLine = "study-talk-recap-line"
    const val studyTalkRecapLineYou = "study-talk-recap-line-you"
    const val studyTalkRecapAvatar = "study-talk-recap-avatar"
    const val studyTalkRecapBubble = "study-talk-recap-bubble"
    const val studyTalkRecapBubbleButton = "study-talk-recap-bubble-button"
    const val studyTalkRecapBubbleContent = "study-talk-recap-bubble-content"
    const val studyTalkRecapSpeaker = "study-talk-recap-speaker"
    const val studyTalkRecapText = "study-talk-recap-text"
    const val studyTalkRecapRestart = "study-talk-recap-restart"
    const val studyComprehendShell = "study-comprehend-shell"
    const val studyComprehendFullscreen = "study-comprehend-fullscreen"
    const val studyComprehendHeader = "study-comprehend-header"
    const val studyComprehendHeaderLeft = "study-comprehend-header-left"
    const val studyComprehendTitle = "study-comprehend-title"
    const val studyComprehendMeta = "study-comprehend-meta"
    const val studyComprehendSceneSteps = "study-comprehend-scene-steps"
    const val studyComprehendSceneStep = "study-comprehend-scene-step"
    const val studyComprehendSceneStepActive = "study-comprehend-scene-step-active"
    const val studyComprehendSceneStepDone = "study-comprehend-scene-step-done"
    const val studyComprehendStage = "study-comprehend-stage"
    const val studyComprehendCanvas = "study-comprehend-canvas"
    const val studyComprehendTasksPanel = "study-comprehend-tasks-panel"
    const val studyComprehendTasksHeader = "study-comprehend-tasks-header"
    const val studyComprehendTasksList = "study-comprehend-tasks-list"
    const val studyComprehendTaskItem = "study-comprehend-task-item"
    const val studyComprehendTaskDone = "study-comprehend-task-done"
    const val studyComprehendInventoryBar = "study-comprehend-inventory-bar"
    const val studyComprehendInventoryItems = "study-comprehend-inventory-items"
    const val studyComprehendInventoryChip = "study-comprehend-inventory-chip"
    const val studyComprehendInventoryChipSelected = "study-comprehend-inventory-chip-selected"
    const val studyComprehendInventoryThumb = "study-comprehend-inventory-thumb"
    const val studyComprehendInteractionStack = "study-comprehend-interaction-stack"
    const val studyComprehendActionTray = "study-comprehend-action-tray"
    const val studyComprehendActionHeader = "study-comprehend-action-header"
    const val studyComprehendActionButtons = "study-comprehend-action-buttons"
    const val studyComprehendActionBtn = "study-comprehend-action-btn"
    const val studyComprehendActionBtnPrimary = "study-comprehend-action-btn-primary"
    const val studyComprehendNextSceneWrap = "study-comprehend-next-scene-wrap"
    const val studyComprehendNextSceneBtn = "study-comprehend-next-scene-btn"
    const val studyComprehendStatusCard = "study-comprehend-status-card"
    const val studyComprehendSpinner = "study-comprehend-spinner"
    const val studyComprehendLoadingOverlay = "study-comprehend-loading-overlay"
    const val studyComprehendWebGpuSteps = "study-comprehend-webgpu-steps"
    const val studyComprehendHintFooter = "study-comprehend-hint-footer"
    const val studyComprehendToast = "study-comprehend-toast"
    const val studySentenceBlock = "study-sentence-block"
    const val studySentenceImage = "study-sentence-image"
    const val studySentenceImagePlaceholder = "study-sentence-image-placeholder"
    const val studyBreakdownButton = "study-breakdown-button"
    const val studyBreakdownSheet = "study-breakdown-sheet"
    const val studyBreakdownSteps = "study-breakdown-steps"
    const val studyBreakdownStep = "study-breakdown-step"
    const val studyBreakdownStepActive = "study-breakdown-step-active"
    const val studyBreakdownSentence = "study-breakdown-sentence"
    const val studyBreakdownPrompt = "study-breakdown-prompt"
    const val studyBreakdownConversation = "study-breakdown-conversation"
    const val studyBreakdownConversationLine = "study-breakdown-conversation-line"
    const val studyBreakdownConversationSpeaker = "study-breakdown-conversation-speaker"
    const val studyBreakdownConversationText = "study-breakdown-conversation-text"
    const val studyBreakdownConversationTranslation = "study-breakdown-conversation-translation"
    const val studyBreakdownChunk = "study-breakdown-chunk"
    const val studyBreakdownChunkActive = "study-breakdown-chunk-active"
    const val studyBreakdownActions = "study-breakdown-actions"
    const val studyBreakdownFooter = "study-breakdown-footer"
    const val studyBreakdownMeaning = "study-breakdown-meaning"
    const val studyBreakdownYourTurn = "study-breakdown-your-turn"
    const val studyBreakdownListen = "study-breakdown-listen"
    const val studyBreakdownPhotos = "study-breakdown-photos"
    const val studyBreakdownPhotoRow = "study-breakdown-photo-row"
    const val studyBreakdownPhoto = "study-breakdown-photo"
    const val studySentenceImageStatus = "study-sentence-image-status"
    const val studySentenceImageStatusBusy = "study-sentence-image-status-busy"
    const val studySentenceError = "study-sentence-error"
    const val studyTokenPlain = "study-token-plain"
    const val studyTokenPending = "study-token-pending"
    const val studyTokenDetail = "study-token-detail"
    const val studyTokenDetailTitle = "study-token-detail-title"
    const val studyTokenDetailEmojis = "study-token-detail-emojis"
    const val studyWordImage = "study-word-image"
    const val studyWordImagePlaceholder = "study-word-image-placeholder"
    const val studyEmphasisSpeakMode = "study-emphasis-speak-mode"
    const val studyEmphasisSentence = "study-emphasis-sentence"
    const val studyEmphasisWord = "study-emphasis-word"
    const val studyEmphasisImage = "study-emphasis-image"
    const val studyEmphasisImageLoaded = "study-emphasis-image-loaded"
    const val studyEmphasisImagePlaceholder = "study-emphasis-image-placeholder"
    const val studyEmphasisDot = "study-emphasis-dot"
    const val studyEmphasisTap = "study-emphasis-tap"
    const val studyExampleSentence = "study-example-sentence"
    const val studyExampleSentenceLoading = "study-example-sentence-loading"
    const val studyExampleWord = "study-example-word"
    const val studyExampleTranslation = "study-example-translation"
    const val studyPlayground = "study-playground"
    const val studyPlaygroundHint = "study-playground-hint"
    const val studyPlaygroundRow = "study-playground-row"
    const val studyPlaygroundInput = "study-playground-input"
    const val studyPlaygroundSend = "study-playground-send"
    const val studyPlaygroundError = "study-playground-error"
    const val studyPlaygroundResult = "study-playground-result"
    const val studyPlaygroundBadge = "study-playground-badge"
    const val studyPlaygroundBadgeNatural = "study-playground-badge-natural"
    const val studyPlaygroundBadgeUnnatural = "study-playground-badge-unnatural"
    const val studyPlaygroundSummary = "study-playground-summary"
    const val studyPlaygroundImage = "study-playground-image"
    const val studyPlaygroundImageStatus = "study-playground-image-status"
    const val studyPlaygroundImageStatusBusy = "study-playground-image-status-busy"
    const val studyPlaygroundSendBusy = "study-playground-send-busy"
    const val studyPreparingMeanings = "study-preparing-meanings"
    const val studyStoryShell = "study-story-shell"
    const val studyAdventureShell = "study-adventure-shell"
    const val studyAdventureFullscreen = "study-adventure-fullscreen"
    const val studyAdventureHeader = "study-adventure-header"
    const val studyAdventureIconButton = "study-adventure-icon-button"
    const val studyAdventureTitle = "study-adventure-title"
    const val studyAdventureHint = "study-adventure-hint"
    const val studyAdventureEmpty = "study-adventure-empty"
    const val studyAdventureGrid = "study-adventure-grid"
    const val studyAdventureLevel = "study-adventure-level"
    const val studyAdventureLocked = "study-adventure-locked"
    const val studyAdventureLevelNumber = "study-adventure-level-number"
    const val studyAdventureLevelStatus = "study-adventure-level-status"
    const val studyAdventureCard = "study-adventure-card"
    const val studyAdventureIntro = "study-adventure-intro"
    const val studyAdventureStage = "study-adventure-stage"
    const val studyAdventurePromptSentence = "study-adventure-prompt-sentence"
    const val studyAdventureTranslation = "study-adventure-translation"
    const val studyAdventureReview = "study-adventure-review"
    const val studyAdventureReviewSentence = "study-adventure-review-sentence"
    const val studyAdventureReviewWord = "study-adventure-review-word"
    const val studyAdventureFlashGrid = "study-adventure-flash-grid"
    const val studyAdventureFlashItem = "study-adventure-flash-item"
    const val studyAdventureFlashcard = "study-adventure-flashcard"
    const val studyAdventureFlashInner = "study-adventure-flash-inner"
    const val studyAdventureFlashFlipped = "study-adventure-flash-flipped"
    const val studyAdventureFlashFace = "study-adventure-flash-face"
    const val studyAdventureFlashWord = "study-adventure-flash-word"
    const val studyAdventureFlashMeaning = "study-adventure-flash-meaning"
    const val studyAdventureFlashImage = "study-adventure-flash-image"
    const val studyAdventureFlashMeaningText = "study-adventure-flash-meaning-text"
    const val studyAdventurePrimary = "study-adventure-primary"
    const val studyAdventurePlay = "study-adventure-play"
    const val studyAdventureBackdrop = "study-adventure-backdrop"
    const val studyAdventureTop = "study-adventure-top"
    const val studyAdventureProgressTrack = "study-adventure-progress-track"
    const val studyAdventureProgressFill = "study-adventure-progress-fill"
    const val studyAdventureWords = "study-adventure-words"
    const val studyAdventureWord = "study-adventure-word"
    const val studyAdventureWordCorrect = "study-adventure-word-correct"
    const val studyAdventureWordText = "study-adventure-word-text"
    const val studyAdventureHealth = "study-adventure-health"
    const val studyAdventureHealthMastered = "study-adventure-health-mastered"
    const val studyAdventureHealthSegment = "study-adventure-health-segment"
    const val studyAdventureHealthFilled = "study-adventure-health-filled"
    const val studyAdventurePrompt = "study-adventure-prompt"
    const val studyAdventurePromptWord = "study-adventure-prompt-word"
    const val studyAdventureTimer = "study-adventure-timer"
    const val studyAdventureTimerFill = "study-adventure-timer-fill"
    const val studyAdventureCorrect = "study-adventure-correct"
    const val studyAdventureCorrectMark = "study-adventure-correct-mark"
    const val studyAdventureMessage = "study-adventure-message"
    const val studyAdventureMessageTitle = "study-adventure-message-title"
    const val studyStoryCard = "study-story-card"
    const val studyStoryCardFullscreen = "study-story-card-fullscreen"
    const val studyStoryHeader = "study-story-header"
    const val studyStoryProgress = "study-story-progress"
    const val studyStoryChapter = "study-story-chapter"
    const val studyStoryImage = "study-story-image"
    const val studyStoryImagePlaceholder = "study-story-image-placeholder"
    const val studyStoryWord = "study-story-word"
    const val studyStorySentence = "study-story-sentence"
    const val studyStoryMeaningLabel = "study-story-meaning-label"
    const val studyStoryMeaning = "study-story-meaning"
    const val studyStoryActions = "study-story-actions"
    const val studyStoryBack = "study-story-back"
    const val studyStoryContinue = "study-story-continue"
    const val studyStoryFullscreen = "study-story-fullscreen"
    const val studyWatchPlayer = "study-watch-player"
    const val studyWatchStage = "study-watch-stage"
    const val studyWatchImage = "study-watch-image"
    const val studyWatchImageBkg = "study-watch-image-bkg"
    const val studyWatchStageStatus = "study-watch-stage-status"
    const val studyWatchControls = "study-watch-controls"
    const val studyWatchSeek = "study-watch-seek"
    const val studyWatchSeekTrack = "study-watch-seek-track"
    const val studyWatchSeekFill = "study-watch-seek-fill"
    const val studyWatchSeekMarker = "study-watch-seek-marker"
    const val studyWatchSeekThumb = "study-watch-seek-thumb"
    const val studyWatchTime = "study-watch-time"
    const val studyWatchSpeed = "study-watch-speed"
    const val studyWatchFullscreen = "study-watch-fullscreen"
    const val studyWatchPlayerFullscreen = "study-watch-player-fullscreen"
    const val studyFluency = "study-fluency"
    const val studyFluencyFeed = "study-fluency-feed"
    const val studyFluencyPaper = "study-fluency-paper"
    const val studyFluencySelected = "study-fluency-selected"
    const val studyFluencyActive = "study-fluency-active"
    const val studyFluencyWords = "study-fluency-words"
    const val studyFluencyWord = "study-fluency-word"
    const val studyFluencyWordHighlight = "study-fluency-word-highlight"
    const val studyFluencyCountdown = "study-fluency-countdown"
    const val studyFluencyCountdownDot = "study-fluency-countdown-dot"
    const val studyFluencyCountdownDotActive = "study-fluency-countdown-dot-active"
    const val studyFluencyProgress = "study-fluency-progress"
    const val studyFluencyControls = "study-fluency-controls"
    const val studyFluencyKeyboardHint = "study-fluency-keyboard-hint"
    const val storiesSoon = "stories-soon"
    const val storiesGrid = "stories-grid"
    const val challengeStartCard = "challenge-start-card"
    const val meetPitchClamp = "meet-pitch-clamp"
    const val meetCardBody = "meet-card-body"
    const val meetDetailPhoto = "meet-detail-photo"
    const val meetDetailPitch = "meet-detail-pitch"
    const val meetPickPhoto = "meet-pick-photo"
    const val meetAdminPhoto = "meet-admin-photo"
    const val locationCard = "location-card"
    const val locationCardMain = "location-card-main"
    const val locationCardPhotos = "location-card-photos"
    const val locationCardPhotosTrack = "location-card-photos-track"
    const val locationCardPhoto = "location-card-photo"
    const val locationCardPhotoFallback = "location-card-photo-fallback"
    const val locationCardCategory = "location-card-category"
    const val locationCardBody = "location-card-body"
    const val locationCardName = "location-card-name"
    const val locationCardType = "location-card-type"
    const val locationCardMeta = "location-card-meta"
    const val locationCardHours = "location-card-hours"
    const val locationHoursInline = "location-hours-inline"
    const val locationWeeklyHours = "location-weekly-hours"
    const val locationWeeklyHoursRow = "location-weekly-hours-row"
    const val locationWeeklyHoursDay = "location-weekly-hours-day"
    const val locationWeeklyHoursTime = "location-weekly-hours-time"
    const val locationWeeklyHoursClosed = "location-weekly-hours-closed"
    const val locationWeeklyHoursToday = "location-weekly-hours-today"
    const val locationCardActions = "location-card-actions"
    const val locationHighlights = "location-highlights"
    const val locationHighlight = "location-highlight"
    const val locationHighlightTone0 = "location-highlight-0"
    const val locationHighlightTone1 = "location-highlight-1"
    const val locationHighlightTone2 = "location-highlight-2"
    const val locationStatus = "location-status"
    const val locationStatusPlanning = "location-status-planning"
    const val locationStatusSoon = "location-status-soon"
    const val locationStatusOpen = "location-status-open"
    const val locationStatusClosed = "location-status-closed"
    const val locationDetailPhotos = "location-detail-photos"
    const val locationDetailPhoto = "location-detail-photo"
    const val locationContentPhoto = "location-content-photo"
    const val locationFooter = "location-footer"
    const val locationMarkdown = "location-markdown"
    const val zaloContactBtn = "zalo-contact-btn"
    const val zaloContactIcon = "zalo-contact-icon"
    const val zaloContactCopy = "zalo-contact-copy"
    const val zaloContactBrand = "zalo-contact-brand"
    const val zaloContactNumber = "zalo-contact-number"
    const val zaloQrDialog = "zalo-qr-dialog"
    const val zaloQrFrame = "zalo-qr-frame"
    const val zaloQrImage = "zalo-qr-image"
    const val zaloQrNumber = "zalo-qr-number"
    const val locationMarkdownEm = "location-markdown-em"
    const val locationAdminPhotos = "location-admin-photos"
    const val locationAdminPhotoWrap = "location-admin-photo-wrap"
    const val locationAdminPhoto = "location-admin-photo"
    const val locationScheduleRow = "location-schedule-row"
    const val challengeCover = "challenge-cover"
    const val challengeCoverMedia = "challenge-cover-media"
    const val challengePickVideo = "challenge-pick-video"
    const val challengePickPreview = "challenge-pick-preview"
    const val challengesReviewList = "challenges-review-list"
    const val challengeReviewCard = "challenge-review-card"
    const val challengeReviewThumb = "challenge-review-thumb"
    const val challengeReviewThumbImg = "challenge-review-thumb-img"
    const val challengeProgressTrack = "challenge-progress-track"
    const val challengeProgressFill = "challenge-progress-fill"
    const val challengePlayer = "challenge-player"
    const val challengePlayerEmpty = "challenge-player-empty"
    const val challengeStage = "challenge-stage"
    const val challengeVideoWrap = "challenge-video-wrap"
    const val challengeVideo = "challenge-video"
    const val challengePreload = "challenge-preload"
    const val challengeFlyEmoji = "challenge-fly-emoji"
    const val challengeClose = "challenge-close"
    const val challengeTopMeta = "challenge-top-meta"
    const val challengeMedal = "challenge-medal"
    const val challengeMedalGold = "challenge-medal-gold"
    const val challengeMedalSilver = "challenge-medal-silver"
    const val challengeMedalBronze = "challenge-medal-bronze"
    const val challengeVoteCount = "challenge-vote-count"
    const val challengeName = "challenge-name"
    const val challengeCaption = "challenge-caption"
    const val challengePauseHint = "challenge-pause-hint"
    const val challengeBottom = "challenge-bottom"
    const val challengeOverlayBar = "challenge-overlay-bar"
    const val challengeNavBtns = "challenge-nav-btns"
    const val challengeDock = "challenge-dock"
    const val challengeNextBtn = "challenge-next-btn"
    const val challengeEmojiRow = "challenge-emoji-row"
    const val challengeEmojiBtn = "challenge-emoji-btn"
    const val challengeEmojiBtnActive = "challenge-emoji-btn-active"
    const val challengeVoteBtn = "challenge-vote-btn"
    const val challengeVoteBtnOn = "challenge-vote-btn-on"
    const val storyCoverCard = "story-cover-card"
    const val storyCoverThumb = "story-cover-thumb"
    const val storyCoverPlaceholder = "story-cover-placeholder"
    const val storyCoverTitle = "story-cover-title"
    const val storyCoverCategory = "story-cover-category"
    const val storyCoverMeta = "story-cover-meta"
    const val storyReaderCover = "story-reader-cover"
    const val storyReaderTitle = "story-reader-title"
    const val storyReaderNav = "story-reader-nav"
    const val storyLearningRow = "story-learning-row"
    const val storyPageMeta = "story-page-meta"
    const val storyPagePhoto = "story-page-photo"
    const val storyPageText = "story-page-text"
    const val storyStudyBlock = "story-study-block"
    const val hiddenAdminWrap = "hidden-admin-wrap"
    const val hiddenAdminButton = "hidden-admin-button"
    const val studyGroupsWrap = "study-groups-wrap"
    const val studyGroupsList = "study-groups-list"
    const val studyGroupsCard = "study-groups-card"
    const val studyGroupsHeader = "study-groups-header"
    const val studyGroupsTitle = "study-groups-title"
    const val studyGroupsMetaRow = "study-groups-meta-row"
    const val studyGroupsBadge = "study-groups-badge"
    const val studyGroupsItems = "study-groups-items"
    const val studyGroupsSequence = "study-groups-sequence"
    const val studyGroupsArrow = "study-groups-arrow"
    const val studyGroupsItem = "study-groups-item"
    const val studyGroupsItemOrdered = "study-groups-item-ordered"
    const val studyGroupsItemMatch = "study-groups-item-match"
    const val studyGroupsItemActive = "study-groups-item-active"
    const val studyGroupsItemTop = "study-groups-item-top"
    const val studyGroupsEmoji = "study-groups-emoji"
    const val studyGroupsItemTrailing = "study-groups-item-trailing"
    const val studyGroupsInSessionBadge = "study-groups-in-session-badge"
    const val studyGroupsSpeakIcon = "study-groups-speak-icon"
    const val studyGroupsWord = "study-groups-word"
    const val studyGroupsGloss = "study-groups-gloss"
    const val studyGroupsNote = "study-groups-note"
    const val studyGroupsEmpty = "study-groups-empty"
    const val studyStructuresExample = "study-structures-example"
    const val studyStructuresVariation = "study-structures-variation"
    const val studyWalkWrap = "study-walk-wrap"
    const val studyWalkStart = "study-walk-start"
    const val studyWalkIcon = "study-walk-icon"
    const val studyWalkTitle = "study-walk-title"
    const val studyWalkHint = "study-walk-hint"
    const val studyWalkMessage = "study-walk-message"
    const val studyWalkPrimary = "study-walk-primary"
    const val studyWalkStage = "study-walk-stage"
    const val studyWalkSky = "study-walk-sky"
    const val studyWalkStageLabel = "study-walk-stage-label"
    const val studyWalkToken = "study-walk-token"
    const val studyWalkEmoji = "study-walk-emoji"
    const val studyWalkQuestion = "study-walk-question"
    const val studyWalkWord = "study-walk-word"
    const val studyWalkTapHint = "study-walk-tap-hint"
    const val studyWordEmojiRow = "study-word-emoji-row"
    const val studyVisualizeEmojiRow = "study-visualize-emoji-row"

    /**
     * Injects [css] into the document head exactly once. Safe to call from
     * `main()` on every load (guarded by an id).
     */
    fun install() {
        if (document.getElementById("app-styles") != null) return
        val style = document.createElement("style") as HTMLStyleElement
        style.id = "app-styles"
        style.textContent = css
        document.head?.appendChild(style)
    }

    private val css = """
        :root {
            --md-sys-color-primary: #6750A4;
            --md-sys-color-primary-dark: #563f93;
            --md-sys-color-on-primary: #FFFFFF;
            --md-sys-color-primary-container: #EADDFF;
            --md-sys-color-on-primary-container: #21005D;
            --md-sys-color-surface: #FEF7FF;
            --md-sys-color-surface-container: #F3EDF7;
            --md-sys-color-surface-container-high: #ECE6F0;
            --md-sys-color-on-surface: #1D1B20;
            --md-sys-color-on-surface-variant: #49454F;
            --md-sys-color-surface-variant: #E7E0EC;
            --md-sys-color-outline: #79747E;
            --md-sys-color-error: #B3261E;
            --md-sys-color-success: #46ba11;
            --md-app-background: #f4f4f4;
            --md-banner-fade: #FEF7FF;
            --md-shadow: rgba(0, 0, 0, 0.15);
            --md-shadow-light: rgba(255, 255, 255, 0.6);
            --md-sys-color-scrim: rgba(0, 0, 0, 0.4);
            --study-inspection-tone-0: #d8eaff;
            --study-inspection-tone-1: #fce1c4;
            --study-inspection-tone-2: #e5ddff;
            --study-inspection-tone-3: #d8f1df;
            --study-inspection-tone-4: #ffe0e8;
            --study-inspection-tone-5: #d9f0f3;
            --study-inspection-tone-6: #f1e8c9;
            --study-inspection-tone-7: #e8e8ec;
            --study-groups-card-bg: #F6F1FA;
            --study-groups-card-border: rgba(121, 116, 126, 0.2);
            --study-groups-item-bg: #FFFFFF;
            --study-groups-item-border: rgba(121, 116, 126, 0.24);
            --study-groups-item-hover-bg: #FAF6FF;
            --study-groups-match-bg: #EDE4FF;
            --study-groups-match-border: #6750A4;
            --study-groups-match-badge-bg: #6750A4;
            --study-groups-match-badge-fg: #FFFFFF;
            --study-groups-note-bg: rgba(103, 80, 164, 0.06);
            --study-groups-meta-bg: rgba(103, 80, 164, 0.1);
            --study-groups-meta-fg: #563f93;
        }

        @media (prefers-color-scheme: dark) {
            :root {
                --md-sys-color-primary: #D0BCFF;
                --md-sys-color-primary-dark: #b69df8;
                --md-sys-color-on-primary: #381E72;
                --md-sys-color-primary-container: #4F378B;
                --md-sys-color-on-primary-container: #EADDFF;
                --md-sys-color-surface: #141218;
                --md-sys-color-surface-container: #211F26;
                --md-sys-color-surface-container-high: #2B2930;
                --md-sys-color-on-surface: #E6E0E9;
                --md-sys-color-on-surface-variant: #CAC4D0;
                --md-sys-color-surface-variant: #2B2930;
                --md-sys-color-outline: #938F99;
                --md-sys-color-error: #F2B8B5;
                --md-sys-color-success: #46ba11;
                --md-app-background: #000000;
                --md-banner-fade: #141218;
                --md-shadow: rgba(0, 0, 0, 0.6);
                --md-shadow-light: rgba(255, 255, 255, 0.6);
                --md-sys-color-scrim: rgba(0, 0, 0, 0.8);
                --study-inspection-tone-0: #26415d;
                --study-inspection-tone-1: #5b3e20;
                --study-inspection-tone-2: #42385f;
                --study-inspection-tone-3: #294d38;
                --study-inspection-tone-4: #5d303b;
                --study-inspection-tone-5: #254c50;
                --study-inspection-tone-6: #524822;
                --study-inspection-tone-7: #3a3942;
                --study-groups-card-bg: #1E1C24;
                --study-groups-card-border: rgba(147, 143, 153, 0.22);
                --study-groups-item-bg: #292631;
                --study-groups-item-border: rgba(147, 143, 153, 0.28);
                --study-groups-item-hover-bg: #322E3C;
                --study-groups-match-bg: #38295C;
                --study-groups-match-border: #D0BCFF;
                --study-groups-match-badge-bg: #D0BCFF;
                --study-groups-match-badge-fg: #2B1558;
                --study-groups-note-bg: rgba(208, 188, 255, 0.08);
                --study-groups-meta-bg: rgba(208, 188, 255, 0.14);
                --study-groups-meta-fg: #EADDFF;
            }
        }

        * { box-sizing: border-box; }

        html, body {
            margin: 0;
            padding: 0;
            height: 100%;
            background-color: var(--md-app-background);
        }

        body {
            font-family: 'Quicksand', sans-serif;
            color: var(--md-sys-color-on-surface);
        }

        #root { height: 100%; }
        
        button {
            user-select: none;
        }

        .${appShell} {
            display: flex;
            justify-content: center;
            align-items: stretch;
            min-height: 100vh;
            width: 100%;
        }

        /* Phone-like frame by default / in mobile layout; full-bleed on small
           screens. Desktop layout overrides below. */
        .${appFrame} {
            position: relative;
            display: flex;
            flex-direction: column;
            width: 100%;
            /* Lock the frame to the viewport height so .content is the only
               scroll container. This keeps overlays (scrim/bottom sheet)
               covering exactly the visible surface and lets us lock page
               scrolling while a modal is open. */
            height: 100vh;
            height: 100dvh;
            /* A flex item's default min-height is `auto`, which lets the
               column grow to its content's intrinsic height and overrides the
               fixed height above. That makes the whole frame (app bar
               included) taller than the viewport so the page itself scrolls.
               Pinning min-height to 0 keeps the frame locked to the viewport
               and leaves .content as the only scroll container. */
            min-height: 0;
            background-color: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            overflow: hidden;
        }

        /* Phone-frame chrome when the user is in mobile layout on a wide screen. */
        @media (min-width: 600px) {
            .${appFrame} { max-width: 480px; }
            .${appShell}.${layoutMobile} { align-items: center; padding: 32px 16px; }
            .${appShell}.${layoutMobile} .${appFrame} {
                min-height: 0;
                max-height: calc(100vh - 64px);
                border-radius: 28px;
                box-shadow: 0 10px 30px var(--md-shadow);
            }
        }

        /* ---- Desktop shell ----
           Full-width top bar, permanent left sidebar, main column fills the
           leftover space with page content centered at max-width 800px. */
        .${appShell}.${layoutDesktop} {
            align-items: stretch;
            padding: 0;
            min-height: 100vh;
            min-height: 100dvh;
        }
        .${appShell}.${layoutDesktop} .${appFrame} {
            max-width: none;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: none;
            border-radius: 0;
            box-shadow: none;
        }
        .${appShell}.${layoutDesktop} .${appBar} {
            border-radius: 0;
            /* Flat full-width bar; ignore phone-frame scroll radius. */
            --appbar-radius: 0px;
        }
        .${appBody} {
            display: flex;
            flex: 1 1 auto;
            min-height: 0;
            min-width: 0;
            overflow: hidden;
        }
        .${appMain} {
            position: relative;
            display: flex;
            flex-direction: column;
            flex: 1 1 auto;
            min-width: 0;
            min-height: 0;
            overflow: hidden;
        }
        .${sidebar} {
            flex: 0 0 280px;
            width: 280px;
            max-width: 32vw;
            min-height: 0;
            display: flex;
            flex-direction: column;
            padding: 12px;
            overflow-y: auto;
            z-index: 1;
            background-color: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            border-right: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 28%, transparent);
            box-shadow: 8px 0 24px -12px var(--md-shadow);
            -ms-overflow-style: none;
            scrollbar-width: none;
        }
        .${sidebar}::-webkit-scrollbar { display: none; }
        /* Center main column content/footer within a 800px readable measure. */
        .${appShell}.${layoutDesktop} .${appMain} > .${content},
        .${appShell}.${layoutDesktop} .${appMain} > .${footer} {
            padding-left: max(24px, calc((100% - 800px) / 2));
            padding-right: max(24px, calc((100% - 800px) / 2));
        }
        /* Banner stays behind the main column only (not under the sidebar). */
        .${appShell}.${layoutDesktop} .${appMain} > .${banner} {
            left: 0;
            right: 0;
        }
        /* Mild density bump so home grids use the wider measure. */
        .${appShell}.${layoutDesktop} .${grid} {
            grid-template-columns: repeat(4, 1fr);
        }
        @media (min-width: 1280px) {
            .${appShell}.${layoutDesktop} .${grid} {
                grid-template-columns: repeat(5, 1fr);
            }
        }
        .${appShell}.${layoutDesktop} .${homeExploreActions} {
            grid-template-columns: repeat(2, minmax(0, 1fr));
        }
        /* Bottom sheets stay docked to the bottom edge on desktop (no floating
           centered dialog). Square off the bottom corners so the sheet meets
           the frame edge cleanly. */
        .${appShell}.${layoutDesktop} .${dialogScrim} {
            align-items: flex-end;
            justify-content: center;
            padding: 0;
        }
        .${appShell}.${layoutDesktop} .${dialogSheet} {
            width: 100%;
            max-width: 800px;
            max-height: 90%;
            border-radius: 28px 28px 0 0;
            transform: translateY(100%);
        }
        .${appShell}.${layoutDesktop} .${dialogScrim}.${dialogScrimVisible} .${dialogSheet} {
            transform: translateY(0);
        }
        
        /* Spacer */
        .${spacer} {
            height: 16px;
        }

        /* App bar */
        .${appBar} {
            flex: 0 0 auto;
            height: 64px;
            display: flex;
            align-items: center;
            padding: 0 16px;
            position: relative;
            z-index: 10;
            background-color: color-mix(in srgb, var(--md-sys-color-surface-variant) 85%, transparent);
            background-image: linear-gradient(to top, transparent 55%, #ffffff16);
            border-bottom: 1px solid #ffffff36;
            backdrop-filter: blur(3px);
            border-radius: 0 0 var(--appbar-radius, 28px) var(--appbar-radius, 28px);
            transition: border-radius 0.8s ease-out;
            user-select: none;
        }
        .${appBarIcon} {
            margin-right: 8px;
            cursor: pointer;
            color: var(--md-sys-color-on-surface);
            border-radius: 50%;
            padding: 8px;
            user-select: none;
            transition: background-color 0.2s, border-color 0.2s;
            border: 1px solid transparent;
        }
        .${appBarIcon}:hover {
            background-color: var(--md-sys-color-surface-variant);
            border: 1px solid #ffffff16;
            box-shadow: 0 -4px 8px -8px var(--md-shadow-light) inset;
         }
        .${appBarTitle} {
            font-size: 20px;
            font-weight: bold;
            margin: 0 8px;
            width: 0;
            flex: 1 1 auto;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
        .${langToggle} {
            border: 1px solid var(--md-sys-color-outline);
            background: transparent;
            color: var(--md-sys-color-on-surface);
            font-family: inherit;
            font-size: 13px;
            font-weight: 700;
            padding: 6px 12px;
            border-radius: 100px;
            cursor: pointer;
            transition: background-color 0.2s;
        }
        .${langToggle}:hover { background-color: var(--md-sys-color-surface-variant); }

        /* Banner image area that fades to the surface colour at the top.
           It is positioned absolutely directly beneath the 64px app bar and
           sits behind .content, so that scrolling the content slides the
           opaque content surface up over the banner (covering it up to the
           perceived top-bar height). */
        .${banner} {
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 240px;
            z-index: 0;
            background-color: var(--md-sys-color-primary-container);
            background-image: url(/banner.jpg);
            background-size: cover;
            background-position: 50% 75%;
        }
        .${banner}::after {
            content: "";
            position: absolute;
            inset: 0;
            /* Fades from the surface colour (white in light mode) at the top
               down into the image so the banner blends into the app bar. */
            background: linear-gradient(to bottom, transparent 55%, var(--md-banner-fade) 100%);
        }
        /* Dimming veil over the banner. Its opacity is driven by the
           --banner-scroll custom property (0 at rest, 1 once the content has
           scrolled up to the top bar), which is updated from a scroll listener
           on .content. The veil uses the surface colour (not pure black) so
           the banner dims dramatically toward the content background as it
           gets covered, rather than going darker than the background. */
        .${banner}::before {
            content: "";
            position: absolute;
            inset: 0;
            z-index: 1;
            background-color: var(--md-sys-color-surface);
            opacity: calc(var(--banner-scroll, 0) * 0.92);
            pointer-events: none;
            transition: opacity 0.08s linear;
        }

        /* Scrollable content region */
        .${content} {
            flex: 1 1 auto;
            /* Allow this flex child to shrink below its content size so it
               scrolls internally instead of forcing the frame to grow. */
            min-height: 0;
            overflow-y: auto;
            padding: 16px;
            -ms-overflow-style: none;
            scrollbar-width: none;
        }
        .${content}::-webkit-scrollbar { display: none; }
        .${content}.${contentLocked} { overflow: hidden; }
        /* When a banner is shown, the content scrolls over it. The content
           sits above the banner and is pushed down so the banner is visible
           at rest; its opaque surface background (clipped to the content box,
           so the top padding stays transparent and reveals the banner)
           covers the banner as the user scrolls up to the top bar. */
        .${content}.${contentHasBanner} {
            position: relative;
            z-index: 1;
            padding-top: 168px;
            // background-color: var(--md-sys-color-surface);
            background-clip: content-box;
        }

        .${homePrompt} {
            margin: 16px 0;
            color: var(--md-sys-color-on-surface-variant);
            font-weight: bold;
        }
        .${homePrompt}.${homePromptLarge} {
            font-size: 1.5em;
        }

        /* Home grid */
        .${grid} {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 16px;
            margin-top: 8px;
        }
        @media (min-width: 420px) {
            .${grid} { grid-template-columns: repeat(3, 1fr); }
        }
        .${card} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 28px;
            padding: 20px 12px;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            text-align: center;
            cursor: pointer;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            border: 1px solid #ffffff16;
            color: var(--md-sys-color-on-surface);
            font-family: inherit;
            transition: background-color 0.2s, transform 0.1s, box-shadow 0.2s;
            user-select: none;
        }
        .${card}:hover { background-color: var(--md-sys-color-primary-container); box-shadow: 0 0 16px -4px #ffffff36; }
        .${card}:active { transform: scale(0.97); }
        .${card} .${materialSymbols} {
            font-size: 32px;
            color: var(--md-sys-color-primary);
            margin-bottom: 8px;
        }
        .${cardLabel} { font-size: 14px; font-weight: 700; }

        /* Category card with a generated cover image. The cover is rendered by
           a reusable async-preloaded, fade-in layer (see .${coverImage}) so a
           missing/broken URL simply falls back to the base card colour (no
           broken-image glyph). */
        .${card}.${cardCovered} {
            position: relative;
            min-height: 116px;
            padding: 0;
            overflow: hidden;
            align-items: center;
            border: none;
        }
        .${card}.${cardCovered} .${cardLabel} {
            position: relative;
            z-index: 1;
            width: 100%;
            padding: 0 12px;
            color: #ffffff;
            text-shadow: 0 1px 3px rgba(0, 0, 0, 0.6);
        }

        /* Reusable async-preloaded, fade-in background image layer. Drop a
           CoverImage(url) as the first child of any position:relative container
           to get an image that is preloaded off-DOM and fades in only once the
           browser has fully decoded it (no pop-in, no layout shift). It sits at
           the very back (z-index: 0) so icons/labels/veils layer on top. */
        .${coverImage} {
            position: absolute;
            inset: 0;
            z-index: 0;
            background-size: cover;
            background-position: center;
            background-repeat: no-repeat;
            border-radius: inherit;
            box-shadow:
                inset 0 0 0 1px #ffffff16,
                inset 0 4px 8px -8px var(--md-shadow-light);
            opacity: 0;
            transition: opacity 0.45s ease, filter 0.45s ease;
            pointer-events: none;
        }
        .${card}:hover.${cardCovered} .${coverImage} { filter: brightness(1.6); }
        .${coverImage}.${coverImageLoaded} { opacity: 1; }
        /* Veiled variant: dims the photo with a 50% surface layer painted
           directly onto the cover image (a huge inset box-shadow), so the
           light border/glow — listed first — still renders on top of both the
           image and the veil, all on the cover image itself (no extra layers). */
        .${coverImageVeiled} {
            position: absolute;
            inset: 0;
            border-radius: 28px;
            background-color: color-mix(in srgb, var(--md-sys-color-surface) 50%, transparent);
            pointer-events: none;
            transition: inset 0.2s ease;
        }
         .${pinnedCard}.${pinnedCardCovered} .${coverImageVeiled} {
            border-radius: 16px;
         }
        .${card}:hover .${coverImageVeiled},
        .${pinnedCard}:hover .${coverImageVeiled} {
            inset: 0px 1px 1px 1px;
        }
        /* Services list */
        .${listCard} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 28px;
            padding: 16px;
            margin-bottom: 12px;
            display: flex;
            align-items: center;
            cursor: pointer;
            gap: 8px;
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            transition: background-color 0.2s, transform 0.1s, box-shadow 0.2s;
            user-select: none;
        }
        .${listCard}:hover { background-color: var(--md-sys-color-primary-container); box-shadow: 0 0 16px -4px #ffffff36; }
        .${listCard}:active { transform: scale(0.99); }
        .${listIcon} {
            font-size: 40px;
            color: var(--md-sys-color-primary);
        }
        /* Thumbnail cover for a service row (falls back to the icon when the
           image has not been generated yet). */
        .${listCover} {
            width: 56px;
            height: 56px;
            border-radius: 16px;
            flex: 0 0 auto;
            background-size: cover;
            background-position: center;
            background-color: var(--md-sys-color-surface-variant);
        }
        .${listDetails} h2 { font-size: 16px; margin: 0 0 4px 0; font-weight: 700; }
        .${listDetails} p { font-size: 14px; margin: 0; color: var(--md-sys-color-on-surface-variant); }

        /* Provider header */
        .${providerHeader} { text-align: center; margin-bottom: 24px; }
        .${avatar} {
            width: 80px;
            height: 80px;
            background-color: var(--md-sys-color-primary-container);
            border-radius: 50%;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            font-size: 36px;
            color: var(--md-sys-color-primary);
            margin-bottom: 12px;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            border: 1px solid #ffffff16;
            user-select: none;
        }
        .${avatarSmall} {
            width: 28px;
            height: 28px;
            background-color: var(--md-sys-color-primary-container);
            border-radius: 50%;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            color: var(--md-sys-color-primary);
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            border: 1px solid #ffffff16;
            user-select: none;
        }
        .${avatar} .${materialSymbols} { font-size: 36px; }
        .${providerHeader} h2 { margin: 0 0 4px 0; font-size: 24px; font-weight: 400; }
        .${rating} { margin: 0; font-size: 14px; color: var(--md-sys-color-primary); font-weight: 700; }

        .${sectionTitle} { font-size: 16px; font-weight: 700; margin: 24px 0 12px 0; }
        /* Super category header rendered as a centered label flanked by
           horizontal rules on either side. */
        .${superCategoryTitle} {
            display: flex;
            align-items: center;
            gap: 12px;
            font-size: 16px;
            font-weight: 700;
            text-align: center;
            margin: 28px 0 12px 0;
            color: var(--md-sys-color-on-surface);
            user-select: none;
        }
        .${superCategoryTitle}::before,
        .${superCategoryTitle}::after {
            content: "";
            flex: 1 1 auto;
            height: 2px;
            border-radius: 2px;
            background-color: color-mix(in srgb, var(--md-sys-color-outline) 20%, transparent);
        }

        /* Chips */
        .${chipGroup} { display: flex; gap: 8px; flex-wrap: wrap; }
        .${chip} {
            padding: 8px 16px;
            border-radius: 16px;
            border: 1px solid var(--md-sys-color-outline);
            font-size: 14px;
            font-weight: 700;
            cursor: pointer;
            background: transparent;
            color: var(--md-sys-color-on-surface);
            font-family: inherit;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            border: 1px solid #ffffff16;
            transition: background-color 0.2s, border-color 0.2s;
            user-select: none;
        }
        .${chip}.${chipActive} {
            background-color: var(--md-sys-color-primary-container);
            border-color: transparent;
        }
        .${chip}:disabled {
            opacity: 0.4;
            cursor: not-allowed;
            color: var(--md-sys-color-on-primary-container);
        }

        /* Body map */
        .${bodyMap} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 16px;
            padding: 16px;
            text-align: center;
            position: relative;
            margin-bottom: 16px;
        }
        .${figure} {
            width: 100px;
            height: 180px;
            background: var(--md-sys-color-outline);
            margin: 0 auto;
            border-radius: 50px;
            position: relative;
            opacity: 0.6;
        }
        .${hotspot} {
            position: absolute;
            width: 24px;
            height: 24px;
            background-color: var(--md-sys-color-error);
            border-radius: 50%;
            top: 40%;
            left: 50%;
            transform: translate(-50%, -50%);
            border: 3px solid var(--md-sys-color-surface);
            box-shadow: 0 2px 4px var(--md-shadow);
        }
        .${bodyMapLabel} { margin: 12px 0 0 0; font-size: 14px; font-weight: 700; color: var(--md-sys-color-error); }

        /* Text field */
        .${textField} { position: relative; margin-bottom: 24px; margin-top: 8px; }
        .${textArea} {
            width: 100%;
            box-sizing: border-box;
            padding: 16px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 16px;
            background: transparent;
            font-family: inherit;
            font-size: 16px;
            resize: none;
            min-height: 100px;
            color: var(--md-sys-color-on-surface);
        }
        .${textArea}:focus { outline: 2px solid var(--md-sys-color-primary); border-color: transparent; }
        .${textLabel} {
            position: absolute;
            top: -8px;
            left: 12px;
            background: var(--md-sys-color-surface);
            padding: 0 4px;
            font-size: 12px;
            color: var(--md-sys-color-primary);
            border-radius: 4px;
            user-select: none;
        }
        .${textError} {
            color: var(--md-sys-color-error);
            font-size: 12px;
            margin-top: 4px;
            display: block;
        }
        .${textHint} {
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            margin-top: 4px;
            display: block;
        }

        /* Footer + primary button */
        .${footer} {
            flex: 0 0 auto;
            padding: 12px 16px 16px 16px;
            background: linear-gradient(to top, var(--md-sys-color-surface) 70%, transparent);
        }
        .${btnPrimary} {
            /* Slight gradient on the button */
            background: linear-gradient(135deg, var(--md-sys-color-primary), var(--md-sys-color-primary-dark));
            color: var(--md-sys-color-on-primary);
            border: none;
            border-radius: 100px;
            padding: 16px 24px;
            font-size: 16px;
            font-weight: 700;
            font-family: inherit;
            width: 100%;
            cursor: pointer;
            box-shadow: 0 4px 12px var(--md-shadow), 0 4px 8px -8px var(--md-shadow-light) inset;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            border: 1px solid #ffffff16;
            transition: filter 0.8s, transform 0.1s;
        }
        .${btnPrimary}:hover { filter: brightness(1.07); }
        .${btnPrimary}:active { transform: scale(0.98); }
        .${btnPrimary}:disabled { filter: grayscale(0.3) brightness(0.7); cursor: default; pointer-events: none; }
        .${btnSecondary} {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            width: 100%;
            background: transparent;
            color: var(--md-sys-color-primary);
            border: 1px solid var(--md-sys-color-primary);
            border-radius: 100px;
            padding: 12px 20px;
            font-size: 15px;
            font-weight: 700;
            font-family: inherit;
            cursor: pointer;
            transition: background-color 0.2s, filter 0.2s, transform 0.1s;
        }
        .${btnSecondary}:hover { background-color: var(--md-sys-color-surface-variant); }
        .${btnSecondary}:active { transform: scale(0.98); }
        .${btnSecondary}:disabled { filter: grayscale(0.3) brightness(0.7); cursor: default; pointer-events: none; }

        /* Success animation overlay */
        .${successOverlay} {
            position: absolute;
            inset: 0;
            background-color: var(--md-sys-color-surface);
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            text-align: center;
            padding: 32px;
            gap: 12px;
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.25s ease;
            z-index: 20;
        }
        .${successOverlay}.${successVisible} { opacity: 1; pointer-events: auto; }

        /* Fullscreen photo viewer */
        .${photoDialog} {
            position: absolute;
            inset: 0;
            background: rgba(0, 0, 0, 0.92);
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 56px 16px 16px;
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.25s ease;
            z-index: 50;
        }
        .${photoDialog}.${photoDialogVisible} {
            opacity: 1;
            pointer-events: auto;
        }
        .${photoDialogImage} {
            max-width: 100%;
            max-height: 100%;
            object-fit: contain;
            border-radius: 12px;
        }
        .${photoDialogClose} {
            position: absolute;
            top: 12px;
            right: 12px;
            width: 44px;
            height: 44px;
            padding: 0;
            border: none;
            border-radius: 50%;
            background: color-mix(in srgb, #000 45%, transparent);
            color: #fff;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
        }
        .${photoDialogClose}:hover {
            background: color-mix(in srgb, #000 65%, transparent);
        }
        .${photoThumbButton} {
            display: block;
            padding: 0;
            border: none;
            background: transparent;
            cursor: pointer;
            line-height: 0;
            border-radius: 12px;
            flex: 0 0 auto;
            max-width: 100%;
        }
        .${photoThumbButton}:has(.${adminCoverPreview}) {
            width: 100%;
        }

        .${successCircle} {
            width: 96px;
            height: 96px;
            border-radius: 50%;
            background: linear-gradient(135deg, var(--md-sys-color-primary), var(--md-sys-color-primary-dark));
            display: flex;
            align-items: center;
            justify-content: center;
            transform: scale(0);
            animation: pop 0.4s cubic-bezier(0.18, 0.89, 0.32, 1.28) forwards;
        }
        .${successOverlay}.${successVisible} .${successCircle} { animation: pop 0.4s cubic-bezier(0.18, 0.89, 0.32, 1.28) forwards; }
        .${successCheck} {
            color: var(--md-sys-color-on-primary);
            font-size: 56px;
            opacity: 0;
            animation: fadeInUp 0.3s ease 0.3s forwards;
        }
        .${successTitle} {
            font-size: 22px;
            font-weight: 700;
            margin: 8px 0 0 0;
            opacity: 0;
            animation: fadeInUp 0.3s ease 0.4s forwards;
        }
        .${successMessage} {
            font-size: 15px;
            color: var(--md-sys-color-on-surface-variant);
            margin: 0;
            max-width: 280px;
            opacity: 0;
            animation: fadeInUp 0.3s ease 0.5s forwards;
        }

        @keyframes pop {
            0% { transform: scale(0); }
            100% { transform: scale(1); }
        }
        @keyframes fadeInUp {
            0% { opacity: 0; transform: translateY(8px); }
            100% { opacity: 1; transform: translateY(0); }
        }

        /* Language flag in the app-bar toggle */
        .${langToggle} { display: inline-flex; align-items: center; gap: 6px; }
        .${langFlag} { font-size: 16px; line-height: 1; }

        /* Navigation drawer */
        .${scrim} {
            position: absolute;
            inset: 0;
            background: rgba(0, 0, 0, 0.4);
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.25s ease;
            z-index: 30;
        }
        .${scrim}.${scrimVisible} { opacity: 1; pointer-events: auto; }
        .${drawer} {
            position: absolute;
            top: 0;
            left: 0;
            bottom: 0;
            width: 78%;
            max-width: 300px;
            background-color: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            box-shadow: 2px 0 16px var(--md-shadow);
            transform: translateX(-105%);
            transition: transform 0.28s cubic-bezier(0.2, 0, 0, 1);
            z-index: 31;
            display: flex;
            flex-direction: column;
            padding: 12px;
            overflow-y: auto;
            border-radius: 0 28px 28px 0;
        }
        .${drawer}.${drawerOpen} { transform: translateX(0); }
        .${drawerHeader} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 8px 8px 16px 8px;
        }
        .${drawerTitle} { font-size: 18px; font-weight: 700; margin: 0; }
        .${drawerItem} {
            display: flex;
            align-items: center;
            gap: 16px;
            padding: 12px;
            border-radius: 96px;
            cursor: pointer;
            border: none;
            background: transparent;
            color: var(--md-sys-color-on-surface);
            font-family: inherit;
            font-size: 15px;
            font-weight: 700;
            width: 100%;
            text-align: left;
            border: 1px solid transparent;
            transition: background-color 0.2s, border-color 0.2s;
        }
        .${drawerItem}:hover {
            background-color: var(--md-sys-color-surface-variant);
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
        }
        .${drawerItem}.${drawerItemActive} {
            background-color: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
        }
        .${drawerItem} .${materialSymbols} { color: var(--md-sys-color-primary); font-size: 22px; }
        .${drawerSection} {
            font-size: 12px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            color: var(--md-sys-color-on-surface-variant);
            margin: 16px 12px 4px 12px;
        }
        .${drawerDivider} {
            height: 0;
            margin: 12px;
            border-top: 1px solid var(--md-sys-color-outline);
            opacity: 0.45;
        }
        .${drawerNote} {
            font-size: 12px;
            color: var(--md-sys-color-on-surface-variant);
            margin: 12px;
        }
        .${langOption} {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px;
            border-radius: 96px;
            cursor: pointer;
            border: none;
            background: transparent;
            color: var(--md-sys-color-on-surface);
            font-family: inherit;
            font-size: 15px;
            font-weight: 700;
            width: 100%;
            text-align: left;
            border: 1px solid transparent;
            transition: background-color 0.2s, border 0.2s;
        }
        .${langOption}:hover {
            background-color: var(--md-sys-color-surface-variant);
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            }
        .${langOption}.${langOptionActive} {
            background-color: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
         }
        .${langOption} .${langFlag} { font-size: 22px; }

        /* "from" price in service list */
        .${listPrice} {
            margin-left: auto;
            padding-left: 12px;
            text-align: right;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
            white-space: nowrap;
        }
        .${listPrice} strong { display: block; font-size: 15px; color: var(--md-sys-color-primary); }

        /* Counter / stepper */
        .${counter} {
            display: flex;
            align-items: center;
            gap: 16px;
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 16px;
            padding: 10px 16px;
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            user-select: none;
        }
        .${counterBtn} {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            border: 1px solid var(--md-sys-color-outline);
            background: transparent;
            color: var(--md-sys-color-on-surface);
            font-size: 22px;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: background-color 0.2s;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            border: 1px solid #ffffff16;
            user-select: none;
        }
        .${counterBtn}:hover:not(:disabled) { background-color: var(--md-sys-color-primary-container); }
        .${counterBtn}:disabled { opacity: 0.4; cursor: default; }
        .${counterValue} { font-size: 20px; font-weight: 700; min-width: 28px; text-align: center; cursor: pointer; }
        .${counterValue}[role="button"]:hover { color: var(--md-sys-color-primary); }
        .${counterUnit} { font-size: 14px; color: var(--md-sys-color-on-surface-variant); margin-left: auto; }
        .${counterInput} {
            flex: 1;
            min-width: 0;
            font-size: 24px;
            font-weight: 700;
            text-align: center;
            border: none;
            background: transparent;
            color: var(--md-sys-color-on-surface);
            -moz-appearance: textfield;
        }
        .${counterInput}::-webkit-outer-spin-button,
        .${counterInput}::-webkit-inner-spin-button { -webkit-appearance: none; margin: 0; }
        .${counterInput}:focus { outline: none; }

        /* price hint inside chips */
        .${chipPrice} { font-weight: 400; opacity: 0.85; margin-left: 4px; font-size: 12px; }

        /* SVG body map */
        .${bodyMapSvg} {
            display: block;
            margin: 0 auto;
            width: 130px;
            height: auto;
            max-height: 230px;
        }
        .${bodyRegion} {
            fill: var(--md-sys-color-primary-dark);
            opacity: 0.45;
            cursor: pointer;
            transition: fill 0.15s, opacity 0.15s;
        }
        .${bodyRegion}:hover { opacity: 0.7; }
        .${bodyRegion}.${bodyRegionActive} { fill: var(--md-sys-color-primary); opacity: 1; }
        .${bodyMapHint} {
            margin: 12px 0 0 0;
            font-size: 13px;
            text-align: center;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${bodyMapLegend} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            justify-content: center;
            margin-top: 8px;
        }

        /* Silhouette and Controls */
        .${bodySilhouette} {
            fill: var(--md-sys-color-surface);
            stroke: var(--md-sys-color-outline);
            stroke-width: 2.5px;
            opacity: 0.85;
        }
        .${bodySilhouetteDetail} {
            stroke: var(--md-sys-color-outline);
            stroke-width: 1.5px;
            fill: none;
            opacity: 0.45;
        }
        .${bodyControlLeft} {
            position: absolute;
            top: 12px;
            left: 12px;
            display: flex;
            background-color: var(--md-sys-color-surface);
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 20px;
            overflow: hidden;
            box-shadow: 0 1px 3px var(--md-shadow);
        }
        .${bodyControlRight} {
            position: absolute;
            top: 12px;
            right: 12px;
            display: flex;
            background-color: var(--md-sys-color-surface);
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 50%;
            overflow: hidden;
            box-shadow: 0 1px 3px var(--md-shadow);
        }
        .${bodyControlBtn} {
            border: none;
            background: transparent;
            padding: 6px 12px;
            font-size: 13px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface-variant);
            cursor: pointer;
            transition: background-color 0.2s, color 0.2s;
            display: flex;
            align-items: center;
            justify-content: center;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            border: 1px solid #ffffff16;
            user-select: none;
        }
        .${bodyControlBtn}:hover {
            background-color: var(--md-sys-color-surface-variant);
        }
        .${bodyControlBtn}.${bodyControlBtnActive} {
            background-color: var(--md-sys-color-primary);
            color: var(--md-sys-color-on-primary);
        }
        .${bodyControlRight} .${bodyControlBtn} {
            padding: 8px;
            border-radius: 50%;
            width: 34px;
            height: 34px;
        }

        /* Reviews */
        .${reviewList} { display: flex; flex-direction: column; gap: 12px; }
        .${reviewCard} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 16px;
            padding: 12px 16px;
        }
        .${reviewHead} { display: flex; align-items: center; justify-content: space-between; margin-bottom: 4px; }
        .${reviewAuthor} { font-weight: 700; font-size: 14px; }
        .${reviewStars} { font-size: 13px; color: #f5a623; letter-spacing: 1px; }
        .${reviewBody} { margin: 0; font-size: 14px; color: var(--md-sys-color-on-surface-variant); }

        /* Info cards (non-clickable) */
        .${infoList} { display: flex; flex-direction: column; gap: 16px; }
        .${infoCard} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 28px;
            padding: 24px;
            display: flex;
            align-items: center;
            gap: 16px;
        }
        .${infoIcon} { font-size: 24px; color: var(--md-sys-color-primary); flex: 0 0 auto; }
        .${infoText} { margin: 0; font-size: 14px; color: var(--md-sys-color-on-surface-variant); }

        /* Provider skills — primary profile highlight */
        .${skillSection} {
            margin-bottom: 20px;
            display: flex;
            flex-direction: column;
            gap: 10px;
        }
        .${skillGrid} {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 10px;
        }
        .${skillCard} {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 14px 14px;
            border-radius: 20px;
            background:
                linear-gradient(
                    145deg,
                    color-mix(in srgb, var(--md-sys-color-primary-container) 55%, var(--md-sys-color-surface-variant)),
                    var(--md-sys-color-surface-variant)
                );
            border: 1px solid color-mix(in srgb, var(--md-sys-color-primary) 18%, transparent);
            box-shadow: 0 6px 16px -12px var(--md-shadow);
            min-width: 0;
        }
        .${skillEmoji} {
            flex: 0 0 auto;
            width: 44px;
            height: 44px;
            border-radius: 14px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            line-height: 1;
            background: color-mix(in srgb, var(--md-sys-color-surface) 80%, transparent);
            box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--md-sys-color-outline) 20%, transparent);
        }
        .${skillBody} {
            flex: 1 1 auto;
            min-width: 0;
            display: flex;
            flex-direction: column;
            gap: 6px;
        }
        .${skillName} {
            margin: 0;
            font-size: 13px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
            line-height: 1.25;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
        .${skillMeter} {
            display: flex;
            align-items: center;
            gap: 4px;
        }
        .${skillPip} {
            width: 10px;
            height: 10px;
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-outline) 35%, transparent);
            transition: background-color 0.15s ease, transform 0.15s ease;
        }
        .${skillPip}.${skillPipFilled} {
            background: linear-gradient(135deg, var(--md-sys-color-primary), var(--md-sys-color-primary-dark));
            box-shadow: 0 0 0 2px color-mix(in srgb, var(--md-sys-color-primary) 18%, transparent);
            transform: scale(1.05);
        }
        .${skillLevelLabel} {
            margin-left: 4px;
            font-size: 11px;
            font-weight: 700;
            color: var(--md-sys-color-primary);
            letter-spacing: 0.02em;
            white-space: nowrap;
        }

        /* Price summary */
        .${priceSummary} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 16px;
            padding: 12px 16px;
            margin-top: 8px;
        }
        .${priceLine} {
            display: flex;
            justify-content: space-between;
            gap: 12px;
            font-size: 14px;
            color: var(--md-sys-color-on-surface-variant);
            padding: 3px 0;
        }
        .${priceLineAmount} { white-space: nowrap; }
        .${priceTotal} {
            display: flex;
            justify-content: space-between;
            gap: 12px;
            font-size: 17px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
            margin-top: 8px;
            padding-top: 8px;
            border-top: 1px solid var(--md-sys-color-outline);
        }

        /* Booking dialog (modal bottom sheet) */
        .${dialogScrim} {
            position: fixed;
            inset: 0;
            background: var(--md-sys-color-scrim);
            display: flex;
            align-items: flex-end;
            justify-content: center;
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.25s ease, filter 0.25s ease;
            z-index: 40;
        }
        .${dialogScrim}.${dialogScrimVisible} {
            opacity: 1;
            pointer-events: auto;
            backdrop-filter: blur(12px);
        }
        .${dialogScrim}.${dialogScrimOpaque} {
            opacity: 1;
            pointer-events: auto;
            background: var(--md-sys-color-surface);
            backdrop-filter: none;
            transition: none;
        }
        .${dialogSheet} {
            width: 100%;
            background-color: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            border-radius: 28px 28px 0 0;
            box-shadow: 0 -8px 24px var(--md-shadow);
            max-height: 90%;
            display: flex;
            flex-direction: column;
            overflow: hidden;
            transform: translateY(100%);
            transition: transform 0.3s cubic-bezier(0.2, 0, 0, 1);
        }
        /* Pin height for large/async content so progressive loads only scroll
           inside the sheet instead of resizing it (and jolting the frame). */
        .${dialogSheet}.${dialogSheetExpanded} {
            height: 90%;
            max-height: 90%;
        }
        .${dialogScrim}.${dialogScrimVisible} .${dialogSheet} { transform: translateY(0); }
        /* Scrollable content region; the grip handle above it stays fixed. */
        .${dialogContent} {
            overflow-y: auto;
            padding: 0 24px 24px 24px;
            flex: 1 1 auto;
            /* Allow the flex child to shrink so overflow-y scrolling works when
               the sheet is height-pinned (expanded). */
            min-height: 0;
        }
        .${dialogContent}.${dialogContentWithFooter} {
            padding-bottom: 12px;
        }
        /* Pinned action row: stays below the scrollable body. */
        .${dialogFooter} {
            flex: 0 0 auto;
            padding: 12px 24px 24px;
            background-color: var(--md-sys-color-surface);
        }
        .${dialogFooter} .${dialogActions} {
            margin-top: 0;
        }
        /* Grab area around the handle: large hit target, no native gestures. */
        .${dialogGrip} {
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 12px 0 16px 0;
            flex: 0 0 auto;
            cursor: grab;
            touch-action: none;
            user-select: none;
        }
        .${dialogGrip}:active { cursor: grabbing; }
        .${dialogHandle} {
            width: 36px;
            height: 4px;
            border-radius: 100px;
            background-color: var(--md-sys-color-outline);
            opacity: 0.4;
        }
        .${dialogHeader} { margin-bottom: 8px; }
        .${dialogTitle} {
            font-size: 14px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            color: var(--md-sys-color-on-surface-variant);
            margin: 0 0 4px 0;
        }
        .${dialogService} {
            font-size: 22px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
            margin: 0;
        }
        .${dialogBody} { margin-top: 16px; }
        .${textInput} {
            width: 100%;
            box-sizing: border-box;
            padding: 16px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 16px;
            background: transparent;
            font-family: inherit;
            font-size: 16px;
            color: var(--md-sys-color-on-surface);
        }
        .${textInput}:focus { outline: 2px solid var(--md-sys-color-primary); border-color: transparent; }

        /* Chat-style input: a text field with a send button that appears on the
           right once the user starts typing. */
        .${chatInput} {
            position: relative;
            display: flex;
            align-items: center;
        }
        .${chatInputField} {
            transition: padding-right 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
        }
        .${chatInputListening} .${chatInputField} {
            padding-right: 60px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 10%, transparent);
            box-shadow: 0 0 0 2px var(--md-sys-color-primary);
        }
        .${chatInputConnecting} .${chatInputField} {
            background: color-mix(in srgb, var(--md-sys-color-primary) 6%, transparent);
            box-shadow: 0 0 0 2px color-mix(in srgb, var(--md-sys-color-primary) 55%, transparent);
        }
        .${chatInputHighlighted} .${chatInputField} {
            background: color-mix(in srgb, var(--md-sys-color-primary) 10%, transparent);
            box-shadow: 0 0 0 2px var(--md-sys-color-primary);
        }
        .${chatInputConnecting} .${chatVoiceIndicator} .${materialSymbols} {
            animation: spin 1.1s linear infinite;
        }
        .${chatInputFieldMultiline} {
            min-height: 56px;
            max-height: 104px;
            line-height: 24px;
            resize: none;
            overflow-y: auto;
        }
        .${chatInputField}.${chatInputFieldFilled} {
            padding-right: 60px;
        }
        .${chatSend} {
            position: absolute;
            right: 8px;
            top: 50%;
            transform: translateY(-50%);
            width: 40px;
            height: 40px;
            border-radius: 50%;
            border: none;
            display: flex;
            align-items: center;
            justify-content: center;
            background: none; //linear-gradient(135deg, var(--md-sys-color-primary), var(--md-sys-color-primary-dark));
            color: var(--md-sys-color-primary);
            cursor: pointer;
            // box-shadow: 0 4px 12px var(--md-shadow), 0 4px 8px -8px var(--md-shadow-light) inset;
            // border: 1px solid #ffffff16;
            transition: filter 0.2s, transform 0.1s;
        }
        .${chatSend} .${materialSymbols} { font-size: 22px; }
        .${chatSend}:hover { filter: brightness(1.07); }
        .${chatSend}:active { transform: translateY(-50%) scale(0.94); }
        .${chatVoiceIndicator} {
            position: absolute;
            right: 16px;
            top: 50%;
            transform: translateY(-50%);
            display: grid;
            place-items: center;
            color: var(--md-sys-color-primary);
            pointer-events: none;
            animation: voice-pulse 1s ease-in-out infinite;
        }
        .${chatVoiceIndicator} .${materialSymbols} { font-size: 24px; }
        @keyframes voice-pulse {
            0%, 100% { opacity: 0.55; transform: translateY(-50%) scale(0.9); }
            50% { opacity: 1; transform: translateY(-50%) scale(1.12); }
        }

        .${aiChat} {
            display: flex;
            flex-direction: column;
            gap: 18px;
            min-height: 100%;
            padding: 8px 0 20px;
        }
        .${chatMessageRow} {
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            gap: 5px;
            max-width: 88%;
        }
        .${chatMessageRowYou} {
            align-self: flex-end;
            align-items: flex-end;
        }
        .${chatMessageMeta} {
            padding: 0 8px;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.03em;
        }
        .${chatBubble} {
            padding: 12px 15px;
            border-radius: 6px 20px 20px 20px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface);
            box-shadow: 0 2px 8px var(--md-shadow);
        }
        .${chatBubbleYou} {
            border-radius: 20px 6px 20px 20px;
            background: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
        }
        .${chatBubble} p { margin: 0; line-height: 1.5; white-space: pre-wrap; }
        .${chatStatus}, .${chatError} {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 4px 8px;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 14px;
        }
        .${chatStatus} .${materialSymbols} { animation: spin 1.2s linear infinite; }
        .${chatError} { color: var(--md-sys-color-error); }
        .${chatEmptyState} {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 11px;
            flex: 1 1 auto;
            width: min(100%, 520px);
            min-height: 55vh;
            margin: auto;
            text-align: center;
        }
        .${chatEmptyIcon} {
            display: grid;
            place-items: center;
            width: 58px;
            height: 58px;
            margin-bottom: 7px;
            border-radius: 20px;
            background: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
        }
        .${chatEmptyIcon} .${materialSymbols} { font-size: 30px; }
        .${chatSuggestion} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 14px;
            width: 100%;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 55%, transparent);
            border-radius: 18px;
            padding: 13px 16px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            box-shadow: 0 3px 12px var(--md-shadow);
            font: inherit;
            text-align: left;
            cursor: pointer;
            transition: background 0.15s, border-color 0.15s, transform 0.15s;
        }
        .${chatSuggestion}:hover {
            border-color: var(--md-sys-color-primary);
            background: var(--md-sys-color-surface-variant);
        }
        .${chatSuggestion}:active { transform: scale(0.97); }
        .${chatSuggestion} .${materialSymbols} {
            flex: 0 0 auto;
            color: var(--md-sys-color-primary);
            font-size: 20px;
        }
        .${chatFollowUps} {
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            gap: 6px;
            width: 100%;
            margin-top: 6px;
        }
        .${chatFollowUp} {
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 35%, transparent);
            border-radius: 999px;
            padding: 7px 12px;
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 55%, transparent);
            color: var(--md-sys-color-on-surface-variant);
            font: inherit;
            font-size: 13px;
            line-height: 1.3;
            text-align: left;
            cursor: pointer;
            transition: background 0.15s, border-color 0.15s, color 0.15s;
        }
        .${chatFollowUp}:hover {
            border-color: color-mix(in srgb, var(--md-sys-color-primary) 65%, transparent);
            background: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
        }
        .${chatFollowUp}:active { filter: brightness(0.96); }
        @keyframes spin { to { transform: rotate(360deg); } }
        .${miniAppCard} {
            width: 100%;
            margin-top: 5px;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 45%, transparent);
            border-radius: 20px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            box-shadow: 0 5px 18px var(--md-shadow);
        }
        .${languageStudyCard} { padding: 16px; }
        .${languageSentence} {
            display: flex;
            flex-wrap: wrap;
            gap: 7px;
            margin-bottom: 14px;
        }
        .${languageToken} {
            border: 0;
            border-radius: 10px;
            padding: 6px 8px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface);
            font: inherit;
            font-size: 18px;
            cursor: pointer;
            transition: background 0.15s, color 0.15s, transform 0.15s;
        }
        .${languageToken}:hover { transform: translateY(-1px); }
        .${languageTokenSelected} {
            background: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
        }
        .${sentencePlay} {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            border: 0;
            border-radius: 999px;
            padding: 9px 13px;
            background: var(--md-sys-color-primary);
            color: var(--md-sys-color-on-primary);
            font: inherit;
            font-weight: 700;
            cursor: pointer;
            transition: filter 0.15s, transform 0.15s;
        }
        .${sentencePlay}:hover { filter: brightness(1.07); }
        .${sentencePlay}:active { transform: scale(0.98); }
        .${sentencePlay}:disabled { opacity: 0.48; cursor: wait; }
        .${wordDefinition} {
            display: flex;
            flex-direction: column;
            gap: 5px;
            margin-top: 14px;
            padding: 14px;
            border-radius: 14px;
            background: var(--md-sys-color-surface-variant);
        }
        .${wordDefinition} p { margin: 0 0 7px; line-height: 1.45; }
        .${wordDefinitionTitle} { font-size: 20px; font-weight: 800; }
        .${studyTokenDetailTitle} {
            display: flex;
            align-items: baseline;
            flex-wrap: wrap;
            gap: 8px;
        }
        .${studyTokenDetailEmojis} { font-size: 22px; line-height: 1.2; }
        .${wordDefinitionLabel} {
            margin-top: 3px;
            color: var(--md-sys-color-primary);
            font-size: 11px;
            font-weight: 800;
            letter-spacing: 0.07em;
            text-transform: uppercase;
        }
        .${factCard} {
            display: flex;
            align-items: flex-start;
            gap: 14px;
            padding: 17px;
            background: linear-gradient(145deg, var(--md-sys-color-surface), var(--md-sys-color-primary-container));
        }
        .${factIcon} {
            display: grid;
            place-items: center;
            flex: 0 0 48px;
            width: 48px;
            height: 48px;
            border-radius: 15px;
            background: var(--md-sys-color-primary);
            color: var(--md-sys-color-on-primary);
        }
        .${factIcon} .${materialSymbols} { font-size: 27px; }
        .${factBody} { min-width: 0; }
        .${factTitle} {
            margin: 1px 0 6px;
            color: var(--md-sys-color-on-surface);
            font-size: 17px;
            font-weight: 800;
        }
        .${factBody} p {
            margin: 0;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 14px;
            line-height: 1.5;
        }
        .${residentChatCard} {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 14px;
            text-align: left;
            font: inherit;
            cursor: pointer;
        }
        .${residentChatAvatar} {
            display: grid;
            place-items: center;
            flex: 0 0 48px;
            width: 48px;
            height: 48px;
            border-radius: 50%;
            background: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
        }
        .${residentChatBody} {
            display: flex;
            flex: 1;
            min-width: 0;
            flex-direction: column;
            gap: 3px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${residentChatName} { color: var(--md-sys-color-on-surface); font-weight: 800; }
        .${residentChatAction} { color: var(--md-sys-color-primary); font-size: 12px; font-weight: 700; }
        @media (max-width: 420px) {
            .${chatMessageRow} { max-width: 94%; }
            .${languageToken} { font-size: 17px; }
        }

        .${dialogActions} {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-top: 24px;
        }
        .${btnText} {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            background: transparent;
            border: none;
            color: var(--md-sys-color-primary);
            font-family: inherit;
            font-size: 15px;
            font-weight: 700;
            text-align: center;
            padding: 14px 20px;
            border-radius: 100px;
            cursor: pointer;
            border: 1px solid transparent;
            transition: background-color 0.2s, border 0.2s;
        }
        .${btnText}:hover {
            background-color: var(--md-sys-color-surface-variant);
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
        }
        .${dialogActions} .${btnPrimary} { width: auto; flex: 1 1 auto; }

        /* Offer toolbar (Save / Share) */
        .${offerToolbar} {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            margin: 12px 0 4px 0;
            padding: 8px 4px;
        }
        .${toolbarBtn} {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 8px 16px;
            border-radius: 100px;
            border: none;
            background: transparent;
            color: var(--md-sys-color-on-surface);
            font-family: inherit;
            font-size: 14px;
            font-weight: 700;
            cursor: pointer;
            transition: background-color 0.2s, color 0.2s;
        }
        .${toolbarBtn} .${materialSymbols} { font-size: 22px; }
        .${toolbarBtn}:hover { background-color: var(--md-sys-color-surface-variant); }
        .${toolbarBtn}.${toolbarBtnActive} { color: var(--md-sys-color-primary); }

        /* Toast notification */
        .${toast} {
            position: absolute;
            left: 50%;
            bottom: 24px;
            transform: translate(-50%, 16px);
            max-width: 80%;
            padding: 12px 20px;
            border-radius: 100px;
            background-color: var(--md-sys-color-on-surface);
            color: var(--md-sys-color-surface);
            font-size: 14px;
            font-weight: 600;
            text-align: center;
            box-shadow: 0 8px 24px var(--md-shadow);
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.25s ease, transform 0.25s ease;
            z-index: 60;
        }
        .${toast}.${toastVisible} { opacity: 1; transform: translate(-50%, 0); }

        /* Home latest-content previews under search */
        .${homeExploreActions} {
            display: flex;
            flex-direction: column;
            width: 100%;
            margin: -8px 0 12px 0;
        }
        .${homeExploreActions} .${sectionTitle} {
            margin-top: 8px;
        }
        .${homeExploreActions} .${sectionTitle}:first-child {
            margin-top: 0;
        }
        .${homeExploreActions} .${storiesGrid} {
            margin-top: 0;
            margin-bottom: 8px;
        }
        .${homeExploreActions} .${btnSecondary} {
            margin: 4px 0 12px 0;
        }
        .${homeExploreCard} {
            display: flex;
            align-items: center;
            gap: 8px;
            width: 100%;
            box-sizing: border-box;
            text-align: left;
            padding: 10px 12px;
            border-radius: 14px;
            border: 1px solid var(--md-sys-color-outline);
            background: color-mix(in srgb, var(--md-sys-color-primary) 8%, var(--md-sys-color-surface));
            color: var(--md-sys-color-on-surface);
            font: inherit;
            cursor: pointer;
            min-width: 0;
            background-image: linear-gradient(to bottom right, #ffffff1c, transparent);
        }
        .${homeExploreCard} > div {
            display: flex;
            flex-direction: column;
            gap: 1px;
            flex: 1 1 auto;
            min-width: 0;
        }
        .${homeExploreCard} .${materialSymbols} {
            font-size: 24px;
            flex: 0 0 auto;
        }
        .${homeExploreTitle} {
            font-weight: 700;
            font-size: 13px;
            line-height: 1.2;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }
        .${homeExploreSub} {
            font-size: 11px;
            line-height: 1.25;
            color: var(--md-sys-color-on-surface-variant);
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }

        /* Home browse mode toggle (Services feed vs Categories) */
        .${homeBrowseToggle} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin: 4px 0 16px 0;
        }

        /* Infinite services feed */
        .${serviceFeed} {
            display: flex;
            flex-direction: column;
            gap: 16px;
            margin-bottom: 8px;
        }
        .${serviceFeedSentinel} {
            min-height: 1px;
            width: 100%;
        }
        .${serviceFeedLoading} {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            padding: 12px 8px 4px 8px;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
            font-weight: 600;
        }
        .${serviceFeedLoading} .${materialSymbols} {
            font-size: 18px;
            animation: spin 1.1s linear infinite;
        }

        /* Service feed card (content-post style) */
        .${serviceCard} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 28px;
            overflow: hidden;
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            color: var(--md-sys-color-on-surface);
            transition: box-shadow 0.2s, transform 0.1s;
        }
        .${serviceCard}:hover {
            box-shadow: 0 0 16px -4px #ffffff36;
        }
        .${serviceCardCover} {
            position: relative;
            width: 100%;
            aspect-ratio: 16 / 10;
            min-height: 160px;
            background: linear-gradient(
                135deg,
                color-mix(in srgb, var(--md-sys-color-primary) 22%, var(--md-sys-color-surface-variant)),
                var(--md-sys-color-surface-variant)
            );
            overflow: hidden;
        }
        .${serviceCardCover}.${serviceCardCovered} {
            background-color: var(--md-sys-color-surface-variant);
        }
        .${serviceCardCoverFallback} {
            position: absolute;
            inset: 0;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .${serviceCardCoverFallback} .${materialSymbols} {
            font-size: 56px;
            color: var(--md-sys-color-primary);
        }
        .${serviceCardCover} .${coverImageVeiled} {
            border-radius: 0;
            background-color: color-mix(in srgb, var(--md-sys-color-surface) 18%, transparent);
        }
        .${serviceCardBody} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 16px 16px 14px 16px;
        }
        .${serviceCardTitle} {
            margin: 0;
            font-size: 20px;
            font-weight: 700;
            line-height: 1.25;
        }
        .${serviceCardPrice} {
            margin: 0;
            font-size: 15px;
            font-weight: 700;
            color: var(--md-sys-color-primary);
        }
        .${serviceCardProvider} {
            display: inline-flex;
            align-items: center;
            flex-wrap: wrap;
            gap: 8px;
            font-size: 14px;
            cursor: pointer;
        }
        .${serviceCardProviderLabel} {
            font-weight: 700;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${serviceCardProviderName} {
            font-weight: 700;
            color: var(--md-sys-color-primary);
        }
        .${serviceCardDescription} {
            margin: 0;
            font-size: 14px;
            line-height: 1.45;
            color: var(--md-sys-color-on-surface-variant);
            display: -webkit-box;
            -webkit-line-clamp: 3;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }
        .${serviceCardRating} {
            margin: 0;
            font-size: 14px;
            font-weight: 700;
            color: var(--md-sys-color-primary);
        }
        .${serviceCardAction} {
            margin-top: 4px;
        }
        .${serviceCardAction} .${btnPrimary} {
            padding: 14px 20px;
            font-size: 15px;
        }

        /* Home "Pinned & Recent" section */
        .${pinnedSection} { }
        .${pinnedHeader} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 8px;
        }
        .${pinnedTitle} {
            font-size: 16px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
            margin: 0;
        }
        .${pinnedClear} {
            background: transparent;
            border: none;
            color: var(--md-sys-color-primary);
            font-family: inherit;
            font-size: 13px;
            font-weight: 700;
            padding: 6px 10px;
            border-radius: 100px;
            cursor: pointer;
            transition: background-color 0.2s;
        }
        .${pinnedClear}:hover { background-color: var(--md-sys-color-surface-variant); }
        .${pinnedRow} {
            display: flex;
            gap: 12px;
            overflow-x: auto;
            padding: 8px 0px;
            scroll-snap-type: x proximity;
            -webkit-overflow-scrolling: touch;
        }
        /* Wrapping variant: lays cards out over multiple lines instead of
           scrolling horizontally. Used for the provider services list. */
        .${pinnedRowWrap} {
            flex-wrap: wrap;
            overflow-x: visible;
            scroll-snap-type: none;
        }
        .${pinnedCard} {
            position: relative;
            flex: 0 0 auto;
            width: 96px;
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 8px;
            padding: 12px 8px;
            border-radius: 16px;
            background-color: var(--md-sys-color-surface);
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            cursor: pointer;
            scroll-snap-align: start;
            transition: background-color 0.2s, transform 0.1s, box-shadow 0.2s;
        }
        .${pinnedCard}:hover { background-color: var(--md-sys-color-surface-variant); box-shadow: 0 0 16px -4px #ffffff36; }
        .${pinnedCard}:active { transform: scale(0.97); }
        /* Service card with a generated cover image. The cover — including its
           50% surface veil and the light border/glow — is rendered entirely by
           the reusable fade-in layer (see .${coverImage}.${coverImageVeiled}),
           which sits at the back; the icon/label just sit on top of it. A
           missing/broken URL simply falls back to the base card colour (no
           broken-image glyph). */
        .${pinnedCard}.${pinnedCardCovered} {
            background-color: var(--md-sys-color-surface);
            border: none;
        }
        .${pinnedCard}.${pinnedCardCovered}:hover .${coverImage} { filter: brightness(1.6); }
        .${card}.${cardCovered} .${pinnedCardIcon},
        .${pinnedCard}.${pinnedCardCovered} .${pinnedCardIcon},
        .${pinnedCard}.${pinnedCardCovered} .${pinnedCardLabel} {
            position: relative;
            z-index: 1;
        }
        .${pinnedCardIcon} {
            width: 48px;
            height: 48px;
            margin-bottom: 16px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            background-color: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
        }
        .${pinnedCardIcon} .${materialSymbols} { font-size: 26px; }
        .${pinnedCardLabel} {
            font-size: 12px;
            font-weight: 600;
            text-align: center;
            line-height: 1.3;
            color: var(--md-sys-color-on-surface);
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }
        .${pinnedBadge} {
            position: absolute;
            top: 6px;
            right: 6px;
            color: var(--md-sys-color-primary);
            font-size: 16px;
        }
        .${pinnedCard}.${pinnedCardCovered} .${pinnedBadge} {
            z-index: 1;
            color: #ffffff;
            text-shadow: 0 1px 3px rgba(0, 0, 0, 0.6);
        }
        .${pinnedEmpty} {
            font-size: 14px;
            color: var(--md-sys-color-on-surface-variant);
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 16px;
            padding: 16px;
            text-align: center;
        }

        /* ---- Phrases ---- */
        .${phraseLocationHeader} {
            display: flex;
            align-items: center;
            gap: 8px;
            margin: 20px 0 8px;
        }
        .${phraseLocationHeader} .${sectionTitle} {
            margin: 0;
        }
        .${phraseLocationHeader} .${materialSymbols} {
            color: var(--md-sys-color-primary);
            font-size: 22px;
        }
        .${phraseCard} {
            position: relative;
            display: flex;
            flex-direction: column;
            gap: 8px;
            padding: 16px;
            margin-bottom: 12px;
            border-radius: 28px; // Must be the same as `cover-image-veiled`
            background: var(--md-sys-color-surface);
            border: 1px solid #ffffff16;
            box-shadow: 0 8px 24px -18px var(--md-shadow);
            cursor: pointer;
            overflow: hidden;
            transition: transform 0.12s ease, box-shadow 0.2s ease;
        }
        .${phraseCard}:active { transform: scale(0.99); }
        .${phraseCard}.${phraseCardCovered} {
            min-height: 160px;
            border: none;
        }
        .${phraseCardBody} {
            position: relative;
            z-index: 1;
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        .${phraseLocationTag} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            font-size: 12px;
            font-weight: 600;
            color: var(--md-sys-color-on-surface-variant);
            text-transform: uppercase;
            letter-spacing: 0.04em;
        }
        .${phraseLocationIcon} { font-size: 16px !important; }
        .${phraseSpoken} {
            margin: 0;
            font-size: 18px;
            line-height: 1.35;
            font-weight: 650;
            color: var(--md-sys-color-on-surface);
            font-style: italic;
        }
        .${phraseRawAsk} {
            margin: 0;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${phraseVerseBlock} {
            margin-top: 12px;
        }

        .${phraseVerse} {
            margin: 4px 0 0;
            font-size: 14px;
            line-height: 1.5;
            color: var(--md-sys-color-on-surface);
            background: color-mix(in srgb, var(--md-sys-color-primary-container) 45%, transparent);
            border-radius: 14px;
            padding: 12px;
        }
        .${phraseExpandHint} {
            font-size: 12px;
            color: var(--md-sys-color-primary);
            font-weight: 600;
        }
        .${phraseReactions} {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
            margin-top: 4px;
        }
        .${phraseReactionBtn} {
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface);
            border-radius: 999px;
            padding: 4px 10px;
            font-size: 13px;
            cursor: pointer;
        }
        .${phraseReactionBtn}:hover {
            background: var(--md-sys-color-primary-container);
        }

        .${phrasesOriginStory} {
            margin: 28px 4px 12px 4px;
            padding: 0 4px;
            font-size: 14px;
            line-height: 1.55;
            font-style: italic;
            opacity: 0.5;
            color: var(--md-sys-color-on-surface);
        }

        /* ---- Admin ---- */
        .${adminToolbar} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 8px;
            margin-bottom: 12px;
            flex-wrap: wrap;
        }
        .${adminStatsCards} {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 10px;
            margin: 4px 0 16px;
        }
        .${adminStatsCard} {
            display: flex;
            flex-direction: column;
            gap: 2px;
            padding: 14px 16px;
            border-radius: 16px;
            background: var(--md-sys-color-surface);
            border: 1px solid #ffffff16;
        }
        .${adminStatsCardLabel} {
            font-size: 12px;
            font-weight: 600;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${adminStatsCardValue} {
            font-size: 28px;
            font-weight: 750;
            line-height: 1.15;
            font-variant-numeric: tabular-nums;
            color: var(--md-sys-color-on-surface);
        }
        .${adminStatsCardHint} {
            font-size: 12px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${adminStatsTimezone} {
            font-size: 12px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${adminStatsChart} {
            margin: 4px 0 16px;
            padding: 12px 10px 8px;
            border-radius: 16px;
            background: var(--md-sys-color-surface);
            border: 1px solid #ffffff16;
        }
        .${adminStatsSvg} {
            display: block;
            width: 100%;
            height: 180px;
        }
        .${adminStatsBar} {
            fill: color-mix(in srgb, var(--md-sys-color-primary) 55%, transparent);
            cursor: pointer;
        }
        .${adminStatsBar}:hover,
        .${adminStatsBarActive} {
            fill: var(--md-sys-color-primary);
        }
        .${adminStatsAxis} {
            display: flex;
            justify-content: space-between;
            gap: 2px;
            margin-top: 6px;
        }
        .${adminStatsAxisLabel} {
            flex: 1;
            min-width: 0;
            text-align: center;
            font-size: 10px;
            font-variant-numeric: tabular-nums;
            color: var(--md-sys-color-on-surface-variant);
            overflow: hidden;
            text-overflow: clip;
            white-space: nowrap;
        }
        .${adminStatsAxisLabelActive} {
            color: var(--md-sys-color-primary);
            font-weight: 700;
        }
        .${adminStatsAxisLabelHidden} {
            color: transparent;
        }
        .${adminStatsLegend} {
            display: flex;
            gap: 14px;
            margin-top: 8px;
            font-size: 12px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${adminStatsLegendVisitors}::before,
        .${adminStatsLegendVisits}::before {
            content: "";
            display: inline-block;
            width: 10px;
            height: 10px;
            margin-right: 6px;
            border-radius: 3px;
            vertical-align: -1px;
        }
        .${adminStatsLegendVisitors}::before {
            background: var(--md-sys-color-primary);
        }
        .${adminStatsLegendVisits}::before {
            background: var(--md-sys-color-success);
            border-radius: 99px;
            height: 3px;
            vertical-align: 2px;
        }
        .${adminStatsSelected} {
            margin: 0 0 16px;
            padding: 12px 14px;
            border-radius: 16px;
            background: var(--md-sys-color-primary-container);
            color: var(--md-sys-color-on-primary-container);
        }
        .${adminStatsSelected} h2 {
            margin: 0 0 4px;
            font-size: 15px;
        }
        .${adminStatsSelected} p {
            margin: 0;
            font-size: 13px;
        }
        .${adminActions} {
            margin-bottom: 12px;
        }
        .${adminRowActions} {
            display: flex;
            flex-direction: column;
            gap: 4px;
            margin-left: auto;
        }
        .${adminPhotoCard} {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px;
            margin-bottom: 10px;
            border-radius: 16px;
            background: var(--md-sys-color-surface);
            border: 1px solid #ffffff16;
        }
        .${adminChallengeRow} {
            flex-direction: column;
            align-items: stretch;
        }
        .${adminChallengeVideo} {
            width: 100%;
            max-height: 320px;
            border-radius: 12px;
            background: #000;
            object-fit: contain;
        }
        .${adminPhotoThumb} {
            width: 64px;
            height: 64px;
            border-radius: 12px;
            object-fit: cover;
            flex: 0 0 auto;
            background: var(--md-sys-color-surface-variant);
        }

        .${adminUploadBlock} {
            margin: 8px 0 20px 0;
        }
        .${adminCoverCard} {
            display: flex;
            flex-direction: column;
            gap: 12px;
            padding: 16px;
            border-radius: 20px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 6%, var(--md-sys-color-surface));
            border: 1px solid var(--md-sys-color-outline, var(--md-sys-color-outline));
            margin-bottom: 16px;
        }
        .${adminCoverPreview} {
            width: 100%;
            object-fit: cover;
            border-radius: 16px;
            display: block;
        }
        .${adminLocationSuggestions} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin: -4px 0 12px 0;
        }
        .${adminIconField} {
            position: relative;
            display: flex;
            align-items: center;
        }
        .${adminIconInput} {
            padding-right: 52px;
        }
        .${adminIconPreview} {
            position: absolute;
            right: 14px;
            top: 50%;
            transform: translateY(-50%);
            display: inline-flex;
            color: var(--md-sys-color-primary);
            pointer-events: none;
        }
        .${adminPhraseThumb} {
            width: 48px;
            height: 48px;
            border-radius: 12px;
            object-fit: cover;
            flex-shrink: 0;
            background: var(--ov-surface-2, rgba(0,0,0,0.06));
        }

        .${adminRefGrid} {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 10px;
            margin-top: 8px;
        }
        .${adminRefTile} {
            display: flex;
            flex-direction: column;
            gap: 6px;
            align-items: stretch;
            text-align: left;
            padding: 8px;
            border-radius: 16px;
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface);
            color: inherit;
            font: inherit;
            cursor: pointer;
        }
        .${adminRefTile}.${adminRefTileSelected} {
            border-color: var(--md-sys-color-primary);
            box-shadow: 0 0 0 2px color-mix(in srgb, var(--md-sys-color-primary) 35%, transparent);
        }
        .${adminRefTile} .${photoThumbButton} {
            width: 100%;
        }
        .${adminRefThumb} {
            width: 100%;
            object-fit: cover;
            border-radius: 12px;
            display: block;
        }
        .${phraseSpokenLabel} {
            display: block;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.4px;
            text-transform: uppercase;
            color: var(--md-sys-color-primary);
            margin: 8px 0 2px 0;
        }
        .${phraseInstructions} {
            margin-top: 12px;
            padding: 12px 14px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-tertiary, var(--md-sys-color-primary)) 10%, transparent);
        }
        .${phraseInstructionsLabel} {
            display: block;
            font-size: 12px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.4px;
            margin-bottom: 4px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${phraseInstructions} p {
            margin: 0;
            font-size: 14px;
            line-height: 1.45;
        }
        .${chatEmptyLead} {
            margin: 0 0 12px 0;
            text-align: center;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 15px;
            line-height: 1.45;
        }
        .${chatEmptyActions} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            width: 100%;
            margin-bottom: 8px;
        }
        .${chatEmptyOr} {
            display: block;
            width: 100%;
            text-align: center;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.5px;
            text-transform: uppercase;
            color: var(--md-sys-color-on-surface-variant);
            opacity: 0.75;
            margin: 4px 0 2px 0;
        }
        .${chatExploreCard} {
            display: flex;
            align-items: center;
            gap: 12px;
            width: 100%;
            box-sizing: border-box;
            text-align: left;
            padding: 14px 16px;
            border-radius: 18px;
            border: 1px solid var(--md-sys-color-outline);
            background: color-mix(in srgb, var(--md-sys-color-primary) 8%, var(--md-sys-color-surface));
            color: var(--md-sys-color-on-surface);
            font: inherit;
            cursor: pointer;
            background-image: linear-gradient(to bottom right, #ffffff1c, transparent);
        }
        .${chatExploreCard} > div {
            display: flex;
            flex-direction: column;
            gap: 2px;
            flex: 1 1 auto;
            min-width: 0;
        }
        .${chatExploreTitle} {
            font-weight: 700;
            font-size: 15px;
        }
        .${chatExploreSub} {
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${chatMessageMeta} {
            display: flex;
            align-items: center;
            gap: 6px;
        }
        .${chatBookmarkBtn} {
            border: none;
            background: transparent;
            color: var(--md-sys-color-on-surface-variant);
            padding: 2px;
            margin: 0;
            cursor: pointer;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            border-radius: 999px;
        }
        .${chatBookmarkBtn}:hover {
            color: var(--md-sys-color-primary);
            background: color-mix(in srgb, var(--md-sys-color-primary) 10%, transparent);
        }
        .${chatBookmarkBtn} .${materialSymbols} {
            font-size: 18px;
        }
        /* Saved-message list body inside BottomDialog, and study-session list
           on the Study screen. Do not nest a second capped scroll region. */
        .${savedPanelBody} {
            display: flex;
            flex-direction: column;
            gap: 12px;
            padding-bottom: 8px;
        }
        .${studyLanguageBubbles} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin-bottom: 8px;
        }
        .${studyLanguageBubbles} .${chip} {
            padding: 6px 12px;
            font-size: 13px;
        }
        .${studyExactRow} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: space-between;
            gap: 4px 16px;
            margin-top: -4px;
            font-size: 14px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyExactLabel} {
            display: flex;
            align-items: center;
            gap: 8px;
            cursor: pointer;
        }
        .${studyInputHint} {
            margin-left: auto;
            font-size: 12px;
            text-align: right;
            opacity: 0.85;
        }
        .${savedPanelEmpty} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 10px;
            text-align: center;
            padding: 36px 12px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${savedPanelEmpty} p {
            margin: 0;
            max-width: 28ch;
            line-height: 1.45;
        }
        .${savedItem} {
            display: flex;
            flex-direction: column;
            gap: 8px;
            padding: 14px;
            border-radius: 18px;
            border: 1px solid var(--md-sys-color-outline);
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${savedItemSender} {
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.3px;
            text-transform: uppercase;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${savedItemText} {
            margin: 0;
            font-size: 15px;
            line-height: 1.45;
            white-space: pre-wrap;
            word-break: break-word;
        }
        .${savedItemActions} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin-top: 2px;
        }
        .${savedItemAction} {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            border-radius: 999px;
            padding: 6px 12px;
            font: inherit;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
        }
        .${savedItemAction}.${savedItemActionIconOnly} {
            padding: 0 3rem;
            flex: 0;
        }
        .${savedItemAction} .${materialSymbols} {
            font-size: 16px;
        }
        .${savedItemActionDanger} {
            color: var(--md-sys-color-error, #b3261e);
            border-color: color-mix(in srgb, var(--md-sys-color-error, #b3261e) 35%, var(--md-sys-color-outline));
        }
        .${studySessionPhraseRow} {
            display: flex;
            flex-direction: row;
            gap: 8px;
            overflow-x: auto;
            margin: -2px -2px 2px;
            padding: 2px;
        }
        .${studySessionPhraseImage} {
            flex: 0 0 auto;
            width: 72px;
            height: 72px;
            border-radius: 12px;
            object-fit: cover;
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface-variant);
        }
        .${studySessionSectionTitle} {
            margin: 16px 0 0;
            font-size: 15px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
        }
        .${studyWordsGrid} {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(min(240px, 100%), 1fr));
            align-items: stretch;
            gap: 18px;
            width: 100%;
        }
        .${studySessionHintRow} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: space-between;
            gap: 8px 12px;
            margin-bottom: 12px;
        }
        .${studySessionHintRow} .${chip} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 6px 12px;
            font-size: 13px;
        }
        .${studySessionHintRow} .${materialSymbols} { font-size: 18px; }
        .${studyWordsCard} {
            overflow: hidden;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 65%, transparent);
            border-radius: 18px;
            background: var(--md-sys-color-surface);
            box-shadow: 0 3px 12px color-mix(in srgb, var(--md-shadow) 12%, transparent);
        }
        .${studyWordsPhoto} {
            display: flex;
            align-items: center;
            justify-content: center;
            flex-direction: column;
            gap: 8px;
            width: 100%;
            aspect-ratio: 4 / 3;
            overflow: hidden;
            box-sizing: border-box;
            padding: 14px;
            color: var(--md-sys-color-on-surface-variant);
            text-align: center;
            background: var(--md-sys-color-surface-variant);
        }
        .${studyWordsPhoto} .${materialSymbols} { font-size: 28px; }
        .${studyWordsPhotoImage} {
            display: block;
            width: 100%;
            height: 100%;
            object-fit: cover;
            border-radius: 8px;
        }
        .${studyWordsCardContent} {
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            gap: 10px;
            padding: 16px;
        }
        .${studyWordsEmojiRow} {
            align-self: flex-start;
            justify-content: flex-start;
            margin: -5px 0 0;
            font-size: 23px;
        }
        .${studyWordsCardContent} .${studyWordsCardWord} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            max-width: 100%;
            min-height: 44px;
            padding: 0 12px;
            border-radius: 12px;
            overflow-wrap: anywhere;
            background: color-mix(in srgb, var(--md-sys-color-primary) 10%, var(--md-sys-color-surface));
            font-size: 20px;
        }
        .${studyWordsCardContent} .${studyWordsCardWord}.${studyWordsReveal} {
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyWordsCardWord}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${studyWordsMeaning} {
            display: flex;
            flex-direction: column;
            gap: 5px;
            width: 100%;
        }
        .${studyWordsMeaningLine} {
            margin: 0;
            color: var(--md-sys-color-on-surface);
            font-size: 15px;
            line-height: 1.5;
            overflow-wrap: anywhere;
        }
        .${studyWordsContextMeaning} {
            color: var(--md-sys-color-on-surface-variant);
            font-size: 14px;
        }
        .${studyWordsTable} {
            width: 100%;
            border-collapse: collapse;
        }
        .${studyWordsTable} th,
        .${studyWordsTable} td {
            padding: 9px 12px;
            text-align: left;
        }
        .${studyWordsWord} {
            padding: 4px 0;
            border: 0;
            background: transparent;
            color: var(--md-sys-color-primary);
            font: inherit;
            font-weight: 600;
            cursor: pointer;
            text-align: left;
        }
        .${studyWordsReveal} {
            display: inline-flex;
            min-width: 32px;
            min-height: 32px;
            align-items: center;
            justify-content: center;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyWordsReveal} .${materialSymbols} { font-size: 20px; }
        .${studyWordsRevealed} {
            display: inline-block;
            transform-origin: center;
            animation: study-words-reveal 580ms cubic-bezier(.2,.8,.25,1.15) both;
        }
        @keyframes study-words-reveal {
            0% { transform: scale(.72) rotate(-5deg); }
            45% { transform: scale(1.13) rotate(4deg); }
            65% { transform: scale(.96) rotate(-3deg); }
            82% { transform: scale(1.03) rotate(1.5deg); }
            100% { transform: scale(1) rotate(0); }
        }
        .${studySessionCard} {
            position: relative;
            border: none;
        }
        .${studySessionCardTitle} {
            margin: 0 88px 8px 0;
            font-size: 17px;
            line-height: 1.35;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
            overflow-wrap: anywhere;
        }
        .${studySessionExamGradeBadge} {
            display: inline-flex;
            align-items: center;
            align-self: flex-start;
            gap: 4px;
            width: fit-content;
            margin: 0 0 8px;
            padding: 4px 9px;
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 9%, var(--md-sys-color-surface));
            color: var(--md-sys-color-primary);
            font-size: 12px;
            font-weight: 700;
            font-variant-numeric: tabular-nums;
        }
        .${studySessionExamGradeBadge} .${materialSymbols} {
            font-size: 14px;
        }
        .${studySessionHeaderExamGradeBadge} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 42px;
            height: 30px;
            margin: 0 4px;
            padding: 0 8px;
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 9%, var(--md-sys-color-surface));
            color: var(--md-sys-color-primary);
            font-size: 12px;
            font-weight: 700;
            font-variant-numeric: tabular-nums;
        }
        .${studySessionCardActions} {
            position: absolute;
            top: 8px;
            right: 8px;
            z-index: 1;
            display: flex;
            gap: 4px;
        }
        .${studySessionRemoveBtn} {
            width: 36px;
            height: 36px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            padding: 0;
            border: none;
            border-radius: 50%;
            background: color-mix(in srgb, var(--md-sys-color-surface) 88%, transparent);
            color: var(--md-sys-color-on-surface-variant);
            box-shadow: 0 1px 6px color-mix(in srgb, var(--md-sys-color-shadow, #000) 22%, transparent);
            cursor: pointer;
        }
        .${studySessionCardActions} .${studySessionRemoveBtn}:last-child {
            color: var(--md-sys-color-error, #b3261e);
        }
        .${studySessionRemoveBtn} .${materialSymbols} {
            font-size: 20px;
        }
        .${savedItem} .${btnPrimary} {
            width: 100%;
        }
        /* Study session content scrolls with the scaffold pane. */
        .${studySessionBody} {
            display: flex;
            flex-direction: column;
            gap: 14px;
            padding-bottom: 8px;
        }
        .${studyCreationProgress} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 12px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 6%, var(--md-sys-color-surface));
        }
        .${studyCreationProgressHeader} {
            display: flex;
            align-items: baseline;
            justify-content: space-between;
            gap: 12px;
        }
        .${studyCreationProgressTitle} {
            font-size: 14px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
        }
        .${studyCreationProgressPercent} {
            font-size: 13px;
            font-weight: 700;
            color: var(--md-sys-color-primary);
        }
        .${studyCreationProgressBar} {
            height: 6px;
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-outline) 35%, transparent);
            overflow: hidden;
        }
        .${studyCreationProgressFill} {
            height: 100%;
            border-radius: inherit;
            background: var(--md-sys-color-primary);
        }
        .${studyCreationProgressSteps} {
            display: flex;
            flex-direction: column;
            gap: 6px;
        }
        .${studyCreationProgressStep} {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface);
        }
        .${studyCreationProgressStep} .${materialSymbols} {
            font-size: 18px;
        }
        .${studyCreationProgressStepRunning} .${materialSymbols} {
            animation: spin 1.2s linear infinite;
            color: var(--md-sys-color-primary);
        }
        .${studyCreationProgressStepDone} .${materialSymbols} {
            color: var(--md-sys-color-primary);
        }
        .${studyCreationProgressStepUpcoming} {
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyCreationProgressStepLabel} {
            flex: 1 1 auto;
        }
        .${studyCreationProgressStepCount} {
            font-variant-numeric: tabular-nums;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyModeTabs} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
        }
        .${studyWorksheetPrint} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
        }
        .${studyWorksheetPrint} .${materialSymbols} {
            font-size: 16px;
            line-height: 1;
        }
        .${studySearchToggle} {
            display: grid;
            flex: 0 0 40px;
            margin-left: auto;
            place-items: center;
            width: 40px;
            height: 40px;
            padding: 0;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 999px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface-variant);
            cursor: pointer;
        }
        .${studySearchToggle}.${chipActive} {
            border-color: var(--md-sys-color-primary);
            background: color-mix(in srgb, var(--md-sys-color-primary) 12%, var(--md-sys-color-surface));
            color: var(--md-sys-color-primary);
        }
        .${studySearchToggle}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${studySearchToggle} .${materialSymbols} { font-size: 20px; }
        .${studySearchPanel} {
            margin: 12px 0;
            padding: 14px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 16px;
            background: var(--md-sys-color-surface);
        }
        .${studySearchFields} {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 12px;
        }
        .${studySearchField} {
            display: flex;
            flex-direction: column;
            gap: 6px;
            min-width: 0;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
            font-weight: 600;
        }
        .${studySearchField} .${textInput} {
            padding: 12px;
            border-radius: 12px;
        }
        .${studyReadPlay} {
            align-self: stretch;
            justify-content: center;
            width: 100%;
            box-sizing: border-box;
        }
        .${studyReadBlock} {
            padding: 12px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studyReadSentence} {
            margin-bottom: 10px;
            line-height: 1.7;
        }
        .${studyReadSentence}:last-child {
            margin-bottom: 0;
        }
        .${studyReadBreak} {
            display: none;
        }
        .${studyWriteBlock} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 12px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studyPracticeInputRow} {
            display: flex;
            align-items: stretch;
            gap: 8px;
        }
        .${studyPracticeInputRow} > :first-child {
            flex: 1;
            min-width: 0;
        }
        .${studyPracticeHint} {
            margin: -4px 0 0;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            line-height: 1.4;
        }
        .${studyPracticeHintParts} {
            display: flex;
            flex-wrap: wrap;
            align-items: flex-start;
            gap: 10px;
            width: 100%;
            margin: -4px 0 0;
        }
        .${studyPracticeHintPart} {
            display: flex;
            flex: 1 1 110px;
            flex-direction: column;
            gap: 4px;
            min-width: 0;
            max-width: 100%;
        }
        .${studyPracticeHintWord} {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 100%;
            min-width: 0;
            min-height: 36px;
            padding: 5px 10px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 999px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface);
            font: inherit;
            font-size: 14px;
            cursor: pointer;
        }
        .${studyPracticeHintWord}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${studyPracticeHintWordText} {
            max-width: 100%;
            overflow-wrap: anywhere;
            opacity: 0;
            transition: opacity 240ms ease;
        }
        .${studyPracticeHintWordTextVisible} {
            opacity: 1;
        }
        .${studyPracticeHintMeaning} {
            margin: 0;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            line-height: 1.4;
            overflow-wrap: anywhere;
        }
        .${studyPracticeRevealButton} {
            display: grid;
            flex: 0 0 44px;
            place-items: center;
            min-height: 44px;
            padding: 0 12px;
            border: none;
            border-radius: 14px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-primary);
            cursor: pointer;
        }
        .${studyPracticeRevealButton}:hover {
            background: color-mix(in srgb, var(--md-sys-color-primary) 8%, var(--md-sys-color-surface));
        }
        .${studyPracticeRevealButton}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${studyPracticeRevealButton} .${materialSymbols} {
            font-size: 20px;
        }
        .${studyWritePrompt} {
            margin: 0;
            font-size: 18px;
            line-height: 1.45;
            font-weight: 600;
        }
        .${studyWritePromptDim} {
            opacity: 0.5;
        }
        .${studyWriteKeyboard} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 12px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studyWriteThreadStage} {
            position: relative;
            display: flex;
            align-items: center;
            height: 92px;
            overflow: hidden;
            border-radius: 12px;
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface);
        }
        .${studyWriteThreadViewport} {
            width: 100%;
        }
        .${studyWriteThreadRow} {
            position: relative;
            display: inline-flex;
            flex-wrap: nowrap;
            white-space: nowrap;
            transition: transform 120ms ease;
            will-change: transform;
        }
        .${studyWriteThreadGrapheme} {
            display: inline-block;
            white-space: pre;
            font-size: 22px;
            line-height: 1.5;
            color: var(--md-sys-color-on-surface);
        }
        .${studyWriteThreadTyped} {
            opacity: 1;
        }
        .${studyWriteThreadCurrent} {
            border-radius: 6px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 20%, transparent);
            animation: study-write-blink 1s ease-in-out infinite;
        }
        .${studyWriteThreadPending} {
            opacity: 0.5;
        }
        @keyframes study-write-blink {
            0%, 100% { opacity: 1; }
            50% { opacity: 0.25; }
        }
        .${studyWriteThreadWrong} {
            position: absolute;
            top: 6px;
            left: 50%;
            transform: translateX(-50%);
            font-size: 20px;
            font-weight: 700;
            color: var(--md-sys-color-error);
            pointer-events: none;
            animation: study-write-wrong-fade 2s ease forwards;
        }
        @keyframes study-write-wrong-fade {
            0% { opacity: 1; }
            70% { opacity: 1; }
            100% { opacity: 0; }
        }
        .${studyWriteThreadInput} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            border: none;
            background: transparent;
            opacity: 0;
            font-size: 22px;
            cursor: text;
        }
        .${studyWriteThreadDone} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 10px;
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyWriteThreadCurrent} { animation: none; }
            .${studyWriteThreadRow} { transition: none; }
        }
        .${studySpeakBlock} {
            display: flex;
            flex-direction: column;
            gap: 12px;
            padding: 12px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studySpeakPrompt} {
            margin: 0;
            font-size: 18px;
            line-height: 1.45;
            font-weight: 600;
        }
        .${studyActBlock} {
            display: flex;
            flex-direction: column;
            gap: 14px;
            padding: 16px;
            border-radius: 20px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studyActPrompt} {
            width: 100%;
            padding: 0;
            border: 0;
            background: transparent;
            color: inherit;
            font: inherit;
            text-align: left;
            cursor: pointer;
            margin: 0;
            font-size: 20px;
            line-height: 1.45;
            font-weight: 700;
        }
        .${studyActPrompt}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 4px;
            border-radius: 4px;
        }
        .${studyActProgress} {
            align-self: flex-end;
            margin: -4px 0 -8px;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
            font-variant-numeric: tabular-nums;
        }
        .${studyActCues} {
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            gap: 6px;
        }
        .${studyActCue} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 4px;
            min-width: 0;
            text-align: center;
        }
        .${studyActCueEmoji} {
            display: block;
            font-size: clamp(30px, 6vw, 42px);
            line-height: 1.1;
            transform-origin: 50% 80%;
            animation: study-act-wiggle 1.8s ease-in-out infinite;
        }
        .${studyActCue}:nth-child(2) .${studyActCueEmoji} { animation-delay: -.45s; }
        .${studyActCue}:nth-child(3) .${studyActCueEmoji} { animation-delay: -.9s; }
        .${studyActCue}:nth-child(4) .${studyActCueEmoji} { animation-delay: -1.35s; }
        .${studyActCueText} {
            color: var(--md-sys-color-on-surface-variant);
            font-size: clamp(10px, 2.8vw, 13px);
            font-weight: 600;
            line-height: 1.3;
            overflow-wrap: anywhere;
        }
        @keyframes study-act-wiggle {
            0%, 100% { transform: rotate(-4deg); }
            50% { transform: rotate(4deg); }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyActCueEmoji} { animation: none; }
        }
        .${studySpeakPhases} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
        }
        .${studySpeakPhase} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 6px 12px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 999px;
            color: var(--md-sys-color-on-surface-variant);
            background: var(--md-sys-color-surface);
            font-size: 13px;
            font-weight: 600;
        }
        .${studySpeakPhaseActive} {
            border-color: var(--md-sys-color-primary);
            color: var(--md-sys-color-on-primary-container);
            background: var(--md-sys-color-primary-container);
        }
        .${studySpeakRound} {
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
            font-variant-numeric: tabular-nums;
        }
        .${studySpeakActions} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }
        .${studySpeakAttempts} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }
        .${studySpeakAttemptButton} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            min-height: 40px;
            padding: 8px 12px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 999px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-primary);
            cursor: pointer;
        }
        .${studySpeakAttemptButton}:hover {
            background: color-mix(in srgb, var(--md-sys-color-primary) 8%, var(--md-sys-color-surface));
        }
        .${studySpeakAttemptButton}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${studyRecallShell} {
            display: flex;
            flex-direction: column;
            gap: 16px;
            min-height: 300px;
            padding: 16px;
            overflow: hidden;
            border-radius: 24px;
            background: radial-gradient(circle at 50% 0%, #4f46e5 0, #18172d 48%, #10111b 100%);
            color: #fff;
            box-shadow: 0 16px 42px rgba(8, 8, 20, .28);
        }
        .${studyRecallFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: 100dvh;
            min-height: 0;
            box-sizing: border-box;
            padding: 14px max(14px, env(safe-area-inset-right)) max(14px, env(safe-area-inset-bottom)) max(14px, env(safe-area-inset-left));
            overflow: auto;
            border-radius: 0;
        }
        .${studyRecallHeader} {
            display: flex;
            align-items: center;
            gap: 10px;
            min-height: 42px;
        }
        .${studyRecallTitle} {
            flex: 1;
            font-size: 17px;
            font-weight: 800;
            letter-spacing: .03em;
        }
        .${studyRecallIconButton} {
            display: grid;
            place-items: center;
            min-width: 40px;
            min-height: 40px;
            padding: 0 10px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 14px;
            background: rgba(255,255,255,.1);
            color: #fff;
            font: inherit;
            font-size: 20px;
            cursor: pointer;
            transition: transform 140ms ease, background 140ms ease;
        }
        .${studyRecallIconButton}:active { transform: scale(.94); }
        .${studyRecallIconButton}:hover { background: rgba(255,255,255,.18); }
        .${studyRecallBlock} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 12px;
            padding: 16px;
            text-align: center;
        }
        .${studyRecallFullscreen} .${studyRecallBlock} {
            flex: 1;
            justify-content: center;
            width: min(100%, 760px);
            min-height: 0;
            align-self: center;
            box-sizing: border-box;
            overflow: auto;
        }
        .${studyRecallImage} {
            width: min(100%, 320px);
            max-height: 260px;
            object-fit: cover;
            border-radius: 14px;
        }
        .${studyRecallCueEnter} {
            animation: study-cues-enter 520ms cubic-bezier(.2,.8,.25,1) both;
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyRecallCueEnter} { animation: none; }
        }
        .${studyRecallPrompt}, .${studyRecallSource}, .${studyRecallAnswer}, .${studyRecallScore} {
            margin: 0;
        }
        .${studyRecallPrompt} {
            color: var(--md-sys-color-on-surface-variant);
            font-size: 15px;
            line-height: 1.45;
        }
        .${studyRecallSource}, .${studyRecallAnswer} {
            font-size: 24px;
            line-height: 1.4;
            font-weight: 700;
        }
        .${studyRecallTimer}, .${studyRecallAnswerLabel}, .${studyRecallProgress} {
            margin: 0;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 14px;
            font-variant-numeric: tabular-nums;
        }
        .${studyRecallTimer} {
            color: var(--md-sys-color-primary);
            font-size: 22px;
            font-weight: 700;
        }
        .${studyRecallActions} {
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            gap: 10px;
        }
        .${studyRecallButton} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            min-height: 44px;
            padding: 9px 16px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 999px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-primary);
            font: inherit;
            font-weight: 700;
            cursor: pointer;
        }
        .${studyRecallButton}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${studyRecallCorrect} {
            border-color: color-mix(in srgb, #2e7d32 45%, var(--md-sys-color-outline));
            background: color-mix(in srgb, #2e7d32 14%, var(--md-sys-color-surface));
            color: #1b5e20;
        }
        .${studyRecallIncorrect}, .${studyRecallTimeUp} {
            border-color: color-mix(in srgb, #c62828 38%, var(--md-sys-color-outline));
            background: color-mix(in srgb, #c62828 12%, var(--md-sys-color-surface));
            color: #b71c1c;
        }
        .${studyRecallTimeUp} {
            margin: 0;
            padding: 7px 12px;
            border: 1px solid color-mix(in srgb, #c62828 38%, var(--md-sys-color-outline));
            border-radius: 999px;
            font-weight: 700;
        }
        .${studyRecallScore} {
            font-size: 22px;
            font-weight: 700;
        }
        .${studyCuesShell} {
            display: flex;
            flex-direction: column;
            gap: 18px;
            min-height: 390px;
            padding: 18px;
            overflow: hidden;
            border: 1px solid rgba(255,255,255,.12);
            border-radius: 26px;
            background: radial-gradient(circle at 50% 0%, #436b71 0, #1d3035 45%, #111c20 100%);
            color: #f7fbfa;
            box-shadow: 0 18px 46px rgba(8, 18, 24, .26);
        }
        .${studyCuesHeader} {
            display: flex;
            align-items: center;
            gap: 10px;
            min-height: 42px;
        }
        .${studyCuesTitle} {
            flex: 1;
            font-size: 17px;
            font-weight: 800;
            letter-spacing: .03em;
        }
        .${studyCuesProgress} {
            margin: 0;
            color: rgba(247,251,250,.72);
            font-size: 14px;
            font-variant-numeric: tabular-nums;
        }
        .${studyCuesStage} {
            display: flex;
            flex: 1;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: clamp(18px, 4vh, 36px);
            width: min(100%, 820px);
            min-height: 300px;
            align-self: center;
            box-sizing: border-box;
            padding: 12px 8px;
            text-align: center;
        }
        .${studyCuesSentence} {
            max-width: 100%;
            color: #fff;
            font-size: clamp(30px, 5.4vw, 58px);
            font-weight: 750;
            line-height: 1.42;
            overflow-wrap: anywhere;
            animation: study-cues-enter 520ms cubic-bezier(.2,.8,.25,1) both;
        }
        .${studyCuesBlank} {
            display: inline-block;
            min-width: 1.25em;
            border-bottom: .075em solid #a9e3ce;
            color: #b6f1d8;
            text-align: center;
            white-space: pre;
            vertical-align: baseline;
        }
        button.${studyCuesBlank} {
            margin: 0;
            padding: 0;
            border-top: 0;
            border-right: 0;
            border-left: 0;
            background: transparent;
            font: inherit;
            color: inherit;
            cursor: pointer;
        }
        .${studyCuesRevealed} {
            transform-origin: center bottom;
            animation: study-cues-reveal 460ms cubic-bezier(.2,.8,.25,1.15) both;
        }
        .${studyCheckShell} {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }
        .${studyCheckList} {
            display: flex;
            flex-direction: column;
            gap: 22px;
        }
        .${studyCheckSentence} {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        .${studyCheckWords} {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
            align-items: start;
            gap: 6px 8px;
        }
        .${studyCheckWord} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 6px;
        }
        .${studyCheckBlank} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 100%;
            min-height: 42px;
            margin: 0;
            padding: 4px 10px;
            border: 1.5px solid color-mix(in srgb, var(--md-sys-color-outline) 55%, transparent);
            border-radius: 12px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface);
            font: inherit;
            font-size: 14px;
            font-weight: 700;
            overflow-wrap: anywhere;
            cursor: pointer;
        }
        @keyframes study-check-fade {
            0% { opacity: 1; }
            100% { opacity: 0; }
        }
        .${studyCheckRevealFade} {
            animation: study-check-fade 2s ease-out forwards;
        }
        .${studyCheckPlain} {
            display: inline-flex;
            align-items: center;
            min-height: 42px;
            font-size: 17px;
            white-space: pre;
        }
        .${studyCheckPhoto} {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 100%;
            aspect-ratio: 1;
            border-radius: 10px;
            overflow: hidden;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyCheckPhoto} .${materialSymbols} { font-size: 22px; }
        .${studyCheckPhotoImage} {
            display: block;
            width: 100%;
            height: 100%;
            object-fit: cover;
        }
        .${studyCheckEmojiRow} {
            margin: 0;
            gap: 3px;
            font-size: 18px;
        }
        .${studyCheckMeaning} {
            display: flex;
            flex-direction: column;
            gap: 2px;
        }
        .${studyCheckMeaningLine} {
            margin: 0;
            color: var(--md-sys-color-on-surface);
            font-size: 12.5px;
            line-height: 1.35;
            text-align: center;
            overflow-wrap: anywhere;
        }
        .${studyCheckContextMeaning} {
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
        }
        .${studyCheckNext} {
            width: 100%;
            margin-top: 6px;
        }
        .${studyPairsShell} {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }
        .${studyPairsHeader} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 8px;
        }
        .${studyPairsTitle} {
            font-size: 15px;
            font-weight: 700;
            color: var(--md-sys-color-on-surface);
        }
        .${studyPairsProgress} {
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyPairsStage} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 14px;
        }
        .${studyPairsWord} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 160px;
            min-height: 64px;
            margin: 0;
            padding: 10px 22px;
            border: 1.5px solid color-mix(in srgb, var(--md-sys-color-outline) 55%, transparent);
            border-radius: 16px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface);
            font: inherit;
            font-size: 26px;
            font-weight: 700;
            overflow-wrap: anywhere;
            cursor: pointer;
        }
        .${studyPairsWord} .${materialSymbols} { font-size: 28px; }
        .${studyPairsOptions} {
            display: flex;
            flex-direction: column;
            gap: 8px;
            width: 100%;
        }
        .${studyPairsOption} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 4px;
            width: 100%;
            margin: 0;
            padding: 12px 16px;
            border: 1.5px solid color-mix(in srgb, var(--md-sys-color-outline) 55%, transparent);
            border-radius: 14px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface);
            font: inherit;
            font-size: 16px;
            font-weight: 600;
            overflow-wrap: anywhere;
            cursor: pointer;
        }
        .${studyPairsOption} .${studyPairsOptionEmojis} {
            margin: 0;
            font-size: 20px;
        }
        .${studyPairsOptionWrong} {
            border-color: rgba(251, 113, 133, .95);
            color: rgba(251, 113, 133, .95);
        }
        .${studyPairsComplete} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 10px;
        }
        .${studyPairsComplete} .${chip} { margin-top: 10px; }
        .${studyPairsCelebration} {
            font-size: 42px;
            line-height: 1;
            animation: study-pairs-pop 700ms cubic-bezier(.2, .9, .3, 1.4);
        }
        .${studyPairsCompleteText} {
            margin: 0;
            font-size: 18px;
            font-weight: 700;
            animation: study-pairs-pop 700ms cubic-bezier(.2, .9, .3, 1.4) 120ms backwards;
        }
        @keyframes study-pairs-pop {
            0% { transform: scale(0); opacity: 0; }
            60% { transform: scale(1.25); opacity: 1; }
            100% { transform: scale(1); opacity: 1; }
        }
        .${studyExploreShell} {
            display: flex;
            flex-direction: column;
            gap: 16px;
            min-height: 300px;
            padding: 16px;
            overflow: hidden;
            border-radius: 24px;
            background: radial-gradient(circle at 50% 0%, #4f46e5 0, #18172d 48%, #10111b 100%);
            color: #fff;
            box-shadow: 0 16px 42px rgba(8, 8, 20, .28);
        }
        .${studyExploreFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: 100dvh;
            min-height: 0;
            box-sizing: border-box;
            padding: 14px max(14px, env(safe-area-inset-right)) max(14px, env(safe-area-inset-bottom)) max(14px, env(safe-area-inset-left));
            overflow: auto;
            border-radius: 0;
        }
        .${studyExploreHeader} {
            display: flex;
            align-items: center;
            gap: 10px;
            min-height: 42px;
        }
        .${studyExploreTitle} {
            flex: 1;
            font-size: 17px;
            font-weight: 800;
            letter-spacing: .03em;
        }
        .${studyExploreIconButton} {
            display: grid;
            place-items: center;
            min-width: 40px;
            min-height: 40px;
            padding: 0 10px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 14px;
            background: rgba(255,255,255,.1);
            color: #fff;
            font: inherit;
            font-size: 20px;
            cursor: pointer;
            transition: transform 140ms ease, background 140ms ease;
        }
        .${studyExploreIconButton}:active { transform: scale(.94); }
        .${studyExploreIconButton}:hover { background: rgba(255,255,255,.18); }
        .${studyExploreShell} .${studySessionHint} { color: rgba(255,255,255,.72); }
        .${studyExploreLegend} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
            font-size: 12px;
            color: rgba(255,255,255,.75);
        }
        .${studyExploreLegendSwatch} {
            display: inline-block;
            flex: none;
            width: 10px;
            height: 10px;
            border-radius: 50%;
        }
        .${studyExploreField} {
            position: relative;
            min-height: 420px;
            overflow: hidden;
            border-radius: 18px;
            touch-action: none;
            background: linear-gradient(180deg, #0b1026 0%, #141b3a 55%, #1d2547 100%);
        }
        .${studyExploreFullscreen} .${studyExploreField} {
            flex: 1;
            min-height: 0;
        }
        .${studyExploreWorld} {
            position: absolute;
            left: 0;
            top: 0;
            will-change: transform;
            transition: transform 90ms ease;
        }
        .${studyExploreDot} {
            position: absolute;
            left: 0;
            top: 0;
            transform: translate(-50%, -50%);
            margin: 0;
            padding: 0;
            border: none;
            border-radius: 50%;
            cursor: pointer;
            touch-action: manipulation;
            transition: transform 120ms ease, box-shadow 120ms ease, filter 120ms ease;
        }
        .${studyExploreDotWord} {
            background: hsl(var(--explore-hue, 200), 70%, 62%);
            box-shadow: 0 0 10px hsla(var(--explore-hue, 200), 70%, 62%, .45);
        }
        .${studyExploreDotPhrase} {
            background: #fff;
            box-shadow: 0 0 10px rgba(255,255,255,.4);
        }
        .${studyExploreDot}:hover { filter: brightness(1.15); }
        .${studyExploreDot}:focus-visible {
            outline: 2px solid #fff;
            outline-offset: 3px;
        }
        .${studyExploreDotActive} {
            transform: translate(-50%, -50%) scale(1.12);
            box-shadow: 0 0 22px rgba(255,255,255,.65);
            filter: brightness(1.2);
        }
        .${studyExploreParticle} {
            position: absolute;
            transform: translate(-50%, -50%);
            pointer-events: none;
            white-space: nowrap;
            color: #fff;
            font-size: 11px;
            line-height: 1.2;
            text-shadow: 0 1px 4px rgba(0,0,0,.85);
            z-index: 1;
            animation: study-explore-particle-in 160ms ease;
            transition: opacity 120ms ease, left 120ms ease, top 120ms ease;
        }
        .${studyExploreParticleEmoji} { font-size: 16px; }
        .${studyExploreParticleMeaning} { color: rgba(255,255,255,.82); }
        .${studyExploreParticleText} { font-size: 12.5px; font-weight: 700; }
        @keyframes study-explore-particle-in {
            from { transform: translate(-50%, -50%) scale(.6); }
            to { transform: translate(-50%, -50%) scale(1); }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyExploreDot}, .${studyExploreIconButton} { transition: none; }
            .${studyExploreWorld} { transition: none; }
            .${studyExploreParticle} { animation: none; transition: none; }
        }
        button.${studyCuesRevealed}:hover { filter: brightness(1.12); }
        button.${studyCuesRevealed}:active { transform: scale(.97); }
        button.${studyCuesRevealed}:focus-visible {
            outline: 2px solid #b6f1d8;
            outline-offset: 4px;
            border-radius: 6px;
        }
        .${studyCuesMeaning} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 3px;
            width: min(100%, 620px);
            color: rgba(247,251,250,.86);
        }
        .${studyCuesMeaning} p {
            max-width: 100%;
            margin: 0;
            font-size: clamp(17px, 2.5vw, 22px);
            font-weight: 550;
            line-height: 1.5;
            overflow-wrap: anywhere;
        }
        .${studyCuesArrow} {
            color: #a9e3ce;
            font-size: 24px;
            line-height: 1;
            animation: study-cues-point 1.8s ease-in-out infinite;
        }
        .${studyCuesButton} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: min(100%, 250px);
            min-height: 58px;
            margin-top: auto;
            padding: 13px 28px;
            border: 1px solid rgba(255,255,255,.26);
            border-radius: 999px;
            background: #b6f1d8;
            color: #17362d;
            font: inherit;
            font-size: 19px;
            font-weight: 800;
            cursor: pointer;
            box-shadow: 0 8px 24px rgba(0,0,0,.2);
            transition: transform 160ms ease, filter 160ms ease;
        }
        .${studyCuesButton}:hover { filter: brightness(1.05); transform: translateY(-2px); }
        .${studyCuesButton}:active { transform: scale(.97); }
        .${studyCuesButton}:focus-visible {
            outline: 2px solid #fff;
            outline-offset: 3px;
        }
        .${studyCuesNotice}, .${studyCuesComplete} {
            display: flex;
            flex: 1;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 20px;
            min-height: 280px;
            color: rgba(247,251,250,.84);
            text-align: center;
            line-height: 1.55;
            overflow-wrap: anywhere;
        }
        .${studyCuesComplete} p { margin: 0; font-size: 25px; font-weight: 750; }
        @keyframes study-cues-enter {
            from { opacity: 0; transform: translateY(12px) scale(.98); }
            to { opacity: 1; transform: translateY(0) scale(1); }
        }
        @keyframes study-cues-reveal {
            0% { opacity: .35; transform: translateY(7px) scale(.9); }
            65% { opacity: 1; transform: translateY(-2px) scale(1.08); }
            100% { transform: translateY(0) scale(1); }
        }
        @keyframes study-cues-point {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-4px); }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyCuesSentence}, .${studyCuesRevealed}, .${studyCuesArrow} {
                animation: none;
            }
            .${studyCuesButton} { transition: none; }
        }
        .${studyVisualizeShell} {
            display: flex;
            flex-direction: column;
            gap: 14px;
            min-height: 420px;
            padding: 16px;
            overflow: hidden;
            border: 1px solid rgba(255,255,255,.1);
            border-radius: 26px;
            background: radial-gradient(circle at 50% 0%, #36566a 0, #182630 42%, #10191f 100%);
            color: #f7fbfa;
            box-shadow: 0 18px 46px rgba(8, 18, 24, .3);
        }
        .${studyVisualizeFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: 100dvh;
            min-height: 0;
            box-sizing: border-box;
            padding: max(14px, env(safe-area-inset-top)) max(14px, env(safe-area-inset-right)) max(14px, env(safe-area-inset-bottom)) max(14px, env(safe-area-inset-left));
            overflow: auto;
            border: 0;
            border-radius: 0;
        }
        .${studyVisualizeHeader} {
            display: flex;
            align-items: center;
            gap: 10px;
            min-height: 42px;
        }
        .${studyVisualizeTitle} {
            flex: 1;
            font-size: 17px;
            font-weight: 800;
            letter-spacing: .04em;
        }
        .${studyVisualizeProgress} {
            padding: 6px 11px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 999px;
            background: rgba(255,255,255,.08);
            color: rgba(255,255,255,.82);
            font-size: 13px;
            font-variant-numeric: tabular-nums;
        }
        .${studyVisualizeIconButton} {
            display: grid;
            place-items: center;
            min-width: 42px;
            min-height: 42px;
            padding: 0 10px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 15px;
            background: rgba(255,255,255,.1);
            color: #fff;
            font: inherit;
            font-size: 20px;
            cursor: pointer;
            transition: transform 140ms ease, background 140ms ease;
        }
        .${studyVisualizeIconButton}:hover { background: rgba(255,255,255,.18); }
        .${studyVisualizeIconButton}:active { transform: scale(.94); }
        .${studyVisualizeNotice}, .${studyVisualizeWelcome}, .${studyVisualizeComplete} {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 14px;
            min-height: 300px;
            padding: 24px;
            border: 1px solid rgba(255,255,255,.12);
            border-radius: 22px;
            background: rgba(255,255,255,.045);
            text-align: center;
        }
        .${studyVisualizeHint}, .${studyVisualizeCompleteTitle} {
            max-width: 560px;
            margin: 0;
            color: rgba(255,255,255,.86);
            font-size: clamp(18px, 2.8vw, 25px);
            line-height: 1.45;
        }
        .${studyVisualizePrimary} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-height: 48px;
            padding: 10px 22px;
            border: 1px solid rgba(240,250,247,.7);
            border-radius: 999px;
            background: linear-gradient(135deg, #d6efe5, #a9d8c8);
            color: #172b29;
            font: inherit;
            font-weight: 800;
            cursor: pointer;
            box-shadow: 0 8px 26px rgba(0,0,0,.2);
            transition: transform 160ms ease, filter 160ms ease;
        }
        .${studyVisualizePrimary}:hover { filter: brightness(1.06); transform: translateY(-1px); }
        .${studyVisualizePrimary}:active { transform: scale(.97); }
        .${studyVisualizeStage} {
            position: relative;
            isolation: isolate;
            flex: 1 1 auto;
            min-height: clamp(360px, 62vh, 720px);
            overflow: hidden;
            border: 1px solid rgba(255,255,255,.16);
            border-radius: 22px;
            background: radial-gradient(ellipse at 50% 35%, #4b6264, #1d2c31 60%, #11191f);
            box-shadow: inset 0 0 90px rgba(4,10,14,.32), 0 14px 36px rgba(0,0,0,.2);
        }
        .${studyVisualizeFullscreen} .${studyVisualizeStage} {
            min-height: 0;
        }
        .${studyVisualizeImageLayer} {
            position: absolute;
            z-index: -2;
            inset: -6%;
            pointer-events: none;
            animation-duration: 28s;
            animation-timing-function: cubic-bezier(.37, 0, .63, 1);
            animation-iteration-count: infinite;
        }
        .${studyVisualizeImageDriftX} { animation-name: study-visualize-image-drift-x; }
        .${studyVisualizeImageDriftY} { animation-name: study-visualize-image-drift-y; }
        .${studyVisualizeBackground} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            object-fit: cover;
            opacity: 0;
            animation: study-visualize-image-fade 1.4s ease both;
        }
        .${studyVisualizeBackgroundOutgoing} {
            animation: study-visualize-image-fade-out 1.4s ease both;
        }
        .${studyVisualizeVignette} {
            position: absolute;
            z-index: -1;
            inset: 0;
            background:
                linear-gradient(180deg, rgba(6,14,18,.24), rgba(6,14,18,.08) 36%, rgba(6,14,18,.37)),
                radial-gradient(ellipse at center, transparent 30%, rgba(4,10,13,.46) 100%);
            pointer-events: none;
        }
        .${studyVisualizeSceneLoading} {
            position: absolute;
            left: 50%;
            top: 50%;
            max-width: min(80%, 520px);
            padding: 10px 17px;
            border: 1px solid rgba(255,255,255,.16);
            border-radius: 999px;
            background: rgba(11,20,24,.32);
            color: rgba(255,255,255,.92);
            font-size: 15px;
            letter-spacing: .035em;
            text-align: center;
            text-shadow: 0 2px 12px rgba(0,0,0,.5);
            transform: translate(-50%, -50%);
            animation: study-visualize-breathe 2.6s ease-in-out infinite;
        }
        .${studyVisualizeChoice} {
            position: absolute;
            z-index: 1;
            width: min(22%, 230px);
            min-height: 46px;
            padding: 0;
            border: 0;
            background: transparent;
            color: inherit;
            font: inherit;
            font-size: clamp(14px, 2vw, 21px);
            font-weight: 750;
            line-height: 1.2;
            text-align: center;
            cursor: pointer;
            opacity: 1;
            transform: translate(-50%, -50%);
            animation: study-visualize-float 3.8s ease-in-out infinite;
            animation-delay: var(--float-delay);
        }
        .${studyVisualizeChoice}:hover:not(:disabled):not(.${studyVisualizeChoiceCorrect}) .${studyVisualizeChoiceText} {
            box-shadow: 0 12px 32px rgba(2,10,14,.46), 0 0 0 4px rgba(219,244,232,.25);
        }
        .${studyVisualizeChoiceText} {
            display: grid;
            min-height: 46px;
            padding: 10px 13px;
            place-items: center;
            border: 1px solid rgba(255,255,255,.72);
            border-radius: 999px;
            background: linear-gradient(145deg, rgba(255,255,255,.92), rgba(237,247,241,.82));
            color: #1b302e;
            text-wrap: balance;
            overflow-wrap: anywhere;
            box-shadow: 0 8px 26px rgba(2,10,14,.36), inset 0 1px 0 rgba(255,255,255,.9);
            backdrop-filter: blur(12px);
            opacity: 0;
            animation: study-visualize-choice-in 420ms ease both;
            animation-delay: var(--reveal-delay);
            transition: box-shadow 160ms ease;
        }
        .${studyVisualizeChoiceCorrect} .${studyVisualizeChoiceText} {
            border-color: #e8f4c7;
            background: linear-gradient(145deg, #fff9db, #e8f4c7);
            box-shadow: 0 12px 36px rgba(2,10,14,.5), 0 0 0 5px rgba(232,244,199,.28);
            transition: background 160ms ease, border-color 160ms ease, box-shadow 160ms ease;
        }
        .${studyVisualizeChoice}:focus-visible {
            outline: 3px solid #d5f3e5;
            outline-offset: 4px;
        }
        .${studyVisualizeChoice}:disabled { cursor: default; }
        .${studyVisualizeChoiceLeaving} {
            animation: study-visualize-leave 180ms ease-in forwards;
            animation-delay: 0ms;
        }
        .${studyVisualizeComplete} { min-height: 180px; }
        .${studyVisualizeCompleteTitle} { font-size: clamp(20px, 3vw, 28px); font-weight: 750; }
        .${studyVisualizeGallery} {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 12px;
        }
        .${studyVisualizeGalleryCard} {
            display: flex;
            min-width: 0;
            flex-direction: column;
            gap: 9px;
            padding: 9px;
            overflow: hidden;
            border: 1px solid rgba(255,255,255,.12);
            border-radius: 16px;
            background: rgba(255,255,255,.065);
            color: inherit;
            font: inherit;
            text-align: center;
            cursor: pointer;
            transition: transform 160ms ease, border-color 160ms ease, background 160ms ease;
        }
        .${studyVisualizeGalleryCard}:hover { transform: translateY(-2px); border-color: rgba(255,255,255,.36); background: rgba(255,255,255,.11); }
        .${studyVisualizeGalleryCard}:focus-visible { outline: 3px solid #d5f3e5; outline-offset: 3px; }
        .${studyVisualizeGalleryImage}, .${studyVisualizeGalleryPlaceholder} {
            display: grid;
            width: 100%;
            height: clamp(90px, 17vw, 180px);
            place-items: center;
            border-radius: 11px;
            background: linear-gradient(145deg, rgba(185,219,207,.24), rgba(48,77,79,.6));
            color: rgba(255,255,255,.72);
            font-size: 28px;
            object-fit: cover;
        }
        .${studyVisualizeGalleryWord} {
            min-width: 0;
            padding: 0 3px 2px;
            color: #fff;
            font-size: clamp(13px, 1.7vw, 17px);
            font-weight: 700;
            line-height: 1.3;
            overflow-wrap: anywhere;
            text-align: center;
        }
        @keyframes study-visualize-image-fade {
            from { opacity: 0; }
            to { opacity: 1; transform: scale(1); }
        }
        @keyframes study-visualize-image-fade-out {
            from { opacity: 1; }
            to { opacity: 0; }
        }
        @keyframes study-visualize-image-drift-x {
            0%, 100% { transform: translateX(-2.2%) scale(1.08); }
            50% { transform: translateX(2.2%) scale(1.08); }
        }
        @keyframes study-visualize-image-drift-y {
            0%, 100% { transform: translateY(2.2%) scale(1.08); }
            50% { transform: translateY(-2.2%) scale(1.08); }
        }
        @keyframes study-visualize-float {
            0%, 100% { transform: translate(-50%, -50%) rotate(-2deg) translateY(0); }
            50% { transform: translate(-50%, -50%) rotate(2deg) translateY(-7px); }
        }
        @keyframes study-visualize-choice-in {
            from { opacity: 0; }
            to { opacity: 1; }
        }
        @keyframes study-visualize-leave {
            to { opacity: 0; transform: translate(-50%, -50%) scale(.82) rotate(-5deg); }
        }
        @keyframes study-visualize-breathe {
            0%, 100% { opacity: .76; }
            50% { opacity: 1; }
        }
        @media (max-width: 560px) {
            .${studyVisualizeShell} { min-height: 360px; padding: 11px; border-radius: 20px; }
            .${studyVisualizeStage} { min-height: 58vh; border-radius: 17px; }
            .${studyVisualizeChoice} { width: 23%; min-height: 42px; font-size: clamp(12px, 3vw, 16px); }
            .${studyVisualizeChoiceText} { min-height: 42px; padding: 8px 6px; }
            .${studyVisualizeGallery} { gap: 7px; }
            .${studyVisualizeGalleryCard} { gap: 7px; padding: 6px; border-radius: 12px; }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyVisualizeImageLayer} { animation: none; }
            .${studyVisualizeBackground}, .${studyVisualizeChoice}, .${studyVisualizeChoiceText}, .${studyVisualizeSceneLoading} { animation-duration: .01ms; animation-iteration-count: 1; }
            .${studyVisualizeChoiceLeaving} { opacity: 0; }
        }
        .${studyIdentifyShell} {
            display: flex;
            flex-direction: column;
            gap: 12px;
            min-height: 360px;
            padding: 16px;
            overflow: hidden;
            border: 1px solid rgba(255,255,255,.1);
            border-radius: 26px;
            background: radial-gradient(circle at 50% 0%, #425d58 0, #1d2c2d 45%, #10191f 100%);
            color: #f7fbfa;
            box-shadow: 0 18px 46px rgba(8, 18, 24, .3);
        }
        .${studyIdentifyFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: 100dvh;
            min-height: 0;
            box-sizing: border-box;
            padding: 14px max(14px, env(safe-area-inset-right)) max(14px, env(safe-area-inset-bottom)) max(14px, env(safe-area-inset-left));
            overflow: auto;
            border-radius: 0;
        }
        .${studyIdentifyHeader} {
            display: flex;
            align-items: center;
            gap: 10px;
            min-height: 42px;
        }
        .${studyIdentifyTitle} { flex: 1; font-size: 17px; font-weight: 800; letter-spacing: .04em; }
        .${studyIdentifyIconButton} {
            display: grid;
            place-items: center;
            min-width: 40px;
            min-height: 40px;
            padding: 0 10px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 14px;
            background: rgba(255,255,255,.1);
            color: #fff;
            font: inherit;
            font-size: 20px;
            cursor: pointer;
            transition: transform 140ms ease, background 140ms ease;
        }
        .${studyIdentifyIconButton}:active { transform: scale(.94); }
        .${studyIdentifyIconButton}:hover { background: rgba(255,255,255,.18); }
        .${studyIdentifyIconButton}:focus-visible { outline: 2px solid #e5ffe9; outline-offset: 2px; }
        .${studyIdentifyProgress} {
            padding: 6px 11px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 999px;
            background: rgba(255,255,255,.08);
            color: rgba(255,255,255,.82);
            font-size: 13px;
            font-variant-numeric: tabular-nums;
        }
        .${studyIdentifyHint} {
            max-width: 700px;
            margin: 0 auto;
            color: rgba(255,255,255,.86);
            font-size: clamp(16px, 2.4vw, 21px);
            line-height: 1.45;
            text-align: center;
        }
        .${studyIdentifyNotice} {
            display: grid;
            min-height: 220px;
            padding: 24px;
            place-items: center;
            border: 1px solid rgba(255,255,255,.12);
            border-radius: 22px;
            background: rgba(255,255,255,.045);
            text-align: center;
        }
        .${studyIdentifyStage} {
            max-height: min(64vh, 760px);
            overflow: auto;
            border: 1px solid rgba(255,255,255,.13);
            border-radius: 22px;
            background: radial-gradient(ellipse at 50% 0%, rgba(196,225,199,.13), rgba(11,20,24,.25) 70%);
            box-shadow: inset 0 0 70px rgba(4,10,14,.25);
            scroll-behavior: smooth;
            scrollbar-color: rgba(220,240,226,.36) transparent;
        }
        .${studyIdentifyCanvas} { position: relative; width: min(100%, 760px); margin: 0 auto; }
        .${studyIdentifyCoin} {
            position: absolute;
            z-index: 1;
            width: clamp(100px, 23vw, 148px);
            aspect-ratio: 1;
            padding: 0;
            border: 0;
            background: transparent;
            color: inherit;
            cursor: pointer;
            perspective: 900px;
            transform: translateX(-50%);
            touch-action: manipulation;
        }
        .${studyIdentifyCoin}:focus-visible { outline: 3px solid #e5ffe9; outline-offset: 6px; border-radius: 50%; }
        .${studyIdentifyCoin}:active { filter: brightness(1.12); }
        .${studyIdentifyCoinInner} {
            position: absolute;
            inset: 0;
            display: block;
            border-radius: 50%;
            transform-style: preserve-3d;
            transition: transform 720ms cubic-bezier(.2,.72,.26,1.12);
        }
        .${studyIdentifyFlipped} .${studyIdentifyCoinInner} { transform: rotateY(180deg); }
        .${studyIdentifyCoinFace} {
            position: absolute;
            inset: 0;
            display: grid;
            overflow: hidden;
            place-items: center;
            border: 5px solid #e5c779;
            border-radius: 50%;
            backface-visibility: hidden;
            box-shadow: inset 0 0 0 2px rgba(77,54,23,.55), 0 9px 22px rgba(0,0,0,.35);
        }
        .${studyIdentifyCoinPhoto} {
            background: radial-gradient(circle at 32% 24%, #f6e8b6, #bd9650 52%, #604624 100%);
        }
        .${studyIdentifyCoinImage} { width: 100%; height: 100%; object-fit: cover; }
        .${studyIdentifyCoinEmojis} {
            position: absolute;
            inset: 0;
            margin: 0;
            padding: 0;
            overflow: hidden;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            background: none;
            color: #fff;
            font-size: clamp(16px, 4vw, 22px);
            line-height: 1.2;
            text-shadow: 0 1px 3px rgba(0, 0, 0, .55);
            pointer-events: none;
            backface-visibility: hidden;
            -webkit-backface-visibility: hidden;
            transform: translateZ(1px);
        }
        .${studyIdentifyCoinPlaceholder} {
            display: grid;
            width: 68%;
            height: 68%;
            place-items: center;
            border: 1px solid rgba(255,255,255,.45);
            border-radius: 50%;
            background: rgba(255,255,255,.16);
            color: rgba(255,255,255,.88);
            font-size: 34px;
        }
        .${studyIdentifyCoinWord} {
            padding: 15px;
            background: radial-gradient(circle at 30% 20%, #fff3cc, #d6ad61 54%, #89622c 100%);
            color: #302316;
            transform: rotateY(180deg);
        }
        .${studyIdentifyCoinWord} span {
            max-width: 100%;
            overflow-wrap: anywhere;
            font-size: clamp(15px, 2.4vw, 21px);
            font-weight: 800;
            line-height: 1.18;
            text-align: center;
            text-shadow: 0 1px rgba(255,255,255,.45);
        }
        .${studyIdentifyActive} { animation: study-identify-glow 1.45s ease-in-out infinite; }
        .${studyIdentifyFooter} { display: flex; justify-content: center; padding: 2px 0 4px; }
        .${studyIdentifyPrimary} {
            display: inline-flex;
            min-width: 180px;
            min-height: 50px;
            align-items: center;
            justify-content: center;
            padding: 10px 24px;
            border: 1px solid rgba(240,250,247,.7);
            border-radius: 999px;
            background: linear-gradient(135deg, #d6efe5, #a9d8c8);
            color: #172b29;
            font: inherit;
            font-weight: 800;
            cursor: pointer;
            box-shadow: 0 8px 26px rgba(0,0,0,.2);
            transition: transform 160ms ease, filter 160ms ease;
        }
        .${studyIdentifyPrimary}:hover { filter: brightness(1.06); transform: translateY(-1px); }
        .${studyIdentifyPrimary}:active { transform: scale(.97); }
        @keyframes study-identify-glow {
            0%, 100% { filter: drop-shadow(0 0 9px rgba(255,228,127,.56)); transform: translateX(-50%) scale(1); }
            50% { filter: drop-shadow(0 0 24px rgba(255,228,127,.98)); transform: translateX(-50%) scale(1.055); }
        }
        @media (max-width: 560px) {
            .${studyIdentifyShell} { min-height: 320px; padding: 10px; border-radius: 20px; }
            .${studyIdentifyStage} { max-height: 58vh; border-radius: 17px; }
            .${studyIdentifyCoin} { width: clamp(88px, 29vw, 126px); }
        }
        .${studyIdentifyFullscreen} .${studyIdentifyStage} {
            flex: 1;
            min-height: 0;
            max-height: none;
            width: 100%;
        }
        .${studyIdentifyFullscreen} .${studyIdentifyCanvas} {
            width: 100%;
            height: auto;
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(min(100%, 160px), 1fr));
            justify-items: center;
            align-content: start;
            gap: clamp(64px, 7vh, 88px) clamp(28px, 3.6vw, 56px);
            padding: clamp(16px, 2.6vw, 40px);
            box-sizing: border-box;
        }
        .${studyIdentifyFullscreen} .${studyIdentifyCoin} {
            position: relative;
            left: auto !important;
            top: auto !important;
            transform: translate(var(--identify-shift-x, 0px), var(--identify-shift-y, 0px));
            /* width: clamp(120px, 16vw, 200px); */
        }
        .${studyIdentifyFullscreen} .${studyIdentifyActive} {
            animation-name: study-identify-glow-fullscreen;
        }
        @keyframes study-identify-glow-fullscreen {
            0%, 100% { filter: drop-shadow(0 0 9px rgba(255,228,127,.56)); transform: translate(var(--identify-shift-x, 0px), var(--identify-shift-y, 0px)) scale(1); }
            50% { filter: drop-shadow(0 0 24px rgba(255,228,127,.98)); transform: translate(var(--identify-shift-x, 0px), var(--identify-shift-y, 0px)) scale(1.055); }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyIdentifyCoinInner} { transition-duration: .01ms; }
            .${studyIdentifyActive} { animation: none; filter: drop-shadow(0 0 14px rgba(255,228,127,.8)); }
            .${studyIdentifyPrimary} { transition: none; }
        }
        .${studyWriteCorrect} {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            align-self: flex-start;
            border-radius: 999px;
            padding: 6px 12px;
            font-size: 14px;
            font-weight: 700;
            background: color-mix(in srgb, #2e7d32 16%, var(--md-sys-color-surface));
            color: #1b5e20;
        }
        .${studyWriteFeedback} {
            margin: 0;
            font-size: 13px;
            line-height: 1.45;
            color: var(--md-sys-color-on-surface-variant);
            padding: 8px 10px;
            border-radius: 12px;
            background: color-mix(in srgb, var(--md-sys-color-tertiary) 10%, var(--md-sys-color-surface));
            border: 1px solid color-mix(in srgb, var(--md-sys-color-tertiary) 28%, var(--md-sys-color-outline));
        }
        .${studyWriteChecking} {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyWriteChecking} .${materialSymbols} { animation: spin 1.2s linear infinite; }
        .${studyWriteCorrect} .${materialSymbols} {
            font-size: 18px;
            color: #2e7d32;
        }
        .${studyPlayBlock} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 12px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studyPlayDescription} {
            margin: 0;
            font-size: 14px;
            line-height: 1.45;
            font-style: italic;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyPlayLine} {
            display: flex;
            flex-direction: column;
            gap: 4px;
            padding: 10px 12px;
            border-radius: 14px;
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 55%, transparent);
        }
        .${studyPlayLineYou} {
            background: color-mix(in srgb, var(--md-sys-color-primary) 12%, var(--md-sys-color-surface));
        }
        .${studyPlayLineOther} {
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 70%, transparent);
        }
        .${studyPlaySpeaker} {
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.02em;
            text-transform: uppercase;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyPlayLine} p {
            margin: 0;
            font-size: 15px;
            line-height: 1.45;
        }
        .${studyPlayStatus} {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyPlayStatus} .${materialSymbols} { animation: spin 1.2s linear infinite; }
        .${studyTalkBlock} {
            display: flex;
            flex-direction: column;
            gap: 12px;
            padding: 14px;
            border-radius: 20px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studyTalkFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: 100dvh;
            min-height: 0;
            box-sizing: border-box;
            padding: max(14px, env(safe-area-inset-top)) max(14px, env(safe-area-inset-right)) max(14px, env(safe-area-inset-bottom)) max(14px, env(safe-area-inset-left));
            overflow: hidden;
            border: 0;
            border-radius: 0;
            background: radial-gradient(circle at 50% 0%, #36566a 0, #182630 42%, #10191f 100%);
            color: #f7fbfa;
        }
        .${studyTalkHeader} {
            display: flex;
            align-items: center;
            justify-content: flex-end;
            gap: 12px;
        }
        .${studyTalkIconButton} {
            display: grid;
            place-items: center;
            min-width: 42px;
            min-height: 42px;
            padding: 0 10px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 15px;
            background: rgba(255,255,255,.1);
            color: #fff;
            font: inherit;
            font-size: 20px;
            cursor: pointer;
            transition: transform 140ms ease, background 140ms ease;
        }
        .${studyTalkIconButton}:hover { background: rgba(255,255,255,.18); }
        .${studyTalkIconButton}:active { transform: scale(.94); }
        .${studyTalkTitle} { margin: 0; font-size: 18px; flex-grow: 1; }
        .${studyTalkProgress} {
            margin: 0;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyTalkStage} {
            position: relative;
            isolation: isolate;
            display: flex;
            align-items: flex-end;
            justify-content: center;
            width: 100%;
            flex: 0 0 auto;
            aspect-ratio: 16 / 9;
            min-height: 260px;
            max-height: 540px;
            overflow: hidden;
            border-radius: 18px;
            background: linear-gradient(135deg, #81765e, #27384a);
        }
        .${studyTalkFullscreen} .${studyTalkStage} {
            flex: 1 1 auto;
            min-height: 0;
            max-height: none;
            aspect-ratio: auto;
        }
        .${studyTalkBackground}, .${studyTalkVignette} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
        }
        .${studyTalkBackground} { z-index: -2; object-fit: cover; opacity: 0; }
        .${studyTalkBackgroundVisible} { animation: study-talk-background-enter 500ms ease-out both; }
        @keyframes study-talk-background-enter {
            from { opacity: 0; }
            to { opacity: 1; }
        }
        .${studyTalkVignette} {
            z-index: -1;
            background: linear-gradient(180deg, #00000018 20%, #00000012 52%, #00000088 100%);
        }
        .${studyTalkCharacterButton} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            padding: 0;
            border: 0;
            background: transparent;
            pointer-events: none;
        }
        .${studyTalkCharacterButton}:focus-visible {
            outline: 3px solid #fff;
            outline-offset: -5px;
        }
        .${studyTalkHud} {
            position: absolute;
            right: 0;
            bottom: 0;
            left: 0;
            z-index: 2;
            display: flex;
            flex-direction: column;
            gap: 8px;
            box-sizing: border-box;
            width: 100%;
            padding: 42px clamp(12px, 3vw, 28px) clamp(12px, 2vw, 20px);
            color: #fff;
            pointer-events: none;
            background: linear-gradient(180deg, transparent, rgba(9, 14, 18, .78) 28%, rgba(9, 14, 18, .94));
        }
        .${studyTalkHud} > * { pointer-events: auto; }
        .${studyTalkHud} .${studyTalkIntent},
        .${studyTalkHud} .${studyTalkAnswer} {
            color: #17212a;
            background: rgba(255, 255, 255, .9);
        }
        .${studyTalkCharacter} {
            position: absolute;
            bottom: -100%;
            left: 50%;
            max-width: none;
            max-height: none;
            width: auto;
            height: 200%;
            object-fit: contain;
            object-position: bottom center;
            transform: translateX(-50%);
            filter: drop-shadow(0 8px 18px #00000066);
            pointer-events: auto;
            cursor: pointer;
            opacity: 0;
        }
        .${studyTalkCharacterVisible} {
            opacity: 1;
        }
        .${studyTalkCharacterEntering} {
            animation: study-talk-character-enter 650ms cubic-bezier(.2, .75, .25, 1) both;
        }
        .${studyTalkCharacterTapped} {
            animation: study-talk-character-tap 380ms ease-out;
        }
        @keyframes study-talk-character-enter {
            from { opacity: 0; transform: translate(-50%, 28px) scale(.98); }
            to { opacity: 1; transform: translate(-50%, 0) scale(1); }
        }
        @keyframes study-talk-character-tap {
            0%, 100% { transform: none; }
            42% { transform: translateY(-7px) scale(1.035); }
        }
        .${studyTalkIntent}, .${studyTalkAnswer} {
            padding: 14px 16px;
            border-radius: 24px;
            line-height: 1.5;
        }
        .${studyTalkIntent} {
            margin: 0;
            background: color-mix(in srgb, var(--md-sys-color-secondary) 12%, var(--md-sys-color-surface));
            font-size: 17px;
            font-style: italic;
        }
        .${studyTalkAnswer} {
            display: block;
            width: 100%;
            margin: 0;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-primary) 18%, transparent);
            font-size: 20px;
            font-weight: 700;
            font-family: inherit;
            text-align: left;
            color: var(--md-sys-color-on-surface);
            background: color-mix(in srgb, var(--md-sys-color-primary) 13%, var(--md-sys-color-surface));
            cursor: pointer;
            transition: transform 140ms ease;
        }
        .${studyTalkAnswer}:active { transform: scale(.99); }
        .${studyTalkActions} {
            display: flex;
            align-items: stretch;
            justify-content: flex-end;
            flex-wrap: nowrap;
            gap: 8px;
        }
        .${studyTalkActions} > button {
            display: flex;
            align-items: center;
            justify-content: center;
            flex: 1 1 0;
            width: auto;
            min-width: 0;
            box-sizing: border-box;
            text-align: center;
        }
        .${studyTalkActions} > button.${studyTalkActionsIconOnly} {
            flex: 0;
            padding: 0 4rem;
        }
        .${studyTalkStatus} {
            display: flex;
            flex-direction: column;
            align-items: stretch;
            gap: 8px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyTalkBuildHeader} {
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .${studyTalkStatus} .${studyTalkBuildHeader} .${materialSymbols} { animation: spin 1.2s linear infinite; }
        .${studyTalkBuildProgress} {
            display: flex;
            flex-direction: column;
            gap: 8px;
            width: 100%;
        }
        .${studyTalkProgressBar} {
            width: 100%;
            height: 9px;
            overflow: hidden;
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 16%, var(--md-sys-color-surface-variant));
        }
        .${studyTalkProgressFill} {
            height: 100%;
            border-radius: inherit;
            background: var(--md-sys-color-primary);
            transition: width 240ms ease;
        }
        .${studyTalkProgressBreakdown} {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
            gap: 4px 12px;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            line-height: 1.4;
            overflow-wrap: anywhere;
        }
        .${studyTalkPreparationSteps} {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(min(100%, 260px), 1fr));
            gap: 6px;
            width: 100%;
        }
        .${studyTalkPreparationStep} {
            display: flex;
            align-items: center;
            gap: 8px;
            min-width: 0;
            padding: 8px 10px;
            border: 1px solid var(--md-sys-color-outline-variant);
            border-radius: 10px;
            font-size: 13px;
        }
        .${studyTalkPreparationStep} > span:nth-child(2) { flex: 1; overflow-wrap: anywhere; }
        .${studyTalkPreparationStepStatus} { font-size: 11px; white-space: nowrap; }
        .${studyTalkPreparationComplete} { color: var(--md-sys-color-primary); }
        .${studyTalkPreparationRunning} { color: var(--md-sys-color-secondary); }
        .${studyTalkPreparationRunning} .${materialSymbols} { animation: spin 1.2s linear infinite; }
        .${studyTalkPreparationFailed} { color: var(--md-sys-color-error); }
        .${studyTalkPreparationUpcoming} { color: var(--md-sys-color-on-surface-variant); }
        .${studyTalkJournal} {
            display: flex;
            flex-direction: column;
            gap: 6px;
            width: 100%;
            padding-top: 8px;
            border-top: 1px solid var(--md-sys-color-outline-variant);
        }
        .${studyTalkJournalTitle} { margin: 0; font-weight: 700; }
        .${studyTalkJournalEmpty} { margin: 0; font-size: 12px; color: var(--md-sys-color-on-surface-variant); }
        .${studyTalkJournalEntries} {
            display: flex;
            flex-direction: column;
            gap: 6px;
            max-height: 360px;
            overflow-y: auto;
            padding-right: 4px;
        }
        .${studyTalkJournalEntry} {
            display: flex;
            flex-direction: column;
            gap: 3px;
            padding: 8px 10px;
            border-radius: 9px;
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 55%, transparent);
            font-size: 12px;
            overflow-wrap: anywhere;
        }
        .${studyTalkJournalEntryHeading}, .${studyTalkJournalMetadata} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 4px 10px;
        }
        .${studyTalkJournalEntryHeading} { justify-content: space-between; font-weight: 600; }
        .${studyTalkJournalOutcome} { color: var(--md-sys-color-primary); }
        .${studyTalkJournalMetadata}, .${studyTalkJournalDetail} { color: var(--md-sys-color-on-surface-variant); }
        .${studyTalkJournalDetail} { margin: 0; line-height: 1.4; }
        @media (prefers-reduced-motion: reduce) {
            .${studyTalkProgressFill} { transition: none; }
            .${studyTalkBackgroundVisible} { animation: none; opacity: 1; }
            .${studyTalkCharacterVisible}, .${studyTalkCharacterEntering}, .${studyTalkCharacterTapped} {
                animation: none;
                opacity: 1;
            }
            .${studyTalkRecapSparkles} { display: none; }
            .${studyTalkRecapSparkle}, .${studyTalkRecapBadge}, .${studyTalkRecapLine} { animation: none; }
            .${studyTalkRecapLine} { opacity: 1; transform: none; }
        }
        .${studyTalkComplete} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 12px;
            padding: 28px 16px;
            text-align: center;
        }
        .${studyTalkRecap} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 18px;
            width: 100%;
            min-width: 0;
        }
        .${studyTalkFullscreen} .${studyTalkRecap} {
            flex: 1 1 0;
            min-height: 0;
            overflow-y: auto;
            overscroll-behavior: contain;
            scrollbar-gutter: stable;
        }
        .${studyTalkRecapHero} {
            position: relative;
            isolation: isolate;
            justify-content: center;
            box-sizing: border-box;
            width: 100%;
            min-height: 164px;
            overflow: hidden;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-primary) 24%, transparent);
            border-radius: 24px;
            color: #f7fbfa;
            background: radial-gradient(circle at 50% 0%, #587f79 0, #263d4c 58%, #1b2936 100%);
            box-shadow: 0 16px 38px rgba(8, 18, 24, .18);
        }
        .${studyTalkRecapSparkles} {
            position: absolute;
            inset: 50% auto auto 50%;
            z-index: -1;
            width: 1px;
            height: 1px;
            pointer-events: none;
        }
        .${studyTalkRecapSparkle} {
            position: absolute;
            top: 0;
            left: 0;
            color: #ffe69b;
            font-size: 20px;
            text-shadow: 0 0 18px rgba(255, 230, 155, .85);
            animation: study-talk-recap-sparkle 880ms cubic-bezier(.15, .65, .25, 1) both;
            animation-delay: var(--sparkle-delay, 0ms);
        }
        @keyframes study-talk-recap-sparkle {
            0% { opacity: 0; transform: translate(0, 0) scale(.2) rotate(0); }
            24% { opacity: 1; }
            100% { opacity: 0; transform: translate(var(--sparkle-x), var(--sparkle-y)) scale(1) rotate(95deg); }
        }
        .${studyTalkRecapBadge} {
            display: grid;
            place-items: center;
            width: 58px;
            height: 58px;
            border: 1px solid rgba(255, 255, 255, .26);
            border-radius: 20px;
            color: #fff1bd;
            background: rgba(255, 255, 255, .13);
            box-shadow: 0 8px 26px rgba(0, 0, 0, .18);
            animation: study-talk-recap-bounce 720ms cubic-bezier(.2, .8, .25, 1.15) both;
        }
        .${studyTalkRecapBadge} .${materialSymbols} { font-size: 30px; }
        @keyframes study-talk-recap-bounce {
            from { opacity: 0; transform: translateY(12px) scale(.72); }
            to { opacity: 1; transform: translateY(0) scale(1); }
        }
        .${studyTalkRecapTitle} {
            margin: 0;
            font-size: clamp(22px, 4vw, 32px);
            font-weight: 750;
            letter-spacing: -.02em;
        }
        .${studyTalkRecapScenes} {
            display: flex;
            flex-direction: column;
            gap: 18px;
            width: min(100%, 900px);
            margin: 0 auto;
        }
        .${studyTalkRecapScene} {
            position: relative;
            isolation: isolate;
            overflow: hidden;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline-variant) 72%, transparent);
            border-radius: 20px;
            background: color-mix(in srgb, var(--md-sys-color-surface) 94%, var(--md-sys-color-primary));
            box-shadow: 0 8px 24px rgba(10, 22, 30, .1);
        }
        .${studyTalkRecapBackdrop} {
            position: absolute;
            inset: 0 0 auto;
            z-index: -1;
            height: 100%;
            overflow: hidden;
            background: linear-gradient(135deg, #567e78, #27384a);
        }
        .${studyTalkRecapBackdrop}::after {
            position: absolute;
            inset: 0;
            content: "";
            background: linear-gradient(180deg, rgba(10, 18, 24, .14), rgba(10, 18, 24, .64));
        }
        .${studyTalkRecapBackdropImage} {
            width: 100%;
            height: 100%;
            object-fit: cover;
            opacity: .8;
        }
        .${studyTalkRecapSceneHeading} {
            position: relative;
            display: flex;
            align-items: baseline;
            justify-content: space-between;
            gap: 10px;
            min-height: 72px;
            box-sizing: border-box;
            padding: 20px 18px 12px;
            color: #fff;
        }
        .${studyTalkRecapSceneTitle} {
            margin: 0;
            font-size: 18px;
            font-weight: 700;
            text-shadow: 0 1px 5px rgba(0, 0, 0, .5);
        }
        .${studyTalkRecapSceneProgress} {
            flex: 0 0 auto;
            font-size: 12px;
            color: rgba(255, 255, 255, .84);
            text-shadow: 0 1px 5px rgba(0, 0, 0, .6);
        }
        .${studyTalkRecapLines} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 12px 16px 18px;
        }
        .${studyTalkRecapLine} {
            display: flex;
            align-items: flex-end;
            gap: 9px;
            width: 100%;
            max-width: 760px;
            animation: study-talk-recap-line-enter 420ms ease-out both;
            animation-delay: var(--reveal-delay, 0ms);
        }
        .${studyTalkRecapLineYou} { justify-content: flex-end; align-self: flex-end; }
        @keyframes study-talk-recap-line-enter {
            from { opacity: 0; transform: translateY(10px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .${studyTalkRecapAvatar} {
            flex: 0 0 auto;
            width: 48px;
            height: 48px;
            border: 2px solid rgba(255, 255, 255, .9);
            border-radius: 50%;
            object-fit: cover;
            box-shadow: 0 2px 8px rgba(0, 0, 0, .16);
        }
        .${studyTalkRecapBubble} {
            display: flex;
            align-items: center;
            gap: 10px;
            width: min(82%, 620px);
            min-width: 0;
            box-sizing: border-box;
            padding: 11px 14px;
            border: 1px solid rgba(23, 33, 42, .1);
            border-radius: 18px 18px 18px 5px;
            color: #17212a;
            background: rgba(255, 255, 255, .96);
            box-shadow: 0 3px 12px rgba(10, 22, 30, .12);
            text-align: left;
        }
        .${studyTalkRecapLineYou} .${studyTalkRecapBubble} {
            border-color: rgba(66, 104, 119, .18);
            border-radius: 18px 18px 5px 18px;
            background: #d9edf0;
        }
        .${studyTalkRecapBubbleButton} {
            margin: 0;
            font: inherit;
            cursor: pointer;
            transition: transform 140ms ease, box-shadow 140ms ease;
        }
        .${studyTalkRecapBubbleButton}:hover { box-shadow: 0 6px 16px rgba(10, 22, 30, .18); }
        .${studyTalkRecapBubbleButton}:active { transform: scale(.99); }
        .${studyTalkRecapBubbleButton}:focus-visible { outline: 3px solid var(--md-sys-color-primary); outline-offset: 3px; }
        .${studyTalkRecapBubbleContent} { flex: 1 1 auto; min-width: 0; }
        .${studyTalkRecapSpeaker} {
            display: block;
            margin-bottom: 3px;
            color: #53636d;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: .035em;
            text-transform: uppercase;
        }
        .${studyTalkRecapText} {
            margin: 0;
            line-height: 1.48;
            overflow-wrap: anywhere;
        }
        .${studyTalkRecapBubble} > .${materialSymbols} {
            flex: 0 0 auto;
            color: #577581;
            font-size: 19px;
        }
        .${studyTalkRecapRestart} { align-self: center; margin: 4px 0 12px; }
        .${studyTalkFullscreen} .${studyTalkRecapScene} {
            border-color: rgba(255, 255, 255, .16);
            background: rgba(255, 255, 255, .08);
        }
        .${studyComprehendShell} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 14px;
            border-radius: 20px;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 55%, transparent);
            background: linear-gradient(160deg, color-mix(in srgb, var(--md-sys-color-primary) 7%, var(--md-sys-color-surface)), var(--md-sys-color-surface));
            box-shadow: 0 12px 32px rgba(15, 23, 42, .10);
        }
        .${studyComprehendFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 1200;
            border-radius: 0;
            border: none;
            background: #0b1220;
            color: #f8fafc;
            padding: 12px 16px;
        }
        .${studyComprehendHeader} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: space-between;
            gap: 10px;
        }
        .${studyComprehendHeaderLeft} {
            display: flex;
            flex-direction: column;
            gap: 2px;
            min-width: 0;
        }
        .${studyComprehendTitle} {
            margin: 0;
            font-size: 17px;
            font-weight: 700;
            line-height: 1.25;
        }
        .${studyComprehendMeta} {
            margin: 0;
            font-size: 12px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyComprehendFullscreen} .${studyComprehendMeta} {
            color: rgba(226, 232, 240, .78);
        }
        .${studyComprehendSceneSteps} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            flex-wrap: wrap;
        }
        .${studyComprehendSceneStep} {
            display: inline-flex;
            align-items: center;
            gap: 5px;
            padding: 5px 11px;
            border-radius: 999px;
            font-size: 12px;
            font-weight: 600;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 60%, transparent);
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 55%, transparent);
            color: var(--md-sys-color-on-surface-variant);
            transition: transform .18s ease, background .18s ease, border-color .18s ease;
        }
        .${studyComprehendSceneStepActive} {
            background: var(--md-sys-color-primary);
            border-color: var(--md-sys-color-primary);
            color: var(--md-sys-color-on-primary);
            box-shadow: 0 4px 12px color-mix(in srgb, var(--md-sys-color-primary) 35%, transparent);
        }
        .${studyComprehendSceneStepDone} {
            border-color: #10b981;
            color: #059669;
            background: rgba(16, 185, 129, .12);
            cursor: pointer;
        }
        .${studyComprehendStage} {
            position: relative;
            width: 100%;
            min-height: 500px;
            height: min(68vh, 640px);
            border-radius: 16px;
            overflow: hidden;
            background: #0f172a;
            border: 1px solid rgba(148, 163, 184, .24);
            user-select: none;
        }
        .${studyComprehendFullscreen} .${studyComprehendStage} {
            flex: 1 1 auto;
            height: auto;
            min-height: 0;
        }
        .${studyComprehendCanvas} {
            display: block;
            width: 100%;
            height: 100%;
            outline: none;
            touch-action: none;
            cursor: pointer;
        }
        .${studyComprehendTasksPanel} {
            position: absolute;
            top: 12px;
            left: 12px;
            z-index: 4;
            width: min(268px, calc(100% - 24px));
            max-height: calc(100% - 110px);
            overflow-y: auto;
            padding: 11px 13px;
            border-radius: 14px;
            background: rgba(15, 23, 42, .80);
            backdrop-filter: blur(10px);
            border: 1px solid rgba(148, 163, 184, .28);
            color: #f8fafc;
            box-shadow: 0 8px 24px rgba(2, 6, 23, .38);
            pointer-events: auto;
        }
        .${studyComprehendTasksHeader} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 8px;
            margin-bottom: 8px;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: .03em;
            text-transform: uppercase;
            color: #cbd5e1;
        }
        .${studyComprehendTasksList} {
            display: flex;
            flex-direction: column;
            gap: 7px;
            margin: 0;
            padding: 0;
            list-style: none;
        }
        .${studyComprehendTaskItem} {
            display: flex;
            align-items: flex-start;
            gap: 8px;
            font-size: 13px;
            line-height: 1.38;
            color: #f1f5f9;
            padding: 6px 8px;
            border-radius: 10px;
            background: rgba(30, 41, 59, .55);
            transition: background .22s ease, transform .22s ease;
        }
        .${studyComprehendTaskItem} .${materialSymbols} {
            font-size: 18px;
            flex: 0 0 auto;
            color: #94a3b8;
            margin-top: 1px;
        }
        .${studyComprehendTaskDone} {
            background: rgba(16, 185, 129, .20);
            color: #d1fae5;
        }
        .${studyComprehendTaskDone} .${materialSymbols} {
            color: #34d399;
            animation: comprehendPop .32s cubic-bezier(.2, .9, .3, 1.2);
        }
        .${studyComprehendInventoryBar} {
            position: absolute;
            top: 12px;
            right: 12px;
            z-index: 4;
            max-width: min(300px, calc(100% - 24px));
            padding: 9px 11px;
            border-radius: 14px;
            background: rgba(15, 23, 42, .80);
            backdrop-filter: blur(10px);
            border: 1px solid rgba(148, 163, 184, .28);
            color: #f8fafc;
            box-shadow: 0 8px 24px rgba(2, 6, 23, .35);
            display: flex;
            flex-direction: column;
            gap: 6px;
        }
        .${studyComprehendInventoryItems} {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
        }
        .${studyComprehendInventoryChip} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 4px 9px 4px 5px;
            border-radius: 999px;
            border: 1px solid rgba(148, 163, 184, .35);
            background: rgba(30, 41, 59, .85);
            color: #f8fafc;
            font-size: 12px;
            font-weight: 600;
            cursor: pointer;
            transition: transform .15s ease, border-color .15s ease, background .15s ease;
        }
        .${studyComprehendInventoryChipSelected} {
            border-color: #38bdf8;
            background: rgba(14, 165, 233, .28);
            box-shadow: 0 0 0 2px rgba(56, 189, 248, .25);
        }
        .${studyComprehendInventoryThumb} {
            width: 24px;
            height: 24px;
            object-fit: contain;
            border-radius: 6px;
            background: rgba(255, 255, 255, .10);
        }
        .${studyComprehendInteractionStack} {
            position: absolute;
            left: 50%;
            bottom: 72px;
            transform: translateX(-50%);
            z-index: 6;
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 10px;
            width: max-content;
            max-width: calc(100% - 28px);
            pointer-events: none;
        }
        .${studyComprehendActionTray} {
            position: relative;
            min-width: min(320px, calc(100vw - 28px));
            max-width: min(520px, 100%);
            padding: 10px 14px;
            border-radius: 16px;
            background: rgba(15, 23, 42, .90);
            backdrop-filter: blur(12px);
            border: 1px solid rgba(148, 163, 184, .35);
            color: #f8fafc;
            box-shadow: 0 12px 28px rgba(2, 6, 23, .48);
            pointer-events: auto;
            animation: comprehendBubbleUp .2s ease-out;
        }
        .${studyComprehendActionHeader} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 10px;
            margin-bottom: 8px;
            font-size: 14px;
            font-weight: 700;
        }
        .${studyComprehendActionButtons} {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }
        .${studyComprehendActionBtn} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 7px 13px;
            border-radius: 999px;
            border: 1px solid rgba(148, 163, 184, .42);
            background: rgba(30, 41, 59, .92);
            color: #f8fafc;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
            transition: transform .14s ease, background .14s ease, border-color .14s ease;
        }
        .${studyComprehendActionBtn}:hover {
            background: rgba(51, 65, 85, .96);
            border-color: rgba(203, 213, 225, .65);
        }
        .${studyComprehendActionBtnPrimary} {
            border-color: rgba(56, 189, 248, .65);
            background: linear-gradient(135deg, #0284c7, #0369a1);
            color: #ffffff;
        }
        .${studyComprehendActionBtnPrimary}:hover {
            background: linear-gradient(135deg, #0ea5e9, #0284c7);
        }
        .${studyComprehendNextSceneWrap} {
            position: absolute;
            left: 50%;
            bottom: 16px;
            transform: translateX(-50%);
            z-index: 6;
            display: flex;
            justify-content: center;
            width: max-content;
            max-width: calc(100% - 24px);
            animation: comprehendSlideUp .28s cubic-bezier(.2, .9, .3, 1.15);
        }
        .${studyComprehendNextSceneBtn} {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 12px 22px;
            border-radius: 999px;
            border: 1px solid rgba(110, 231, 183, .7);
            background: linear-gradient(135deg, #059669, #0d9488);
            color: #ffffff;
            font-size: 15px;
            font-weight: 700;
            cursor: pointer;
            box-shadow: 0 10px 28px rgba(5, 150, 105, .48);
            transition: transform .16s ease, box-shadow .16s ease;
        }
        .${studyComprehendNextSceneBtn}:hover {
            transform: translateY(-2px);
            box-shadow: 0 14px 32px rgba(5, 150, 105, .6);
        }
        .${studyComprehendStatusCard} {
            display: flex;
            flex-direction: column;
            gap: 12px;
            padding: 22px 20px;
            border-radius: 16px;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 50%, transparent);
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 42%, var(--md-sys-color-surface));
        }
        .${studyComprehendSpinner} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            flex: 0 0 auto;
            animation: spin 8s linear infinite;
        }
        .${studyComprehendLoadingOverlay} {
            position: absolute;
            inset: 0;
            z-index: 8;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 12px;
            background: rgba(15, 23, 42, .88);
            color: #f8fafc;
            font-size: 14px;
            font-weight: 600;
        }
        .${studyComprehendLoadingOverlay} .${materialSymbols} {
            font-size: 32px;
            color: #38bdf8;
            animation: spin 8s linear infinite;
        }
        .${studyComprehendWebGpuSteps} {
            display: flex;
            flex-direction: column;
            gap: 8px;
            margin: 4px 0 0;
            padding-left: 18px;
            font-size: 13px;
            line-height: 1.5;
        }
        .${studyComprehendHintFooter} {
            margin: 0;
            font-size: 12px;
            color: var(--md-sys-color-on-surface-variant);
            line-height: 1.4;
        }
        .${studyComprehendToast} {
            position: relative;
            max-width: min(500px, 100%);
            padding: 9px 15px;
            border-radius: 14px;
            background: rgba(15, 23, 42, .92);
            backdrop-filter: blur(10px);
            border: 1px solid rgba(56, 189, 248, .52);
            color: #e0f2fe;
            font-size: 13px;
            font-weight: 600;
            line-height: 1.42;
            text-align: center;
            box-shadow: 0 10px 24px rgba(2, 6, 23, .45);
            pointer-events: auto;
            animation: comprehendBubbleUp .18s ease-out;
        }
        @keyframes comprehendPop {
            0% { transform: scale(.6); opacity: .4; }
            70% { transform: scale(1.22); }
            100% { transform: scale(1); opacity: 1; }
        }
        @keyframes comprehendSlideUp {
            0% { opacity: 0; transform: translate(-50%, 10px); }
            100% { opacity: 1; transform: translate(-50%, 0); }
        }
        @keyframes comprehendBubbleUp {
            0% { opacity: 0; transform: translateY(8px); }
            100% { opacity: 1; transform: translateY(0); }
        }
        @media (max-width: 640px) {
            .${studyComprehendStage} { min-height: 430px; height: 62vh; }
            .${studyComprehendTasksPanel} { width: min(210px, 56%); padding: 9px 10px; }
            .${studyComprehendInventoryBar} { max-width: 40%; padding: 7px 9px; }
        }
        @media (max-width: 560px) {
            .${studyTalkBlock} { padding: 10px; }
            .${studyTalkStage} { aspect-ratio: 4 / 3; min-height: 240px; }
            .${studyTalkCharacter} { height: 185%; }
            .${studyTalkRecapHero} { min-height: 142px; }
            .${studyTalkRecapLines} { gap: 8px; padding: 10px 10px 14px; }
            .${studyTalkRecapSceneHeading} { padding: 17px 12px 10px; }
            .${studyTalkRecapSceneTitle} { font-size: 16px; }
            .${studyTalkRecapAvatar} { width: 32px; height: 32px; }
            .${studyTalkRecapBubble} { width: min(86%, 620px); padding: 10px 11px; }
        }
        .${studySessionHint} {
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
            line-height: 1.4;
        }
        .${studySessionHintBold} {
            font-size: 16px;
            font-weight: 700;
        }
        .${studySessionError} {
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            gap: 10px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studySessionError} p {
            margin: 0;
            line-height: 1.45;
        }
        .${studySentenceBlock} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            padding: 12px;
            border-radius: 16px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 5%, var(--md-sys-color-surface));
        }
        .${studySentenceBlock} .${languageSentence} {
            margin-bottom: 0;
        }
        .${studySentenceImage} {
            display: block;
            width: 100%;
            border-radius: 14px;
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface-variant);
            aspect-ratio: 1 / 1;
            object-fit: cover;
        }
        .${studySentenceImagePlaceholder} {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
            width: 100%;
            max-width: 420px;
            min-height: 160px;
            border-radius: 14px;
            border: 1px dashed color-mix(in srgb, var(--md-sys-color-outline) 70%, transparent);
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 55%, transparent);
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
        }
        .${studySentenceImageStatus} {
            display: inline-flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studySentenceImageStatusBusy} .${materialSymbols} {
            animation: spin 1.2s linear infinite;
        }
        .${studyTokenPlain} {
            display: inline-flex;
            align-items: center;
            padding: 6px 2px;
            font-size: 18px;
            line-height: 1.3;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyTokenPending} {
            display: inline-flex;
            align-items: center;
            border: 1px dashed color-mix(in srgb, var(--md-sys-color-outline) 70%, transparent);
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 45%, transparent);
            color: var(--md-sys-color-on-surface-variant);
            border-radius: 10px;
            padding: 4px 8px;
            margin: 2px;
            font: inherit;
            font-size: 17px;
            line-height: 1.3;
            opacity: 0.78;
            cursor: default;
        }
        .${studySentenceError} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--md-sys-color-error, #b3261e);
        }
        .${studyPreparingMeanings} .${materialSymbols} { animation: spin 1.2s linear infinite; }
        .${studyPreparingMeanings} {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyBreakdownButton} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 7px;
            min-height: 40px;
            padding: 8px 13px;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-primary) 30%, var(--md-sys-color-outline));
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-primary) 9%, var(--md-sys-color-surface));
            color: var(--md-sys-color-primary);
            font: inherit;
            font-weight: 650;
            cursor: pointer;
        }
        .${studyBreakdownSheet} {
            display: flex;
            flex-direction: column;
            gap: 14px;
            width: 100%;
            max-width: 720px;
            margin: 0 auto;
        }
        .${studyBreakdownSteps} {
            display: flex;
            gap: 7px;
            overflow-x: auto;
            padding: 2px 0 6px;
        }
        .${studyBreakdownStep} {
            flex: 1 0 auto;
            padding: 7px 10px;
            border-radius: 999px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            text-align: center;
        }
        .${studyBreakdownStepActive} {
            background: var(--md-sys-color-primary);
            color: var(--md-sys-color-on-primary);
            font-weight: 700;
        }
        .${studyBreakdownSentence} {
            margin: 4px 0;
            font-size: clamp(20px, 5vw, 30px);
            font-weight: 650;
            line-height: 1.45;
            text-align: center;
        }
        .${studyBreakdownPrompt} {
            margin: 0;
            color: var(--md-sys-color-on-surface-variant);
            text-align: center;
        }
        .${studyBreakdownConversation} {
            display: flex;
            flex-direction: column;
            gap: 8px;
            width: 100%;
            max-height: 36vh;
            overflow-y: auto;
        }
        .${studyBreakdownConversationLine} {
            padding: 8px 11px;
            border-radius: 12px;
            background: var(--md-sys-color-surface-variant);
            cursor: pointer;
        }
        .${studyBreakdownConversationSpeaker} {
            margin: 0 0 2px;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            font-weight: 700;
        }
        .${studyBreakdownConversationText} {
            margin: 0;
            font-size: clamp(18px, 4vw, 23px);
            font-weight: 650;
            line-height: 1.35;
        }
        .${studyBreakdownConversationTranslation} {
            margin: 2px 0 0;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 12px;
            line-height: 1.35;
        }
        .${studyBreakdownListen} {
            margin: 4px 0 0;
            color: var(--md-sys-color-primary);
            font-size: 22px;
            font-weight: 750;
            line-height: 1.3;
        }
        .${studyBreakdownPhotos} {
            width: 100%;
            margin: 4px 0 8px;
            overflow-x: auto;
            scrollbar-width: none;
        }
        .${studyBreakdownPhotos}::-webkit-scrollbar {
            display: none;
        }
        .${studyBreakdownPhotoRow} {
            display: flex;
            align-items: center;
            justify-content: center;
            width: max-content;
            min-width: 100%;
            box-sizing: border-box;
            padding: 5px 12px;
        }
        .${studyBreakdownPhoto} {
            position: relative;
            width: 120px;
            height: 120px;
            flex: 0 0 72px;
            object-fit: cover;
            border: 3px solid var(--md-sys-color-surface);
            border-radius: 20px;
            box-shadow: 0 5px 13px rgba(0, 0, 0, .2);
        }
        .${studyBreakdownPhoto} + .${studyBreakdownPhoto} {
            margin-left: -16px;
        }
        .${studyBreakdownPhoto}:nth-of-type(4n + 1) { transform: rotate(-7deg); z-index: 1; }
        .${studyBreakdownPhoto}:nth-of-type(4n + 2) { transform: rotate(5deg); z-index: 2; }
        .${studyBreakdownPhoto}:nth-of-type(4n + 3) { transform: rotate(-3deg); z-index: 3; }
        .${studyBreakdownPhoto}:nth-of-type(4n) { transform: rotate(7deg); z-index: 4; }
        .${studyBreakdownChunk} {
            display: inline-flex;
            margin: 3px;
            padding: 7px 11px;
            border: 1px solid var(--md-sys-color-outline-variant);
            border-radius: 12px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            font: inherit;
            cursor: pointer;
        }
        .${studyBreakdownChunkActive} {
            border-color: var(--md-sys-color-primary);
            background: color-mix(in srgb, var(--md-sys-color-primary) 15%, var(--md-sys-color-surface));
            box-shadow: 0 0 0 2px color-mix(in srgb, var(--md-sys-color-primary) 24%, transparent);
        }
        .${studyBreakdownActions} {
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            gap: 9px;
        }
        .${studyBreakdownFooter} {
            display: flex;
            width: 100%;
            gap: 9px;
        }
        .${studyBreakdownFooter} .${studyBreakdownButton} {
            flex: 1 1 0;
            min-width: 0;
        }
        .${studyBreakdownMeaning} {
            margin: 2px 0 0;
            font-size: 18px;
            font-weight: 750;
            line-height: 1.45;
            text-align: center;
            color: var(--md-sys-color-on-surface);
        }
        .${studyBreakdownYourTurn} {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            margin: 4px 0 0;
            padding: 0;
            border: none;
            background: transparent;
            color: var(--md-sys-color-primary);
            font-size: 22px;
            font-weight: 750;
            line-height: 1.3;
            text-align: center;
            pointer-events: none;
            animation: study-breakdown-your-turn-pulse 1.7s ease-in-out infinite;
        }
        .${studyBreakdownYourTurn} .${materialSymbols} {
            font-size: 26px;
        }
        @keyframes study-breakdown-your-turn-pulse {
            0%, 100% { opacity: 0.48; transform: scale(0.97); }
            50% { opacity: 1; transform: scale(1.05); }
        }
        """.trimIndent() + """
        .study-adventure-shell {
            display: flex;
            flex-direction: column;
            gap: 16px;
            min-height: 420px;
            padding: 16px;
            overflow: hidden;
            border-radius: 24px;
            background: radial-gradient(circle at 50% 0%, #4f46e5 0, #18172d 48%, #10111b 100%);
            color: #fff;
            box-shadow: 0 16px 42px rgba(8, 8, 20, .28);
        }
        .study-adventure-shell.study-adventure-fullscreen {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: 100dvh;
            min-height: 0;
            box-sizing: border-box;
            padding: 14px max(14px, env(safe-area-inset-right)) max(14px, env(safe-area-inset-bottom)) max(14px, env(safe-area-inset-left));
            overflow: hidden;
            border-radius: 0;
        }
        .study-adventure-header {
            display: flex;
            align-items: center;
            gap: 10px;
            min-height: 42px;
        }
        .study-adventure-title {
            flex: 1;
            font-size: 17px;
            font-weight: 800;
            letter-spacing: .03em;
        }
        .study-adventure-icon-button {
            display: grid;
            place-items: center;
            min-width: 40px;
            min-height: 40px;
            padding: 0 10px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 14px;
            background: rgba(255,255,255,.1);
            color: #fff;
            font: inherit;
            font-size: 20px;
            cursor: pointer;
            transition: transform 140ms ease, background 140ms ease;
        }
        .study-adventure-icon-button:active { transform: scale(.94); }
        .study-adventure-icon-button:hover { background: rgba(255,255,255,.18); }
        .study-adventure-hint {
            margin: 0;
            color: rgba(255,255,255,.7);
            font-size: 13px;
            line-height: 1.5;
            text-align: center;
        }
        .study-adventure-empty {
            display: grid;
            flex: 1;
            place-items: center;
            color: rgba(255,255,255,.72);
        }
        .study-adventure-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(min(150px, 42vw), 1fr));
            gap: 12px;
            overflow: auto;
            padding: 2px 2px 8px;
        }
        .study-adventure-level {
            display: flex;
            position: relative;
            align-items: flex-start;
            justify-content: space-between;
            min-height: 128px;
            padding: 14px;
            overflow: hidden;
            border: 1px solid rgba(255,255,255,.24);
            border-radius: 20px;
            background-color: #363553;
            background-position: center;
            background-size: cover;
            color: #fff;
            text-align: left;
            cursor: pointer;
            box-shadow: 0 8px 24px rgba(0,0,0,.22);
            transition: transform 160ms ease, border-color 160ms ease, filter 160ms ease;
            animation: adventure-pop 280ms ease both;
        }
        .study-adventure-level:hover { transform: translateY(-3px); border-color: rgba(255,255,255,.62); }
        .study-adventure-locked { filter: grayscale(.7) brightness(.62); cursor: not-allowed; }
        .study-adventure-level-number {
            font-size: 18px;
            font-weight: 900;
            text-shadow: 0 2px 10px rgba(0,0,0,.8);
        }
        .study-adventure-level-status {
            display: grid;
            place-items: center;
            width: 34px;
            height: 34px;
            border-radius: 50%;
            background: rgba(8,8,20,.48);
            font-size: 19px;
            font-weight: 800;
            text-shadow: 0 1px 5px rgba(0,0,0,.8);
        }
        .study-adventure-card {
            display: flex;
            flex: 1;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 18px;
            min-height: 280px;
            padding: 24px;
            border: 1px solid rgba(255,255,255,.15);
            border-radius: 24px;
            background: rgba(255,255,255,.08);
            text-align: center;
            backdrop-filter: blur(12px);
            animation: adventure-slide-in 300ms ease both;
        }
        .study-adventure-prompt-sentence {
            display: block;
            width: 100%;
            max-width: 900px;
            margin: 0;
            padding: 0;
            border: 0;
            background: transparent;
            color: inherit;
            font: inherit;
            font-size: clamp(24px, 5vw, 46px);
            font-weight: 800;
            line-height: 1.25;
            text-align: center;
            cursor: pointer;
        }
        .study-adventure-prompt-sentence:disabled {
            opacity: .6;
            cursor: wait;
        }
        .study-adventure-prompt-sentence:focus-visible {
            outline: 2px solid rgba(255,255,255,.8);
            outline-offset: 8px;
            border-radius: 4px;
        }
        .study-adventure-translation {
            margin: -8px 0 0;
            color: rgba(255,255,255,.76);
            font-size: clamp(14px, 2.4vw, 20px);
            line-height: 1.4;
            animation: adventure-slide-in 350ms ease 2s backwards;
        }
        .study-adventure-review {
            flex: 1 1 0;
            justify-content: center;
            gap: 16px;
            min-height: 0;
            max-height: min(72vh, 720px);
            overflow: hidden;
        }
        .study-adventure-review:has(.study-adventure-flash-grid) {
            justify-content: flex-start;
        }
        .study-adventure-review-sentence {
            max-width: 900px;
            margin: 0;
            font-size: clamp(24px, 5vw, 46px);
            font-weight: 800;
            line-height: 1.35;
        }
        .study-adventure-review-word {
            display: inline;
            padding: 0 2px;
            border: 0;
            border-radius: 4px;
            background: transparent;
            color: inherit;
            font: inherit;
            cursor: pointer;
            text-decoration: underline dotted rgba(255,255,255,.45);
            text-underline-offset: 5px;
        }
        .study-adventure-review-word:hover { color: #c4b5fd; }
        .study-adventure-flash-grid {
            display: grid;
            flex: 1 1 0;
            grid-template-columns: repeat(auto-fill, minmax(min(150px, 40vw), 1fr));
            align-content: start;
            gap: 14px;
            width: 100%;
            max-width: 1100px;
            min-height: 0;
            margin: 0;
            padding: 8px;
            overflow-x: hidden;
            overflow-y: auto;
            overscroll-behavior: contain;
            -webkit-overflow-scrolling: touch;
        }
        .study-adventure-flash-item {
            min-width: 0;
            perspective: 1000px;
        }
        .study-adventure-flash-item:nth-child(4n + 2) { transform: translateY(12px) rotate(1deg); }
        .study-adventure-flash-item:nth-child(4n + 3) { transform: translateY(-4px) rotate(-.6deg); }
        .study-adventure-flash-item:nth-child(4n) { transform: translateY(8px) rotate(.6deg); }
        .study-adventure-flashcard {
            display: block;
            position: relative;
            width: 100%;
            height: clamp(120px, 16vw, 172px);
            padding: 0;
            border: 0;
            border-radius: 18px;
            background: transparent;
            color: inherit;
            font: inherit;
            text-align: center;
            cursor: pointer;
            transition: filter 150ms ease;
        }
        .study-adventure-flashcard:hover { filter: brightness(1.12); }
        .study-adventure-flashcard:focus-visible {
            outline: 2px solid rgba(255,255,255,.9);
            outline-offset: 4px;
        }
        .study-adventure-flash-inner {
            position: absolute;
            inset: 0;
            transform-style: preserve-3d;
            transition: transform 500ms cubic-bezier(.2,.7,.25,1);
        }
        .study-adventure-flash-flipped { transform: rotateY(180deg); }
        .study-adventure-flash-face {
            display: grid;
            position: absolute;
            inset: 0;
            place-items: center;
            overflow: hidden;
            padding: 16px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 18px;
            background: linear-gradient(145deg, #343357, #202039);
            box-shadow: 0 8px 20px rgba(0,0,0,.24);
            backface-visibility: hidden;
            -webkit-backface-visibility: hidden;
        }
        .study-adventure-flash-word {
            font-size: clamp(19px, 2.4vw, 28px);
            font-weight: 850;
            line-height: 1.2;
            overflow-wrap: anywhere;
        }
        .study-adventure-flash-meaning { transform: rotateY(180deg); background: #17172a; }
        .study-adventure-flash-image {
            position: absolute;
            z-index: 0;
            inset: 0;
            width: 100%;
            height: 100%;
            object-fit: cover;
            opacity: .5;
            pointer-events: none;
        }
        .study-adventure-flash-meaning-text {
            z-index: 1;
            font-size: clamp(16px, 2vw, 22px);
            font-weight: 800;
            line-height: 1.25;
            overflow-wrap: anywhere;
            text-shadow: 0 2px 8px rgba(0,0,0,.9), 0 0 18px rgba(0,0,0,.7);
        }
        .study-adventure-stage {
            margin: 0;
            color: #c4b5fd;
            font-size: 12px;
            font-weight: 800;
            letter-spacing: .12em;
            text-transform: uppercase;
        }
        .study-adventure-primary {
            min-height: 48px;
            padding: 0 24px;
            border: 0;
            border-radius: 16px;
            background: linear-gradient(135deg, #a78bfa, #6366f1);
            color: #fff;
            font: inherit;
            font-size: 16px;
            font-weight: 800;
            cursor: pointer;
            box-shadow: 0 8px 24px rgba(99,102,241,.34);
            transition: transform 150ms ease, filter 150ms ease;
        }
        .study-adventure-primary:hover { transform: translateY(-2px); filter: brightness(1.08); }
        .study-adventure-primary:disabled { opacity: .48; cursor: wait; transform: none; }
        .study-adventure-play {
            display: flex;
            position: relative;
            isolation: isolate;
            flex: 1;
            flex-direction: column;
            justify-content: space-between;
            gap: 24px;
            min-height: 360px;
            padding: clamp(16px, 4vw, 32px);
            overflow: hidden;
            border: 1px solid rgba(255,255,255,.15);
            border-radius: 24px;
            background-color: #17172a;
            color: #fff;
        }
        .study-adventure-backdrop {
            position: absolute;
            z-index: -1;
            inset: -24px;
            background-position: center;
            background-size: cover;
            background-repeat: no-repeat;
            filter: blur(6px) brightness(.45) saturate(1.1);
            transform: scale(1.06);
            pointer-events: none;
        }
        .study-adventure-top {
            display: flex;
            flex-direction: column;
            gap: 10px;
        }
        .study-adventure-progress-track,
        .study-adventure-timer {
            width: 100%;
            height: 9px;
            overflow: hidden;
            border-radius: 999px;
            background: rgba(255,255,255,.2);
        }
        .study-adventure-progress-fill {
            height: 100%;
            border-radius: inherit;
            background: linear-gradient(90deg, #34d399, #a3e635);
            transition: width 180ms ease;
        }
        .study-adventure-words {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: center;
            gap: clamp(8px, 2vw, 16px);
            margin: auto 0;
        }
        .study-adventure-word {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 8px;
            max-width: 100%;
            padding: 6px 6px 10px;
            border: 0;
            border-radius: 14px;
            background: transparent;
            color: #fff;
            font: inherit;
            cursor: pointer;
            transition: transform 120ms ease, color 120ms ease;
            animation: adventure-pop 250ms ease both;
        }
        .study-adventure-word:active { transform: scale(.92); }
        .study-adventure-word-correct {
            color: #bbf7d0;
            animation: adventure-correct-pop 360ms ease both;
        }
        .study-adventure-word-text {
            font-size: clamp(23px, 5vw, 42px);
            font-weight: 800;
            line-height: 1.2;
            overflow-wrap: anywhere;
            text-shadow: 0 2px 12px rgba(0,0,0,.48);
        }
        .study-adventure-health { display: flex; gap: 3px; }
        .study-adventure-health-segment {
            display: block;
            width: 13px;
            height: 5px;
            border-radius: 999px;
            background: rgba(255,255,255,.2);
        }
        .study-adventure-health-filled { background: #a3e635; box-shadow: 0 0 8px rgba(163,230,53,.7); }
        .study-adventure-health-mastered .study-adventure-health-segment {
            animation: adventure-health-mastered 700ms ease-in-out both;
        }
        .study-adventure-health-mastered .study-adventure-health-segment:nth-child(2) { animation-delay: 35ms; }
        .study-adventure-health-mastered .study-adventure-health-segment:nth-child(3) { animation-delay: 70ms; }
        .study-adventure-health-mastered .study-adventure-health-segment:nth-child(4) { animation-delay: 105ms; }
        .study-adventure-health-mastered .study-adventure-health-segment:nth-child(5) { animation-delay: 140ms; }
        .study-adventure-health-mastered .study-adventure-health-segment:nth-child(6) { animation-delay: 175ms; }
        .study-adventure-health-mastered .study-adventure-health-segment:nth-child(7) { animation-delay: 210ms; }
        .study-adventure-prompt {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 9px;
            width: min(100%, 560px);
            margin: 0 auto;
            padding: 18px;
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 20px;
            background: rgba(12,12,25,.58);
            backdrop-filter: blur(10px);
            animation: adventure-slide-in 200ms ease both;
        }
        .study-adventure-prompt-word {
            margin: 0;
            font-size: clamp(18px, 2vw, 38px);
            font-weight: 800;
            text-align: center;
        }
        .study-adventure-timer-fill {
            height: 100%;
            border-radius: inherit;
            background: linear-gradient(90deg, #fb7185, #fbbf24);
            transition: width 100ms linear;
        }
        .study-adventure-correct {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 12px;
            min-height: calc(clamp(24px, 5vw, 38px) * 1.2 + 18px);
            color: #bbf7d0;
            font-size: clamp(24px, 5vw, 38px);
            font-weight: 900;
            animation: adventure-burst 420ms ease both;
        }
        .study-adventure-correct-mark {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 1.1em;
            height: 1.1em;
            font-size: .9em;
            border-radius: 50%;
            background: #22c55e;
            color: #052e16;
        }
        .study-adventure-message { min-height: 240px; }
        .study-adventure-message-title {
            margin: 0;
            font-size: clamp(28px, 5vw, 50px);
            font-weight: 900;
            line-height: 1.15;
            animation: adventure-burst 420ms ease both;
        }
        @keyframes adventure-pop {
            from { opacity: 0; transform: scale(.92); }
            to { opacity: 1; transform: scale(1); }
        }
        @keyframes adventure-shake {
            20%, 60% { transform: translateX(-5px); }
            40%, 80% { transform: translateX(5px); }
        }
        @keyframes adventure-slide-in {
            from { opacity: 0; transform: translateY(12px); }
            to { opacity: 1; transform: translateY(0); }
        }
        @keyframes adventure-burst {
            0% { opacity: 0; transform: scale(.72); }
            70% { opacity: 1; transform: scale(1.08); }
            100% { transform: scale(1); }
        }
        @keyframes adventure-correct-pop {
            0% { transform: scale(.88); }
            65% { transform: scale(1.08); }
            100% { transform: scale(1); }
        }
        @keyframes adventure-health-mastered {
            0%, 100% { background-color: #a3e635; box-shadow: 0 0 8px rgba(163,230,53,.7); }
            45% { background-color: #fde047; box-shadow: 0 0 14px rgba(253,224,71,.95); }
        }
        @media (max-width: 560px) {
            .study-adventure-shell { min-height: 340px; padding: 12px; }
            .study-adventure-level { min-height: 105px; padding: 11px; }
            .study-adventure-play { min-height: 330px; padding: 16px; }
            .study-adventure-flash-grid { grid-template-columns: repeat(auto-fill, minmax(min(132px, 40vw), 1fr)); gap: 10px; }
            .study-adventure-flashcard { height: 124px; }
        }
        .study-adventure-shell.study-adventure-fullscreen .study-adventure-review { max-height: none; }
        .study-adventure-shell.study-adventure-fullscreen .study-adventure-words {
            display: flex;
            flex-wrap: wrap;
            align-content: flex-start;
            align-items: flex-start;
            justify-content: center;
            gap: clamp(8px, 1.8vw, 14px);
            flex: 1 1 0;
            min-height: 0;
            margin: 0;
            padding: 4px 2px 8px;
            overflow-y: auto;
            overflow-x: hidden;
            overscroll-behavior: contain;
            -webkit-overflow-scrolling: touch;
            height: 0;
            flex-grow: 1;
        }
        .study-adventure-shell.study-adventure-fullscreen .study-adventure-prompt {
            flex-shrink: 0;
            margin-top: auto;
            margin-bottom: 0;
            width: min(100%, 560px);
            padding: 14px 18px;
            box-sizing: border-box;
        }
        """.trimIndent() + """
        .${studyStoryCard} {
            display: flex;
            flex-direction: column;
            align-items: stretch;
            gap: 16px;
            padding: 18px 16px 16px;
            border-radius: 22px;
            background:
                radial-gradient(circle at top, color-mix(in srgb, var(--md-sys-color-primary) 14%, transparent), transparent 58%),
                color-mix(in srgb, var(--md-sys-color-primary) 4%, var(--md-sys-color-surface));
            box-shadow: 0 10px 28px color-mix(in srgb, var(--md-shadow) 35%, transparent);
        }
        .${studyStoryHeader} {
            display: grid;
            grid-template-columns: 1fr auto 1fr;
            align-items: center;
            gap: 8px;
            min-height: 40px;
        }
        .${studyStoryHeader} .${studyStoryProgress} {
            grid-column: 1;
            justify-self: start;
            align-self: auto;
        }
        .${studyStoryChapter} {
            grid-column: 2;
            justify-self: center;
            min-width: 0;
            max-width: min(52vw, 420px);
            padding: 8px 10px;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 65%, transparent);
            border-radius: 999px;
            color: var(--md-sys-color-on-surface);
            background: var(--md-sys-color-surface);
            font: inherit;
            font-size: 13px;
        }
        .${studyStoryFullscreen} {
            grid-column: 3;
            justify-self: end;
            padding: 9px;
        }
        .${studyStoryShell}.${studyStoryCardFullscreen} {
            display: flex;
            flex-direction: column;
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            box-sizing: border-box;
            padding: 12px 12px 16px;
            overflow: auto;
            background: var(--md-sys-color-surface);
        }
        .${studyStoryShell}.${studyStoryCardFullscreen} .${studyStoryCard} {
            flex: 1;
            min-height: 0;
            height: 100%;
            max-height: 100%;
            overflow: auto;
            border-radius: 0;
            box-sizing: border-box;
        }
        .${studyStoryProgress} {
            align-self: center;
            font-size: 12px;
            font-weight: 600;
            letter-spacing: 0.04em;
            text-transform: uppercase;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyStoryImage} {
            display: block;
            width: 100%;
            max-width: 440px;
            margin: 0 auto;
            border-radius: 18px;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-outline) 70%, transparent);
            background: var(--md-sys-color-surface-variant);
            aspect-ratio: 1 / 1;
            object-fit: cover;
            box-shadow: 0 12px 30px color-mix(in srgb, var(--md-shadow) 28%, transparent);
            cursor: pointer;
        }
        .${studyStoryImagePlaceholder} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: center;
            gap: 10px;
            width: 100%;
            max-width: 440px;
            min-height: 220px;
            margin: 0 auto;
            border-radius: 18px;
            border: 1px dashed color-mix(in srgb, var(--md-sys-color-outline) 70%, transparent);
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 55%, transparent);
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
        }
        .${studyStoryImagePlaceholder} .${materialSymbols} {
            animation: spin 1.2s linear infinite;
        }
        .${studyStoryWord} {
            margin: 0;
            text-align: center;
            font-size: 34px;
            line-height: 1.5;
            font-weight: 750;
            letter-spacing: -0.02em;
            color: var(--md-sys-color-on-surface);
            cursor: pointer;
        }
        .${studyStorySentence} {
            margin: 0;
            text-align: center;
            font-size: 24px;
            line-height: 1.45;
            font-weight: 650;
            color: var(--md-sys-color-on-surface);
            cursor: pointer;
        }
        .${studyStoryMeaningLabel} {
            display: block;
            margin: 4px 0 2px;
            text-align: center;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.05em;
            text-transform: uppercase;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyStoryMeaning} {
            margin: 0 0 6px;
            text-align: center;
            font-size: 17px;
            line-height: 1.5;
            color: var(--md-sys-color-on-surface);
        }
        .${studyStoryActions} {
            display: flex;
            gap: 10px;
            margin-top: 4px;
        }
        .${studyStoryActions} > button {
            flex: 1 1 0;
            min-width: 0;
            justify-content: center;
            min-height: 48px;
            border-radius: 999px;
            font-size: 16px;
            font-weight: 700;
        }
        .${studyStoryContinue} {
            width: 100%;
        }
        .${studyWatchPlayer} {
            display: flex;
            flex-direction: column;
            align-items: stretch;
            gap: 10px;
            padding: 0 0 16px;
            border-radius: 22px;
            background:
                radial-gradient(circle at top, color-mix(in srgb, var(--md-sys-color-primary) 14%, transparent), transparent 58%),
                color-mix(in srgb, var(--md-sys-color-primary) 4%, var(--md-sys-color-surface));
            box-shadow: 0 10px 28px color-mix(in srgb, var(--md-shadow) 35%, transparent);
        }
        .${studyFluency} {
            display: flex;
            flex-direction: column;
            gap: 18px;
        }
        .${studyFluencyFeed} {
            display: flex;
            flex-direction: column;
            gap: 16px;
            padding: 8px 4px 14px;
            perspective: 900px;
        }
        .${studyFluencyPaper} {
            width: 100%;
            min-height: 84px;
            padding: 20px 24px;
            border: 1px solid color-mix(in srgb, #917a4a 30%, var(--md-sys-color-outline));
            border-radius: 8px;
            color: var(--md-sys-color-on-surface);
            background:
                repeating-linear-gradient(to bottom, transparent 0, transparent 35px, color-mix(in srgb, #927e52 10%, transparent) 36px),
                linear-gradient(135deg, color-mix(in srgb, #fff8df 82%, var(--md-sys-color-surface)), color-mix(in srgb, #eadfbd 28%, var(--md-sys-color-surface)));
            box-shadow: 0 5px 10px color-mix(in srgb, #403823 16%, transparent), 0 1px 2px color-mix(in srgb, #403823 12%, transparent);
            font: inherit;
            font-family: Georgia, "Times New Roman", serif;
            font-size: clamp(14px, 2vw, 32px);
            line-height: 1.55;
            text-align: left;
            cursor: pointer;
            transform: rotate(-0.35deg);
            transition: transform 160ms ease, box-shadow 160ms ease;
        }
        .${studyFluencyPaper}:nth-child(even) {
            transform: rotate(0.45deg);
        }
        .${studyFluencyPaper}:hover,
        .${studyFluencySelected} {
            transform: translateY(-2px) rotate(0deg);
            box-shadow: 0 9px 16px color-mix(in srgb, #403823 20%, transparent), 0 1px 3px color-mix(in srgb, #403823 14%, transparent);
        }
        .${studyFluencyActive} {
            padding: 20px 24px;
            border: 1px solid color-mix(in srgb, var(--md-sys-color-primary) 30%, var(--md-sys-color-outline));
            border-radius: 8px 4px 7px 5px;
            color: var(--md-sys-color-on-surface);
            background:
                repeating-linear-gradient(to bottom, transparent 0, transparent 39px, color-mix(in srgb, #927e52 9%, transparent) 40px),
                linear-gradient(135deg, color-mix(in srgb, #fff8df 84%, var(--md-sys-color-surface)), color-mix(in srgb, #eadfbd 30%, var(--md-sys-color-surface)));
            box-shadow: 0 12px 24px color-mix(in srgb, #403823 18%, transparent);
            font-family: Georgia, "Times New Roman", serif;
        }
        .${studyFluencyActive} .${studySessionHint} {
            font-family: 'Quicksand', sans-serif;
        }
        .${studyFluencyKeyboardHint} {
            display: block;
        }
        .${studyFluencyWords} {
            font-size: clamp(27px, 5vw, 42px);
            line-height: 1.65;
        }
        .${studyFluencyWord} {
            position: relative;
            display: inline-block;
            border-radius: 5px;
            transition: background-color 100ms ease, color 100ms ease;
            cursor: pointer;
        }
        .${studyFluencyWordHighlight} {
            background: color-mix(in srgb, var(--md-sys-color-primary) 20%, transparent);
            box-shadow: 0 0 0 3px color-mix(in srgb, var(--md-sys-color-primary) 20%, transparent);
        }
        .${studyFluencyWordHighlight}::after {
            content: "";
            position: absolute;
            top: -9px;
            left: 50%;
            width: 9px;
            height: 9px;
            border-radius: 50%;
            background: var(--md-sys-color-primary);
            box-shadow: 0 1px 3px color-mix(in srgb, var(--md-sys-color-primary) 35%, transparent);
            animation: study-fluency-bounce 440ms ease-in-out infinite alternate;
        }
        .${studyFluencyCountdown} {
            display: flex;
            justify-content: center;
            gap: 12px;
            padding: 10px;
        }
        .${studyFluencyCountdownDot} {
            width: 15px;
            height: 15px;
            border-radius: 50%;
            background: color-mix(in srgb, var(--md-sys-color-outline) 40%, transparent);
        }
        .${studyFluencyCountdownDotActive} {
            background: var(--md-sys-color-primary);
        }
        .${studyFluencyProgress} {
            width: 100%;
            height: 8px;
            overflow: hidden;
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-outline) 25%, transparent);
        }
        .${studyFluencyProgress} > span {
            display: block;
            height: 100%;
            border-radius: inherit;
            background: var(--md-sys-color-primary);
            transition: width 60ms linear;
        }
        .${studyFluencyControls} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: center;
            gap: 10px;
            margin-top: 12px;
        }
        .${studyFluencyControls} .${chip} {
            border-color: color-mix(in srgb, #403823 55%, var(--md-sys-color-outline));
            background: color-mix(in srgb, var(--md-sys-color-surface) 82%, transparent);
            font-family: 'Quicksand', sans-serif;
        }
        @keyframes study-fluency-bounce {
            from { transform: translate(-50%, 0); }
            to { transform: translate(-50%, -5px); }
        }
        @media (prefers-color-scheme: dark) {
            .${studyFluencyPaper},
            .${studyFluencyActive} {
                border-color: color-mix(in srgb, #d6bd82 22%, var(--md-sys-color-outline));
                background:
                    repeating-linear-gradient(to bottom, transparent 0, transparent 39px, color-mix(in srgb, #e1cc9a 8%, transparent) 40px),
                    linear-gradient(135deg, color-mix(in srgb, #5b523e 68%, var(--md-sys-color-surface)), color-mix(in srgb, #39352c 50%, var(--md-sys-color-surface)));
                color: var(--md-sys-color-on-surface);
            }
            .${studyFluencyControls} .${chip} {
                border-color: color-mix(in srgb, #d6bd82 45%, var(--md-sys-color-outline));
            }
        }
        .${studyWatchStage} {
            position: relative;
            width: 100%;
            aspect-ratio: 16 / 9;
            overflow: hidden;
            border-radius: 21px 21px 0 0;
            background: var(--md-sys-color-surface);
        }
        .${studyWatchImage} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            display: block;
            object-fit: contain;
            object-position: center;
            border: none;
        }
        .${studyWatchImage}.${studyWatchImageBkg} {
            object-fit: cover;
            filter: blur(8px) brightness(1.25);
            scale: 1.05;
        }
        @media (prefers-color-scheme: dark) {
            .${studyWatchImage}.${studyWatchImageBkg} {
                filter: blur(8px) brightness(.75);
            }
        }
        .${studyWatchStageStatus} {
            position: absolute;
            inset: 0;
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: center;
            gap: 10px;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 70%, transparent);
        }
        .${studyWatchControls} {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 0 16px;
        }
        .${studyWatchControls} .${sentencePlay} {
            flex: 0 0 auto;
            white-space: nowrap;
        }
        .${studyWatchSpeed} {
            flex: 0 0 auto;
            max-width: 88px;
            padding: 8px 9px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 999px;
            color: var(--md-sys-color-on-surface);
            background: var(--md-sys-color-surface);
            font: inherit;
            font-size: 13px;
            text-align: center;
            font-weight: 900;
        }
        .${studyWatchPlayer} .${studyPreparingMeanings} {
            padding: 0 16px;
        }
        .${studyWatchSeek} {
            position: relative;
            width: 100%;
            flex: none;
            height: 28px;
            display: flex;
            align-items: center;
            cursor: pointer;
            touch-action: none;
            user-select: none;
            padding: 0 16px;
        }
        .${studyWatchSeekTrack} {
            position: relative;
            width: 100%;
            height: 6px;
            border-radius: 99px;
            background: color-mix(in srgb, var(--md-sys-color-outline) 55%, var(--md-sys-color-surface-variant));
        }
        .${studyWatchSeekFill} {
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            border-radius: 99px;
            background: var(--md-sys-color-primary);
        }
        .${studyWatchSeekMarker} {
            position: absolute;
            top: 50%;
            width: 2px;
            height: 12px;
            transform: translate(-50%, -50%);
            background: var(--md-sys-color-on-surface);
            opacity: 0.55;
            pointer-events: none;
        }
        .${studyWatchSeekThumb} {
            position: absolute;
            top: 50%;
            width: 14px;
            height: 14px;
            border-radius: 50%;
            transform: translate(-50%, -50%);
            background: var(--md-sys-color-primary);
            box-shadow: 0 0 0 3px color-mix(in srgb, var(--md-sys-color-primary) 22%, transparent);
            pointer-events: none;
        }
        .${studyWatchTime} {
            flex: 0 0 auto;
            margin-left: auto;
            font-size: 12px;
            font-variant-numeric: tabular-nums;
            color: var(--md-sys-color-on-surface-variant);
            white-space: nowrap;
        }
        .${studyWatchFullscreen} {
            padding: 9px;
        }
        .${studyWatchPlayer}.${studyWatchPlayerFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100%;
            max-width: none;
            box-sizing: border-box;
            border-radius: 0;
            border: none;
            padding: 12px 0 16px;
            box-shadow: none;
        }
        .${studyWatchPlayer}.${studyWatchPlayerFullscreen} .${studyWatchStage} {
            flex: 1 1 auto;
            aspect-ratio: auto;
            min-height: 0;
            border-radius: 0;
        }
        .${studyTokenDetail} {
            margin-top: 2px;
        }
        .${studyWordImage} {
            display: block;
            width: 100%;
            border-radius: 14px;
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface-variant);
            aspect-ratio: 1 / 1;
            object-fit: cover;
            margin: 8px 0;
            max-width: 16rem;
        }
        .${studyWordImagePlaceholder} {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            width: 100%;
            max-width: 280px;
            min-height: 120px;
            border-radius: 14px;
            border: 1px dashed color-mix(in srgb, var(--md-sys-color-outline) 70%, transparent);
            background: color-mix(in srgb, var(--md-sys-color-surface-variant) 55%, transparent);
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13px;
            margin-bottom: 8px;
        }
        .${studyWordImagePlaceholder} .${materialSymbols} {
            animation: spin 1.2s linear infinite;
        }
        .${studyEmphasisSpeakMode} {
            flex: 0 0 auto;
            max-width: 280px;
            padding: 8px 12px;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 999px;
            color: var(--md-sys-color-on-surface);
            background: var(--md-sys-color-surface);
            font: inherit;
            font-size: 13px;
        }
        .${studyEmphasisSentence} {
            box-sizing: border-box;
            width: 100%;
            max-width: 800px;
            padding: 52px 0 20px;
            font-size: clamp(18px, 4vw, 25px);
            line-height: 2.5;
            text-align: center;
        }
        .${studyEmphasisWord} {
            position: relative;
            display: inline-block;
            margin: 0 2px 0 6px;
            font-weight: 700;
            line-height: 1;
            vertical-align: baseline;
            text-shadow: 0 0 16px #ffffff63;
        }
        .${studyEmphasisTap} {
            cursor: pointer;
        }
        .${studyEmphasisTap}:hover {
            text-decoration: underline;
        }
        .${studyEmphasisImage} {
            position: absolute;
            z-index: 1;
            left: 50%;
            bottom: calc(100% + 4px);
            transform: translateX(-50%);
            width: 64px;
            height: 64px;
            max-width: 64px;
            margin: 0;
            border-radius: 999px;
            background-color: var(--md-sys-color-surface-variant);
            opacity: 0;
            transition: opacity 240ms ease;
        }
        .${studyEmphasisImageLoaded} {
            opacity: 1;
        }
        .${studyEmphasisImagePlaceholder} {
            position: absolute;
            z-index: 1;
            left: 50%;
            bottom: calc(100% + 4px);
            transform: translateX(-50%);
            display: flex;
            align-items: center;
            justify-content: center;
            box-sizing: border-box;
            width: 40px;
            height: 40px;
            margin: 0;
            border: 1px dashed var(--md-sys-color-outline);
            border-radius: 999px;
            background: var(--md-sys-color-surface-variant);
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyEmphasisDot} {
            position: absolute;
            display: block;
            left: 50%;
            top: calc(100% + 4px);
            transform: translateX(-50%);
            transform-origin: 50% 50%;
            animation: study-emphasis-dot-breathe 1.8s ease-in-out infinite;
            width: 12px;
            height: 12px;
            box-sizing: border-box;
            border: 0;
            border-radius: 50%;
            background: #e53935;
            box-shadow: 1px 2px 4px 0px #ffadad inset, -1px -1px 2px 0px #e9e9e9 inset, 0 0 12px 0 #e53935;
        }
        @keyframes study-emphasis-dot-breathe {
            0%, 100% { transform: translateX(-50%) scale(1); }
            50% { transform: translateX(-50%) scale(1.25); }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyEmphasisDot} { animation: none; }
        }
        .${studyExampleSentence} {
            margin: 0 0 10px;
            padding-left: 10px;
            border-left: 3px solid color-mix(in srgb, var(--md-sys-color-primary) 45%, transparent);
            cursor: pointer;
        }
        .${studyExampleSentenceLoading} {
            animation: study-example-alpha-pulse 0.9s ease-in-out infinite;
        }
        @keyframes study-example-alpha-pulse {
            0%, 100% { opacity: 1; }
            50% { opacity: 0.35; }
        }
        .${studyExampleSentence} p {
            margin: 0 !important;
            line-height: 1.4;
        }
        .${studyExampleWord} {
            font-weight: 700;
        }
        .${studyExampleTranslation} {
            margin-top: 2px !important;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyPlayground} {
            display: flex;
            flex-direction: column;
            gap: 8px;
            margin-top: 12px;
            padding-top: 10px;
            border-top: 1px dashed color-mix(in srgb, var(--md-sys-color-outline) 55%, transparent);
        }
        .${studyPlaygroundHint} {
            margin: 0 !important;
            font-size: 13px;
            line-height: 1.4;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyPlaygroundRow} {
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .${studyPlaygroundInput} {
            flex: 1;
            min-width: 0;
            box-sizing: border-box;
            border: 1px solid var(--md-sys-color-outline);
            border-radius: 12px;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            padding: 10px 12px;
            font: inherit;
            font-size: 14px;
        }
        .${studyPlaygroundInput}:focus {
            outline: 2px solid var(--md-sys-color-primary);
            border-color: transparent;
        }
        .${studyPlaygroundInput}:disabled {
            opacity: 0.7;
        }
        .${studyPlaygroundSend} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 40px;
            height: 40px;
            border: none;
            border-radius: 999px;
            background: var(--md-sys-color-primary);
            color: var(--md-sys-color-on-primary);
            cursor: pointer;
            flex-shrink: 0;
        }
        .${studyPlaygroundSend}:disabled {
            opacity: 0.45;
            cursor: default;
        }
        .${studyPlaygroundSend} .${materialSymbols} {
            font-size: 20px;
        }
        .${studyPlaygroundError} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            font-size: 13px;
            color: var(--md-sys-color-error, #b3261e);
        }
        .${studyPlaygroundResult} {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        .${studyPlaygroundBadge} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            align-self: flex-start;
            border-radius: 999px;
            padding: 4px 10px;
            font-size: 13px;
            font-weight: 700;
        }
        .${studyPlaygroundBadge} .${materialSymbols} {
            font-size: 16px;
        }
        .${studyPlaygroundBadgeNatural} {
            background: color-mix(in srgb, #2e7d32 16%, var(--md-sys-color-surface));
            color: #1b5e20;
        }
        .${studyPlaygroundBadgeUnnatural} {
            background: color-mix(in srgb, var(--md-sys-color-error, #b3261e) 14%, var(--md-sys-color-surface));
            color: var(--md-sys-color-error, #b3261e);
        }
        .${studyPlaygroundSummary} {
            margin: 0 !important;
            font-size: 14px;
            line-height: 1.45;
        }
        .${studyPlaygroundImage} {
            display: block;
            width: 100%;
            max-width: 360px;
            border-radius: 14px;
            border: 1px solid var(--md-sys-color-outline);
            background: var(--md-sys-color-surface-variant);
            aspect-ratio: 1 / 1;
            object-fit: cover;
        }
        .${studyPlaygroundImageStatus} {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${studyPlaygroundImageStatusBusy} .${materialSymbols},
        .${studyPlaygroundSendBusy} .${materialSymbols} {
            animation: spin 1.2s linear infinite;
        }
        .${storiesSoon} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 12px;
            padding: 24px 8px 40px;
            text-align: center;
            height: 100%;
            justify-content: center;
            align-items: center;
        }
        .${storiesGrid} {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 12px;
            margin: 8px 0 24px;
        }
        .${storyCoverCard} {
            display: flex;
            flex-direction: column;
            align-items: stretch;
            gap: 8px;
            padding: 0;
            border: none;
            background: var(--md-sys-color-surface-container);
            box-shadow: 8px 8px 4px var(--md-shadow);
            border-radius: 16px;
            overflow: hidden;
            cursor: pointer;
            text-align: left;
            color: inherit;
        }
        .${storyCoverThumb}, .${storyCoverPlaceholder} {
            width: 100%;
            aspect-ratio: 3 / 4;
            object-fit: cover;
            background: var(--md-sys-color-surface-container-high);
        }
        .${storyCoverPlaceholder} {
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 36px;
            color: var(--md-sys-color-primary);
        }
        .${storyCoverTitle} {
            font-weight: 700;
            padding: 0 10px;
        }
        .${storyCoverCategory} {
            padding: 0 10px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${storyCoverMeta} {
            padding: 0 10px 12px;
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${storyReaderCover}, .${storyPagePhoto} {
            width: 100%;
            border-radius: 16px;
            object-fit: cover;
            margin-bottom: 12px;
        }
        .${storyReaderCover} {
            aspect-ratio: 3 / 4;
        }
        .${storyReaderTitle} {
            margin: 0 0 16px;
            font-size: 32px;
            font-weight: 700;
            line-height: 1.2;
            text-align: center;
        }
        .${storyLearningRow} {
            display: flex;
            align-items: center;
            gap: 8px;
            margin: 12px 0 16px;
            cursor: pointer;
        }
        .${storyReaderNav} {
            display: flex;
            align-items: center;
            gap: 12px;
            width: 100%;
        }
        .${storyReaderNav} .${btnPrimary} {
            flex: 1;
        }
        .${storyPageMeta} {
            font-size: 13px;
            color: var(--md-sys-color-on-surface-variant);
            margin: 0 0 8px;
        }
        .${storyPageText} {
            font-size: 24px;
            line-height: 1.65;
            white-space: pre-wrap;
        }
        .${storyStudyBlock} {
            margin-top: 20px;
            padding-top: 12px;
            border-top: 1px solid var(--md-sys-color-outline);
        }
        .${storiesSoon} h2 {
            margin: 0;
            font-size: 22px;
        }
        .${hiddenAdminWrap} {
            display: flex;
            justify-content: center;
            margin-top: 28px;
            opacity: 0.18;
        }
        .${hiddenAdminButton} {
            border: none;
            background: transparent;
            color: var(--md-sys-color-on-surface-variant);
            font-size: 18px;
            line-height: 1;
            padding: 12px 24px;
            cursor: default;
        }
        .${hiddenAdminButton}:hover {
            opacity: 1;
            cursor: pointer;
        }
        .${challengeStartCard} {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 10px;
            min-height: 180px;
            border: 2px solid var(--md-sys-color-primary-dark);
            background: linear-gradient(to bottom right, var(--md-sys-color-surface-container), var(--md-sys-color-primary-container));
            border-radius: 16px;
            cursor: pointer;
            color: inherit;
        }
        .${challengeCover} {
            position: relative;
            width: 100%;
            aspect-ratio: 1 / 1;
            overflow: hidden;
            background: #111;
        }
        .${challengeCoverMedia} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
            background: #111;
        }
        .${challengePickVideo} {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 10px;
            width: 100%;
            min-height: 132px;
            box-sizing: border-box;
            padding: 14px;
            border: 2px solid var(--md-sys-color-outline);
            border-radius: 16px;
            background: var(--md-sys-color-surface-container);
            cursor: pointer;
            text-align: center;
        }
        .${challengePickPreview} {
            width: 100%;
            max-height: 220px;
            border-radius: 12px;
            object-fit: cover;
            background: #000;
            display: block;
        }
        .${challengesReviewList} {
            display: flex;
            flex-direction: column;
            gap: 10px;
            margin: 0 0 16px;
        }
        .${challengeReviewCard} {
            display: flex;
            gap: 12px;
            align-items: center;
            padding: 10px;
            border-radius: 14px;
            background: var(--md-sys-color-surface-container);
            overflow: hidden;
        }
        .${challengeReviewThumb} {
            position: relative;
            flex: 0 0 64px;
            width: 64px;
            height: 64px;
            border-radius: 10px;
            overflow: hidden;
            background: var(--md-sys-color-surface-container-high);
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .${challengeReviewThumbImg} {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
            border-radius: 0;
        }
        .${challengeProgressTrack} {
            height: 8px;
            border-radius: 99px;
            background: var(--md-sys-color-surface-container-high);
            overflow: hidden;
            margin: 12px 0 6px;
        }
        .${challengeProgressFill} {
            height: 100%;
            background: var(--md-sys-color-primary);
            transition: width 180ms ease;
        }
        .${challengePlayer} {
            position: relative;
            display: flex;
            flex-direction: column;
            height: 100%;
            min-height: 100%;
            color: #fff;
            padding: 10px;
            box-sizing: border-box;
        }
        .${challengePlayerEmpty} {
            margin: auto;
            padding: 24px;
        }
        .${challengeStage} {
            position: relative;
            flex: 1;
            overflow: hidden;
            background: #000;
            background-size: cover;
            background-position: center;
            border-radius: 24px;
        }
        .${challengeVideoWrap}, .${challengeVideo} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            object-fit: cover;
            border-radius: 24px;
            z-index: 1;
        }
        .${challengePreload} {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            overflow: hidden;
            opacity: 0;
            pointer-events: none;
            z-index: 0;
        }
        .${challengeFlyEmoji} {
            position: absolute;
            bottom: 28%;
            font-size: 28px;
            animation: challenge-fly 2.2s ease-out forwards;
            pointer-events: none;
            z-index: 3;
        }
        @keyframes challenge-fly {
            0% { transform: translateY(0) scale(0.8); opacity: 0; }
            12% { opacity: 1; }
            100% { transform: translateY(-220px) scale(1.15); opacity: 0; }
        }
        .${challengeClose} {
            position: absolute;
            top: 12px;
            left: 12px;
            z-index: 4;
            border: none;
            background: rgba(0,0,0,0.35);
            color: #fff;
            border-radius: 999px;
            width: 48px;
            height: 48px;
            line-height: 0;
        }
        .${challengeTopMeta} {
            position: absolute;
            top: 16px;
            right: 16px;
            z-index: 4;
            display: flex;
            gap: 8px;
            align-items: center;
        }
        .${challengeMedal} {
            padding: 4px 10px;
            border-radius: 999px;
            font-weight: 700;
            font-size: 13px;
        }
        .${challengeMedalGold} { background: #f5c518; color: #2b2100; }
        .${challengeMedalSilver} { background: #cfd4da; color: #222; }
        .${challengeMedalBronze} { background: #cd7f32; color: #fff; }
        .${challengeVoteCount} {
            font-size: 18px;
            font-weight: 700;
            text-shadow: 0 1px 6px rgba(0,0,0,0.6);
        }
        .${challengeName} {
            flex: 1;
            min-width: 0;
            font-size: 28px;
            line-height: 1.1;
            font-weight: 800;
            text-shadow: 0 1px 2px rgba(0,0,0,0.95);
        }
        .${challengeCaption} {
            font-size: 36px;
            text-align: center;
            font-weight: 700;
            text-shadow: 0 1px 2px rgba(0,0,0,0.95);
        }
        .${challengePauseHint} {
            position: absolute;
            inset: 0;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 64px;
            opacity: 0.8;
            pointer-events: none;
        }
        .${challengeBottom} {
            position: absolute;
            left: 0;
            right: 0;
            bottom: 0;
            z-index: 5;
            display: flex;
            flex-direction: column;
            align-items: stretch;
            gap: 10px;
            padding: 28px 16px 20px;
            background: linear-gradient(transparent, rgba(0,0,0,0.72));
            border-radius: 0 0 24px 24px;
            pointer-events: none;
        }
        .${challengeOverlayBar} {
            display: flex;
            align-items: flex-end;
            justify-content: space-between;
            gap: 12px;
        }
        .${challengeNavBtns} {
            display: flex;
            flex-direction: column;
            gap: 8px;
            flex: 0 0 auto;
            pointer-events: auto;
        }
        .${challengeDock} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 10px;
            pointer-events: auto;
        }
        .${challengeNextBtn} {
            width: 48px;
            height: 48px;
            border: none;
            border-radius: 999px;
            background: rgba(255,255,255,0.2);
            color: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
            backdrop-filter: blur(8px);
            cursor: pointer;
            pointer-events: auto;
        }
        .${challengeEmojiRow} {
            display: flex;
            gap: 8px;
        }
        .${challengeEmojiBtn} {
            border: none;
            background: rgba(255,255,255,0.12);
            font-size: 24px;
            width: 44px;
            height: 44px;
            border-radius: 999px;
        }
        .${challengeEmojiBtnActive} {
            background: rgba(255,255,255,0.35);
        }
        .${challengeVoteBtn} {
            border: none;
            background: #fff;
            color: #111;
            border-radius: 999px;
            padding: 12px 22px;
            font-weight: 700;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .${challengeVoteBtn}:disabled {
            opacity: .25;
        }
        .${challengeVoteBtnOn} {
            background: #ff4d6d;
            color: #fff;
        }
        .${meetCardBody} {
            display: flex;
            flex-direction: column;
            gap: 4px;
            padding: 4px 16px 16px;
            min-width: 0;
        }
        .${meetCardBody} .${storyCoverTitle},
        .${meetCardBody} .${storyCoverMeta} {
            padding: 0;
        }
        .${meetPitchClamp} {
            margin: 0;
            padding: 0;
            font-size: 13px;
            line-height: 1.4;
            color: var(--md-sys-color-on-surface-variant);
            display: -webkit-box;
            -webkit-line-clamp: 3;
            -webkit-box-orient: vertical;
            overflow: hidden;
            overflow-wrap: anywhere;
            word-break: break-word;
            mask-image: linear-gradient(to right, #000 88%, transparent);
            -webkit-mask-image: linear-gradient(to right, #000 88%, transparent);
        }
        .${meetDetailPhoto} {
            display: block;
            width: 100%;
            aspect-ratio: 3 / 4;
            object-fit: cover;
            border-radius: 16px;
            margin-bottom: 12px;
            background: var(--md-sys-color-surface-container-high);
        }
        .${meetDetailPitch} {
            font-size: 24px;
        }
        .${meetPickPhoto} {
            display: block;
            width: 100%;
            max-height: 220px;
            object-fit: cover;
            border-radius: 12px;
        }
        .${meetAdminPhoto} {
            display: block;
            width: 100%;
            object-fit: cover;
            border-radius: 12px;
            margin-bottom: 8px;
            aspect-ratio: 16/9;
        }
        .${locationCard} {
            background-color: var(--md-sys-color-surface-variant);
            border-radius: 28px;
            padding: 12px;
            margin-bottom: 12px;
            display: flex;
            flex-direction: column;
            gap: 10px;
            cursor: pointer;
            border: 1px solid #ffffff16;
            box-shadow: 0 4px 8px -8px var(--md-shadow-light) inset;
            transition: background-color 0.2s, transform 0.1s, box-shadow 0.2s;
            user-select: none;
        }
        .${locationCardMain} {
            display: flex;
            align-items: stretch;
            gap: 12px;
            min-width: 0;
        }
        .${locationCard}:hover {
            background-color: var(--md-sys-color-primary-container);
            box-shadow: 0 0 16px -4px #ffffff36;
        }
        .${locationCard}:active { transform: scale(0.99); }
        .${locationCardPhotos} {
            position: relative;
            flex: 0 0 35%;
            width: 35%;
            min-width: 0;
            align-self: stretch;
            overflow: hidden;
            border-radius: 20px;
            background: var(--md-sys-color-surface-container-high);
        }
        .${appShell}.${layoutDesktop} .${locationCardPhotos} {
            flex-basis: 50%;
            width: 50%;
        }
        .${locationCardPhotosTrack} {
            position: absolute;
            inset: 0;
            display: flex;
            overflow-x: auto;
            overflow-y: hidden;
            scroll-snap-type: x mandatory;
            -webkit-overflow-scrolling: touch;
            scrollbar-width: none;
        }
        .${locationCardPhotosTrack}::-webkit-scrollbar { display: none; }
        .${locationCardPhoto} {
            flex: 0 0 100%;
            width: 100%;
            height: 100%;
            object-fit: cover;
            object-position: center;
            scroll-snap-align: start;
            display: block;
        }
        .${locationCardPhotoFallback} {
            position: absolute;
            inset: 0;
            display: flex;
            align-items: center;
            justify-content: center;
            color: var(--md-sys-color-primary);
            font-size: 40px;
        }
        .${locationCardCategory} {
            position: absolute;
            left: 8px;
            top: 8px;
            z-index: 1;
            padding: 4px 8px;
            border-radius: 999px;
            background: color-mix(in srgb, var(--md-sys-color-surface) 82%, transparent);
            color: var(--md-sys-color-on-surface);
            font-size: 11px;
            font-weight: 600;
            pointer-events: none;
            backdrop-filter: blur(8px);
        }
        .${locationCardBody} {
            flex: 1;
            min-width: 0;
            display: flex;
            flex-direction: column;
            gap: 4px;
        }
        .${locationCardName} {
            margin: 0;
            font-size: 18px;
            line-height: 1.25;
        }
        .${locationCardType},
        .${locationCardMeta},
        .${locationCardHours} {
            margin: 0;
            font-size: 13px;
            line-height: 1.35;
            color: var(--md-sys-color-on-surface-variant);
        }
        .${locationCardHours} { font-weight: 600; color: var(--md-sys-color-primary); }
        .${locationHighlights} {
            display: flex;
            flex-direction: column;
            gap: 6px;
            width: 100%;
            margin: 4px 0;
        }
        .${locationHighlight} {
            display: flex;
            align-items: center;
            gap: 10px;
            width: 100%;
            margin: 0;
            padding: 10px 14px;
            border-radius: 16px;
            font-size: 14px;
            font-weight: 800;
            line-height: 1.3;
            letter-spacing: 0.01em;
            box-sizing: border-box;
        }
        .${locationHighlight} .${materialSymbols} {
            font-size: 18px;
            flex: 0 0 auto;
        }
        .${locationHighlightTone0} {
            background: linear-gradient(90deg, #ff8a6540, #ffcc8040);
            color: #c45c26;
        }
        .${locationHighlightTone1} {
            background: linear-gradient(90deg, #26a69a40, #80cbc440);
            color: #0f766e;
        }
        .${locationHighlightTone2} {
            background: linear-gradient(90deg, #7e57c240, #ce93d840);
            color: #6a1b9a;
        }
        @media (prefers-color-scheme: dark) {
            .${locationHighlightTone0} { color: #ffc59a; }
            .${locationHighlightTone1} { color: #7ee0d0; }
            .${locationHighlightTone2} { color: #e0b8ff; }
        }
        .${locationCardActions} {
            display: flex;
            gap: 8px;
            margin-top: auto;
            padding-top: 6px;
        }
        .${locationStatus} {
            align-self: flex-start;
            padding: 2px 8px;
            border-radius: 999px;
            font-size: 13px;
            font-weight: 700;
            letter-spacing: .02em;
        }
        .${locationStatusPlanning} { background: #f5d98a33; color: #c9a227; }
        .${locationStatusSoon} { background: #8ab4f533; color: #5b8def; }
        .${locationStatusOpen} { background: #7dcea033; color: #2e8b57; }
        .${locationStatusClosed} { background: #00000014; color: var(--md-sys-color-on-surface-variant); }
        .${locationHoursInline} {
            display: flex;
            align-items: center;
            gap: 8px;
            flex-wrap: wrap;
            margin: 8px 0;
        }
        .${locationHoursInline} .${locationCardHours} { margin: 0; }
        .${locationWeeklyHours} {
            display: flex;
            flex-direction: column;
            gap: 2px;
            width: 100%;
            margin: 0 0 12px;
            padding: 8px 12px;
            box-sizing: border-box;
            border-radius: 16px;
            background: var(--md-sys-color-surface-container-high);
        }
        .${locationWeeklyHoursRow} {
            display: flex;
            align-items: baseline;
            justify-content: space-between;
            gap: 12px;
            padding: 4px 0;
            font-size: 13px;
            line-height: 1.4;
        }
        .${locationWeeklyHoursDay} {
            font-weight: 600;
            min-width: 2.6em;
            color: var(--md-sys-color-on-surface);
        }
        .${locationWeeklyHoursTime} {
            color: var(--md-sys-color-on-surface-variant);
            text-align: right;
            font-variant-numeric: tabular-nums;
        }
        .${locationWeeklyHoursClosed} { color: var(--md-sys-color-outline); }
        .${locationWeeklyHoursToday} .${locationWeeklyHoursDay},
        .${locationWeeklyHoursToday} .${locationWeeklyHoursTime} {
            color: var(--md-sys-color-primary);
            font-weight: 700;
        }
        .${locationDetailPhotos} {
            display: flex;
            gap: 8px;
            overflow-x: auto;
            scroll-snap-type: x mandatory;
            -webkit-overflow-scrolling: touch;
            margin-bottom: 12px;
        }
        .${locationDetailPhoto} {
            flex: 0 0 1;
            width: 100%;
            aspect-ratio: 16 / 9;
            object-fit: cover;
            border-radius: 20px;
            scroll-snap-align: start;
            background: var(--md-sys-color-surface-container-high);
        }
        .${locationContentPhoto} {
            display: block;
            width: 100%;
            border-radius: 16px;
            margin: 12px 0;
            object-fit: cover;
        }
        .${locationFooter} {
            display: flex;
            gap: 8px;
            align-items: stretch;
        }
        .${locationFooter} .${btnPrimary},
        .${locationFooter} .${btnText} {
            flex: 1;
        }
        .${locationMarkdown} p { margin: 0 0 12px; line-height: 1.55; }
        .${locationMarkdown} h2, .${locationMarkdown} h3 { margin: 16px 0 8px; }
        .${locationMarkdown} ul { margin: 0 0 12px; padding-left: 18px; }
        .${locationMarkdownEm} { font-style: italic; }
        .${locationAdminPhotos} {
            display: flex;
            gap: 8px;
            flex-wrap: wrap;
            margin-bottom: 8px;
        }
        .${locationAdminPhotoWrap} { width: 96px; }
        .${locationAdminPhoto} {
            width: 96px;
            height: 96px;
            object-fit: cover;
            border-radius: 12px;
            display: block;
        }
        .${locationScheduleRow} {
            display: flex;
            gap: 8px;
            align-items: center;
            margin-bottom: 8px;
            flex-wrap: wrap;
        }
        .${locationScheduleRow} .${textInput} { flex: 1; }
    """.trimIndent() + studyExamCss() + photoGalleryCss()

    private fun studyExamCss(): String = """
        .${studyExamResult},
        .${studyExamBriefing} {
            --exam-accent: var(--md-sys-color-primary);
            display: flex;
            flex-direction: column;
            gap: 18px;
            padding: 22px 18px 18px;
            border-radius: 28px;
            border: 1px solid color-mix(in srgb, var(--exam-accent) 28%, transparent);
            background:
                radial-gradient(90% 70% at 50% -20%, color-mix(in srgb, var(--exam-accent) 34%, transparent), transparent 62%),
                linear-gradient(180deg, color-mix(in srgb, var(--exam-accent) 10%, var(--md-sys-color-surface)), var(--md-sys-color-surface));
            box-shadow: 0 22px 48px -30px var(--exam-accent);
        }
        .${studyExamResult}[data-level="5"] { --exam-accent: #e8c35a; }
        .${studyExamResult}[data-level="4"] { --exam-accent: var(--md-sys-color-primary); }
        .${studyExamResult}[data-level="3"] { --exam-accent: color-mix(in srgb, var(--md-sys-color-primary) 82%, #7ad0c8); }
        .${studyExamResult}[data-level="2"] { --exam-accent: color-mix(in srgb, var(--md-sys-color-primary) 55%, var(--md-sys-color-on-surface)); }
        .${studyExamResult}[data-level="1"] { --exam-accent: color-mix(in srgb, var(--md-sys-color-on-surface) 62%, var(--md-sys-color-primary)); }
        .${studyExamHero} {
            display: flex;
            flex-direction: column;
            align-items: center;
            text-align: center;
            gap: 14px;
        }
        .${studyExamGradeMark} {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 128px;
            height: 128px;
            flex: 0 0 auto;
            border-radius: 50%;
            border: 6px solid var(--exam-accent);
            background:
                radial-gradient(circle at 50% 38%, color-mix(in srgb, var(--exam-accent) 22%, var(--md-sys-color-surface)), var(--md-sys-color-surface) 64%);
            color: var(--exam-accent);
            box-shadow:
                0 0 0 10px color-mix(in srgb, var(--exam-accent) 16%, transparent),
                0 18px 40px -20px var(--exam-accent);
        }
        .${studyExamGradeValue} {
            display: inline-flex;
            align-items: baseline;
        }
        .${studyExamGradeNumber} {
            font-size: 56px;
            font-weight: 800;
            line-height: 1;
            letter-spacing: -0.04em;
            font-variant-numeric: tabular-nums;
        }
        .${studyExamGradeOutOf} {
            font-size: 18px;
            font-weight: 700;
            opacity: 0.72;
            margin-left: 1px;
        }
        .${studyExamHeroCopy} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 6px;
        }
        .${studyExamLevel} {
            margin: 0;
            font-size: 28px;
            font-weight: 800;
            letter-spacing: 0.01em;
        }
        .${studyExamCheer} {
            margin: 0;
            max-width: 28rem;
            line-height: 1.45;
            color: color-mix(in srgb, var(--md-sys-color-on-surface) 78%, transparent);
        }
        .${studyExamSkills} {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 12px;
        }
        .${studyExamSkill} {
            display: grid;
            grid-template-columns: 1fr auto;
            grid-template-rows: auto auto;
            align-items: center;
            gap: 8px 10px;
            padding: 14px;
            border-radius: 18px;
            background: color-mix(in srgb, var(--exam-accent) 10%, var(--md-sys-color-surface));
            border: 1px solid color-mix(in srgb, var(--exam-accent) 18%, transparent);
            font-size: 13px;
            font-weight: 700;
        }
        .${studyExamSkillTrack} {
            display: none;
        }
        .${studyExamSkillFill} {
            display: none;
        }
        .${studyExamSkillPips} {
            display: flex;
            gap: 6px;
            grid-column: 1;
        }
        .${studyExamSkillPip} {
            width: 10px;
            height: 10px;
            border-radius: 50%;
            background: color-mix(in srgb, var(--exam-accent) 18%, var(--md-sys-color-surface));
        }
        .${studyExamSkillPipOn} {
            background: var(--exam-accent);
            box-shadow: 0 0 10px color-mix(in srgb, var(--exam-accent) 55%, transparent);
        }
        .${studyExamSkillScore} {
            grid-column: 2;
            grid-row: 1 / span 2;
            font-size: 28px;
            font-weight: 800;
            line-height: 1;
            font-variant-numeric: tabular-nums;
            color: var(--exam-accent);
        }
        .${studyExamMoments} {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        .${studyExamMoment} {
            display: flex;
            gap: 10px;
            align-items: baseline;
            padding: 10px 12px;
            border-radius: 14px;
            background: color-mix(in srgb, var(--exam-accent) 8%, var(--md-sys-color-surface));
            font-size: 14px;
        }
        .${studyExamMomentPoints} {
            flex: 0 0 auto;
            font-weight: 800;
            color: var(--exam-accent);
        }
        .${studyExamOutlineTitle} {
            margin: 4px 0 0;
            font-size: 18px;
            font-weight: 800;
        }
        .${studyExamOutline} {
            margin: 0;
            padding: 0 0 0 1.5em;
            list-style: decimal;
            list-style-position: outside;
        }
        .${studyExamOutlineItem} {
            display: list-item;
            padding: 8px 0;
            line-height: 1.45;
        }
        .${studyExamOutlineItem} + .${studyExamOutlineItem} {
            border-top: 1px solid color-mix(in srgb, var(--md-sys-color-outline-variant, var(--md-sys-color-on-surface)) 16%, transparent);
        }
        .${studyExamOutlineItem}::marker {
            font-weight: 800;
            color: var(--exam-accent);
        }
        .${studyExamStart} {
            align-self: center;
            min-width: 132px;
            background: var(--exam-accent);
            color: var(--md-sys-color-on-primary);
            border-color: transparent;
            font-weight: 700;
        }
        .${studyExamBriefing} .${btnPrimary} {
            width: 100%;
            align-self: stretch;
        }
        .${studyExamResult} .${btnPrimary} { width: 100%; }
        @media (max-width: 520px) {
            .${studyExamSkills} { grid-template-columns: 1fr; }
            .${studyExamGradeMark} { width: 112px; height: 112px; }
            .${studyExamGradeNumber} { font-size: 48px; }
        }
    """.trimIndent()

    private fun photoGalleryCss(): String = """
        .${photoDialogNav} {
            position: absolute;
            top: 50%;
            transform: translateY(-50%);
            width: 44px;
            height: 44px;
            padding: 0;
            border: none;
            border-radius: 50%;
            background: color-mix(in srgb, #000 45%, transparent);
            color: #fff;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
        }
        .${photoDialogNav}:hover {
            background: color-mix(in srgb, #000 65%, transparent);
        }
        .${photoDialogNavPrev} { left: 12px; }
        .${photoDialogNavNext} { right: 12px; }
        .${photoScroller} { margin-bottom: 12px; }
        .${photoScrollerViewport} {
            position: relative;
            overflow: hidden;
            border-radius: 20px;
            aspect-ratio: 16 / 9;
            background: var(--md-sys-color-surface-container-high);
            touch-action: pan-y;
            user-select: none;
            cursor: grab;
        }
        .${photoScrollerTrack} {
            display: flex;
            height: 100%;
            transition: transform 0.35s cubic-bezier(0.22, 1, 0.36, 1);
            will-change: transform;
        }
        .${photoScrollerTrack}.${photoScrollerDragging} { transition: none; }
        .${photoScrollerSlide} {
            flex: 0 0 100%;
            width: 100%;
            height: 100%;
        }
        .${photoScrollerImage} {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
            pointer-events: none;
            -webkit-user-drag: none;
        }
        .${photoScrollerNav} {
            position: absolute;
            top: 50%;
            transform: translateY(-50%);
            width: 36px;
            height: 36px;
            padding: 0;
            border: none;
            border-radius: 50%;
            background: color-mix(in srgb, #000 40%, transparent);
            color: #fff;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            z-index: 1;
        }
        .${photoScrollerNav}:hover {
            background: color-mix(in srgb, #000 60%, transparent);
        }
        .${photoScrollerNavPrev} { left: 16px; }
        .${photoScrollerNavNext} { right: 16px; }
        .${photoScrollerDots} {
            position: absolute;
            left: 0;
            right: 0;
            bottom: 10px;
            display: flex;
            justify-content: center;
            gap: 6px;
            pointer-events: none;
            z-index: 1;
        }
        .${photoScrollerDot} {
            width: 6px;
            height: 6px;
            padding: 0;
            border: none;
            border-radius: 999px;
            background: #fff;
            opacity: 0.45;
            pointer-events: auto;
            cursor: pointer;
            transition: width 0.2s ease, opacity 0.2s ease;
        }
        .${photoScrollerDot}.${photoScrollerDotActive} {
            width: 16px;
            opacity: 1;
        }
        .${photoScrollerThumbs} {
            display: flex;
            gap: 8px;
            overflow-x: auto;
            margin-top: 8px;
            padding: 2px;
            -webkit-overflow-scrolling: touch;
        }
        .${photoScrollerThumb} {
            display: block;
            padding: 0;
            width: 56px;
            height: 56px;
            border: 2px solid transparent;
            border-radius: 12px;
            overflow: hidden;
            background: var(--md-sys-color-surface-container-high);
            cursor: pointer;
            flex: 0 0 auto;
            opacity: 0.62;
            transition: opacity 0.2s, border-color 0.2s;
        }
        .${photoScrollerThumb}:hover { opacity: 1; }
        .${photoScrollerThumb}.${photoScrollerThumbActive} {
            opacity: 1;
            border-color: var(--md-sys-color-primary);
        }
        .${photoScrollerThumb} img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
            pointer-events: none;
            -webkit-user-drag: none;
        }
        .${photoScrollerNav}:focus-visible,
        .${photoScrollerDot}:focus-visible,
        .${photoScrollerThumb}:focus-visible,
        .${photoDialogNav}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${zaloContactBtn} {
            display: flex;
            align-items: center;
            gap: 12px;
            width: 100%;
            margin: 0 0 12px;
            padding: 12px 14px;
            box-sizing: border-box;
            text-align: left;
            border: none;
            border-radius: 16px;
            background: var(--md-sys-color-surface-container-high);
            color: var(--md-sys-color-on-surface);
            cursor: pointer;
        }
        .${zaloContactBtn}:hover {
            background: var(--md-sys-color-surface-container-highest);
        }
        .${zaloContactBtn}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${zaloContactIcon} {
            flex: 0 0 auto;
            font-size: 28px;
            color: var(--md-sys-color-primary);
        }
        .${zaloContactCopy} {
            display: flex;
            flex-direction: column;
            gap: 2px;
            min-width: 0;
        }
        .${zaloContactBrand} {
            font-size: 15px;
            font-weight: 700;
            line-height: 1.2;
        }
        .${zaloContactNumber} {
            font-size: 13px;
            font-weight: 500;
            line-height: 1.3;
            color: var(--md-sys-color-on-surface-variant);
            font-variant-numeric: tabular-nums;
        }
        .${zaloQrDialog} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 16px;
            padding: 8px 0 4px;
        }
        .${zaloQrFrame} {
            position: relative;
            width: min(72vw, 260px);
            aspect-ratio: 1;
            background: #fff;
            border-radius: 16px;
            overflow: hidden;
        }
        .${zaloQrImage} {
            display: block;
            width: 100%;
            height: 100%;
        }
        .${zaloQrNumber} {
            margin: 0;
            font-size: 18px;
            font-weight: 700;
            font-variant-numeric: tabular-nums;
            color: var(--md-sys-color-on-surface);
        }
        .${zaloQrDialog} .${dialogActions} {
            width: 100%;
            justify-content: center;
        }

        .${appShell}.${layoutFullscreen} {
            justify-content: stretch;
            align-items: stretch;
            min-height: 100vh;
            min-height: 100dvh;
            padding: 0;
        }
        .${appShell}.${layoutFullscreen} .${appFrame} {
            width: 100%;
            max-width: none;
            height: 100vh;
            height: 100dvh;
            max-height: none;
            min-height: 0;
            border-radius: 0;
            box-shadow: none;
        }
        .${appShell}.${layoutFullscreen} .${appBody} {
            display: flex;
            flex: 1 1 auto;
            min-height: 0;
            min-width: 0;
        }
        .${appShell}.${layoutFullscreen} .${appMain} {
            flex: 1 1 auto;
            min-height: 0;
            min-width: 0;
            width: 100%;
        }
        .${fullscreenExit} {
            position: fixed;
            top: 12px;
            left: 12px;
            z-index: 1000;
            display: grid;
            place-items: center;
            width: 40px;
            height: 40px;
            padding: 0;
            border: 0;
            border-radius: 50%;
            background: var(--md-sys-color-surface);
            color: var(--md-sys-color-on-surface);
            opacity: 0.28;
            cursor: pointer;
            transition: opacity 150ms ease, background-color 150ms ease;
        }
        .${fullscreenExit}:hover,
        .${fullscreenExit}:focus-visible {
            opacity: 0.9;
        }

        .${studyBubblesShell} {
            display: flex;
            flex-direction: column;
            gap: 12px;
            min-height: 600px;
            padding: 14px;
            overflow: hidden;
            border: 1px solid rgba(186, 230, 253, .16);
            border-radius: 26px;
            background: linear-gradient(180deg, #060b1d 0%, #0b1530 65%, #10261b 100%);
            color: #f8fafc;
            box-shadow: 0 18px 46px rgba(4, 9, 24, .38);
        }
        .${studyBubblesShell}.${studyBubblesFullscreen} {
            position: fixed;
            inset: 0;
            z-index: 70;
            width: 100%;
            height: 100vh;
            height: 100dvh;
            max-height: 100dvh;
            min-height: 0;
            box-sizing: border-box;
            padding: max(12px, env(safe-area-inset-top)) max(14px, env(safe-area-inset-right)) max(12px, env(safe-area-inset-bottom)) max(14px, env(safe-area-inset-left));
            border: 0;
            border-radius: 0;
            overflow: hidden;
        }
        .${studyBubblesHeader} {
            display: flex;
            align-items: center;
            flex-wrap: wrap;
            gap: 10px;
            min-height: 42px;
        }
        .${studyBubblesTitle} {
            flex: 1 1 auto;
            font-size: 17px;
            font-weight: 800;
            letter-spacing: .03em;
        }
        .${studyBubblesHud} {
            display: flex;
            align-items: center;
            flex-wrap: wrap;
            gap: 8px;
        }
        .${studyBubblesBadge} {
            padding: 5px 11px;
            border: 1px solid rgba(186, 230, 253, .22);
            border-radius: 999px;
            background: rgba(15, 23, 42, .55);
            color: rgba(241, 245, 249, .9);
            font-size: 13px;
            font-weight: 600;
            font-variant-numeric: tabular-nums;
        }
        .${studyBubblesLives} {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            padding: 5px 11px;
            border: 1px solid rgba(251, 113, 133, .28);
            border-radius: 999px;
            background: rgba(15, 23, 42, .55);
            font-size: 15px;
            line-height: 1;
            transition: border-color 180ms ease, background 180ms ease, box-shadow 180ms ease, transform 180ms ease;
        }
        .${studyBubblesLivesHurt} {
            border-color: rgba(248, 113, 113, .95);
            background: rgba(127, 29, 29, .78);
            box-shadow: 0 0 18px rgba(239, 68, 68, .65);
            transform: scale(1.08);
        }
        .${studyBubblesHeart} {
            display: inline-block;
            color: #fb7185;
            text-shadow: 0 0 10px rgba(251, 113, 133, .55);
            transition: transform 180ms ease, opacity 180ms ease, filter 180ms ease;
        }
        .${studyBubblesHeartLost} {
            opacity: .26;
            filter: grayscale(1);
            text-shadow: none;
            transform: scale(.86);
        }
        .${studyBubblesIconButton} {
            display: grid;
            place-items: center;
            min-width: 40px;
            min-height: 40px;
            padding: 0 10px;
            border: 1px solid rgba(255, 255, 255, .2);
            border-radius: 14px;
            background: rgba(255, 255, 255, .1);
            color: #fff;
            font: inherit;
            font-size: 20px;
            cursor: pointer;
            transition: transform 140ms ease, background 140ms ease;
        }
        .${studyBubblesIconButton}:hover { background: rgba(255, 255, 255, .18); }
        .${studyBubblesIconButton}:active { transform: scale(.94); }
        .${studyBubblesStage} {
            position: relative;
            display: flex;
            flex-direction: column;
            flex: 1 1 auto;
            min-height: clamp(540px, 72vh, 820px);
            border-radius: 22px;
            overflow: hidden;
            border: 1px solid rgba(186, 230, 253, .18);
            box-shadow: inset 0 1px 0 rgba(255, 255, 255, .08);
            user-select: none;
        }
        .${studyBubblesFullscreen} .${studyBubblesStage} {
            flex: 1 1 auto;
            min-height: 0;
        }
        .${studyBubblesStageHurt} {
            border-color: rgba(248, 113, 113, .88);
            box-shadow: 0 0 28px rgba(220, 38, 38, .55);
            animation: study-bubbles-hurt 520ms cubic-bezier(.36, .07, .19, .97);
        }
        .${studyBubblesStageHurtAlt} {
            border-color: rgba(248, 113, 113, .88);
            box-shadow: 0 0 28px rgba(220, 38, 38, .55);
            animation: study-bubbles-hurt-alt 520ms cubic-bezier(.36, .07, .19, .97);
        }
        .${studyBubblesStageHurt}::after,
        .${studyBubblesStageHurtAlt}::after {
            content: "";
            position: absolute;
            inset: 0;
            z-index: 4;
            pointer-events: none;
            box-shadow: inset 0 0 64px rgba(239, 68, 68, .72);
            border: 2px solid rgba(252, 165, 165, .62);
            border-radius: inherit;
        }
        @keyframes study-bubbles-hurt {
            0%, 100% { transform: translate3d(0, 0, 0); }
            14% { transform: translate3d(-8px, 0, 0); }
            28% { transform: translate3d(7px, 0, 0); }
            44% { transform: translate3d(-5px, 0, 0); }
            60% { transform: translate3d(4px, 0, 0); }
            78% { transform: translate3d(-2px, 0, 0); }
        }
        @keyframes study-bubbles-hurt-alt {
            0%, 100% { transform: translate3d(0, 0, 0); }
            14% { transform: translate3d(8px, 0, 0); }
            28% { transform: translate3d(-7px, 0, 0); }
            44% { transform: translate3d(5px, 0, 0); }
            60% { transform: translate3d(-4px, 0, 0); }
            78% { transform: translate3d(2px, 0, 0); }
        }
        .${studyBubblesSky} {
            position: relative;
            container-type: inline-size;
            flex: 1 1 auto;
            min-height: 430px;
            overflow: hidden;
            background:
                radial-gradient(circle at 84% 16%, rgba(224, 242, 254, .18) 0%, rgba(125, 211, 252, .06) 22%, transparent 46%),
                radial-gradient(ellipse at 25% 88%, rgba(56, 189, 248, .10) 0%, transparent 52%),
                linear-gradient(180deg, #05091a 0%, #0b1535 38%, #132550 74%, #1d3c5e 100%);
        }
        .${studyBubblesSkyHurtFlash} {
            position: absolute;
            inset: 0;
            z-index: 1;
            pointer-events: none;
            background:
                radial-gradient(circle at 50% 44%, rgba(220, 38, 38, .66) 0%, rgba(153, 27, 27, .86) 50%, rgba(69, 10, 10, .96) 100%),
                linear-gradient(180deg, #4c0519 0%, #7f1d1d 52%, #450a0a 100%);
            box-shadow: inset 0 0 110px rgba(248, 113, 113, .78);
            animation: study-bubbles-sky-hurt-flash 750ms cubic-bezier(.16, .84, .32, 1) forwards;
        }
        @keyframes study-bubbles-sky-hurt-flash {
            0% { opacity: 0; }
            12% { opacity: .96; }
            32% { opacity: .82; }
            52% { opacity: .90; }
            100% { opacity: 0; }
        }
        .${studyBubblesFullscreen} .${studyBubblesSky} {
            min-height: 0;
        }
        .${studyBubblesMoon} {
            position: absolute;
            top: 22px;
            right: 7%;
            width: 38px;
            height: 38px;
            border-radius: 50%;
            box-shadow: -9px 5px 0 0 rgba(254, 249, 195, .86);
            filter: drop-shadow(0 0 14px rgba(254, 240, 138, .42));
            pointer-events: none;
            opacity: .9;
        }
        .${studyBubblesStar} {
            position: absolute;
            border-radius: 50%;
            background: #f8fafc;
            box-shadow: 0 0 6px rgba(224, 242, 254, .88);
            pointer-events: none;
            animation: study-bubbles-twinkle var(--twinkle-duration, 3.2s) ease-in-out var(--twinkle-delay, 0s) infinite;
        }
        .${studyBubblesLowFps} .${studyBubblesStar} { animation: none; }
        @keyframes study-bubbles-twinkle {
            0%, 100% { opacity: .24; transform: scale(.78); }
            50% { opacity: 1; transform: scale(1.22); }
        }
        .${studyBubblesItem} {
            position: absolute;
            left: 0;
            z-index: 2;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            box-sizing: border-box;
            width: max-content;
            max-width: min(480px, 48%);
            min-width: 132px;
            min-height: 74px;
            padding: 18px 32px;
            border: 1.5px solid rgba(224, 242, 254, .62);
            border-radius: 999px;
            background:
                radial-gradient(circle at 26% 24%, rgba(255, 255, 255, .42) 0%, rgba(255, 255, 255, .12) 26%, transparent 50%),
                radial-gradient(circle at 74% 78%, rgba(196, 181, 253, .28) 0%, rgba(56, 189, 248, .16) 55%, rgba(15, 23, 42, .34) 100%);
            box-shadow:
                inset 0 2px 6px rgba(255, 255, 255, .38),
                inset 0 -3px 8px rgba(56, 189, 248, .24),
                0 6px 18px rgba(2, 8, 28, .36);
            backdrop-filter: blur(3px);
            color: #ffffff;
            font: inherit;
            font-size: clamp(24px, 2.7vw, 30px);
            font-weight: 700;
            line-height: 1.28;
            text-align: center;
            text-shadow: 0 1px 6px rgba(3, 7, 22, .92), 0 0 2px rgba(3, 7, 22, .95);
            cursor: pointer;
            will-change: transform;
            transition: border-color 140ms ease, box-shadow 140ms ease;
        }
        .${studyBubblesLowFps} .${studyBubblesItem} { backdrop-filter: none; }
        .${studyBubblesItem}::before {
            content: "";
            position: absolute;
            top: 7px;
            left: 16%;
            width: 28%;
            height: 6px;
            border-radius: 999px;
            background: rgba(255, 255, 255, .52);
            pointer-events: none;
        }
        .${studyBubblesItem}:hover {
            border-color: rgba(255, 255, 255, .92);
            box-shadow:
                inset 0 2px 8px rgba(255, 255, 255, .52),
                inset 0 -3px 10px rgba(125, 211, 252, .34),
                0 0 18px rgba(125, 211, 252, .34);
        }
        .${studyBubblesItem}:focus-visible {
            outline: 2px solid #bae6fd;
            outline-offset: 3px;
        }
        .${studyBubblesItemText} {
            position: relative;
            z-index: 1;
            overflow-wrap: break-word;
        }
        .${studyBubblesItemWrong} {
            border-color: rgba(251, 113, 133, .95);
            box-shadow:
                inset 0 0 14px rgba(244, 63, 94, .45),
                0 0 18px rgba(244, 63, 94, .42);
            animation: study-bubbles-wrong-wobble 360ms ease;
        }
        @keyframes study-bubbles-wrong-wobble {
            0%, 100% { filter: none; }
            25% { filter: hue-rotate(-25deg) brightness(1.08); }
            50% { filter: hue-rotate(-35deg) brightness(1.12); }
        }
        .${studyBubblesItemPopping} {
            pointer-events: none;
            border-color: rgba(186, 230, 253, .95);
            animation: study-bubbles-pop-body 360ms cubic-bezier(.16, .84, .32, 1) forwards;
        }
        @keyframes study-bubbles-pop-body {
            0% { opacity: 1; filter: brightness(1.25); }
            35% { opacity: .88; filter: brightness(1.55); }
            100% { opacity: 0; filter: brightness(1.8); }
        }
        .${studyBubblesPopRing} {
            position: absolute;
            inset: -6px;
            border: 2px solid rgba(186, 230, 253, .92);
            border-radius: 999px;
            pointer-events: none;
            animation: study-bubbles-pop-ring 360ms ease-out forwards;
        }
        @keyframes study-bubbles-pop-ring {
            0% { transform: scale(.86); opacity: 1; }
            100% { transform: scale(1.42); opacity: 0; }
        }
        .${studyBubblesPopDroplet} {
            position: absolute;
            left: 50%;
            top: 50%;
            width: 10px;
            height: 10px;
            margin: -5px 0 0 -5px;
            border-radius: 50%;
            background: radial-gradient(circle, #ffffff 0%, #7dd3fc 70%, transparent 100%);
            box-shadow: 0 0 8px rgba(125, 211, 252, .9);
            pointer-events: none;
            animation: study-bubbles-pop-droplet 360ms ease-out forwards;
        }
        @keyframes study-bubbles-pop-droplet {
            0% { transform: translate(0, 0) scale(1); opacity: 1; }
            100% { transform: translate(var(--dx, 0px), var(--dy, 0px)) scale(.2); opacity: 0; }
        }
        .${studyBubblesLifeToast} {
            position: absolute;
            top: 14px;
            left: 50%;
            z-index: 4;
            padding: 6px 14px;
            border: 1px solid rgba(134, 239, 172, .6);
            border-radius: 999px;
            background: rgba(20, 83, 45, .86);
            color: #dcfce7;
            font-size: 14px;
            font-weight: 800;
            pointer-events: none;
            animation: study-bubbles-life-toast 1.1s ease forwards;
        }
        @keyframes study-bubbles-life-toast {
            0% { opacity: 0; transform: translate(-50%, 8px) scale(.9); }
            22% { opacity: 1; transform: translate(-50%, 0) scale(1.04); }
            80% { opacity: 1; transform: translate(-50%, -4px) scale(1); }
            100% { opacity: 0; transform: translate(-50%, -12px) scale(.96); }
        }
        .${studyBubblesGround} {
            position: relative;
            z-index: 3;
            flex: 0 0 auto;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 8px;
            min-height: 102px;
            padding: 22px 18px 18px;
            background: linear-gradient(180deg, #1f5a34 0%, #174728 46%, #0f311b 100%);
            border-top: 2px solid rgba(134, 239, 172, .28);
            box-shadow: 0 -10px 28px rgba(5, 20, 12, .52);
        }
        .${studyBubblesGrassHills} {
            position: absolute;
            top: -18px;
            left: -4%;
            right: -4%;
            height: 24px;
            pointer-events: none;
            background:
                radial-gradient(ellipse 32% 100% at 18% 100%, #24663b 96%, transparent 100%),
                radial-gradient(ellipse 38% 100% at 54% 100%, #1f5a34 96%, transparent 100%),
                radial-gradient(ellipse 34% 100% at 86% 100%, #276c3f 96%, transparent 100%);
        }
        .${studyBubblesGrassBlades} {
            position: absolute;
            top: -11px;
            left: 0;
            right: 0;
            height: 14px;
            pointer-events: none;
            opacity: .92;
            background-image: repeating-linear-gradient(
                -72deg,
                transparent 0px,
                transparent 6px,
                #34844f 6px,
                #34844f 8px,
                transparent 8px,
                transparent 13px,
                #2a6f42 13px,
                #2a6f42 15px
            );
        }
        .${studyBubblesPromptCard} {
            position: relative;
            z-index: 1;
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 7px;
            max-width: min(760px, 94%);
            padding: 10px 20px;
            border: 1px solid rgba(187, 247, 208, .26);
            border-radius: 18px;
            background: rgba(9, 28, 16, .62);
            backdrop-filter: blur(6px);
            text-align: center;
        }
        .${studyBubblesPromptText} {
            margin: 0;
            color: #f0fdf4;
            font-size: clamp(16px, 2.2vw, 23px);
            font-weight: 780;
            line-height: 1.32;
            text-shadow: 0 2px 8px rgba(0, 0, 0, .65);
        }
        .${studyBubblesPromptDots} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
        }
        .${studyBubblesPromptDot} {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background: rgba(187, 247, 208, .24);
            border: 1px solid rgba(187, 247, 208, .44);
            transition: background 180ms ease, transform 180ms ease;
        }
        .${studyBubblesPromptDotDone} {
            background: #4ade80;
            border-color: #86efac;
            box-shadow: 0 0 8px rgba(74, 222, 128, .65);
            transform: scale(1.12);
        }
        .${studyBubblesOverlay} {
            position: absolute;
            inset: 0;
            z-index: 5;
            display: grid;
            place-items: center;
            padding: 20px;
            background: rgba(5, 10, 26, .58);
            backdrop-filter: blur(5px);
        }
        .${studyBubblesOverlayCard} {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 14px;
            max-width: 440px;
            padding: 26px 24px;
            border: 1px solid rgba(186, 230, 253, .26);
            border-radius: 24px;
            background: rgba(12, 22, 52, .84);
            box-shadow: 0 18px 44px rgba(2, 6, 23, .55);
            text-align: center;
        }
        .${studyBubblesOverlayTitle} {
            margin: 0;
            color: #f8fafc;
            font-size: clamp(20px, 3vw, 28px);
            font-weight: 850;
            line-height: 1.25;
        }
        .${studyBubblesOverlayHint} {
            margin: 0;
            color: rgba(226, 232, 240, .86);
            font-size: 15px;
            line-height: 1.48;
        }
        .${studyBubblesPrimary} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-height: 46px;
            padding: 10px 24px;
            border: 1px solid rgba(224, 242, 254, .78);
            border-radius: 999px;
            background: linear-gradient(135deg, #bae6fd 0%, #7dd3fc 52%, #86efac 100%);
            color: #082032;
            font: inherit;
            font-size: 15px;
            font-weight: 800;
            cursor: pointer;
            box-shadow: 0 8px 24px rgba(2, 8, 28, .34);
            transition: transform 150ms ease, filter 150ms ease;
        }
        .${studyBubblesPrimary}:hover { filter: brightness(1.06); transform: translateY(-1px); }
        .${studyBubblesPrimary}:active { transform: scale(.96); }
        @media (max-width: 560px) {
            .${studyBubblesShell} { min-height: 520px; padding: 10px; border-radius: 20px; }
            .${studyBubblesStage} { min-height: 66vh; border-radius: 17px; }
            .${studyBubblesSky} { min-height: 360px; }
            .${studyBubblesItem} { max-width: min(360px, 74%); min-width: 108px; min-height: 60px; padding: 14px 24px; font-size: 22px; }
            .${studyBubblesGround} { min-height: 88px; padding: 16px 12px 14px; }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyBubblesStar} { animation: none; opacity: .72; }
            .${studyBubblesStageHurt},
            .${studyBubblesStageHurtAlt} { animation: none; }
        }
        .${studyGroupsWrap} {
            display: flex;
            flex-direction: column;
            gap: 18px;
            padding: 4px 0 20px;
        }
        .${studyGroupsList} {
            display: flex;
            flex-direction: column;
            gap: 20px;
        }
        .${studyGroupsCard} {
            display: flex;
            flex-direction: column;
            gap: 16px;
            padding: 22px 24px;
            border-radius: 22px;
            background: var(--study-groups-card-bg);
            border: 1px solid var(--study-groups-card-border);
        }
        .${studyStructuresExample} {
            padding: 11px 13px;
            border-left: 3px solid var(--md-sys-color-primary);
            border-radius: 0 12px 12px 0;
            background: var(--study-groups-item-bg);
        }
        .${studyStructuresVariation} {
            padding: 11px 12px;
            border: 1px solid var(--study-groups-item-border);
            border-radius: 12px;
            background: var(--study-groups-item-bg);
        }
        .${studyGroupsHeader} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: space-between;
            gap: 8px 12px;
        }
        .${studyGroupsTitle} {
            margin: 0;
            font-size: 19px;
            font-weight: 700;
            line-height: 1.3;
            color: var(--md-sys-color-on-surface);
        }
        .${studyGroupsMetaRow} {
            display: inline-flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
        }
        .${studyGroupsBadge} {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            padding: 4px 11px;
            border-radius: 999px;
            font-size: 12px;
            font-weight: 600;
            line-height: 1.25;
            background: var(--study-groups-meta-bg);
            color: var(--study-groups-meta-fg);
        }
        .${studyGroupsItems} {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(175px, 1fr));
            gap: 14px;
        }
        .${studyGroupsSequence} {
            display: flex;
            flex-wrap: wrap;
            align-items: stretch;
            gap: 12px 10px;
        }
        .${studyGroupsArrow} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            align-self: center;
            color: var(--md-sys-color-on-surface-variant);
            opacity: 0.65;
            font-size: 18px;
            padding: 0 2px;
            user-select: none;
        }
        .${studyGroupsItem} {
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            justify-content: space-between;
            gap: 10px;
            padding: 15px 17px;
            border-radius: 16px;
            background: var(--study-groups-item-bg);
            border: 1.5px solid var(--study-groups-item-border);
            color: var(--md-sys-color-on-surface);
            font: inherit;
            text-align: left;
            cursor: pointer;
            transition: transform 140ms ease, background-color 140ms ease, border-color 140ms ease, box-shadow 140ms ease;
        }
        .${studyGroupsItemOrdered} {
            flex: 1 1 160px;
            min-width: 148px;
        }
        .${studyGroupsItem}:hover {
            background: var(--study-groups-item-hover-bg);
            border-color: var(--md-sys-color-primary);
            transform: translateY(-1px);
        }
        .${studyGroupsItem}:active {
            transform: scale(0.985);
        }
        .${studyGroupsItem}:focus-visible {
            outline: 2px solid var(--md-sys-color-primary);
            outline-offset: 2px;
        }
        .${studyGroupsItemMatch} {
            background: var(--study-groups-match-bg);
            border: 2px solid var(--study-groups-match-border);
            box-shadow: 0 4px 14px var(--md-shadow);
        }
        .${studyGroupsItemMatch}:hover {
            background: var(--study-groups-match-bg);
        }
        .${studyGroupsItemActive} {
            border-color: var(--md-sys-color-primary);
            box-shadow: 0 0 0 3px var(--study-groups-meta-bg);
        }
        .${studyGroupsItemTop} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 8px;
            width: 100%;
        }
        .${studyGroupsEmoji} {
            font-size: 24px;
            line-height: 1.2;
        }
        .${studyGroupsItemTrailing} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            margin-left: auto;
        }
        .${studyGroupsInSessionBadge} {
            display: inline-flex;
            align-items: center;
            gap: 3px;
            padding: 3px 9px;
            border-radius: 999px;
            font-size: 11px;
            font-weight: 700;
            line-height: 1.2;
            background: var(--study-groups-match-badge-bg);
            color: var(--study-groups-match-badge-fg);
        }
        .${studyGroupsSpeakIcon} {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            color: var(--md-sys-color-on-surface-variant);
            opacity: 0.72;
            font-size: 18px;
        }
        .${studyGroupsWord} {
            font-size: 20px;
            font-weight: 700;
            line-height: 1.35;
            color: var(--md-sys-color-on-surface);
            overflow-wrap: anywhere;
            word-break: break-word;
        }
        .${studyGroupsGloss} {
            font-size: 14px;
            font-weight: 500;
            line-height: 1.4;
            color: var(--md-sys-color-on-surface-variant);
            overflow-wrap: anywhere;
        }
        .${studyGroupsNote} {
            display: flex;
            align-items: flex-start;
            gap: 8px;
            margin: 0;
            padding: 12px 15px;
            border-radius: 14px;
            background: var(--study-groups-note-bg);
            color: var(--md-sys-color-on-surface-variant);
            font-size: 13.5px;
            line-height: 1.5;
        }
        .${studyGroupsEmpty} {
            padding: 24px 20px;
            border-radius: 18px;
            background: var(--study-groups-card-bg);
            border: 1px solid var(--study-groups-card-border);
            color: var(--md-sys-color-on-surface-variant);
            text-align: center;
            font-size: 15px;
            line-height: 1.5;
        }
        .${studyWordEmojiRow} {
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            gap: 5px;
            margin: 3px 0 8px;
            font-size: 25px;
            line-height: 1.25;
        }
        .${studyVisualizeEmojiRow} {
            position: absolute;
            z-index: 4;
            top: 16px;
            left: 50%;
            display: flex;
            gap: 8px;
            transform: translateX(-50%);
            padding: 8px 14px;
            border: 1px solid rgba(255, 255, 255, .36);
            border-radius: 999px;
            background: rgba(15, 20, 33, .54);
            box-shadow: 0 5px 20px rgba(0, 0, 0, .22);
            font-size: 28px;
            line-height: 1;
        }
        .${studyWalkWrap} { display: flex; flex-direction: column; gap: 14px; }
        .${studyWalkStart}, .${studyWalkMessage} {
            display: flex;
            min-height: 330px;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 12px;
            padding: 28px;
            border: 1px solid rgba(88, 125, 166, .2);
            border-radius: 24px;
            background: linear-gradient(165deg, #eaf5ff, #f8fbff 60%, #eef4fa);
            color: #233447;
            text-align: center;
        }
        .${studyWalkIcon} { font-size: 48px; }
        .${studyWalkTitle} { margin: 0; font-size: 24px; font-weight: 750; }
        .${studyWalkHint} { max-width: 580px; margin: 0; color: #4b5c6e; line-height: 1.55; }
        .${studyWalkPrimary} {
            min-height: 46px;
            padding: 11px 22px;
            border: 0;
            border-radius: 999px;
            background: #355f8a;
            color: #fff;
            font: inherit;
            font-weight: 700;
            cursor: pointer;
        }
        .${studyWalkStage} {
            position: relative;
            min-height: min(62vh, 590px);
            overflow: hidden;
            border: 1px solid rgba(94, 132, 169, .28);
            border-radius: 26px;
            background: linear-gradient(180deg, #9bc9ec 0%, #d7edfc 66%, #f8f6e8 100%);
            box-shadow: inset 0 0 80px rgba(255, 255, 255, .28), 0 12px 32px rgba(28, 54, 80, .12);
        }
        .${studyWalkSky} { position: absolute; inset: 0; overflow: hidden; cursor: pointer; }
        .${studyWalkStageLabel} {
            position: absolute;
            z-index: 2;
            top: 16px;
            left: 18px;
            margin: 0;
            padding: 6px 12px;
            border-radius: 999px;
            background: rgba(255, 255, 255, .48);
            color: #1d3852;
            font-size: 12px;
            font-weight: 800;
            letter-spacing: .07em;
            text-transform: uppercase;
            pointer-events: none;
            user-select: none;
        }
        .${studyWalkToken} {
            position: absolute;
            top: 53%;
            z-index: 1;
            white-space: nowrap;
            transform: translate(-50%, -50%);
            will-change: left;
            pointer-events: none;
        }
        .${studyWalkEmoji} {
            display: inline-block;
            animation: study-walk-emoji-bob ease-in-out infinite;
        }
        .${studyWalkQuestion}, .${studyWalkWord} {
            min-width: 72px;
            padding: 12px 18px;
            border: 2px solid rgba(255, 255, 255, .76);
            border-radius: 999px;
            background: rgba(255, 255, 255, .82);
            color: #1e3348;
            font: inherit;
            font-size: clamp(24px, 4vw, 36px);
            font-weight: 750;
            text-align: center;
            box-shadow: 0 10px 24px rgba(31, 57, 78, .18);
        }
        .${studyWalkQuestion} {
            appearance: none;
            -webkit-appearance: none;
            z-index: 2;
            line-height: 1.2;
            cursor: pointer;
            pointer-events: auto;
        }
        .${studyWalkQuestion}:disabled { cursor: default; }
        .${studyWalkToken}:not(.${studyWalkWord}):not(.${studyWalkQuestion}) { font-size: clamp(32px, 5vw, 46px); }
        .${studyWalkTapHint} {
            position: absolute;
            top: calc(53% + 70px);
            left: 50%;
            margin: 0;
            padding: 7px 12px;
            border-radius: 999px;
            background: rgba(255, 255, 255, .6);
            color: #243d55;
            font-size: 13px;
            transform: translateX(-50%);
        }
        @keyframes study-walk-emoji-bob {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-12px); }
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyWalkEmoji} { animation: none; }
        }
        @media (max-width: 560px) {
            .${studyGroupsCard} { padding: 18px 16px; border-radius: 18px; }
            .${studyGroupsItems} { grid-template-columns: repeat(auto-fill, minmax(145px, 1fr)); gap: 10px; }
            .${studyGroupsItemOrdered} { flex: 1 1 135px; min-width: 130px; }
            .${studyGroupsItem} { padding: 13px 14px; }
            .${studyWalkStage} { min-height: 58vh; border-radius: 19px; }
            .${studyWalkQuestion}, .${studyWalkWord} { min-width: 58px; padding: 10px 12px; }
            .${studyWalkStart}, .${studyWalkMessage} { min-height: 300px; padding: 22px 18px; }
        }
        @media (prefers-color-scheme: dark) {
            .${studyWalkStart}, .${studyWalkMessage} {
                border-color: rgba(175, 202, 231, .16);
                background: linear-gradient(165deg, #1d2937, #202631 60%, #222b35);
                color: #e6edf5;
            }
            .${studyWalkHint} { color: #c1ccda; }
            .${studyWalkStage} { background: linear-gradient(180deg, #315776 0%, #567990 66%, #aaa98d 100%); }
            .${studyWalkStageLabel}, .${studyWalkTapHint} { background: rgba(13, 23, 33, .62); color: #eef5fc; }
            .${studyWalkQuestion}, .${studyWalkWord} { background: rgba(28, 38, 49, .88); color: #f1f5f9; }
        }
        .${studyScenesShell} {
            display: flex;
            flex-direction: column;
            gap: 16px;
            padding: 18px;
            border: 1px solid rgba(201, 168, 119, .28);
            border-radius: 24px;
            background: linear-gradient(155deg, rgba(66, 49, 37, .96), rgba(34, 31, 31, .98));
            color: #fff3df;
            box-shadow: inset 0 1px 0 rgba(255, 242, 217, .08), 0 18px 48px rgba(25, 16, 11, .22);
        }
        .${studyScenesHeading}, .${studyScenesCardHeading} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 14px;
        }
        .${studyScenesEyebrow} {
            color: #d7b989;
            font-size: 11px;
            font-weight: 800;
            letter-spacing: .14em;
            text-transform: uppercase;
        }
        .${studyScenesTitle} { margin: 3px 0 0; color: #fff0d6; font-size: clamp(20px, 3vw, 27px); font-weight: 760; }
        .${studyScenesHint}, .${studyScenesPreparing} { color: #e0cba9; font-size: 13px; }
        .${studyScenesList} {
            display: flex;
            max-height: 74vh;
            flex-direction: column;
            gap: 22px;
            overflow-y: auto;
            padding: 2px 6px 6px 2px;
            overscroll-behavior: contain;
        }
        .${studyScenesCard} { display: flex; flex-direction: column; gap: 10px; }
        .${studyScenesSceneTitle} { margin: 0; color: #fff0d6; font-size: clamp(16px, 2.4vw, 21px); font-weight: 740; }
        .${studyScenesSceneCount} {
            padding: 6px 10px;
            border: 1px solid rgba(231, 205, 166, .24);
            border-radius: 999px;
            color: #ead4b2;
            font-size: 12px;
            white-space: nowrap;
        }
        .${studyScenesStage} {
            position: relative;
            width: 100%;
            aspect-ratio: 16 / 9;
            overflow: hidden;
            border: 1px solid rgba(246, 221, 183, .28);
            border-radius: 18px;
            background: #3c332b;
            box-shadow: 0 12px 30px rgba(11, 8, 6, .3);
            isolation: isolate;
        }
        .${studyScenesImage} { position: absolute; inset: 0; display: block; width: 100%; height: 100%; object-fit: cover; }
        .${studyScenesOverlay} { position: absolute; inset: 0; }
        .${studyScenesBubble} {
            position: absolute;
            z-index: 1;
            display: flex;
            box-sizing: border-box;
            width: max-content;
            max-width: 46%;
            height: auto;
            align-items: center;
            justify-content: center;
            gap: 7px;
            padding: clamp(3px, .7vw, 9px);
            border: 1px solid rgba(255, 255, 255, .86);
            border-radius: 18px 18px 18px 5px;
            background: rgba(255, 248, 231, .64);
            color: #352a20;
            box-shadow: 0 4px 12px rgba(22, 14, 8, .2);
            cursor: pointer;
            transition: transform .16s ease, background .16s ease, box-shadow .16s ease;
        }
        .${studyScenesBubble}:hover, .${studyScenesBubbleActive} {
            z-index: 2;
            background: rgba(255, 250, 239, .97);
            box-shadow: 0 8px 24px rgba(22, 14, 8, .34);
            transform: scale(1.035);
        }
        .${studyScenesBubbleMarker} { font-size: clamp(13px, 2.5vw, 25px); line-height: 1; }
        .${studyScenesBubbleText} {
            display: block;
            flex: 1 1 auto;
            min-width: 0;
            font-size: clamp(10px, 1.3vw, 16px);
            font-weight: 690;
            line-height: 1.35;
            text-align: left;
            overflow-wrap: anywhere;
            white-space: normal;
        }
        .${studyScenesReplay} {
            display: inline-flex;
            flex: 0 0 auto;
            align-items: center;
            justify-content: center;
            width: clamp(23px, 3vw, 34px);
            height: clamp(23px, 3vw, 34px);
            border: 0;
            border-radius: 50%;
            background: rgba(126, 87, 47, .12);
            color: #654624;
            cursor: pointer;
        }
        .${studyScenesPlaceholder}, .${studyScenesStatus} {
            display: flex;
            min-height: 170px;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 12px;
            color: #f0dfc5;
            text-align: center;
        }
        .${studyScenesPlaceholder} { position: absolute; inset: 0; min-height: 0; background: radial-gradient(ellipse at 50% 30%, rgba(201, 157, 101, .25), transparent 70%); }
        .${studyScenesPlaceholder} > span, .${studyScenesStatus} > span { font-size: 36px; }
        .${studyScenesStatus} { min-height: 260px; border: 1px solid rgba(246, 221, 183, .16); border-radius: 18px; }
        .${studyScenesStatus} > p { max-width: 560px; margin: 0; line-height: 1.55; }
        .${studyScenesRetry} {
            min-height: 38px;
            padding: 8px 14px;
            border: 1px solid rgba(238, 210, 170, .42);
            border-radius: 999px;
            background: rgba(226, 186, 128, .18);
            color: #fff0d6;
            font: inherit;
            font-weight: 700;
            cursor: pointer;
        }
        .${studyMeshShell} {
            display: flex;
            flex-direction: column;
            gap: 14px;
            padding: 18px;
            border: 1px solid rgba(150, 170, 208, .26);
            border-radius: 24px;
            background: linear-gradient(155deg, rgba(28, 36, 58, .96), rgba(17, 21, 34, .98));
            color: #e6ecf8;
            box-shadow: inset 0 1px 0 rgba(226, 234, 255, .07), 0 18px 48px rgba(6, 9, 20, .26);
        }
        .${studyMeshHeading} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 14px;
        }
        .${studyMeshHeading} > div:first-child { display: flex; flex-direction: column; gap: 4px; }
        .${studyMeshEyebrow} {
            color: #a9b8dd;
            font-size: 11px;
            font-weight: 800;
            letter-spacing: .14em;
            text-transform: uppercase;
        }
        .${studyMeshTitle} { color: #eef2ff; font-size: clamp(18px, 3vw, 25px); font-weight: 760; line-height: 1.2; }
        .${studyMeshHint} { color: #b9c4de; font-size: 13px; line-height: 1.5; }
        .${studyMeshSky} { position: relative; }
        .${studyMeshStar} {
            position: absolute;
            width: 22px;
            height: 22px;
            border-radius: 50%;
            cursor: pointer;
            touch-action: manipulation;
        }
        .${studyMeshStar}:not(.${studyMeshStarInert}):hover, .${studyMeshStarPreview} {
            box-shadow: 0 0 0 2px var(--mesh-ink, #e6ecf8);
        }
        .${studyMeshStar}:focus-visible { outline: 3px solid var(--mesh-ink, #e6ecf8); outline-offset: 2px; }
        .${studyMeshStarInert} { cursor: default; }
        .${studyMeshCanvas} {
            display: block;
            width: 100%;
            height: clamp(150px, 24vh, 230px);
            border: 1px solid rgba(160, 180, 220, .2);
            border-radius: 18px;
            background: radial-gradient(ellipse at 50% 30%, rgba(88, 112, 176, .22), rgba(13, 17, 29, .82));
        }
        .${studyMeshStudySet} { display: flex; flex-wrap: wrap; gap: 8px; }
        .${studyMeshSeedChip} {
            min-height: 34px;
            max-width: 100%;
            padding: 6px 12px;
            overflow: hidden;
            border: 1px solid rgba(170, 190, 232, .26);
            border-radius: 999px;
            background: rgba(120, 142, 198, .12);
            color: #d9e2f7;
            font: inherit;
            font-size: 13px;
            text-overflow: ellipsis;
            white-space: nowrap;
            cursor: pointer;
            transition: background .16s ease, border-color .16s ease;
        }
        .${studyMeshSeedChip}:hover { background: rgba(140, 164, 220, .22); }
        .${studyMeshSeedChipActive} {
            border-color: rgba(214, 228, 255, .72);
            background: rgba(168, 190, 246, .3);
            color: #f4f7ff;
            font-weight: 720;
        }
        .${studyMeshSpecimen} {
            position: sticky;
            top: 0;
            z-index: 3;
            display: flex;
            flex-direction: column;
            gap: 8px;
            padding: 16px;
            border: 1px solid rgba(168, 188, 230, .22);
            border-radius: 18px;
            background: linear-gradient(160deg, rgba(30, 39, 63, .98), rgba(20, 26, 44, .98));
            box-shadow: 0 10px 26px rgba(6, 9, 20, .34);
        }
        @keyframes study-mesh-chunk-enter {
            from { opacity: 0; transform: translateY(-7px) scale(.86); padding-left: 0; padding-right: 0; }
            to { opacity: 1; transform: none; padding-left: 5px; padding-right: 5px; }
        }
        @keyframes study-mesh-chunk-replace {
            from { opacity: 0; transform: perspective(240px) rotateX(-62deg); }
            to { opacity: 1; transform: none; }
        }
        @keyframes study-mesh-chunk-exit {
            from { opacity: 1; transform: none; padding-left: 5px; padding-right: 5px; }
            to { opacity: 0; transform: translateY(5px) scale(.84); padding-left: 0; padding-right: 0; }
        }
        .${studyMeshReading} { color: #b9c6e6; font-size: 14px; }
        .${studyMeshGloss} { color: #cfd8ee; font-size: 14px; font-style: italic; }
        .${studyMeshGlossPartial} {
            margin-left: 8px;
            padding: 1px 7px;
            border: 1px solid rgba(240, 196, 116, .45);
            border-radius: 999px;
            color: #f4d59a;
            font-size: 11px;
            font-style: normal;
            font-weight: 700;
            letter-spacing: .04em;
        }
        .${studyMeshTags} { display: flex; flex-wrap: wrap; gap: 6px; }
        .${studyMeshTag} {
            padding: 3px 9px;
            border: 1px solid rgba(178, 196, 236, .3);
            border-radius: 999px;
            color: #c6d2ee;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: .05em;
            text-transform: uppercase;
        }
        .${studyMeshTagNegative} { border-color: rgba(238, 158, 158, .5); color: #f0bcbc; }
        .${studyMeshXray} { display: flex; flex-wrap: wrap; align-items: baseline; }
        /* An fr column animates to and from the word's own width, so neighbours slide instead of jumping.
           Padding and spacing live outside that column, so they collapse alongside it. */
        .${studyMeshPiece} { display: inline-grid; grid-template-columns: 1fr; margin-right: 2px; }
        .${studyMeshPieceEnter} { animation: study-mesh-piece-open .22s cubic-bezier(.22, .9, .3, 1); }
        .${studyMeshPieceExit} { animation: study-mesh-piece-close .18s ease forwards; }
        @keyframes study-mesh-piece-open {
            from { grid-template-columns: 0fr; margin-right: 0; }
            to { grid-template-columns: 1fr; margin-right: 2px; }
        }
        @keyframes study-mesh-piece-close {
            from { grid-template-columns: 1fr; margin-right: 2px; }
            to { grid-template-columns: 0fr; margin-right: 0; }
        }
        .${studyMeshChunk} {
            min-width: 0;
            padding: 2px 5px;
            overflow: hidden;
            border-radius: 7px;
            font-size: clamp(15px, 2.2vw, 20px);
            font-weight: 680;
            white-space: pre;
        }
        .${studyMeshChunkEnter} { animation: study-mesh-chunk-enter .22s cubic-bezier(.22, .9, .3, 1); }
        .${studyMeshChunkReplace} { animation: study-mesh-chunk-replace .24s cubic-bezier(.22, .9, .3, 1); }
        .${studyMeshChunkExit} {
            animation: study-mesh-chunk-exit .18s ease forwards;
            pointer-events: none;
        }
        .${studyMeshRoleTime} { --mesh-tint: rgba(148, 190, 226, .16); --mesh-ink: #a9d3f0; }
        .${studyMeshRoleSubject} { --mesh-tint: rgba(150, 214, 176, .16); --mesh-ink: #a9e0be; }
        .${studyMeshRoleVerb} { --mesh-tint: rgba(238, 186, 130, .18); --mesh-ink: #f2c795; }
        .${studyMeshRoleObject} { --mesh-tint: rgba(206, 166, 232, .16); --mesh-ink: #d9b7f0; }
        .${studyMeshRoleModal} { --mesh-tint: rgba(232, 160, 184, .16); --mesh-ink: #f0b3c2; }
        .${studyMeshRoleParticle} { --mesh-tint: rgba(176, 190, 216, .16); --mesh-ink: #c3cee2; }
        .${studyMeshRolePunct} { --mesh-ink: #9aa6c0; }
        .${studyMeshChunk} { background: var(--mesh-tint, none); color: var(--mesh-ink, inherit); }
        .${studyMeshDeck} { display: flex; flex-direction: column; gap: 10px; }
        .${studyMeshDeckGroup} { display: flex; flex-direction: column; gap: 5px; }
        .${studyMeshDeckLabel} {
            color: #9dabd0;
            font-size: 10px;
            font-weight: 800;
            letter-spacing: .13em;
            text-transform: uppercase;
        }
        .${studyMeshDeckChips} { display: flex; flex-wrap: wrap; gap: 7px; }
        .${studyMeshChip} {
            display: inline-flex;
            flex-direction: column;
            align-items: flex-start;
            gap: 1px;
            min-height: 40px;
            padding: 6px 13px;
            border: 1px solid rgba(170, 190, 232, .28);
            border-radius: 14px;
            background: var(--mesh-tint, rgba(118, 140, 196, .14));
            color: var(--mesh-ink, #e2e9fa);
            font: inherit;
            text-align: left;
            cursor: pointer;
            touch-action: manipulation;
            transition: transform .14s ease, background .14s ease;
        }
        .${studyMeshChip}:hover { background: rgba(142, 166, 222, .24); transform: translateY(-1px); }
        .${studyMeshChipAdd} { border-color: rgba(150, 214, 176, .44); }
        .${studyMeshChipRemove} { border-color: rgba(238, 158, 158, .44); }
        .${studyMeshChipReplace} { border-color: rgba(238, 200, 140, .44); }
        .${studyMeshChipPreview} { background: rgba(168, 190, 246, .34); transform: translateY(-2px); }
        .${studyMeshChipSelected} {
            border-color: rgba(226, 236, 255, .82);
            background: rgba(176, 198, 250, .34);
            color: #f6f9ff;
            box-shadow: inset 0 0 0 1px rgba(226, 236, 255, .28);
        }
        .${studyMeshChipSelected} .${studyMeshChipSublabel} { color: #d3ddf6; }
        .${studyMeshChipLabel} { font-size: 14px; font-weight: 700; }
        .${studyMeshChipSublabel} { color: #a8b5d6; font-size: 11px; }
        .${studyMeshControls} { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; }
        .${studyMeshControl} {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            min-height: 36px;
            padding: 7px 13px;
            border: 1px solid rgba(174, 194, 236, .34);
            border-radius: 999px;
            background: rgba(122, 144, 200, .16);
            color: #e4eafb;
            font: inherit;
            font-size: 13px;
            font-weight: 700;
            cursor: pointer;
        }
        .${studyMeshControl}:disabled { opacity: .42; cursor: default; }
        .${studyMeshControlActive} { border-color: rgba(214, 228, 255, .7); background: rgba(168, 190, 246, .3); }
        .${studyMeshTrail} { display: flex; flex-wrap: wrap; align-items: center; gap: 5px; }
        .${studyMeshTrailStep} {
            padding: 3px 9px;
            border-radius: 999px;
            background: rgba(120, 142, 198, .14);
            color: #b6c2e0;
            font-size: 12px;
        }
        .${studyMeshTrailStepCurrent} { background: rgba(168, 190, 246, .3); color: #f2f6ff; font-weight: 720; }
        .${studyMeshCoverage} { color: #a9b6d8; font-size: 12px; }
        .${studyMeshPartial} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: space-between;
            gap: 10px;
            padding: 10px 14px;
            border: 1px solid rgba(240, 196, 116, .4);
            border-radius: 14px;
            background: rgba(226, 172, 74, .12);
            color: #f4d59a;
            font-size: 13px;
        }
        .${studyMeshStatus} {
            display: flex;
            min-height: 240px;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 14px;
            padding: 28px;
            border: 1px solid rgba(170, 190, 232, .18);
            border-radius: 20px;
            background: radial-gradient(ellipse at 50% 20%, rgba(96, 120, 184, .2), rgba(18, 23, 38, .62));
            color: #cbd6ef;
            text-align: center;
        }
        .${studyMeshStatus} > span { font-size: 40px; }
        .${studyMeshStatus} > p { max-width: 560px; margin: 0; line-height: 1.55; }
        .${studyMeshRetry} {
            min-height: 38px;
            padding: 8px 14px;
            border: 1px solid rgba(198, 214, 250, .44);
            border-radius: 999px;
            background: rgba(150, 174, 232, .2);
            color: #eef3ff;
            font: inherit;
            font-weight: 700;
            cursor: pointer;
        }
        @media (prefers-reduced-motion: reduce) {
            .${studyMeshChip}, .${studyMeshSeedChip} { transition: none; }
            .${studyMeshChip}:hover, .${studyMeshChipPreview} { transform: none; }
            .${studyMeshChunkEnter}, .${studyMeshChunkReplace}, .${studyMeshChunkExit},
            .${studyMeshPieceEnter}, .${studyMeshPieceExit} { animation: none; }
        }
        .${studyGardenShell} {
            display: flex;
            flex-direction: column;
            gap: 14px;
            padding: 18px;
            border: 1px solid rgba(164, 190, 172, .24);
            border-radius: 24px;
            background: linear-gradient(155deg, rgba(28, 48, 43, .96), rgba(15, 29, 27, .98));
            color: #e4eee3;
            box-shadow: inset 0 1px 0 rgba(230, 238, 218, .06), 0 18px 48px rgba(5, 15, 13, .22);
        }
        .${studyGardenStatus} {
            display: flex;
            min-height: 260px;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 14px;
            padding: 28px;
            border: 1px solid rgba(171, 197, 177, .18);
            border-radius: 20px;
            background: radial-gradient(ellipse at 50% 20%, rgba(128, 158, 139, .2), rgba(20, 36, 32, .62));
            color: #d7e3d8;
            text-align: center;
        }
        .${studyGardenStatus} > span { font-size: 40px; filter: drop-shadow(0 0 16px rgba(223, 229, 184, .38)); }
        .${studyGardenStatus} > p { max-width: 560px; margin: 0; line-height: 1.55; }
        .${studyGardenHeading} {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 14px;
        }
        .${studyGardenHeading} > div:first-child { display: flex; flex-direction: column; gap: 4px; }
        .${studyGardenEyebrow} {
            color: #b6c8ad;
            font-size: 11px;
            font-weight: 800;
            letter-spacing: .14em;
            text-transform: uppercase;
        }
        .${studyGardenTitle} { color: #f0ead4; font-size: clamp(18px, 3vw, 25px); font-weight: 760; line-height: 1.2; }
        .${studyGardenActions} { display: inline-flex; align-items: center; gap: 9px; }
        .${studyGardenModeSwitch} { display: flex; justify-content: flex-end; gap: 6px; }
        .${studyGardenModeButton} {
            min-height: 38px;
            padding: 8px 14px;
            border: 1px solid rgba(204, 218, 187, .24);
            border-radius: 999px;
            background: rgba(215, 227, 207, .07);
            color: #dce5d2;
            font: inherit;
            font-size: 13px;
            font-weight: 700;
            cursor: pointer;
        }
        .${studyGardenModeButtonActive} {
            border-color: rgba(218, 226, 173, .58);
            background: rgba(195, 205, 143, .2);
            color: #fff3c4;
        }
        .${studyGardenProgress} {
            padding: 7px 12px;
            border: 1px solid rgba(204, 218, 187, .2);
            border-radius: 999px;
            background: rgba(215, 227, 207, .08);
            color: #dce5d2;
            font-size: 13px;
            font-weight: 750;
            white-space: nowrap;
        }
        .${studyGardenMusic} {
            display: inline-flex;
            width: 38px;
            height: 38px;
            align-items: center;
            justify-content: center;
            border: 1px solid rgba(204, 218, 187, .25);
            border-radius: 50%;
            background: rgba(215, 227, 207, .09);
            color: #e4eee3;
            font: inherit;
            font-size: 18px;
            cursor: pointer;
        }
        .${studyGardenStage} {
            position: relative;
            width: 100%;
            min-height: 300px;
            aspect-ratio: 1 / 1;
            overflow: hidden;
            border: 1px solid rgba(198, 215, 190, .25);
            border-radius: 54px;
            background: #1c302c;
            box-shadow: inset 0 0 45px rgba(8, 18, 15, .55), 0 12px 30px rgba(2, 10, 8, .25);
            isolation: isolate;
        }
        .${studyGardenStage}:fullscreen,
        .${studyGardenStage}:-webkit-full-screen {
            width: 100vw;
            height: 100vh;
            height: 100dvh;
            min-height: 100vh;
            min-height: 100dvh;
            aspect-ratio: auto;
            border: 0;
            border-radius: 0;
            box-shadow: none;
        }
        .${studyGardenCanvas} { display: block; width: 100%; height: 100%; cursor: crosshair; touch-action: none; }
        .${studyGardenTextStage} {
            height: min(72vh, 720px);
            min-height: 320px;
            aspect-ratio: auto;
            overflow: auto;
            padding: clamp(14px, 3vw, 24px);
            box-sizing: border-box;
            border-radius: 24px;
        }
        .${studyGardenTextWorld} { display: grid; gap: 12px; padding-top: 44px; }
        .${studyGardenTextGarden} {
            display: grid;
            gap: 10px;
            padding: 14px;
            border: 1px solid rgba(198, 215, 190, .18);
            border-radius: 18px;
            background: rgba(9, 22, 19, .45);
        }
        .${studyGardenTextGardenTitle} { color: #f0ead4; font-size: 15px; font-weight: 760; }
        .${studyGardenTextGardenComplete} { margin-left: 9px; color: #8ee6a1; font-size: 20px; font-weight: 900; text-shadow: 0 0 12px rgba(90, 227, 124, .45); }
        .${studyGardenTextTholoi} { display: grid; gap: 8px; }
        .${studyGardenTextTholos} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 9px;
            min-height: 48px;
            padding: 6px 8px;
            border: 1px solid rgba(204, 218, 187, .12);
            border-radius: 14px;
            background: rgba(215, 227, 207, .035);
        }
        .${studyGardenTextTholosButton}, .${studyGardenTextConfirm} {
            display: inline-flex;
            min-width: 42px;
            min-height: 42px;
            align-items: center;
            justify-content: center;
            border: 1px solid rgba(204, 218, 187, .24);
            border-radius: 12px;
            background: rgba(215, 227, 207, .1);
            color: #f5edd3;
            font: inherit;
            font-size: 23px;
            cursor: pointer;
        }
        .${studyGardenTextTholosButton}:disabled { opacity: .68; cursor: default; }
        .${studyGardenTextEmojis} { font-size: clamp(22px, 4vw, 30px); letter-spacing: .08em; }
        .${studyGardenTextPhrase} { flex: 1 1 100%; padding: 4px 8px 7px; color: #f7f0d7; font-size: 16px; line-height: 1.45; }
        .${studyGardenTextConfirm} { margin-left: auto; font-size: 20px; }
        .${studyGardenCanvasActions} {
            position: absolute;
            z-index: 5;
            top: 14px;
            right: 14px;
            display: flex;
            align-items: center;
            gap: 8px;
            pointer-events: none;
        }
        .${studyGardenRemaining} {
            padding: 8px 12px;
            border: 1px solid rgba(204, 218, 187, .26);
            border-radius: 999px;
            background: rgba(15, 29, 25, .78);
            color: #eef0d7;
            font-size: 13px;
            font-weight: 780;
            text-shadow: 0 1px 5px rgba(0, 0, 0, .6);
            white-space: nowrap;
            pointer-events: auto;
        }
        .${studyGardenFullscreen} {
            display: inline-flex;
            width: 40px;
            height: 40px;
            align-items: center;
            justify-content: center;
            border: 1px solid rgba(204, 218, 187, .3);
            border-radius: 50%;
            background: rgba(15, 29, 25, .82);
            color: #f0ead4;
            font: inherit;
            font-size: 21px;
            cursor: pointer;
            pointer-events: auto;
        }
        .${studyGardenFullscreen}:focus-visible { outline: 3px solid #f4e3a8; outline-offset: 3px; }
        .${studyGardenPhraseCard} {
            position: absolute;
            z-index: 2;
            display: flex;
            min-width: 72px;
            max-width: min(390px, 78%);
            align-items: center;
            justify-content: center;
            padding: 5px;
            transform: translate(-50%, -145%);
            pointer-events: none;
            animation: study-garden-float 2.6s ease-in-out infinite;
        }
        .${studyGardenPhrase} {
            display: block;
            padding: 10px 15px;
            border: 1px solid rgba(238, 227, 190, .3);
            border-radius: 14px;
            background: rgba(16, 29, 25, .84);
            color: #f5eedb;
            font-size: clamp(15px, 2.6vw, 21px);
            font-weight: 730;
            line-height: 1.35;
            text-align: center;
            box-shadow: 0 8px 24px rgba(6, 14, 11, .38);
        }
        .${studyGardenQuestion} {
            display: inline-flex;
            width: 54px;
            height: 54px;
            align-items: center;
            justify-content: center;
            border: 2px solid rgba(244, 234, 195, .85);
            border-radius: 50%;
            background: rgba(44, 61, 48, .92);
            color: #fff3c9;
            font: inherit;
            font-size: 32px;
            font-weight: 800;
            cursor: pointer;
            pointer-events: auto;
            box-shadow: 0 0 24px rgba(241, 220, 148, .36), 0 7px 20px rgba(4, 12, 9, .4);
        }
        .${studyGardenQuestion}:hover { transform: scale(1.08); background: rgba(76, 91, 62, .96); }
        .${studyGardenQuestion}:focus-visible { outline: 3px solid #f4e3a8; outline-offset: 3px; }
        .${studyGardenAnnouncement} {
            position: absolute;
            z-index: 3;
            top: 18px;
            left: 50%;
            max-width: min(520px, calc(100% - 32px));
            padding: 12px 18px;
            transform: translateX(-50%);
            border: 1px solid rgba(238, 227, 190, .38);
            border-radius: 999px;
            background: rgba(18, 31, 26, .88);
            color: #f5eedb;
            font-size: clamp(13px, 2.4vw, 17px);
            font-weight: 760;
            line-height: 1.4;
            text-align: center;
            box-shadow: 0 8px 26px rgba(4, 12, 9, .38);
            animation: study-garden-appear .45s ease-out both;
        }
        .${studyGardenComplete} {
            position: absolute;
            z-index: 4;
            inset: 0;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 12px;
            padding: 26px;
            background: radial-gradient(ellipse at center, rgba(24, 42, 34, .84), rgba(8, 18, 16, .78));
            color: #f5eedb;
            text-align: center;
            backdrop-filter: blur(5px);
        }
        .${studyGardenComplete} > span { font-size: clamp(42px, 10vw, 68px); filter: drop-shadow(0 0 20px rgba(238, 211, 147, .42)); }
        .${studyGardenComplete} > p { max-width: 470px; margin: 0; font-size: clamp(17px, 3vw, 25px); font-weight: 760; line-height: 1.45; }
        .${studyGardenComplete} button { margin-top: 6px; }
        @keyframes study-garden-appear { from { opacity: 0; transform: translate(-50%, -8px); } to { opacity: 1; transform: translate(-50%, 0); } }
        .${studyGardenHint} {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: space-between;
            gap: 8px 14px;
            color: rgba(221, 232, 217, .8);
            font-size: 13px;
            line-height: 1.5;
        }
        .${studyGardenHint} > span:first-child { margin-right: -6px; }
        @keyframes study-garden-float { 0%, 100% { margin-top: 0; } 50% { margin-top: -6px; } }
        @media (max-width: 560px) {
            .${studyGardenShell} { gap: 11px; padding: 11px; border-radius: 18px; }
            .${studyGardenStage} { min-height: 250px; border-radius: 15px; }
            .${studyGardenStage}:fullscreen,
            .${studyGardenStage}:-webkit-full-screen { min-height: 100vh; min-height: 100dvh; border-radius: 0; }
            .${studyGardenCanvasActions} { top: 10px; right: 10px; }
            .${studyGardenRemaining} { padding: 7px 9px; font-size: 12px; }
            .${studyGardenHeading} { align-items: flex-start; }
            .${studyGardenProgress} { padding: 6px 9px; font-size: 12px; }
            .${studyGardenHint} { justify-content: flex-start; }
        }
        @media (prefers-reduced-motion: reduce) { .${studyGardenPhraseCard} { animation: none; } }
    """.trimIndent()
}
