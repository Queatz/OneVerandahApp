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
paradigm cells. A lexeme is a **word**, never a piece of one — see *The lexeme boundary* below.

## 1. Three layers

| Layer | Type | Purpose |
| --- | --- | --- |
| Slots | `StudyMeshSlots(time?, subject?, verb, object?, modal?, soft, neg, mood)` | The mesh. Language-agnostic meaning; `verb` is the only required slot. |
| Frames | seed-derived role order + noun-slot particles | Word order, learned from the study sentences. |
| Paradigm | `StudyMeshParadigm(realizations, glossCells, punctuation, glossPatterns)` | Whole-form cells that realize a feature bundle, in the study language and in the learner's. |

`StudyMeshMood` is `WILL, PRESENT, PAST, PROGRESSIVE, WANT, WANTED, LETS, PLEASE`; roles are
`TIME, SUBJECT, OBJECT, VERB, MODAL, PARTICLE, PUNCT`, and only the first four are frame positions
(`isSlotRole()`). Every lexicon word carries
`id, surface, reading?, gloss, role, source, transitive, accepts, classes, moods, glossByVerb`, where
`source` is `STUDY_TEXT` or `GENERATED` — provenance is never lost, and expansions are additive only.

### Morphology is data, not code

The engine is **Word-and-Paradigm**, not stem-plus-affixes. Concatenation cannot represent
cumulation, extended exponence, suppletion or zero exponence, so the only morphological primitive is
a whole-form **realization cell**:

```kotlin
StudyMeshRealization(template, reading?, mood?, neg?, soft?, agreesWith?, wordId?, modal?)
```

`template` has **at most one hole**, and `{v}` takes the verb's **citation form** — or, in a
modifier cell, the form the mood already resolved:

* `{v}` — verb stratum. `မ{v}နေဘူး`, `did not {v}`, `ge{v}t`, `{v}`.
* `{clause}` — clause stratum, wrapping the finished clause inside the terminator. `please {clause}`,
  `{clause}, please`.
* **no hole** — the template *is* the wordform: suppletion and stored irregulars (`ate`, `eats`).

A circumfix, an auxiliary chain and a fused ending are therefore the same shape of data, and
`order` / `position` / `bareStem` / `spaced` do not exist — the collision they used to cause is
unrepresentable. Fused versus spaced is simply whether the template contains a space. `reading` is a
parallel template carrying the same hole. `agreesWith` names a subject word id; `wordId` scopes a
cell to one lexeme (grammar card) instead of the whole language (paradigm); `modal` scopes it to the
verb complex carrying that modal lexeme.

**Selection is Paninian blocking.** Every non-null feature must match the state; among the matches
the most specific wins *outright* — `modal` +32, `wordId` +16, `agreesWith` +8, `mood` +4, `neg` +2,
`soft` +1.
Nothing is composed within a stratum. Exactly two strata nest: the verb cell builds the verb
complex, then a clause cell wraps it. When a clause cell realizes `soft`, verb-cell selection
ignores `soft` so politeness is never marked twice.

### The lexeme boundary

A verb's `surface` is its **citation form** — the dictionary entry: `хотеть`, `食べる`, `eat`, `ထွက်`.
It is never a sub-word stem. Requiring a stem to be a substring of every wordform is not a
morphological primitive that exists: Jakobson's Russian one-stem system is morphophonemic and lists
`хотеть` as an exception outright; OpenCorpora/pymorphy2 stores a lexeme as tagged *whole wordforms*
with the infinitive as lemma; Stump's PFM realizes whole wordforms, and Blevins notes sub-word units
cannot recover them. Asking for a bare stem produced `хоч` + `у` and `приш` + `ёл`, and swapping the
verb then gave `Я пришёлу…`.

Two mechanisms carry the languages where the citation form does not survive inflection:

* **Per-lexeme whole forms, derived not requested.** Where the language mutates the citation form
  away (`хотеть` → `хочу`), `studyMeshAttestedCells` records the whole observed complex as a zero-hole
  cell stamped with that `wordId`. The sentence is its own evidence, so extraction never depends on
  the model restating a form the text already shows. Specificity `wordId 16` beats any language-level
  cell, so an ending learned on one lexeme can never reach another. A model-supplied whole form
  (`пришёл`, `食べます`) is still accepted and simply agrees with the derivation.
* **The stem-mutation filter** — `studyMeshStemMutating(world)`. When *no* seed's verb run contains
  its own citation form, the language mutates its citation forms: language-level cells that **fuse**
  `{v}` to letters (`fusesStem`) are dropped. `{v}у` and `{v}ます` go; whole forms and separate-word
  chains (`не {v}`, `did not {v}`) stay. The verdict is read from the **observed runs**, never from
  derived cells — otherwise every language would look stem-preserving the moment attestation filled
  in a whole form. With no mutation evidence nothing is dropped — a generated lexeme is never
  starved, and English keeps `{v}ed` even though `ate` is suppletive.

`studyMeshGrammarGaps(world, verbs)` turns that verdict into the grammar call's ask: in a
stem-mutating language every fused language-level bundle is listed per verb (`present affirmative`)
so the card supplies the whole forms the filter removed. In a language that keeps its citation form
the gap map is empty and cards stay free of redundant forms.

**A moodless cell is a modifier, applied in a second pass.** A cell that names a `mood` realizes the
bundle jointly and takes the citation form (`မ{v}ဘူး` → `မထွက်ဘူး`). A cell with `mood == null` that
sets only `neg`/`soft` wraps the form already resolved for `(mood, neg = false, soft = false)`:
Russian `не {v}` gives `не хочу`, not `не хотеть`. Depth is fixed at two inside the verb stratum —
no new hole, no ordering field, and a per-lexeme cell for the exact bundle still wins outright.

