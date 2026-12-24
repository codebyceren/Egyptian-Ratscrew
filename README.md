# Egyptian Ratscrew · CS2001 · Project 60

**[GitHub repository and commit history](https://github.com/codebyceren/Egyptian-Ratscrew)**

| Team member | Student ID | Assigned topic |
| --- | --- | --- |
| Ceren Günhan | 240201028 | 60 |
| Muslima Mamajonova | 240201346 | 23 |

Selected project 60 — Egyptian Ratscrew

Java Swing desktop game for 2–4 players. The optional [browser preview](https://egyptian-ratscrew-masa.creamymarmot6.chatgpt.site) is an earlier, separate implementation. It does not run the Java classes or share their saves. The desktop application works offline.

## Start on macOS

Use a full JDK 17 or 21 with java, javac and jar on PATH. No Maven, database or external Java libraries are needed. The build uses Bash and Unix classpath separators. A graphical desktop is required to play.

1. Extract the ZIP first. In VS Code use File > Open Folder and choose the directory containing src, assets and build.sh. If a previous folder moved, open this directory in a new window.
2. Install Extension Pack for Java. Open src/Main.java and choose Run, or select Play Egyptian Ratscrew in Run and Debug. No absolute paths are needed.
3. Alternatively, from this directory run the following commands. The first rebuilds the JAR and runs all checks. The second opens the game. If the JAR is already present, you can run the second command alone.

```bash
bash build.sh
java -jar EgyptianRatscrew.jar
```

## Try a game

Choose Practice, flip twice and claim the 7–3–7 with A. For a full game choose friends for all human seats or bots for one human and 1–3 computer opponents. Enter different names (1–14 UTF-16 units after trimming). Bot names can be left blank. Select bot difficulty individually. Continue through the guide. The active deck is highlighted. Space flips. Human seats 1 through 4 claim with A, L, V and N respectively. On-screen buttons are also available.

Match two adjacent ranks or the first and last of the latest three. The first eligible claimant wins the pile. Missing a claim is allowed. A wrong slap buries one card unless learning mode blocks the action. A player with no cards cannot claim. J, Q, K and A give the next player 1, 2, 3 and 4 attempts. A new special transfers the obligation. On expiry the last special wins automatically, subject to a final claim window. Collect all 52 to win.

## Save and reproduce

Save during a regular game. Close the application, reopen and select Load game. Compare names, active player, pile and remaining attempts. There is one local slot at ~/.egyptian-ratscrew/match.txt. Back up an existing save before trying another game. The file contains plain text names, so keep it private. Do not edit its line endings. The tests use temporary files and docs/sample.txt. RecoveryCheck reads this fictional fixture without overwriting your own game.

## Evidence and limitations

- bash build.sh stops on failure. view.Run generates docs/results.txt, docs/sample.txt and the Swing PNGs. view.DesignCheck compares seven rule inputs. view.RecoveryCheck starts in a separate JVM. See docs/TestCases.md, design-results.txt, recovery-results.txt and model.svg.
- VS Code's Run checks configuration runs view.Run only. Use the build task for all three runners. Verification used JDK 21 with Java 17 source and target settings on Linux. Desktop focus, simultaneous physical keys, real dialogs and the browser preview need separate manual checks.
- Local play only. No joker, re-entry after elimination or selectable extra pattern. Timer delays are targets and depend on event dispatch. Languages are English, Turkish, Spanish, German and Russian.
- Source includes the project artwork, translation table and bundled fonts. See assets/fonts/font-license.txt and symbols-license.txt, docs/AI-Use.md and docs/Team.md.
