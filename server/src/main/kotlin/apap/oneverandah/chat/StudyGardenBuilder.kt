package apap.oneverandah.chat

import apap.oneverandah.api.STUDY_GARDEN_EMOJI_COUNT
import apap.oneverandah.api.STUDY_GARDEN_GRID_SIZE
import apap.oneverandah.api.STUDY_GARDEN_PHRASES_PER_GARDEN
import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenBridge
import apap.oneverandah.api.StudyGardenFeature
import apap.oneverandah.api.StudyGardenFeatureKind
import apap.oneverandah.api.StudyGardenLayout
import apap.oneverandah.api.StudyGardenPalette
import apap.oneverandah.api.StudyGardenPath
import apap.oneverandah.api.StudyGardenPoint
import apap.oneverandah.api.StudyGardenPond
import apap.oneverandah.api.StudyGardenTholos
import apap.oneverandah.api.StudyGardenWorld
import apap.oneverandah.api.studyGardenIsWalkable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

internal object StudyGardenBuilder {
    private val fallbackThemes = listOf(
        "Moonlit lotus sanctuary",
        "Rain-misted bamboo maze",
        "Lanterns beneath the old fig tree",
        "Mossy koi courtyard",
        "Cloud garden of silver bells",
        "The quiet plum orchard",
        "Fern hollow at blue hour",
        "The hidden stone pavilion",
    )
    private val fallbackFeatures = listOf(
        StudyGardenFeatureKind.FLOWER to "🌼",
        StudyGardenFeatureKind.TREE to "🌳",
        StudyGardenFeatureKind.PLANT to "🌿",
        StudyGardenFeatureKind.ANIMAL to "🐇",
        StudyGardenFeatureKind.BUG to "✨",
        StudyGardenFeatureKind.BENCH to "🪑",
        StudyGardenFeatureKind.ROCK to "🪨",
        StudyGardenFeatureKind.STATUE to "🗿",
        StudyGardenFeatureKind.LANTERN to "🏮",
    )

    fun planWorld(
        phrases: List<String>,
        themes: List<String>,
        random: Random = Random.Default,
    ): StudyGardenWorld {
        val batches = phrases.map(String::trim).filter(String::isNotEmpty).chunked(STUDY_GARDEN_PHRASES_PER_GARDEN)
        require(batches.isNotEmpty()) { "A Garden needs at least one practice phrase." }
        val usedThemes = mutableSetOf<String>()
        val gardens = batches.mapIndexed { gardenIndex, phrasesInGarden ->
            val baseTheme = themes.getOrNull(gardenIndex)?.trim()?.takeIf(String::isNotEmpty)
                ?: fallbackThemes[gardenIndex % fallbackThemes.size]
            var theme = baseTheme
            var suffix = 2
            while (!usedThemes.add(theme.lowercase())) {
                theme = "$baseTheme $suffix"
                suffix += 1
            }
            StudyGarden(
                index = gardenIndex,
                theme = theme,
                tholoi = placeTholoi(phrasesInGarden, random),
            )
        }
        return StudyGardenWorld(gardens = gardens)
    }

    fun withPhraseEmojis(garden: StudyGarden, generated: Map<String, List<String>>): StudyGarden {
        val emojisById = generated.mapValues { (_, emojis) ->
            emojis.map(String::trim).filter(String::isNotEmpty).distinct().take(STUDY_GARDEN_EMOJI_COUNT)
        }
        val tholoi = garden.tholoi.map { tholos ->
            val emojis = emojisById[tholos.id].orEmpty()
            require(emojis.size == STUDY_GARDEN_EMOJI_COUNT) {
                "Garden emoji generation must produce exactly $STUDY_GARDEN_EMOJI_COUNT distinct emojis for ${tholos.id}."
            }
            tholos.copy(emojis = emojis)
        }
        return garden.copy(tholoi = tholoi)
    }