**A cell may not restate the stem it is about to receive.** A model sometimes answers with its
example verb still fused against the hole (`သွား{v}တယ်` for *go*), which would say the stem twice
once the stem is dropped in (`သွားသွားတယ်`). `withoutStemLeak` strips the stem being inserted when
it sits immediately before or after the hole, and trims the parallel `reading` the same way. It is
adjacency-only and stem-specific, so a marker that spells some *other* verb survives — English
`do not {v}` still gives *do not do*, and `{v}သွားတယ်` applied to `လုပ်` still gives `လုပ်သွားတယ်`.
The repair runs where the hole is filled, so it covers declared, transferred and grammar-card cells
alike.

**The grid is filled without demanding 32 AI cells**, in three tiers:

1. **Attested cells, zero AI** — `studyMeshAttestedCells(world)` takes each seed's observed verb
   complex (`studyMeshVerbRun`) and replaces the citation form with `{v}`. Where the form does not
   survive — it is absent, or occurs twice so no unique hole placement exists — the whole complex is
   recorded for that lexeme instead of guessing. A complex that *is* nothing but the citation form
   proves nothing and yields no cell.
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
| `render(state)` / `surface(state)` | Normalizes, picks the closest seed-derived frame, resolves each noun slot's form, fills the winning verb cell with the citation form (or the mood-resolved form for a modifier), and wraps the result in the winning clause cell. Seeds are **not** a short-circuit: every state, including a seed, is composed. |
| `reading(state)` | Space-joins the chunk readings (furigana/pinyin), not the seed's reading line. Pronunciation is read piece by piece, so an unspaced script still gets separated syllable groups. |
| `gloss(state)` | Fills a learner-language sentence skeleton (see below). A seed's own gloss wins when the state matches it exactly. |
| `glossComplete(state)` | Whether that gloss can say everything the specimen shows. False when a rendered word belongs to no slot, the skeleton omits a filled slot, or nothing carries the mood. |
| `normalize(state)` | Never rejects. Repairs impossible combinations — missing verb, foreign-role slot, object on an intransitive or semantically incompatible verb, time word that cannot carry the mood, unsupported softener. Idempotent. |
| `getTweaks(state)` | Every legal one-slot move, grouped `time / subject / verb / object / modal / mood / negation / soft`. The option already in use is **included** and marked `selected`; every other tweak is guaranteed to change the rendered surface. |
| `moodLabel` / `negationLabel` / `softLabel` | The study-language result of taking that option, used as the chip's top line. |
| `tweakByCode(state, code)` | Resolves a stable code such as `object:replace:bread` or `mood:replace:past`, used by long-press preview. |
| `oneMove(a, b)` | `SOLID` when only the moved slot's surface changed, `RIPPLE` when agreement spread further, `null` when the pair is not a one-slot move. |
| `bfs(a, b)` | Shortest drill path. Tries a direct one-slot-per-step walk first (drop object/time/subject → verb → mood → negation → softener → add subject/time/object); falls back to breadth-first search over `getTweaks` with a 20 000-state budget. |
| `stateKey(state)` | Order-independent identity used for history, dedupe and seed lookup. |
| `coverage(touched)` | Splits touched/total into `STUDY_TEXT` and `GENERATED` counts. |
| `constellationNodes(limit)` / `constellationEdges(nodes)` | Golden-angle spiral layout, study-text words first; an edge per pair of words sharing a study-text seed. |

Word order is **learned from the seeds**: `deriveRoleOrder()` counts role pairs across the study
sentences and each seed becomes a reusable frame. That is why the engine works for verb-final and
topic-marked languages without a per-language branch. Bare-verb states (no subject, object or time)
act as hubs, which guarantees connectivity between any two study-text sentences even when their
verbs differ in transitivity.

### A frame keeps what the paradigm does not realize

A frame is the seed's sentence minus the verb run, which is rebuilt from a cell so a mood change can
never be silently cancelled by a borrowed sentence. Everything else survives:

* **Only one occurrence of a role is live.** A sentence can name the same role twice (`ở đây bên cạnh
  em`, two verbs in a serial construction) while the slot layer addresses it once. Each occurrence
  records the word the seed put there; only the one the seed's slots name is re-filled from the state,
  the rest render their own word. Re-filling every occurrence produced `bên cạnh đây` and a doubled
  `သွားမလဲ`.
* **Only the attested verb run is dropped.** A degree word (`quá`) or a sentence-final particle
  (`nhé`, `နည်း`, `ပါ`) is not inflection; deleting it changes what the sentence says. The run is
  adjacency-only, so a politeness particle sitting on the last noun of the sentence is *outside* it
  and must stay in the frame — dropping every chunk that merely looked like a marker lost the `ပါ`
  of `အဆင်ပြေသွားပြီဗျကျေးဇူးပါ`. Duplication is prevented at composition instead: a frame particle is
  skipped when the winning verb cell already emits it, or when the winning clause cell does.
* **The verb cell inherits the run's trailing space**, not the stem's, so a marker that ended the run
  does not take the word separator with it when it is replaced.
* **Terminal punctuation keeps the seed's own spacing.** French-style `space + .` is preserved;
  English `word.` is not given an invented space.
