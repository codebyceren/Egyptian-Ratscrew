# Team contributions

**CS2001 · Project 60 · Egyptian Ratscrew**

[GitHub repository](https://github.com/codebyceren/Egyptian-Ratscrew) · [Commit history](https://github.com/codebyceren/Egyptian-Ratscrew/commits/main/) · [AI-use statement](AI-Use.md)

## Technical report presentation

The three-minute report walkthrough is split equally. Times are relative to the start of this section.

| Presenter | Time | Report pages | Topics |
| --- | --- | --- | --- |
| Ceren Günhan | 0:00–1:30 | 1–5 | Game objectives, Friends and Bots setup, tests 49–54, the Player hierarchy, polymorphism through responseTime(), and the controls for flipping and claiming cards. |
| Muslima Mamajonova | 1:30–3:00 | 6–14 | The Queen–2–2 example, saving and restoring a match, tests 32 and 33, the SumTen experiment, macOS checks, team contributions and AI use. |

## Repository contributions

The team started from an AI-assisted version. The table follows the initial submissions listed on page 14 of the report. Each account submitted 24 files. The presentation covers some topics across both submissions.

| Team member | Initial submission | Selected files |
| --- | --- | --- |
| Ceren Günhan (codebyceren) | Swing interface, graphics, language support, resources, screenshots and the design experiment. Commit `6b5b9e7` added 1,379 lines. | [App.java](../src/view/App.java), [Art.java](../src/view/Art.java), [Languages.java](../src/util/Languages.java), [DesignCheck.java](../tests/view/DesignCheck.java) |
| Muslima Mamajonova (muslima97) | Game rules, player classes, turn controller, persistence, automated tests, build script and documentation. Commit `ea559da` added 1,519 lines. | [Match.java](../src/model/Match.java), [TurnController.java](../src/controller/TurnController.java), [Archive.java](../src/persistence/Archive.java), [Run.java](../tests/view/Run.java), [RecoveryCheck.java](../tests/view/RecoveryCheck.java) |

Ceren later updated the [README](../README.md) and the team contribution record. The commit history documents uploads and edits. File and line counts alone cannot establish individual authorship or effort.

## Review and verification

| Check | Reviewer | Observation | Evidence |
| --- | --- | --- | --- |
| Player setup | Ceren Günhan | Ceren identified a bot selector in Friends mode. The revised setup accepts human players only in Friends mode and shows difficulty controls in Bots mode. | [Friends](Friends.png), [Bots](Bots.png), [tests 49–54](results.txt) |
| Player setup and GUI | Muslima Mamajonova | Muslima tested the player setup interface submitted by Ceren, checking the Friends and Bots modes. | [Setup code](../src/view/App.java), [Friends](Friends.png), [Bots](Bots.png) |
| Desktop workflows | Ceren Günhan | Local play, bot claims, saving and loading after a restart, and pausing, resuming and resizing worked on macOS. | Technical report, page 13 |

## Automated test results

On 24 December 2026, the team ran `bash build.sh` on macOS. All 63 checks passed.

| Test program | Passed | Key findings |
| --- | --- | --- |
| [Run](results.txt) | 54/54 | Test 32 restored a pending claim. Test 33 confirmed that all 52 cards remained accounted for across 90 simulated games. Tests 49–54 checked both setup modes for two, three and four players. |
| [DesignCheck](design-results.txt) | 7/7 | The experimental SumTen rule accepted 3 and 7 while preserving doubles and sandwiches. The rule remained confined to the experiment. |
| [RecoveryCheck](recovery-results.txt) | 2/2 | A new Java process restored the match. The next Queen transferred the challenge to the other player with two attempts remaining. |
