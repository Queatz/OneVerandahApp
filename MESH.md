# Study Mesh

Mesh is the last tab in the **Exposure** group of a study session (🕸️). It turns the session's study
text into a sentence playground: one sentence on screen, a deck of tweak chips underneath, and every
chip changes exactly one slot. Any sentence of the study text can be reached from any other through
one-word steps.

Two rules shape the whole feature:

* **AI only extracts.** The provider produces a lexicon, a language-level paradigm and grammar cards
  *from the study text*, and only inside the study session build queue. There are zero AI calls while
  the learner interacts.
* **The engine computes.** Sentences, tweaks, edges and drill paths are produced by pure,
  deterministic Kotlin in `core`. The same slot state always renders the same surface.

Nothing in the engine is language-specific. There is no Burmese branch, no English branch, no
per-language table: word order comes from the seeds and morphology comes from declared whole-form
paradigm cells.

## 1. Three layers

| Layer | Type | Purpose |
| --- | --- | --- |
| Slots | `StudyMeshSlots(time?, subject?, verb, object?, soft, neg, mood)` | The mesh. Language-agnostic meaning; `verb` is the only required slot. |
| Frames | seed-derived role order + noun-slot particles | Word order, learned from the study sentences. |
| Paradigm | `StudyMeshParadigm(realizations, glossCells, punctuation, glossPatterns)` | Whole-form cells that realize a feature bundle, in the study language and in the learner's. |

`StudyMeshMood` is `WILL, PRESENT, PAST, PROGRESSIVE, WANT, WANTED, LETS, PLEASE`; roles are
`TIME, SUBJECT, OBJECT, VERB, PARTICLE, PUNCT`. Every lexicon word carries
`id, surface, reading?, gloss, role, source, transitive, accepts, classes, moods, glossByVerb`, where
`source` is `STUDY_TEXT` or `GENERATED` — provenance is never lost, and expansions are additive only.

### Morphology is data, not code

The engine is **Word-and-Paradigm**, not stem-plus-affixes. Concatenation cannot represent
cumulation, extended exponence, suppletion or zero exponence, so the only morphological primitive is
a whole-form **realization cell**:

```kotlin
StudyMeshRealization(template, reading?, mood?, neg?, soft?, agreesWith?, wordId?)
```

`template` has **at most one hole**, and `{v}` is always the **bare stem**:

* `{v}` — verb stratum. `မ{v}နေဘူး`, `did not {v}`, `ge{v}t`, `{v}`.
* `{clause}` — clause stratum, wrapping the finished clause inside the terminator. `please {clause}`,
  `{clause}, please`.
* **no hole** — the template *is* the wordform: suppletion and stored irregulars (`ate`, `eats`).

A circumfix, an auxiliary chain and a fused ending are therefore the same shape of data, and
`order` / `position` / `bareStem` / `spaced` do not exist — the collision they used to cause is
unrepresentable. Fused versus spaced is simply whether the template contains a space. `reading` is a
parallel template carrying the same hole. `agreesWith` names a subject word id; `wordId` scopes a
cell to one lexeme (grammar card) instead of the whole language (paradigm).

**Selection is Paninian blocking.** Every non-null feature must match the state; among the matches
the most specific wins *outright* — `wordId` +16, `agreesWith` +8, `mood` +4, `neg` +2, `soft` +1.
Nothing is composed within a stratum. Exactly two strata nest: the verb cell builds the verb
complex, then a clause cell wraps it. When a clause cell realizes `soft`, verb-cell selection
ignores `soft` so politeness is never marked twice.

**The grid is filled without demanding 32 AI cells**, in three tiers:

1. **Attested cells, zero AI** — `studyMeshAttestedCells(world)` takes each seed's observed verb
   complex and replaces the stem with `{v}`. A seed whose stem does not occur exactly once, or whose
   complex is nothing but the stem, yields nothing rather than a guess.
2. **Minimal AI ask** — the paradigm step must emit at least one affirmative and one negative cell
   for the default mood, plus the moods the text does not attest. Two cells, not thirty-two.