* **A seed prefers its own frame.** Frames are matched on the exact state key first, then scored by
  role coverage, then by how many of the state's own words they carry, then by mood/negation/softener
  distance. Role coverage alone let the first frame that fitted win every tie, so the moment a state
  stopped matching its seed exactly it borrowed a plainer sentence and deleted whatever that seed
  alone carried: negating `She eats bread, not rice.` lost the contrast, and negating a question in a
  text that also had statements lost `か`.

### Nothing impossible is offered

`getTweaks` filters four ways, so a chip can never be a dead button:

1. `moodRealizable` — a cell must actually realize the mood on this verb.
2. `softSupported` — a cell must realize the softener, or the study text must attest it.
3. every non-selected tweak must survive `normalize`, change `stateKey`, change the surface, be
   `realizable` (a citation form with no cell is not a sentence), and still be a one-slot move.
4. its state key must not be in `world.unnaturalKeys` — the verdicts `MESH_VALIDATE` paid for.

**A seed flagged `embedded` offers no tweaks at all.** A sentence with a subordinate clause
(`Я хочу, чтобы ты пришёл.`) has more than one clause but only one slot layer; moving the matrix verb
would silently drop the rest, which is how the gloss degraded to `I come.` Such a seed is
display-only and its gloss is marked partial. The flag comes from extraction, never from counting
VERB chunks — a Burmese serial-verb sentence is monoclausal and stays fully interactive.

**A verbless clause plays its nouns and nothing else.** A nominal predicate or a counting label
(`Три цветка.`, `ပန်းသုံးပန်း။`) has no verb complex, so its slot layer carries `verb = ""` — a blank
string, not a nullable field, because the serialized shape must stay version 4. `normalize` never
invents a verb for it and never strips an object it cannot license; the noun slots stay live, and
the verb / mood / negation / politeness groups are withheld because nothing in the text attests a
form to inflect. Two guards stop the paradigm speaking for a verb that is not there: a `{v}` cell
and a clause-level `{clause}` cell both require a non-blank verb, so a realis marker never wraps a
bare label. `realizable` still demands a noun, so removing the last one is not a move. The gloss is
complete once its noun holes are filled — there is nothing verbal left to say — while a mood nothing
carries still marks it partial.

**A verbless clause's lone noun is its subject, whatever the lexicon calls it.** TIME in this engine
is an event-locating adjunct: it says *when* the verb happened. A label has no event, so a weekday
that extraction lexically tagged `time` is really the predicate nominal. The engine canonicalizes
that one shape — blank verb, no subject, a time slot — into `subject`, in the seed (chunk role
included, so its frame marks the noun live) and in `normalize`, and offers every nominal word in the
single `subject` deck. A world of seven weekday labels therefore plays as one deck of seven
interchangeable nouns instead of two half-decks that cannot reach each other. The repair reads the
stored world, so existing sessions are fixed without a rebuild; a verbal seed in the same world
keeps its genuine time adjunct and its `time` deck. The extract prompt now states the same rule for
future builds (`STUDY_MESH_PROMPT_VERSION` 5).

### The modal is a feature of the verb complex, not a frame position

`slots.modal` names a lexicon word of role `MODAL` — *must*, *can*, နိုင်, *phải* — and the winning
verb cell emits it. `MODAL` is deliberately **not** a slot role, so `compose` never inserts a separate
frame part for it: `must not {v}` and `မ{v}နိုင်ဘူး` are the same shape of data, one cell carrying the
whole complex with negation on its finite element. That is the only way one representation serves an
English auxiliary chain and a Burmese circumfix without a per-language branch.

* The modal chunk sits **inside the verb run**, beside the verb, whether the language writes it
  before the verb, after it or fused around it. The run therefore drops it and the cell replaces it,
  instead of doubling it. A serial-verb extraction that tagged the modal as a second `VERB` chunk is
  read the same way when that chunk's word is the one `slots.modal` names.
* Cells scoped by `modal` outrank every unscoped cell (+32 over `wordId`'s +16), so flipping negation
  on `I must eat rice.` selects `must not {v}` rather than the language-wide `do not {v}`. Unscoped
  cells stay usable for every sentence without a modal.
* `normalize` nulls a modal that no cell can realize on the current verb, and a mood is only offered
  when the winning cell keeps the modal — a tense the modal cannot express is a dead button.
* The deck offers `modal:replace:<id>` and `modal:remove`, tinted like any other slot word, and the
  constellation gives the modal its own star. `stateKey` carries it, so a modal swap is one move.
* The cell emits the modal as a literal, so the specimen re-tags the token that contains its surface
  as `MODAL`. A script that fuses the modal with the next marker keeps the whole token (`နိုင်ဘူး`),
  the way a fused verb form keeps its ending — splitting it would cut the reading.

`modal` is an additive defaulted field, so schema version **4** still decodes every stored world;
`STUDY_MESH_PROMPT_VERSION` moved to **6** for the modal lexeme and to **7** for clause splitting
(below). Both are free cache invalidations that change only newly built sessions.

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

**A slot says only its own share.** The skeleton already spells the verb, so an object gloss that
opens by restating it says the verb twice: `glossByVerb["bathe"] = "bathe with warm water"` on
ရေပူ produced "Will not bathe bathe with warm water". `slotLocalGloss` removes the verb's share —
the resolved phrase, the mood phrase, the plain gloss or a rendered per-verb cell, longest first —
and keeps the residue, "with warm water". A gloss that is nothing but the verb leaves the slot
silent, and a **declared-but-empty `glossByVerb` entry means the same thing**: a tied or cognate
object the learner language already carries inside the verb (ရေ in ရေချိုး). Only a *leading*
restatement is removed, so an object that merely ends in the verb's word ("warm water" for a verb
"water", "a walk" for "take") is kept whole. The boundary test is mechanical: whitespace or
punctuation ends a word, and in a script that writes no spaces a substring is already a word.
This runs in the engine, so it repairs persisted worlds with no schema change.