    fun normalizeLayout(
        garden: StudyGarden,
        generated: StudyGardenLayout,
    ): StudyGardenLayout {
        val tholosPoints = garden.tholoi.map { StudyGardenPoint(it.x, it.y) }
        val spawn = normalizedSpawn(generated.spawn, tholosPoints)
        val ponds = generated.ponds.take(MAX_PONDS).mapNotNull { pond ->
            val x = pond.x.takeIf(Float::isFinite)?.coerceIn(MAP_MARGIN, 1f - MAP_MARGIN) ?: return@mapNotNull null
            val y = pond.y.takeIf(Float::isFinite)?.coerceIn(MAP_MARGIN, 1f - MAP_MARGIN) ?: return@mapNotNull null
            val radius = pond.radius.takeIf(Float::isFinite)?.coerceIn(MIN_POND_RADIUS, MAX_POND_RADIUS)
                ?: return@mapNotNull null
            val candidate = StudyGardenPond(pond.id.trim().ifEmpty { "pond-${x.toKey()}-${y.toKey()}" }, x, y, radius)
            if (contains(candidate, spawn, POND_CLEARANCE) || tholosPoints.any { contains(candidate, it, POND_CLEARANCE) }) {
                null
            } else {
                candidate
            }
        }.distinctBy { it.id }
        val paths = generated.paths.take(MAX_PATHS).mapNotNull { path ->
            val points = path.points.map(::normalizedPoint).distinct()
            if (points.size < 2) return@mapNotNull null
            path.copy(
                id = path.id.trim().ifEmpty { "path-${pathsKey(points)}" },
                points = points,
                width = path.width.takeIf(Float::isFinite)?.coerceIn(MIN_PATH_WIDTH, MAX_PATH_WIDTH)
                    ?: DEFAULT_PATH_WIDTH,
            )
        }
        val bridges = generated.bridges.take(MAX_BRIDGES).mapNotNull { bridge ->
            val from = normalizedPoint(bridge.from)
            val to = normalizedPoint(bridge.to)
            if (from == to) return@mapNotNull null
            bridge.copy(
                id = bridge.id.trim().ifEmpty { "bridge-${from.x.toKey()}-${from.y.toKey()}" },
                from = from,
                to = to,
                width = bridge.width.takeIf(Float::isFinite)?.coerceIn(MIN_BRIDGE_WIDTH, MAX_BRIDGE_WIDTH)
                    ?: DEFAULT_BRIDGE_WIDTH,
            )
        }.distinctBy { it.id }

        var connectedPonds = ponds
        var layout = makeLayout(garden, generated, spawn, connectedPonds, bridges, paths)
        while (connectedPonds.isNotEmpty() && !allTholoiReachable(layout, garden.tholoi)) {
            connectedPonds = connectedPonds.dropLast(1)
            layout = makeLayout(garden, generated, spawn, connectedPonds, bridges, paths)
        }
        return layout
    }

