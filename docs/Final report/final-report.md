ProjectBuddy final product and SQE report
Product and scope
ProjectBuddy helps students find course project teams and manage join requests. The desktop release supports registration, sign-in, team creation and discovery, applicant history, creator moderation, and administrator account and listing controls. It uses Java Swing, Java 21-compatible source, and a local SQLite database. The project README gives setup and launch instructions.

Architecture and data
Swing screens collect inputs and display results. Application rules enforce capacity and ownership, and JDBC persists state in SQLite. Users can create teams, apply to teams, and become members after approval. The team and its initial membership are saved together. Approval and membership creation also commit together. See the schema and review record.

Quality assurance and results
Measure	Evidence
Requirements traceability	36 of 36 requirements mapped
Formal case baseline	18 Pass, 12 Partial, 6 Pending
Combined automated verification	23 of 23 standalone JUnit invocations passed
Combined code coverage	51.49% lines and 48.00% branches on the documented tested revision
Defects	Two documented defects fixed and retested
The SQA plan, risk register, and metrics report document objectives, release risks, and calculation boundaries.

Contributions and evidence
Anees coordinated application testing and recorded the last-place approval result. Pirha reviewed the architecture and schema, verified My Teams persistence, and contributed the merged restart guide in PR #8. Araza’s individual decline and resubmission record remains pending in Issue #3.

Known verification gaps
The standalone combined run exceeded both configured coverage floors. The earlier local Maven attempt stopped during dependency resolution. The GitHub Actions Maven verification subsequently passed at the submission PR revision. The five-person usability trial and 500-team filtering benchmark remain pending. The full persistence snapshot and remaining partial cases also need evidence. Use the non-functional execution record for those checks before final acceptance.