Tidying collapses whitespace and closes up terminal punctuation, but separators keep their spaces:
`there is / exist` is a choice between readings, not a word followed by a full stop.

`StudyMeshGlossHints` is **UI labelling only** — chip sublabels and the mood/negative/soft tags. It is
banned from sentence assembly; treating its labels as fragments is what produced
"She is is...-ing be busy with work-ing".

A gloss that cannot say the whole specimen is **labelled, not hidden**: `glossComplete(state)` is
mechanical (a rendered word no slot represents, a filled slot the skeleton omits, a mood nothing
carries), and the tab appends a *Partial translation* marker beside it. A seed's own recorded gloss
always counts as complete.

## 3. Study text → lexicon pipeline

Five steps in the **existing** study build queue. Nothing else calls the mesh AI methods.

| # | Kind | Granularity | Required | Checkpoint |
| --- | --- | --- | --- | --- |
| 1 | `MESH_EXTRACT` | one call per study-text sentence; a run-on that cannot compose adds one split call plus one extract per clause | yes | seed(s) (+ `embedded`) + their words (`STUDY_TEXT`) + observed realizations + gloss hints + `inflecting` |
| 2 | `MESH_LEXICON` | batches of 8 words | no | extra `GENERATED` words, `expandedBatches`, `expanded` |
| 3 | `MESH_PARADIGM` | **one language-level call** | no | `paradigm` (realizations + gloss cells), refined gloss hints, `paradigmReady` |
| 4 | `MESH_GRAMMAR` | batches of 8 verbs, carrying the computed coverage gap | no | grammar cards, `grammarBatches`, `grammarReady` |
| 5 | `MESH_VALIDATE` | one call, computed sentences only | no | `naturalKeys`, `unnaturalKeys`, `validated` |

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
* **A seed's identity is `(sentenceIndex, id)`, never a model-supplied id alone.** `StudyService`
  stamps `mesh-seed-<index>` for a whole sentence and `mesh-seed-<index>-c<n>` for the n-th clause of a
  split run-on, and `mergeStudyMeshWorlds` dedups on the composite `(sentenceIndex to id)`. Each
  extraction is a separate response, so the model reuses one slug (`mesh-seed-0`) for every sentence;
  keying on that id alone silently dropped every seed after the first, and the step then failed
  verification with "finished without checkpointing its result" even though the call had succeeded.
  Keying on `sentenceIndex` alone would instead drop clause siblings, which legitimately share one
  index; the composite keeps both the reused-id guard and the clause siblings.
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
  are excluded via `studyMeshSurfaceKey`, and study-text sentences are never rewritten. Both verdicts
  are checkpointed — `naturalKeys` and `unnaturalKeys` — and the rejections are **consumed**:
  `getTweaks` drops any chip landing on a rejected key. Coverage moves when this lands, by design.
* Surface comparisons everywhere use `studyMeshSurfaceKey`, which drops whitespace **and invisible
  Unicode format characters** (U+200B zero-width space, joiners, bidi marks, BOM — category `Cf`).
  Those are segmentation hints, not content: a model that drops them from chunks or templates still
  says the same thing. Combining marks and punctuation are kept, so nothing script-specific is
  assumed. Rejection messages escape control and format characters as `\u200b`, otherwise the two
  sides of the comparison look identical in the log.
* `StudyService` validates extraction before it is accepted — the chunks must reproduce the study
  sentence under that key, slot ids must reference collected words of the right role, and a verb slot
  must name a VERB word **or be blank**. On top of that, two mechanical invariants: the verb's lexicon
  surface must not be an **inflected expansion of the observed word** (`wanted` declared for an observed `want`) — a
  citation form the language mutates away is fine, since attestation records the observed form; and the
  slot layer must compose the sentence back under the same key. The chunk-verbatim and citation-form
  guards still **throw** (the queue retries); only the compose check became a branch. The probe composes
  with `seed.copy(embedded = false)` so it tests genuine composition, not the display-only
  short-circuit. When composition reproduces the sentence the seed is kept — playable, or display-only
  when the model itself flagged it `embedded`; when it does not, the sentence is a run-on the four slots
  cannot rebuild, so it is **split into clauses** (below) instead of rejected at build time.
  Realizations are sanitized first: an unknown `agreesWith` is nulled, a reading whose hole does not
  match the template is dropped, and a cell stamped with an **unknown `wordId` is rejected outright**.
  Nulling it would promote one lexeme's whole wordform to a language-wide wildcard — `хочу` rendering
  for `приш` — which is worse than the defect being fixed.
* **A verbless sentence is accepted, not retried.** `QwenStudyMeshParser` reads a null, missing or
  whitespace-only `verb` as `""`, which is what a nominal predicate correctly returns. Rejecting it
  was deterministic, so the three queue attempts were three paid calls that could not succeed and
  the seed stayed missing — or the whole tab read "failed" when it was the first sentence. When the
  slot is blank but the model labelled a VERB chunk, the verb is inferred from that chunk, so a
  verbal sentence whose slot was omitted is not left with a frozen verb. The verb-chunk requirement
  and the citation-form check run only when a verb is present; both round-trips still apply to every
  seed, verbless ones included.