    private fun makeLayout(
        garden: StudyGarden,
        generated: StudyGardenLayout,
        spawn: StudyGardenPoint,
        ponds: List<StudyGardenPond>,
        givenBridges: List<StudyGardenBridge>,
        paths: List<StudyGardenPath>,
    ): StudyGardenLayout {
        val normalizedPaths = paths.ifEmpty {
            garden.tholoi.map { tholos ->
                StudyGardenPath(
                    id = "path-to-${tholos.id}",
                    points = listOf(spawn, StudyGardenPoint(tholos.x, tholos.y)),
                    width = DEFAULT_PATH_WIDTH,
                )
            }
        }
        val bridges = (givenBridges + ponds.flatMap { pond ->
            normalizedPaths.mapNotNull { path -> deriveBridge(pond, path) }
        }).distinctBy { it.id }.take(MAX_BRIDGES)
        val signatureFeatures = tholosClusterFeatures(garden)
        val features = generated.features.take((MAX_FEATURES - signatureFeatures.size).coerceAtLeast(0)).mapNotNull { feature ->
            val emoji = feature.emoji.trim().take(MAX_EMOJI_CHARS).takeIf(String::isNotEmpty)
                ?: return@mapNotNull null
            val x = feature.x.takeIf(Float::isFinite)?.coerceIn(MAP_MARGIN, 1f - MAP_MARGIN)
                ?: return@mapNotNull null
            val y = feature.y.takeIf(Float::isFinite)?.coerceIn(MAP_MARGIN, 1f - MAP_MARGIN)
                ?: return@mapNotNull null
            feature.copy(
                id = feature.id.trim().ifEmpty { "feature-${x.toKey()}-${y.toKey()}" },
                emoji = emoji,
                x = x,
                y = y,
                scale = feature.scale.takeIf(Float::isFinite)?.coerceIn(MIN_FEATURE_SCALE, MAX_FEATURE_SCALE)
                    ?: 1f,
            )
        }.distinctBy { it.id }.toMutableList()
        features += signatureFeatures
        val missingFeatureCount = (MIN_FEATURES - features.size).coerceAtLeast(0)
        if (missingFeatureCount > 0) {
            repeat(missingFeatureCount) { offset ->
                val feature = fallbackFeatures[(offset + garden.index) % fallbackFeatures.size]
                val point = fallbackFeaturePoint(offset, missingFeatureCount)
                features += StudyGardenFeature(
                    id = "garden-${garden.index}-accent-$offset",
                    kind = feature.first,
                    emoji = feature.second,
                    x = point.x,
                    y = point.y,
                    scale = if (offset % 4 == 0) 1.25f else 0.85f,
                )
            }
        }
        return StudyGardenLayout(
            spawn = spawn,
            ponds = ponds,
            bridges = bridges,
            paths = normalizedPaths,
            features = features.take(MAX_FEATURES),
            palette = normalizedPalette(generated.palette),
        )
    }

    private fun deriveBridge(pond: StudyGardenPond, path: StudyGardenPath): StudyGardenBridge? {
        val crossing = path.points.zipWithNext().firstOrNull { (from, to) ->
            distanceToSegment(pond.x, pond.y, from, to) <= pond.radius + path.width / 2f
        } ?: return null
        val dx = crossing.second.x - crossing.first.x
        val dy = crossing.second.y - crossing.first.y
        val length = kotlin.math.sqrt(dx * dx + dy * dy).takeIf { it > 0f } ?: return null
        val halfWidth = pond.radius * 1.15f
        val perpendicularX = -dy / length * halfWidth
        val perpendicularY = dx / length * halfWidth
        return StudyGardenBridge(
            id = "bridge-${pond.id}-${path.id}",
            from = normalizedPoint(StudyGardenPoint(pond.x - perpendicularX, pond.y - perpendicularY)),
            to = normalizedPoint(StudyGardenPoint(pond.x + perpendicularX, pond.y + perpendicularY)),
            width = DEFAULT_BRIDGE_WIDTH,
        )
    }

    private fun allTholoiReachable(layout: StudyGardenLayout, tholoi: List<StudyGardenTholos>): Boolean {
        val start = gridPoint(layout.spawn)
        val visited = mutableSetOf(start)
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.addLast(start)
        while (queue.isNotEmpty()) {
            val (x, y) = queue.removeFirst()
            listOf(x - 1 to y, x + 1 to y, x to y - 1, x to y + 1).forEach { next ->
                if (next.first !in 0 until STUDY_GARDEN_GRID_SIZE || next.second !in 0 until STUDY_GARDEN_GRID_SIZE) {
                    return@forEach
                }
                if (visited.add(next) && studyGardenIsWalkable(
                        layout,
                        next.first.toFloat() / (STUDY_GARDEN_GRID_SIZE - 1),
                        next.second.toFloat() / (STUDY_GARDEN_GRID_SIZE - 1),
                    )
                ) {
                    queue.addLast(next)
                }
            }
        }
        return tholoi.all { gridPoint(StudyGardenPoint(it.x, it.y)) in visited }
    }

