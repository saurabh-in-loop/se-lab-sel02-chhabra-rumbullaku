# AI Prompt Log

One entry for every AI interaction that contributed to what you submit.
If you used no AI in a lab, write "No AI used." under that lab's heading.

Copy this block for each entry:

```
### YYYY-MM-DD — <tool> — <your name>
**Goal:** what you wanted
**Prompt:**
> your prompt, verbatim
**Kept / changed / rejected, and why:**
```

---

## Lab 1

### 2026-10-30 – ChatGPT – Requirements Engineering

**Goal:** Complete the Lab 1 requirements engineering documentation.

**Prompt:**
> Help me complete the Lab 1 report according to the assignment PDF. Prepare the functional requirements with sources and acceptance criteria, non-functional requirements, use cases and traceability matrix based on the stakeholder session.

**Kept / changed / rejected, and why:**
> Used AI suggestions as a starting point for the documentation. Reviewed and adjusted the requirements, acceptance criteria and use cases according to the actual decisions made by the CEO.

---

### 2026-11-07 – ChatGPT – Stakeholder Conflict Analysis

**Goal:** Analyse conflicts between the two stakeholder emails and document how the reference application handles them.

**Prompt:**
> Analyse the two stakeholder emails, identify conflicting expectations and compare them with the behaviour of the reference application. Help me write the silently decided conflicts section of the report.

**Kept / changed / rejected, and why:**
> Used the comparison to document conflicts involving overbooking, booking confirmation, cancellation, pricing, payment and personal data. Prioritised the final decisions made by the CEO.

## Lab 2

### 2026-11-25 – ChatGPT – Class Diagram Revision
**Goal:** Review and revise the Lab 2 domain/design class diagram for completeness and consistency with the requirements.

**Prompt:**
> Review my Lab 2 class diagram against our Lab 1 functional requirements and the reference application domain. Check for missing attributes, incorrect multiplicities, unclear association names, and violations of object-oriented design principles, and suggest specific improvements.

**Kept / changed / rejected, and why:**
> Kept the AI suggestions for adding missing multiplicities, refining association directions, and separating tightly coupled responsibilities. Rejected changes that introduced unnecessary classes or implementation details beyond the scope of the Lab 2 model.

---

### 2026-11-25 – ChatGPT – Reference Application Revision (Lab 2)
**Goal:** Audit and revise our implementation and analysis of the Lab 2 reference application.

**Prompt:**
> Revise my work on the Lab 2 reference application. Check whether our findings for the domain model are consistent with the code and our own domain model. Check for missing attributes. 

**Kept / changed / rejected, and why:**
> Used the feedback to fix mismatched method signatures, add missing input validations, and align the code behavior with the updated class diagram. 

## Lab 3

### 2026-12-09 – ChatGPT – ADR Critique & Mermaid Class Diagram Transcription
**Goal:** Critique our finished Architecture Decision Records for potential weaknesses and transcribe the updated pattern roles into Mermaid syntax for the class diagram.

**Prompt:**
> Here is my finished Architecture Decision Record (`ADR-001`) where we chose to apply the Observer pattern to our booking notification classes in the hotel booking system to solve tight coupling between booking state changes and notification logic. What are the specific weaknesses, trade-offs, and potential maintenance pitfalls of applying this pattern here? Additionally, transcribe the updated relationships for these classes into valid Mermaid class diagram syntax with stereotypes marking each pattern role.

**Kept / changed / rejected, and why:**
> Kept the critique points regarding notification ordering and memory leak risks from unregistered observers to strengthen the "Consequences" section of `ADR-001`. Used the Mermaid syntax with stereotypes (`«Subject»`, `«ConcreteObserver»`) to update `docs/design/class-diagram.png`, while manually verifying that all class names and associations matched our own Lab 2 model.
## Lab 4