* **A verbless noun goes in `subject`, never in `time`.** The extract prompt says so explicitly, so
  seven weekday labels are extracted as seven subjects instead of a lexical coin-flip between
  `time` and `subject`. The engine canonicalizes the same shape at read time, which is what repairs
  worlds already stored; the prompt rule only keeps future builds from needing the repair.
  `QwenStudyClientTest` asserts the rule is in the prompt actually sent, and that a label extracts
  with `subject` set, `time` null and `verb` blank.
* **A modal is its own lexeme, and its cells realize the whole complex.** The extract prompt asks for
  role `modal`, a chunk beside the verb inside the verb run, `slots.modal` naming it and `slots.verb`
  staying the main verb; every realization of that sentence carries the same modal id, names its mood
  and puts negation on the finite element (`must not {v}`, `မ{v}နိုင်ဘူး`). The paradigm floor accepts
  only modal-null cells for the generic pair and additionally demands a negative cell per attested
  modal, and the grammar path is given the modal lexemes so their cards survive sanitization.
  `QwenStudyClientTest` asserts all three prompts carry the contract.
* **A slot word is a whole noun phrase.** Determiners, numerals, classifiers, measure words and
  adjectives travel with the noun inside one chunk and one word id (`သစ်ပင်တစ်ပင်`, "two birds",
  "hai con chim"); only function words the language writes as separate case/topic markers stay
  outside. A quantity left in the frame is a quantity the learner cannot swap, which is how
  `ငှက်နှစ်ကောင်တစ်ပင်ရှိသည်။` was produced. Two sentences differing only in quantity must therefore
  differ in a slot id, and ids are unique per distinct surface — one id never names two words.
* **A verb chunk contains only the verb.** A noun bound to it — a tied/cognate object or a light-verb
  complement — is its own chunk with its own lexicon entry, role `OBJECT`. Burmese `ခရီးထွက်` splits
  into `ခရီး` + `ထွက်`, so negation lands on the verb: `ခရီးမထွက်ဘူး`, not `မခရီးထွက်ဘူး`. Okell 1969
  §2.16 describes the tied-noun `NmaV` pattern and §6.19 n.1 notes `ma` attaches to verb bases;
  Vittrant 2005 pp.148–149 reports the same "negatibility" restriction (`စမလုပ်ဘူး`, `*မစလုပ်ဘူး`).
  Hindi conjunct verbs (Masica 1991 p.368), Turkish `yardım etmek` and English *take a walk* behave
  alike. The rule is structural, so it needs no engine change and no language branch.
* `generateStudyMeshParadigm` requires at least one affirmative and one negative realization **only
  when the lexicon has verbs** — an all-verbless world has no polarity to mark, and the verb-only
  grammar batches plan nothing for it;
  `generateStudyMeshGrammar` strips a card cell's `wordId`, since the engine re-stamps it from the
  card — every reader of card realizations must stamp the same way. The request carries
  `studyMeshGrammarGaps`, so a stem-mutating language is asked for whole forms per bundle while an
  isolating one is asked for none and still gets gloss cards. Expansion output is forced to
  `GENERATED`.
* A stale `schemaVersion` world is replaced with an empty current-schema world before any mesh step
  runs, and the planner treats it as unbuilt. Mesh content is derived AI output, fully rebuildable.
* Retries use the queue's existing backoff (`5s / 30s / 60s`) plus jitter for mesh kinds, since mesh
  batches run in parallel across sessions. Cancellation is cooperative and keeps checkpoints.

### Clause splitting

A study session whose whole text is one messy run-on — an embedded question, a conditional, a main
clause and two reason clauses chained together, plus a stray quote and an emoji — cannot be rebuilt by
the four-slot compose layer. Rejecting it (the old behaviour) retried three paid calls and left the
session with **zero** usable seeds, which makes the mesh useless for that text. Instead, when the
compose probe fails, `StudyService.extractStudyMeshUncached` makes **one** additional build-queue call,
`aiClient.splitStudyMeshClauses(request)`, and extracts each returned clause as its own seed:

* The splitter returns 2–6 contiguous **verbatim** spans. `studyMeshClauseSpans(sentence, spans)` (pure,
  in `StudyMeshEngine.kt`) verifies them language-agnostically: each span is non-empty with at least one
  Unicode letter, the spans occur in reading order as non-overlapping substrings, and every gap —
  leading, between and trailing — carries **no** letter or digit (`Char.isLetterOrDigit`). Whitespace,
  punctuation, symbols and emoji (a 😭, a stray `”`) may fall between spans; a trailing `.` is a legal
  gap. Invalid or empty spans return null.
* **Valid spans** → each span is extracted recursively with `allowSplit = false` (depth cap 1, no
  re-split) under the parent's `sentenceIndex`, stamped `mesh-seed-<index>` for the first and
  `mesh-seed-<index>-c<n>` for the rest. Words union by id; realizations union of the composing cells.
  A span whose own extraction throws is caught (rethrowing `CancellationException`) and becomes a
  **minimal display-only seed**: one SUBJECT word whose surface is the span, `slots.subject` naming it,
  `verb = ""`, `embedded = true`, `gloss = ""`. Its subject id is derived from the seed id
  (`<id>-label`), so two failed spans keep distinct state keys and never collapse on the engine's
  first-wins seed lookup.
* **Invalid/empty spans**, or a sub-call at the depth cap, → the whole sentence falls back to
  `seed.copy(embedded = true)` with its realizations **dropped** (they did not compose) and its words
  kept. A thrown split-call exception (transport/parse) propagates so the queue retries; a
  deterministic-invalid split falls back without wasting a retry.
* An `embedded` seed **renders verbatim**: `render` short-circuits to the seed's stored chunks before
  composing, so a display-only clause is shown exactly as written and never drifts (compose appends
  paradigm punctuation when the frame has no tail). `getTweaks` returns nothing for it.