    private fun placeTholoi(phrases: List<String>, random: Random): List<StudyGardenTholos> {
        val placed = mutableListOf<StudyGardenPoint>()
        val fallbackOffset = random.nextFloat() * 2f * PI.toFloat()
        val tholoi = phrases.mapIndexed { index, phrase ->
            var point: StudyGardenPoint? = null
            repeat(MAX_PLACEMENT_ATTEMPTS) {
                if (point != null) return@repeat
                val candidate = StudyGardenPoint(
                    x = random.nextFloat().coerceIn(0.1f, 0.9f),
                    y = random.nextFloat().coerceIn(0.1f, 0.9f),
                )
                if (distanceSquared(candidate, SPAWN) >= MIN_SPAWN_DISTANCE_SQUARED &&
                    placed.all { distanceSquared(candidate, it) >= MIN_THOLOS_DISTANCE_SQUARED }
                ) {
                    point = candidate
                }
            }
            val resolved = point ?: run {
                val angle = fallbackOffset + 2f * PI.toFloat() * index / max(phrases.size, 1)
                StudyGardenPoint(0.5f + cos(angle) * 0.36f, 0.5f + sin(angle) * 0.36f)
            }
            placed += resolved
            StudyGardenTholos(
                id = "garden-tholos-$index",
                phrase = phrase,
                x = resolved.x,
                y = resolved.y,
            )
        }
        return tholoi
    }

    private fun normalizedPalette(palette: StudyGardenPalette): StudyGardenPalette = StudyGardenPalette(
        ground = palette.ground.normalizedColor(DEFAULT_PALETTE.ground),
        path = palette.path.normalizedColor(DEFAULT_PALETTE.path),
        water = palette.water.normalizedColor(DEFAULT_PALETTE.water),
        accent = palette.accent.normalizedColor(DEFAULT_PALETTE.accent),
        fog = palette.fog.normalizedColor(DEFAULT_PALETTE.fog),
    )

    private fun String.normalizedColor(fallback: String): String =
        uppercase().takeIf { COLOR_PATTERN.matches(it) } ?: fallback

    private fun normalizedPoint(point: StudyGardenPoint): StudyGardenPoint = StudyGardenPoint(
        x = point.x.takeIf(Float::isFinite)?.coerceIn(MAP_MARGIN, 1f - MAP_MARGIN) ?: 0.5f,
        y = point.y.takeIf(Float::isFinite)?.coerceIn(MAP_MARGIN, 1f - MAP_MARGIN) ?: 0.5f,
    )

    private fun normalizedSpawn(point: StudyGardenPoint, tholoi: List<StudyGardenPoint>): StudyGardenPoint {
        val normalized = normalizedPoint(point)
        if (tholoi.all { distanceSquared(normalized, it) >= SPAWN_THOLOS_DISTANCE_SQUARED }) return normalized
        return (0..2).flatMap { x ->
            (0..2).map { y -> StudyGardenPoint(0.1f + x * 0.4f, 0.1f + y * 0.4f) }
        }.maxByOrNull { candidate ->
            tholoi.minOfOrNull { distanceSquared(candidate, it) } ?: Float.MAX_VALUE
        } ?: normalized
    }

    private fun contains(pond: StudyGardenPond, point: StudyGardenPoint, clearance: Float): Boolean {
        val dx = point.x - pond.x
        val dy = point.y - pond.y
        val radius = pond.radius + clearance
        return dx * dx + dy * dy <= radius * radius
    }

    private fun distanceToSegment(x: Float, y: Float, from: StudyGardenPoint, to: StudyGardenPoint): Float {
        val dx = to.x - from.x
        val dy = to.y - from.y
        val lengthSquared = dx * dx + dy * dy
        if (lengthSquared <= 0f) return kotlin.math.sqrt((x - from.x) * (x - from.x) + (y - from.y) * (y - from.y))
        val projection = (((x - from.x) * dx + (y - from.y) * dy) / lengthSquared).coerceIn(0f, 1f)
        val closestX = from.x + projection * dx
        val closestY = from.y + projection * dy
        return kotlin.math.sqrt((x - closestX) * (x - closestX) + (y - closestY) * (y - closestY))
    }

