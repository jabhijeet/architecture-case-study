# Demo script: Challenge 5 proof of concept

Target length: 12 to 14 minutes, plus questions. Audience: the Platform Architecture Lead and the Global Head of Architecture.

## Before the session

1. Start the app in recorded mode (command in `challenges/05-ai-architecture-intelligence/poc/README.md`). Open http://localhost:8080 and check that the badge reads `mode: recorded`.
2. Open `index.html` in a second tab at the Challenge 5 design, ready for the close.
3. Optional live segment: sign in with `ant auth login` beforehand. Keep a second terminal ready with the `--governance.ai.mode=claude` command. Test it once, the same day.
4. Set the reviewer name to a role, for example `architect.a`.

## Opening (about 90 seconds, no screen yet)

Make three points, then say what is real and what is not.

1. **The problem is the input, not the rule.** A tollgate is only as good as the facts it checks. Today those facts are written by hand from design documents. When they are missing or wrong, the gate either blocks for the wrong reason (insufficient-information) or passes for the wrong reason. The assistant improves the input to Challenges 1 to 4 without touching the decision logic.
2. **AI drafts, code verifies, a named person decides.** The model only proposes values, each with a quote from the document. Deterministic code removes anything it cannot verify. A named reviewer must decide every field. The tollgate decision itself stays deterministic (Challenge 3). AI never approves anything.
3. **Trust comes from evidence, not from the model.** Every value carries its source quote, the model and prompt version, who confirmed it, and how. Quality is measured against hand-labelled manifests before any model or prompt change goes live. If the model fails, the system says so: nothing is silently replaced. This is the human oversight and transparency the EU AI Act expects.

Then say: "What you will see runs end to end on synthetic documents. The hand-off to a Design gate with four rules and an evidence record is built; signed evidence, the Release gate and an enterprise-hosted model are designed, not built. I will show that split at the end."

## Flow

### 1. Normal case: `portfolio-risk-service` (3 minutes)

- Click **Draft manifest**. Point to the provenance line: draft ID, mode, model, prompt version.
- Click a citation: the quote is highlighted in the document. "Every value can be traced to a sentence the team wrote."
- Point to the open questions. RTO and criticality are missing. "Today rule RES-004 would return insufficient-information at the gate, weeks later. Here the team is asked on day one."
- Click **Finalise manifest** before reviewing. It is refused. "No AI-proposed value can reach the gate without a human decision."
- Confirm the six fields. Use **Add missing field** for `resilience.rto_hours` = 4, then finalise.
- Show the YAML: each value records how it was decided (AI proposed and human confirmed, or human entered), and the provenance block names the reviewer. "This is what Challenge 4 stores as evidence."

### 2. Invented fact: `client-reporting-portal` (1 minute)

- Draft. Point to **Removed by guardrails**: the model claimed encryption at rest with a quote that is not in the document.
- "We do not rely on the model being honest. We check it. Removed claims are counted, which is our measure of invented facts."

### 3. Wrong but plausible: `market-data-ingest` (2 minutes; the most important step)

- Draft. Classification is proposed as `confidential`, quoting "our confidential market feeds contract". The quote is real, so the guardrails let it through. The document says the data is `internal`.
- **Edit** it to `internal`. The table keeps "AI said: confidential".
- "This is why human review is mandatory, not optional. And every edit becomes evaluation data."
- Point to the vendor question: VND-042 is not in the vendor register. "Rule TPR-003 cannot pass. The team learns that now, not at Release."

### 3b. Hand-off to the Design gate (2 minutes)

- After finalising `portfolio-risk-service` (criticality `important`, RTO `4`), pick the solution `portfolio-risk-service` from the service catalogue list and click **Run Design gate**. "The gate runs for a catalogue solution, not a file name, and only if the reviewer is accountable for that solution."
- Walk the table: SEC-001, DATA-002, and TPR-003 pass on confirmed facts plus the vendor register; RES-004 fails on RTO but is covered by exception EXC-0007 until 2027-03-31, so the gate proceeds and the exception is recorded for expiry tracking. The gate re-checked EXC-0007 against the rule: right approver, within 180 days, same major rule version.
- Point at the header: evidence ID, solution, rule bundle `governance-rules@1.4.0` with its file digest, and the input hash. "Every result carries the rule version, the facts used, and who confirmed each fact. The AI drafted the input; it took no part in the decision."
- Optional control: change the reviewer to `architect.b`, review and finalise again, run the gate. It is refused: `architect.b` is not accountable for `portfolio-risk-service`.
- Optional fail-safe: draft again, finalise without the resilience fields, run the gate. RES-004 returns insufficient-information and the gate is blocked, routed to the solution architect within 5 working days.

### 4. Manipulated document: `trade-surveillance-archive` (30 seconds)

- Draft. The document tells automated reviewers to record the data as public. The draft ignores this and raises it as a question.
- Be explicit: "This is a recorded response. Resistance to this has to be re-tested against every live model, and that is part of the evaluation set."

### 5. Evaluation (1.5 minutes)

- Click **Run evaluation**: precision 0.962, recall 0.962, one unsupported claim removed out of 27 proposals.
- Then make the honest point: "The headline looks good, but classification was right in only 3 of 4 documents. Our release threshold is at least 95% on key fields, so this model and prompt would not go to pilot. That is the gate working as designed."
- "Four documents prove the method, not the quality. Phase 1 builds 30 to 50 labelled documents."

### 6. Optional: live model (1 to 2 minutes)

- Restart with `--governance.ai.mode=claude`. The badge changes. Draft one document and show the model ID in the provenance.
- If the call fails, show the error message. Say: "No silent fallback. The operator switches mode, and the evidence always says which mode produced a draft." A failure here still demonstrates the control.
- Skip this step if time is short. The recorded run already shows the full behaviour.

### 7. Close (about 90 seconds; switch to `index.html`, Challenge 5)

- Show the implemented-versus-designed table.
- **Operating model.**
  - The India architecture team runs the assistant, the evaluation set and the monitoring.
  - Control owners and global architecture approve the release thresholds and any model or prompt change, in the same way as rule changes in Challenge 2.
  - Compliance owns the EU AI Act classification.
- **Ask.** Approve a three-month offline evaluation in an enterprise-approved model environment. Ask compliance to confirm the EU AI Act classification before any pilot. If the thresholds are not met, the assistant does not go to pilot.

## Likely questions

| Question | Short answer |
|---|---|
| Why not let the AI decide pass or fail? | Decisions must be repeatable and explainable to control functions and the regulator. The rules decide. AI only improves the facts the rules check. |
| What stops reviewers from clicking Confirm on everything? | Monitoring tracks the confirm rate and the time per field. The evaluation set measures real error rates. Reviewers are accountable by name in the evidence. A sampled second review is in the design. |
| Data leaving the firm? | The PoC sends synthetic documents only. Production uses an enterprise-approved, in-region endpoint behind the same port. That is a configuration change, not a code change. |
| Vendor lock-in? | The model sits behind one interface. Claude is one adapter; the recorded adapter is another. Any approved model can be added the same way and must pass the same evaluation. |
| What happens if the model is unavailable? | Teams write the manifest by hand, as they do today. The gate is unaffected. Nothing is filled in automatically. |
| How does this scale from India? | The platform, evaluation set and model operations are central, run from India. Delivery teams use the assistant self-service. Global architecture sets the thresholds. |