The split fires only on compose failure, so the happy path is still one extract call; the worst case is
1 extract + 1 split + ≤6 sub-extracts = 8 calls for one messy sentence. This is **prompt version 7**
(schema stays 4): the cache fingerprint carries the prompt version, so the bump is free and only newly
built sessions split. A sentence that already FAILED needs a `MESH_EXTRACT` retry, not a rebuild.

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
* Every sentence change **speaks the sentence**; a preview (star hover, chip or star hold) is spoken
  too, once it has settled for `STUDY_MESH_PREVIEW_SPEECH_MS` (250 ms). Opening the tab is silent, a
  no-op move is silent, sweeping the pointer says nothing, and restoring the committed sentence on
  leave does not repeat it. The mesh owns one speech job: when the shown sentence moves on, the job
  is cancelled and the abandoned sentence is un-marked as heard, so a later tap still speaks it.
  `StudyScreen`'s `onSpeak` re-checks `currentCoroutineContext().isActive` after the TTS fetch — a
  cache hit may not suspend, and `runCatching` swallows cancellation — so **audio that arrives after
  the specimen changed never plays**. The two-note chime (`MeshSfx`, Web Audio, unlocked on the first
  gesture) stays on real moves only, keyed on `morphNonce`.
* **Only the pieces that actually changed animate.** `studyMeshPieces(previous, next)` diffs the
  rendered chunks by identity — slot pieces by role, markers by side and owning slot — so a verb swap
  is a *replace* (a short flip), a new marker or slot is an *enter* (drop-in), and a departing piece
  *exits* in place for 180 ms before it is dropped. Untouched pieces keep their DOM nodes and stay
  still. Reconciling is idempotent, so a recomposition never restarts an animation.
* Tweak deck straight from `getTweaks`, with localized group headings. Tap applies; long press
  (350 ms) previews without committing — releasing after a hold does not apply the tweak. The option
  in use stays in the deck **highlighted** (`aria-pressed`, `data-selected`) rather than disappearing.
* Controls: undo, redo, Surprise (a random legal move that is never the current option), reset to
  seed, speak, reading/gloss toggles. The toggles are owned by the tab and keyed on `session.text`,
  so a build step delivering more mesh data never resets them.
* **Learner state survives a mid-build update.** Progress, preview, morph pulse, spoken surface,
  speech job and chunk pieces are keyed on `world.seeds.map { it.id }`, not on the engine instance, so a checkpoint
  arriving while the learner is playing does not throw them back to the first seed.
* **An incomplete gloss is labelled** with a *Partial translation* marker beside it, in all ten
  locales, whenever `glossComplete` is false.
* Trail shows the last 8 states with the current one highlighted; coverage reports study-text words
  and expansions together.
* States: building, partial (retry banner for the optional steps only), failed extraction (retry, never
  a dead end), and no study text (tab explains why it is empty). The mesh is playable from its first
  checkpoint, so `studyMeshStillBuilding(world, buildState)` shows a *still building more forms*
  spinner only while a missing step could yet arrive — a step in flight, or a step neither ready nor
  failed. A failed step is reported as partial, never as still building.

Learner progress — history, cursor, touched words — lives in `StudyMeshProgress` in memory only.
**No per-user data is persisted**; only the AI-produced world is stored with the session.

### Constellation

`StudyMeshConstellation.kt` draws the lexicon above the content on a Compose `Canvas` with a single
`requestAnimationFrame` loop: study-text nodes larger and brighter than generated ones, **every node
labelled with its surface**, an edge between two words that share a study-text seed, current-sentence
words glowing in their role colour and joined by an animated dashed path in word order, a pulse ring
on morph, gentle drift. `studyMeshDrift(index, frame, animated)` is the one drift formula: the canvas
dot and the invisible star over it read the same pair, so the target can never slide off its dot.
It caps at 64 nodes (32 on low-end devices, detected with the existing `StudyBubblesFpsMonitor`),
paints only while on-screen and the document is visible, and renders a static frame under
`prefers-reduced-motion: reduce` — which also disables the chunk enter/replace/exit animations.

**The picture is a map of what is reachable.** A transparent `role="button"` Div sits over each dot,
the established many-small-targets pattern (`SceneBubble`, `BodyMap`) rather than canvas hit-testing,
so keyboard and screen readers work with no coordinate math. `studyMeshStarTweaks` reads the same
`getTweaks` groups the deck renders and keeps only slot `add`/`replace` codes, so a star offers exactly
the move its chip offers: tap applies through the same `move()`, hover previews, and a 350 ms hold
previews on touch. Words with no legal move — a verb that cannot take the current object, a particle,
every word of an `embedded` seed — draw dim and carry `aria-disabled`, out of the tab order.
Hover listens to `pointerenter`/`pointerleave` gated on `pointerType != "touch"`, because the
compatibility `mouseenter` fires *after* `pointerup` on touch and would strand a preview.
Each star's `ref` registers itself in a plain `starElements` map keyed by `wordId` (identity-guarded
removal on dispose), and the frame loop writes one transform per registered star. A captured element
list would go stale: the two-pass emission destroys and recreates a star when its reachability flips.
Transform-only writes keep it off the layout path, inside the same off-screen / hidden / FPS gates.
Edges are computed from `world.seeds` alone, so the picture is stable across moves; a world of
single-word seeds honestly draws no lines. Nothing here is persisted: **the schema stays 4**, so no
stored world is rebuilt.

## 5. Tests