    private fun fallbackFeaturePoint(index: Int, count: Int): StudyGardenPoint {
        val angle = 2f * PI.toFloat() * index / max(count, 1)
        val radius = 0.34f + (index % 3) * 0.055f
        return StudyGardenPoint(
            x = (0.5f + cos(angle) * radius).coerceIn(MAP_MARGIN, 1f - MAP_MARGIN),
            y = (0.5f + sin(angle) * radius).coerceIn(MAP_MARGIN, 1f - MAP_MARGIN),
        )
    }

    private fun tholosClusterFeatures(garden: StudyGarden): List<StudyGardenFeature> =
        garden.tholoi.flatMapIndexed { tholosIndex, tholos ->
            List(THOLOS_CLUSTER_FEATURE_COUNT) { featureIndex ->
                val angle = (garden.index * 37 + tholosIndex * 83 + featureIndex * 72) * PI.toFloat() / 180f
                val radius = 0.065f + featureIndex % 3 * 0.018f
                val decoration = fallbackFeatures[(garden.index + tholosIndex * 2 + featureIndex) % fallbackFeatures.size]
                val point = StudyGardenPoint(
                    x = (tholos.x + cos(angle) * radius).coerceIn(MAP_MARGIN, 1f - MAP_MARGIN),
                    y = (tholos.y + sin(angle) * radius * 0.8f).coerceIn(MAP_MARGIN, 1f - MAP_MARGIN),
                )
                StudyGardenFeature(
                    id = "garden-${garden.index}-${tholos.id}-cluster-$featureIndex",
                    kind = decoration.first,
                    emoji = decoration.second,
                    x = point.x,
                    y = point.y,
                    scale = if (featureIndex % 2 == 0) 1.1f else 0.78f,
                )
            }
        }

    private fun gridPoint(point: StudyGardenPoint): Pair<Int, Int> =
        (point.x * (STUDY_GARDEN_GRID_SIZE - 1)).toInt().coerceIn(0, STUDY_GARDEN_GRID_SIZE - 1) to
                (point.y * (STUDY_GARDEN_GRID_SIZE - 1)).toInt().coerceIn(0, STUDY_GARDEN_GRID_SIZE - 1)

    private fun distanceSquared(first: StudyGardenPoint, second: StudyGardenPoint): Float {
        val dx = first.x - second.x
        val dy = first.y - second.y
        return dx * dx + dy * dy
    }

    private fun pathsKey(points: List<StudyGardenPoint>): String =
        points.first().x.toKey() + "-" + points.first().y.toKey()

    private fun Float.toKey(): String = (this * 100).toInt().toString()

    private const val MAX_PONDS = 10
    private const val MAX_BRIDGES = 12
    private const val MAX_PATHS = 24
    private const val MAX_FEATURES = 64
    private const val MIN_FEATURES = 18
    private const val THOLOS_CLUSTER_FEATURE_COUNT = 5
    private const val MAX_EMOJI_CHARS = 12
    private const val MAX_PLACEMENT_ATTEMPTS = 256
    private const val MAP_MARGIN = 0.04f
    private const val POND_CLEARANCE = 0.085f
    private const val MIN_POND_RADIUS = 0.035f
    private const val MAX_POND_RADIUS = 0.16f
    private const val MIN_PATH_WIDTH = 0.01f
    private const val MAX_PATH_WIDTH = 0.08f
    private const val DEFAULT_PATH_WIDTH = 0.028f
    private const val MIN_BRIDGE_WIDTH = 0.012f
    private const val MAX_BRIDGE_WIDTH = 0.07f
    private const val DEFAULT_BRIDGE_WIDTH = 0.035f
    private const val MIN_FEATURE_SCALE = 0.5f
    private const val MAX_FEATURE_SCALE = 1.8f
    private const val MIN_SPAWN_DISTANCE_SQUARED = 0.045f
    private const val MIN_THOLOS_DISTANCE_SQUARED = 0.035f
    private const val SPAWN_THOLOS_DISTANCE_SQUARED = 0.0225f
    private val SPAWN = StudyGardenPoint(0.5f, 0.5f)
    private val DEFAULT_PALETTE = StudyGardenPalette()
    private val COLOR_PATTERN = Regex("#[0-9A-F]{6}")
}