3. **Conservative analogy** — `studyMeshDerivedCells(cells)` transfers an attested one-feature
   contrast onto a base form, and **only** when the shapes line up: the base prefix must equal the
   donor's affirmative prefix and the base suffix must end with the donor's affirmative suffix.
   Burmese `("", တယ်) → (မ, ဘူး)` transfers onto `("", နေတယ်)` to give `မ{v}နေဘူး`; English
   `is {v}-ing` refuses, because `is` already occupies the prefix slot. Suppletive whole forms never
   take part. Derived cells are ordinary computed states, so `MESH_VALIDATE` prunes bad analogies.

All of this lives in `core/src/commonMain/kotlin/apap/oneverandah/api/StudyMeshModels.kt`, so the
server and the web client share one definition. `StudyMeshWorld` is the AI-produced bundle: seeds,
lexicon, grammar cards, gloss hints, paradigm, and per-batch progress flags. It carries a
`schemaVersion`; a world written by an older schema decodes with no usable cells, so
`studyMeshWorldStale()` makes the planner and the build queue rebuild it from scratch.

## 2. The slot engine

`core/src/commonMain/kotlin/apap/oneverandah/api/StudyMeshEngine.kt` — `class StudyMeshEngine(world)`.
No platform imports, no I/O, no clock, no randomness.

| Function | Behaviour |
| --- | --- |
| `render(state)` / `surface(state)` | Normalizes, picks the closest seed-derived frame, resolves each noun slot's form, fills the winning verb cell with the bare stem, and wraps the result in the winning clause cell. Seeds are **not** a short-circuit: every state, including a seed, is composed. |
| `reading(state)` | Joins the chunk readings (furigana/pinyin), not the seed's reading line. |
| `gloss(state)` | Fills a learner-language sentence skeleton (see below). A seed's own gloss wins when the state matches it exactly. |
| `normalize(state)` | Never rejects. Repairs impossible combinations — missing verb, foreign-role slot, object on an intransitive or semantically incompatible verb, time word that cannot carry the mood, unsupported softener. Idempotent. |
| `getTweaks(state)` | Every legal one-slot move, grouped `time / subject / verb / object / mood / negation / soft`. The option already in use is **included** and marked `selected`; every other tweak is guaranteed to change the rendered surface. |
| `moodLabel` / `negationLabel` / `softLabel` | The study-language result of taking that option, used as the chip's top line. |
| `tweakByCode(state, code)` | Resolves a stable code such as `object:replace:bread` or `mood:replace:past`, used by long-press preview. |
| `oneMove(a, b)` | `SOLID` when only the moved slot's surface changed, `RIPPLE` when agreement spread further, `null` when the pair is not a one-slot move. |
| `bfs(a, b)` | Shortest drill path. Tries a direct one-slot-per-step walk first (drop object/time/subject → verb → mood → negation → softener → add subject/time/object); falls back to breadth-first search over `getTweaks` with a 20 000-state budget. |
| `stateKey(state)` | Order-independent identity used for history, dedupe and seed lookup. |
| `coverage(touched)` | Splits touched/total into `STUDY_TEXT` and `GENERATED` counts. |
| `constellationNodes(limit)` / `constellationEdges(nodes)` | Golden-angle spiral layout, study-text words first; faint nearest-neighbour edges. |

Word order is **learned from the seeds**: `deriveRoleOrder()` counts role pairs across the study
sentences and each seed becomes a reusable frame. That is why the engine works for verb-final and
topic-marked languages without a per-language branch. Bare-verb states (no subject, object or time)
act as hubs, which guarantees connectivity between any two study-text sentences even when their
verbs differ in transitivity.

### Nothing impossible is offered

`getTweaks` filters three ways, so a chip can never be a dead button:

1. `moodRealizable` — a cell must actually realize the mood on this verb.
2. `softSupported` — a cell must realize the softener, or the study text must attest it.
3. every non-selected tweak must survive `normalize`, change `stateKey`, change the surface, be
   `realizable` (a bare stem with no cell is not a sentence), and still be a one-slot move.