| Suite | Location | Covers |
| --- | --- | --- |
| `StudyMeshEngineTest` (114) | `core/src/commonTest` | Citation forms carrying fusional and agglutinative verbs, per-lexeme whole forms blocking a transferred ending, a mutated citation form composing with no model-supplied whole form, the stem-mutation filter dropping fused cells but never starving a generated lexeme, moodless modifier cells wrapping the resolved form, tied nouns negating on the verb, `embedded` seeds offering no tweaks, `unnaturalKeys` pruning exactly one chip, mechanical gloss completeness, seed round-trip through composition, a second occurrence of a role keeping its own word (two objects, two verbs), degree and final particles surviving composition, a marker outside the verb run kept in both spaced and unspaced scripts and never doubled by its clause cell, a seed using its own frame when another shares its roles, spaced readings in an unspaced script, gloss separators keeping their spaces, spaced sentence terminators, normalize branches + idempotence, 1000 random walks per fixture, one-slot moves, no-op filtering, unrealizable moods and softeners withheld, study-language chip labels, connectivity between all seed pairs, bare-verb hubs, ripple reporting, circumfix negation with no ordering field, suppletion and agreement blocking general cells, clause-level softeners, analogy transfer and refusal, stem-leak repair (both leak shapes, parallel reading, auxiliaries left intact), sentence-shaped glosses, a slot gloss never restating the verb (spaced and unspaced learner scripts) while an object merely ending in the verb's word is kept, an empty override silencing a tied object, invisible format characters ignored by surface keys and alignment, coverage, node cap, co-occurrence edges attested by a seed in every fixture (cap-skipped words dropped, `embedded` seeds still attesting, single-word seeds drawing none), merge additivity, seeds keyed by sentence so a reused id never drops one, verbless seeds composing verbatim in a spaced and an unspaced script, a clause cell never wrapping a clause with no verb, noun swaps keeping their own frames and their own gloss, normalize never inventing a verb nor stripping an object no verb licenses, every verbal chip withheld while the verbal seed of the same world keeps them, removing the last noun not being a move, verbless seed pairs connected by one-slot moves, 1000 random walks over the verbless fixture, seven weekday labels stored half `time` / half `subject` playing as one `subject` deck where every day reaches every other, a day swap being one move that replaces the noun instead of adding a second one (`MondayTuesday.`), a verbless clause never keeping two noun slots, a verbal seed of the same world keeping its genuine time adjunct and its `time` deck, 1000 random walks over the weekday fixture, a polar question keeping its particle and its terminator through mood, negation and verb swaps in a spaced and an unspaced script, a question staying a question when the text also has statements, a numeral-plus-classifier travelling inside the noun slot through swaps and negation, the coarser extraction that leaves a quantity outside the slot collapsing two seeds into one state, Russian past gender/number agreement inside a negative, English progressive agreement and its negative, a dative object refused by an accusative verb and dropped on a verb swap, a subject case marker neither stranded nor doubled and dying with its noun, a separate-word modal round-tripping in both storage shapes, Spanish negative concord marked exactly once, constituent negation surviving clausal negation, negating a modal chain stored as a particle and as a second verb (`I must not eat rice.`), a post-verbal modal inside a circumfix keeping its fused marker and its reading, the modal deck swapping and removing the modal, a mood the modal cannot express withheld, 1000 random walks over the modal fixture, clause siblings sharing a sentence index keeping distinct ids, the verbatim ordered clause-span verifier covering every lexical word (emoji gap accepted, letter gap and out-of-order spans rejected), an embedded seed rendering verbatim even when compose would drift, and a minimal embedded label rendering verbatim despite paradigm punctuation. |
| `StudyMeshBuildTest` (34) | `server/src/test` | One call per sentence, one seed per sentence even when the model reuses a seed id, inflected-expansion and compose round-trip rejection, a mutated citation form composing with no model-supplied whole form, an orphan `wordId` dropped rather than promoted to a wildcard, computed grammar gaps only where the language mutates its citation form, persisted validator rejections pruning exactly those tweaks, zero-width tolerance, rejected answers re-asked rather than replayed, cache placement above validation, five-step ordering, the paradigm as one language-level call carrying every seed and the whole lexicon, both-polarity requirement, paradigm failure keeping steps 1–2 complete, grammar failure and cancellation checkpoints, gloss-only cards for isolating languages, validation scope, total optional failure, stale-schema rebuild, the architecture guard, a missing/null/blank verb read as no verb, a noun-only sentence extracted and checkpointed without a verb, a blank verb slot repaired from a labelled verb chunk, an all-verbless world needing no polarity cells and planning no grammar batch, a run-on that cannot compose split into one playable seed per clause, an invalid split falling back to a display-only seed with its cells dropped, an embedded seed that still composes kept display-only without a split call, a failed clause staying display-only beside its playable siblings, clause seeds checkpointed once with no re-split on a re-run, and the reported Burmese run-on splitting into clause seeds instead of failing. |
| `StudyMeshLogicTest` (19) | `app/web/src/jsTest` | Drift exactly zero when still, inside its radius and out of phase between neighbours across 200 frames, progress opens on the seed, no-op applies, redo-tail truncation, undo/redo bounds, seeded Surprise walks, piece diffing (only the swapped slot animates and reconciling twice is a no-op, a dropped slot lingers then returns as an enter, negation enters markers while the ending replaces), the still-building verdict, an embedded specimen reporting a partial translation, star ownership (the chip's own slot code, a selected word, no star for a mood/negation/removal or a verb that cannot take the object, an embedded seed leaving every star inert, a colon-bearing word id parsed whole). |
| `StudyMeshTabTest` (28) | `app/web/src/jsTest` | Tab registration in Exposure, first-seed render, seed switching, tap/undo/redo/reset, long-press preview, speech on every change and on a settled preview (silence on open, on a pointer sweep, and on restoring the committed sentence), audio abandoned before it loads never playing while a sentence still on screen does, a star gaining a drift transform, selected-chip highlighting, pinned specimen + localized deck, single dissected specimen with shaded markers and plain punctuation, toggles (including survival across new mesh data), unchanged chunks keeping their DOM nodes, a removed chunk playing its exit then leaving, retry wiring, partial banner, blank-text state, stars over an `aria-hidden` canvas in a labelled group, a star tap moving its slot, hover preview restoring on leave (and a touch compatibility event ignored), an unreachable star dim and inert, a held star previewing then swallowing its click, clause siblings sharing a sentence index each getting a chip and their own specimen. |

```shell
CHROME_BIN=/snap/bin/chromium ./gradlew --offline \
  :core:jvmTest :core:jsBrowserTest :server:test :app:web:jsBrowserTest
```

`CHROME_BIN` is required for **every** JS browser suite, `:core:jsBrowserTest` included.

## 6. Known limitations

* A mood the language does not mark on the current verb is not offered at all, rather than rendered
  with an invented marker. If no cell realizes it and analogy cannot derive it, the chip is absent.
* Analogy is deliberately conservative: it refuses whenever the base form carries a competing prefix
  or a mismatched suffix. A gap the study text and the paradigm both leave open stays a gap.
* In a stem-mutating language a bundle is only as complete as its per-lexeme whole forms. If the
  grammar step fails or a card omits a bundle, that mood is absent rather than invented — the fused
  language-level cell was dropped on purpose, because it would produce `пришёлу`.
* A run-on the four slots cannot compose is split into clause seeds (prompt version 7); a clause that
  still cannot be extracted, or a sentence whose split is invalid, stays a display-only `embedded` seed
  shown verbatim. The slot layer addresses one clause; representing clausal embedding properly would
  need a recursive slot tree, which this engine does not have, so a multi-clause seed is never
  interactive.
* Clause siblings share a `sentenceIndex` but keep distinct ids and distinct slots, so each renders its
  own span. Two clauses whose slots are nonetheless identical share one state key and the first wins —
  the same pre-existing limitation as the identical-slot seeds below. The minimal fallback gives each
  failed span a distinct subject id (`<id>-label`) precisely to avoid it.
* Attested cells are re-derived from every seed's verbatim chunks, including `embedded` ones
  (`studyMeshAttestedCells` / `studyMeshStemMutating`). A whole-sentence fallback keeps its chunks, so it
  still attests the forms it shows; only its suspect `realizations` are dropped. This is pre-existing —
  model-declared embedded seeds attest today — and grounded in verbatim chunks; excluding embedded seeds
  from attestation would be a larger engine change, out of scope here.
* The stem-mutation verdict is whole-language, taken from the seeds. A language that mutates only
  some verbs is treated conservatively: one verb keeping its citation form in its own run is enough
  to keep the fused cells, and the per-lexeme cells still outrank them for the irregular verbs.
* A session extracted before the whole-noun-phrase or citation-form rules still carries quantities in
  its frames and sub-word stems in its lexicon. The engine cannot move a numeral into a slot it was
  never given, nor recover a wordform from a truncated stem; only a rebuild of that session's mesh
  fixes it, and **only `STUDY_MESH_SCHEMA_VERSION` makes a stored world stale** —
  `studyMeshWorldStale()` reads that field alone, so a schema bump costs fresh provider calls for
  every existing session. A `STUDY_MESH_PROMPT_VERSION` bump costs nothing: it only invalidates the
  in-memory cache, and the planner skips a sentence that already has a seed, so it changes future
  builds only. That is why a defect repairable at read time (the weekday split below) is repaired in
  the engine rather than by a bump. Two seeds whose slots are identical because the quantity sits
  outside them share one state key, and the first seed wins. Verbless seeds have no verb to
  differentiate them either, so two labels whose nouns both sit outside the slot layer collapse the
  same way.
* A verbless label whose noun extraction tagged `time` is canonicalized to `subject` at read time,
  so an existing weekday session plays as one deck without a rebuild. The repair only covers the
  lone-noun shape: a label whose noun sits outside the slot layer entirely still has nothing to move.
* Word order for a mood that never appears in the study text is borrowed from the closest seed
  frame. The repair is silent — the engine guarantees a legal sentence, not a commentary.
* **A world extracted before prompt version 6 has no modal lexeme.** `must`, `can`, `နိုင်`, `phải`
  were stored as a particle or a second verb with no `slots.modal`, so negating `I must eat rice.`
  still yields `I do not eat rice.` there. The dimension itself is additive and free — schema version
  4 is unchanged, so nothing is stale and no rebuild is bought — but the engine cannot invent a modal
  word the extraction never named. Only a session built after the bump carries one. A prompt rule
  alone could never have fixed it: extract cells are unioned into one language-wide paradigm
  (`mergeStudyMeshParadigms`), so an unscoped `must not {v}` cell would put a modal into every other
  sentence of the same bundle, and a grammar card is per-verb, not per-sentence.
* `bfs` stops at 20 000 visited states and returns the endpoints as a two-step path; with study-text
  lexicons the direct walk almost always succeeds first.
* The canvas is decorative: it is capped, paused off-screen, and static under reduced motion, so it
  never gates the playground. The stars over it are the interactive layer, and they only ever offer
  moves the deck already offers.
