# Team contributions

**CS2001 · Project 60 · Egyptian Ratscrew**

[GitHub repository](https://github.com/codebyceren/Egyptian-Ratscrew) · [Commit history on main](https://github.com/codebyceren/Egyptian-Ratscrew/commits/main/)

## Repository contributions

The table groups files by the account that submitted them. The team started from an existing AI-assisted version. The commit history records the uploads and subsequent edits. See [AI-Use.md](AI-Use.md) for details.

| Team member | Files and changes submitted | Related evidence |
| --- | --- | --- |
| Ceren Günhan (codebyceren) | Swing interface, graphics, language support, resources, screenshots and the design evaluation. Updated the README with team details and the repository link. | [App.java](../src/view/App.java), [Art.java](../src/view/Art.java), [DesignCheck.java](../tests/view/DesignCheck.java), [README](../README.md) |
| Muslima Mamajonova (muslima97) | Game rules, player classes, turn controller, save and load logic, main test runner, recovery checks, build script and technical documentation. | [Match.java](../src/model/Match.java), [TurnController.java](../src/controller/TurnController.java), [Archive.java](../src/persistence/Archive.java), [RecoveryCheck.java](../tests/view/RecoveryCheck.java), [Test cases](TestCases.md) |

## Review and verification

| Check | Reviewer | Observation | Evidence |
| --- | --- | --- | --- |
| Player setup | Ceren | An earlier version allowed bot selection in friends mode. The revised screen accepts human players only. Bot difficulty controls appear in bot mode. | [Friends setup](Friends.png), [Bot setup](Bots.png), [Cases 49–54](results.txt) |
| Desktop workflows | Ceren | On macOS, local play, bot claims, saving and loading after a full restart, and pausing, resuming and resizing all worked during the walkthrough. | Technical report, page 13 |

## Automated results

The team ran `bash build.sh` on macOS on 24 December 2026. All 63 checks passed.

| Test program | Result | What it verified |
| --- | --- | --- |
| [Run](results.txt) | 54/54 | Game rules, input validation, interface workflows and persistence. Case 33 included 90 complete games and checked that the total stayed at 52 cards. |
| [DesignCheck](design-results.txt) | 7/7 | The experimental SumTen rule accepted 3 and 7 while preserving the existing double and sandwich examples. |
| [RecoveryCheck](recovery-results.txt) | 2/2 | A new Java process restored the saved match and correctly transferred the challenge after the next Queen. |