### Glosses read as sentences

A gloss is not a word salad. `glossPattern(state)` picks the most specific matching
`StudyMeshGlossPattern` (scored mood 4 / negation 2 / soft 1), falling back to `glossHints.pattern`
and then a default skeleton. Templates use `{time} {subject} {verb} {object} {soft}`; `[...]` groups
vanish when any placeholder inside them is empty. **`{mood}` and `{neg}` are gone**: tense and
polarity live in the verb gloss cell, so a doubled auxiliary is impossible by construction.

Gloss cells are `StudyMeshRealization`s on the learner-language side, selected by the same blocking
rule and the same two strata:

* a **per-verb** cell (grammar card) supplies the mood's verb phrase — `feeling sorry`, `ate`;
* a **language-level** cell (paradigm) wraps it — `is {v}` → "is feeling sorry", `did not {base}` →
  "did not feel sorry". `{v}` takes the resolved phrase, `{base}` the uninflected gloss, so a
  periphrastic template can carry a tense the verb phrase does not know.

`StudyMeshGlossHints` is **UI labelling only** — chip sublabels and the mood/negative/soft tags. It is
banned from sentence assembly; treating its labels as fragments is what produced
"She is is...-ing be busy with work-ing".

## 3. Study text → lexicon pipeline

Five steps in the **existing** study build queue. Nothing else calls the mesh AI methods.

| # | Kind | Granularity | Required | Checkpoint |
| --- | --- | --- | --- | --- |
| 1 | `MESH_EXTRACT` | one call per study-text sentence | yes | seed + its words (`STUDY_TEXT`) + observed realizations + gloss hints + `inflecting` |
| 2 | `MESH_LEXICON` | batches of 8 words | no | extra `GENERATED` words, `expandedBatches`, `expanded` |
| 3 | `MESH_PARADIGM` | **one language-level call** | no | `paradigm` (realizations + gloss cells), refined gloss hints, `paradigmReady` |
| 4 | `MESH_GRAMMAR` | batches of 8 verbs | no | grammar cards, `grammarBatches`, `grammarReady` |
| 5 | `MESH_VALIDATE` | one call, computed sentences only | no | `naturalKeys`, `validated` |

The paradigm step sees the whole text, every seed and the whole lexicon at once, because mood,
negation and politeness are properties of the *language*, not of a sentence. Asking per sentence
produced contradictory markers; asking once produces one coherent paradigm.

* `StudyBuildPlanner.pendingMeshBuilds()` enforces the order: no expansion until every sentence has a
  seed, no paradigm until every expansion batch settled, no grammar until the paradigm settled, no
  validation until grammar settled. `MESH_EXTRACT` is `URGENT` and mesh kinds are exempt from
  low-priority recovery.
* `StudyBuildTasks` skips work already recorded in the world, so a resume re-calls only what is
  `FAILED` or missing.
* **Every success is checkpointed before the next step starts.** `checkpointMesh()` writes through
  `StudySessionStore.update(immediate = true)` and then publishes a `Snapshot` plus a `MeshWorld`
  event. `verifyMeshTaskResult()` fails the task if a mesh step finished without checkpointing.
* Failure never discards earlier output. `failMeshStep` only sets `meshFailed` when there is no world
  at all, so a partial mesh is never marked wholesale failed. Steps 2–5 can all fail and the
  study-text-only mesh still renders, still round-trips, and still offers tweaks.
* The paradigm step **merges** into the extraction's gloss hints rather than replacing them, so a
  mood gloss learned during extraction survives a paradigm that only refines the skeleton. The
  realizations observed during extraction are merged into `paradigm.realizations` the same additive
  way, and the paradigm call receives them so it extends what the text proves instead of restating it.
* Isolating languages still get grammar cards: with `inflecting = false` the cards carry no
  realizations but do carry `glossCells`, which is what makes computed glosses read as sentences.
* Validation asks only about **computed** sentences (capped at 48): seed keys and seed surfaces
  are excluded via `studyMeshSurfaceKey`, and study-text sentences are never rewritten.
