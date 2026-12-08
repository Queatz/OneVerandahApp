package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyScene
import apap.oneverandah.api.StudySceneBubble
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.components.MaterialSymbol
import apap.oneverandah.i18n.StudyScenesStrings
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.events.Event

@Composable
internal fun StudyScenesTab(
    session: StudySessionResponse,
    buildState: StudyBuildState?,
    strings: StudyScenesStrings,
    onPlaySentence: (Int) -> Unit,
    onRetry: (List<StudyBuildElement>) -> Unit,
) {
    val scenes = session.scenesWorld?.scenes.orEmpty()
    Div(attrs = { classes(Styles.studyScenesShell) }) {
        Div(attrs = { classes(Styles.studyScenesHeading) }) {
            Div {
                Span(attrs = { classes(Styles.studyScenesEyebrow) }) { Text(strings.tab) }
                P(attrs = { classes(Styles.studyScenesTitle) }) { Text(strings.title) }
            }
            Span(attrs = { classes(Styles.studyScenesHint) }) { Text(strings.tapHint) }
        }
        if (scenes.isEmpty()) {
            val failed = buildState?.failed.orEmpty().any { it.kind == StudyBuildElementKind.SCENES_PLAN }
            Div(attrs = { classes(Styles.studyScenesStatus) }) {
                Span { Text(if (failed) "🌧️" else "🗺️") }
                P { Text(if (failed) strings.failed else strings.preparing) }
                if (failed) {
                    Button(attrs = {
                        classes(Styles.studyScenesRetry)
                        attr("type", "button")
                        onClick { onRetry(listOf(StudyBuildElement(StudyBuildElementKind.SCENES_PLAN))) }
                    }) { Text(strings.retry) }
                }
            }
        } else {
            Div(attrs = { classes(Styles.studyScenesList) }) {
                scenes.forEachIndexed { index, scene ->
                    StudySceneCard(
                        scene = scene,
                        sceneIndex = index,
                        session = session,
                        buildState = buildState,
                        strings = strings,
                        onPlaySentence = onPlaySentence,
                        onRetry = onRetry,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudySceneCard(
    scene: StudyScene,
    sceneIndex: Int,
    session: StudySessionResponse,
    buildState: StudyBuildState?,
    strings: StudyScenesStrings,
    onPlaySentence: (Int) -> Unit,
    onRetry: (List<StudyBuildElement>) -> Unit,
) {
    var hoveredBubbleId by remember(scene.id) { mutableStateOf<String?>(null) }
    var pinnedBubbleId by remember(scene.id) { mutableStateOf<String?>(null) }
    val activeBubbleId = pinnedBubbleId ?: hoveredBubbleId
    val activeBubble = scene.bubbles.firstOrNull { it.id == activeBubbleId }
    val sceneFailures = buildState?.failed.orEmpty().filter { element ->
        element.sceneIndex == sceneIndex &&
                (element.kind == StudyBuildElementKind.SCENE_IMAGE || element.kind == StudyBuildElementKind.SCENE_LAYOUT)
    }
    val missingImage = scene.backgroundImageUrl.isNullOrBlank()
    val missingLayout = !missingImage && scene.bubbles.isEmpty()

    LaunchedEffect(activeBubble?.id) {
        activeBubble?.let { bubble ->
            playStudyScenesSound()
            onPlaySentence(bubble.sentenceIndex)
        }
    }

    Div(attrs = { classes(Styles.studyScenesCard) }) {
        Div(attrs = { classes(Styles.studyScenesCardHeading) }) {
            P(attrs = { classes(Styles.studyScenesSceneTitle) }) { Text(scene.title.ifBlank { strings.sceneLabel(sceneIndex + 1) }) }
            Span(attrs = { classes(Styles.studyScenesSceneCount) }) { Text(strings.sceneLabel(sceneIndex + 1)) }
        }
        Div(attrs = { classes(Styles.studyScenesStage) }) {
            if (!missingImage) {
                Img(src = scene.backgroundImageUrl.orEmpty(), attrs = {
                    classes(Styles.studyScenesImage)
                    attr("alt", "")
                    attr("aria-hidden", "true")
                })
                Div(attrs = { classes(Styles.studyScenesOverlay) }) {
                    scene.bubbles.forEach { bubble ->
                        SceneBubble(
                            bubble = bubble,
                            sentenceText = session.sentences.getOrNull(bubble.sentenceIndex)?.text.orEmpty(),
                            active = activeBubbleId == bubble.id,
                            strings = strings,
                            onEnter = { if (pinnedBubbleId == null) hoveredBubbleId = bubble.id },
                            onLeave = { if (hoveredBubbleId == bubble.id) hoveredBubbleId = null },
                            onToggle = {
                                pinnedBubbleId = if (pinnedBubbleId == bubble.id) null else bubble.id
                            },
                            onReplay = { onPlaySentence(bubble.sentenceIndex) },
                        )
                    }
                }
            } else {
                Div(attrs = { classes(Styles.studyScenesPlaceholder) }) {
                    Span { Text("🎨") }
                    Text(if (sceneFailures.any { it.kind == StudyBuildElementKind.SCENE_IMAGE }) strings.failed else strings.preparing)
                }
            }
        }
        if (missingImage && sceneFailures.any { it.kind == StudyBuildElementKind.SCENE_IMAGE }) {
            SceneRetryButton(strings) {
                onRetry(listOf(StudyBuildElement(StudyBuildElementKind.SCENE_IMAGE, sceneIndex = sceneIndex)))
            }
        } else if (missingLayout && sceneFailures.any { it.kind == StudyBuildElementKind.SCENE_LAYOUT }) {
            SceneRetryButton(strings) {
                onRetry(listOf(StudyBuildElement(StudyBuildElementKind.SCENE_LAYOUT, sceneIndex = sceneIndex)))
            }
        } else if (missingLayout) {
            P(attrs = { classes(Styles.studyScenesPreparing) }) { Text(strings.preparing) }
        }
    }
}

@Composable
private fun SceneBubble(
    bubble: StudySceneBubble,
    sentenceText: String,
    active: Boolean,
    strings: StudyScenesStrings,
    onEnter: () -> Unit,
    onLeave: () -> Unit,
    onToggle: () -> Unit,
    onReplay: () -> Unit,
) {
    Div(attrs = {
        classes(Styles.studyScenesBubble)
        if (active) classes(Styles.studyScenesBubbleActive)
        attr("role", "button")
        attr("tabindex", "0")
        attr("aria-label", if (active) sentenceText else "${strings.tapHint}: $sentenceText")
        ref { element ->
            val onMouseEnter: (Event) -> Unit = { onEnter() }
            val onMouseLeave: (Event) -> Unit = { onLeave() }
            element.addEventListener("mouseenter", onMouseEnter)
            element.addEventListener("mouseleave", onMouseLeave)
            onDispose {
                element.removeEventListener("mouseenter", onMouseEnter)
                element.removeEventListener("mouseleave", onMouseLeave)
            }
        }
        onClick { onToggle() }
        onKeyDown { event ->
            val key = event.asDynamic().key as? String
            if (key == "Enter" || key == " ") {
                event.preventDefault()
                onToggle()
            }
        }
        style {
            val x = bubble.x.coerceIn(0f, 1f)
            val y = bubble.y.coerceIn(0f, 1f)
            if (x > 0.56f) {
                property("left", "auto")
                property("right", "${(1f - x) * 100}%")
            } else {
                property("left", "${x * 100}%")
                property("right", "auto")
            }
            if (y > 0.58f) {
                property("top", "auto")
                property("bottom", "${(1f - y) * 100}%")
            } else {
                property("top", "${y * 100}%")
                property("bottom", "auto")
            }
        }
    }) {
        if (active) {
            Span(attrs = { classes(Styles.studyScenesBubbleText) }) { Text(sentenceText) }
            Button(attrs = {
                classes(Styles.studyScenesReplay)
                attr("type", "button")
                attr("aria-label", strings.replay)
                onClick { event ->
                    event.stopPropagation()
                    onReplay()
                }
            }) { MaterialSymbol("volume_up") }
        } else {
            Span(attrs = {
                classes(Styles.studyScenesBubbleMarker)
                attr("aria-hidden", "true")
            }) { Text("💬") }
        }
    }
}

@Composable
private fun SceneRetryButton(
    strings: StudyScenesStrings,
    retry: () -> Unit,
) {
    Button(attrs = {
        classes(Styles.studyScenesRetry)
        attr("type", "button")
        onClick { retry() }
    }) { Text(strings.retry) }
}

private object StudyScenesSfx {
    private var context: dynamic = null

    fun play() {
        runCatching {
            if (context == null) context = newStudyScenesAudioContext()
            val oscillator = context.createOscillator()
            val gain = context.createGain()
            val now = context.currentTime as Double
            oscillator.type = "sine"
            oscillator.frequency.setValueAtTime(640.0, now)
            gain.gain.setValueAtTime(0.035, now)
            gain.gain.exponentialRampToValueAtTime(0.001, now + 0.075)
            oscillator.connect(gain)
            gain.connect(context.destination)
            oscillator.start(now)
            oscillator.stop(now + 0.075)
        }
    }
}

private fun playStudyScenesSound() = StudyScenesSfx.play()

private fun newStudyScenesAudioContext(): dynamic = js("new (window.AudioContext || window.webkitAudioContext)()")