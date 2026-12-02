---
name: demo-prep
description: Prepare the Dec 9 presentation as a build story - a timed live-demo script (docs/demo-script.md), slide-by-slide content (docs/slides-content.md) where each steering moment is tied to the class it produced and a CSC110 concept, with GitHub links and real code snippets, then a practice Q&A. Use for "demo", "presentation", "slides", "practice", or "get ready to present".
---

# Demo Prep

The presentation is a **build story**: the app working live, then how the student's steering shaped the classes
and which CSC110 concepts they use. The student does NOT walk through code in an editor; slides show short snippets
and link to files on GitHub.

Inputs (read these, not the whole repo): `docs/reference/slide-deck-outline.md`, `docs/reference/deliverables.md`
(rubrics), `docs/02-project-plan.md` (manual test checklist), `docs/03-class-design.md`, `docs/concept-map.md`,
`docs/steering-log.md`, `docs/decisions.md`, and the save file in `data/`. Open a `src/` file only to copy a real snippet.

1. **Demo script** → `docs/demo-script.md`: a ~3 minute story through the app (a named user with a goal, not a
   menu tour) that hits every major requirement, including one **error case**, a **summary updating**, and
   **save → close → reopen**. Table: step · what to click · what to say (1 sentence) · requirement shown.
   Start with a **reset** step (which sample file to load so the demo starts the same every time).

2. **Pick 2–3 steering moments, with the student.** From `docs/steering-log.md` (and `docs/decisions.md`), list
   the candidate moments where the student changed Claude's direction AND it changed the code. For each candidate
   say which class/method it produced and which CSC110 concept that is. Ask the student to pick 2–3 and confirm
   each in their own words. **Never invent a moment that isn't in the log.** If the log has fewer than 2 real
   moments that changed code, say so honestly and help them find real ones from their commits and decisions.

3. **Slide content** → `docs/slides-content.md`, following the outline (5–7 slides). Per slide: title, short
   bullets (≤ 6 words each), what image/snippet goes on it, and 2–3 sentences of speaker notes in plain words
   the student can say.
   - **GitHub links:** get the repo URL with `git remote get-url origin` (turn it into `https://github.com/<user>/<repo>`).
     Link each class as `<repo>/blob/main/src/<File>.java`, adding `#L<start>-L<end>` for the snippet's lines.
     Check line numbers against the current file.
   - **Snippets:** copy real code (≤ 8 lines) from the current file. Mark the key line. Never paraphrase code.
   - **My classes at a glance:** every class in `src/`, one line each (what it owns or does), model vs UI.
   - **Steering → code slides:** one per moment: Claude suggested → I changed → so now (class/method + link +
     snippet) → CSC110 concept (use the names from `docs/concept-map.md`).
   - **My data:** key fields and why their types; saved vs calculated; 3–5 real lines from the save file.
   The student builds the deck in Google Slides / PowerPoint / Canva and exports `docs/slides.pdf`.

4. **Practice Q&A (worth 15 points, so take it seriously).** The instructor asks ~3 questions, one per area.
   Ask 6 questions (2 per area), ONE at a time, about the student's real code and docs:
   - **Architecture:** why these classes; which class owns which list; why a rule lives in that class and not the
     UI; what happens to linked data when something is edited or deleted; another design they considered.
   - **Your data:** why a field has its type; why something is calculated instead of saved; walk through one line
     of the save file; how loading turns it back into objects.
   - **Steering → concepts:** pick a steering-log entry: what Claude suggested, what they changed, which class or
     method came out of it, which CSC110 concept that is, and how they checked it worked.
   Score each 0–5 (5 = clear, correct, own words, explains *why* and points to the code; 4 = small gaps or one
   hint; 3 = says *what* but not *why*; 1–2 = vague or memorized; 0 = couldn't answer), with one tip to improve.
   For any score under 4, suggest `/explain-it` on that code.

5. Remind them: rehearse once out loud with a timer (about 5 minutes before Q&A), run the app from a fresh download
   of the repo, and put screenshots in the slides as a backup. Then suggest `/checkpoint`.