* Surface comparisons everywhere use `studyMeshSurfaceKey`, which drops whitespace **and invisible
  Unicode format characters** (U+200B zero-width space, joiners, bidi marks, BOM — category `Cf`).
  Those are segmentation hints, not content: a model that drops them from chunks or templates still
  says the same thing. Combining marks and punctuation are kept, so nothing script-specific is
  assumed. Rejection messages escape control and format characters as `\u200b`, otherwise the two
  sides of the comparison look identical in the log.
* `StudyService` validates extraction before it is accepted — the chunks must reproduce the study
  sentence under that key, slot ids must reference collected words of the right role, and at least
  one verb must exist. On top of that, two mechanical invariants: the verb's lexicon surface must be
  the **bare stem**, occurring exactly once in the verb chunk, and
  `StudyMeshEngine(probe).surface(seed.slots)` must equal the sentence under the same key,
  **through composition**. A
  world that cannot rebuild its own seed is rejected at build time instead of shipping a broken tab.
  Realizations are sanitized first: unknown `agreesWith`/`wordId` are nulled and readings whose hole
  does not match the template are dropped.
* `generateStudyMeshParadigm` requires at least one affirmative and one negative realization;
  `generateStudyMeshGrammar` strips a card cell's `wordId`, since the engine re-stamps it from the
  card. Expansion output is forced to `GENERATED`.
* A stale `schemaVersion` world is replaced with an empty current-schema world before any mesh step
  runs, and the planner treats it as unbuilt. Mesh content is derived AI output, fully rebuildable.
* Retries use the queue's existing backoff (`5s / 30s / 60s`) plus jitter for mesh kinds, since mesh
  batches run in parallel across sessions. Cancellation is cooperative and keeps checkpoints.

### Cache and dedupe

`server/src/main/kotlin/apap/oneverandah/chat/StudyMeshCache.kt` keys every call on
`SHA-256(step, textLanguageTag, languageTag, STUDY_MESH_SCHEMA_VERSION, STUDY_MESH_PROMPT_VERSION, input)`
with length-prefixed parts, where `input` is the serialized request. It is an LRU (256 entries) with a
per-fingerprint mutex, so identical in-flight calls share one provider request. Bump the schema or
prompt version in `StudyMeshModels.kt` to invalidate the cache.

The cache lives in `StudyService`, **around** validation, never around the bare provider call in
`QwenStudyClient`. Only a validated answer is memoized; a rejection propagates without being stored,
so the queue's next attempt asks the provider again. Caching below validation would replay the same
rejected answer on every attempt and make the mandatory extraction step unrecoverable.

### Architecture guard

`StudyMeshBuildTest.mesh AI calls are reachable only from build queue steps` scans the server sources:
`aiClient.<meshMethod>(` may appear only in `StudyService.kt`, and `studyService.<meshMethod>(` only in
`StudyBuildTasks.kt`. A new call site anywhere else fails the build.
`the mesh cache sits above validation so a rejection is never memoized` likewise requires
`StudyMeshCache(` to be instantiated only in `StudyService.kt`.

## 4. The tab

`app/web/src/jsMain/kotlin/apap/oneverandah/screens/StudyMesh.kt`

* Opens on the **first study-text sentence**, never a synthetic one. The study-set row shows one chip
  per study sentence; tapping loads that seed verbatim.
* Specimen card is **pinned** (`position: sticky`) so the sentence stays visible while the deck
  scrolls. The sentence is rendered **once**, as a role-coloured grammar x-ray at the top, followed
  by the optional reading line, the gloss and the mood/negative/soft tags. Slot words and verb
  markers are shaded pills; punctuation alone is plain coloured text.
* Every sentence change **speaks the sentence** and plays a two-note chime (`MeshSfx`, Web Audio,
  unlocked on the first gesture). Opening the tab is silent, a no-op move is silent, and a long-press
  preview is silent — only committed changes speak. The x-ray replays a short morph animation via
  `key(surface)`.
* Tweak deck straight from `getTweaks`, with localized group headings. Tap applies; long press
  (350 ms) previews without committing — releasing after a hold does not apply the tweak. The option
  in use stays in the deck **highlighted** (`aria-pressed`, `data-selected`) rather than disappearing.
* Controls: undo, redo, Surprise (a random legal move that is never the current option), reset to
  seed, speak, reading/gloss toggles.
* Trail shows the last 8 states with the current one highlighted; coverage reports study-text words
  and expansions together.
* States: building, partial (retry banner for the optional steps only), failed extraction (retry, never
  a dead end), and no study text (tab explains why it is empty).

Learner progress — history, cursor, touched words — lives in `StudyMeshProgress` in memory only.
**No per-user data is persisted**; only the AI-produced world is stored with the session.

### Constellation

`StudyMeshConstellation.kt` draws the lexicon above the content on a Compose `Canvas` with a single
`requestAnimationFrame` loop: study-text nodes larger and brighter than generated ones, **every node
labelled with its surface**, faint nearest-neighbour edges, current-sentence words glowing in their
role colour and joined by an animated dashed path in word order, a pulse ring on morph, gentle drift.
It caps at 64 nodes (32 on low-end devices, detected with the existing `StudyBubblesFpsMonitor`),
paints only while on-screen and the document is visible, and renders a static frame under
`prefers-reduced-motion: reduce` — which also disables the morph animation.

## 5. Tests

| Suite | Location | Covers |
| --- | --- | --- |
| `StudyMeshEngineTest` (45) | `core/src/commonTest` | Seed round-trip through composition, spaced sentence terminators, normalize branches + idempotence, 1000 random walks per fixture, one-slot moves, no-op filtering, unrealizable moods and softeners withheld, study-language chip labels, connectivity between all seed pairs, bare-verb hubs, ripple reporting, circumfix negation with no ordering field, suppletion and agreement blocking general cells, clause-level softeners, analogy transfer and refusal, sentence-shaped glosses, invisible format characters ignored by surface keys and alignment, coverage, node cap, merge additivity. |
| `StudyMeshBuildTest` (18) | `server/src/test` | One call per sentence, bare-stem and compose round-trip rejection, zero-width tolerance, rejected answers re-asked rather than replayed, cache placement above validation, five-step ordering, the paradigm as one language-level call carrying every seed and the whole lexicon, both-polarity requirement, paradigm failure keeping steps 1–2 complete, grammar failure and cancellation checkpoints, gloss-only cards for isolating languages, validation scope, total optional failure, stale-schema rebuild, the architecture guard. |
| `StudyMeshLogicTest` (5) | `app/web/src/jsTest` | Progress opens on the seed, no-op applies, redo-tail truncation, undo/redo bounds, seeded Surprise walks. |
| `StudyMeshTabTest` (13) | `app/web/src/jsTest` | Tab registration in Exposure, first-seed render, seed switching, tap/undo/redo/reset, long-press preview, auto-speak on every change (and silence on open/preview), selected-chip highlighting, pinned specimen + localized deck, single dissected specimen with shaded markers and plain punctuation, toggles, retry wiring, partial banner, blank-text state. |

```shell
./gradlew :core:jvmTest :server:test --offline
CHROME_BIN=/snap/bin/chromium ./gradlew :app:web:jsBrowserTest --offline
```

## 6. Known limitations

* A mood the language does not mark on the current verb is not offered at all, rather than rendered
  with an invented marker. If no cell realizes it and analogy cannot derive it, the chip is absent.
* Analogy is deliberately conservative: it refuses whenever the base form carries a competing prefix
  or a mismatched suffix. A gap the study text and the paradigm both leave open stays a gap.
* Word order for a mood that never appears in the study text is borrowed from the closest seed
  frame. The repair is silent — the engine guarantees a legal sentence, not a commentary.
* `bfs` stops at 20 000 visited states and returns the endpoints as a two-step path; with study-text
  lexicons the direct walk almost always succeeds first.
* The constellation is decorative: it is capped, paused off-screen, and static under reduced motion,
  so it never gates the playground.
