# Verification register

Run `bash build.sh` from the project root. IDs correspond to docs/results.txt and tests/view/Run.java. P1 is the first seat. Observations describe the asserted conditions. Delay rows report range membership only. Cases 49–54 check role selection, name handling and navigation in addition to the seat counts.

| ID | Setup or input | Expected | Observed | Result |
|---|---|---|---|---|
| 1 | Standard deck IDs | 52 unique IDs | 52 distinct | PASS |
| 2 | Deal to 2 seats | 26 each | 26 / 26 | PASS |
| 3 | Deal to 3 seats | First 18, last 17 | 18 / 17 at ends | PASS |
| 4 | Deal to 4 seats | First and last 13 | 13 / 13 at ends | PASS |
| 5 | Human name of spaces | Reject name | Rejected | PASS |
| 6 | Repeat one seat twice | Reject duplicate | Rejected | PASS |
| 7 | One seat only | Reject table | Rejected | PASS |
| 8 | Two computers only | Require a human | Rejected | PASS |
| 9 | P2 flips and slaps at start | Deny both, log empty | Both denied, no actions | PASS |
| 10 | Flip ranks 2 through 7 | P1 next, pile of 6 | P1, pile 6 | PASS |
| 11 | 2, 2 then P2 claims | P2 has 27 and one hit | 27 cards, 1 hit | PASS |
| 12 | P1 immediately retries | Deny second transfer | Rejected | PASS |
| 13 | 7, 3, 7 then P1 claims | P1 holds 27 | 27 cards | PASS |
| 14 | 2, 3 then P1 misses | 24 left, 3 piled, 2 open | 24 / 3 / 2, no hit | PASS |
| 15 | Retry in guided mode | Block extra penalty | Blocked, still 24 | PASS |
| 16 | Flip a Jack | One attempt | 1 remaining | PASS |
| 17 | Flip a Queen | Two attempts | 2 remaining | PASS |
| 18 | Flip a King | Three attempts | 3 remaining | PASS |
| 19 | Flip an Ace | Four attempts | 4 remaining | PASS |
| 20 | K, 5, Q | P1 owes two | P1, 2 remaining | PASS |
| 21 | J, 3 with no match | P1 automatic, no hit | 1 award, 0 hits, pile 0 | PASS |
| 22 | Q, 2, 2 then P2 claims | Override pending award | P2 has 27 and 1 hit | PASS |
| 23 | Q, 2, 2 then settle | Credit P1 automatically | P1 has 1 award | PASS |
| 24 | Flip past a pair of threes | No current pattern | Pile 3, pattern 0 | PASS |
| 25 | Human as Player | No timed response | Negative delay | PASS |
| 26 | Easy computer | 1200–1800 ms | Sample in range | PASS |
| 27 | Medium computer | 700–1100 ms | Sample in range | PASS |
| 28 | Hard computer | 350–650 ms | Sample in range | PASS |
| 29 | Read missing file | I/O exception | IOException | PASS |
| 30 | UTF-8 names, German, FF | Same text and 2 left | Identical, index 3, 2 left | PASS |
| 31 | Empty, ERS2, FT, repeat ID | Preserve good save | All 4 refused, intact | PASS |
| 32 | Reload pending Q, 2, 2 | Keep claim window | Still pending | PASS |
| 33 | 90 deals, seed 2029 | Conserve 52, finish all | 90 winners with 52 | PASS |
| 34 | Flip after victory | Reject extra action | Rejected | PASS |
| 35 | Add rule for 3 + 7 | New hit, old rules work | All predicates passed | PASS |
| 36 | Deniz, guide, back, start | Keep name, reach play | Flip control found | PASS |
| 37 | Practice 7, 3, 7 and claim | Reach replay choice | Play again found | PASS |
| 38 | Render completed game | Show replay choice | Play again found | PASS |
| 39 | Pause hard bot for 850 ms | Retain both cards | Pile still 2 | PASS |
| 40 | Resume, wait 3200 ms | Bot claims once | P2 has 1 hit | PASS |
| 41 | Pause, Home, cancel | Keep log and pause | Same log, Resume visible | PASS |
| 42 | Open friends setup | Two empty fields | Both blank | PASS |
| 43 | Submit spaces | Remain in setup | Field still attached | PASS |
| 44 | Submit Deniz and deniz | Reject duplicate | Setup retained | PASS |
| 45 | Güneş, guide, back | Preserve Unicode name | Güneş retained | PASS |
| 46 | Four humans, two flips | P3 turn, N for P4 | P3 active, N present | PASS |
| 47 | Reload in five languages | Keep locale and window | All 5 restored | PASS |
| 48 | Inspect translation rows | Key plus five fields | Column checks passed | PASS |
| 49 | Friends, 2 seats | 2 humans, no levels | 2 humans, 0 toggles | PASS |
| 50 | Bots, 2 seats | 1 human, 1 bot | Roles valid, 3 toggles | PASS |
| 51 | Friends, 3 seats | 3 humans, no levels | 3 humans, 0 toggles | PASS |
| 52 | Bots, 3 seats | 1 human, 2 bots | Roles valid, 6 toggles | PASS |
| 53 | Friends, 4 seats | 4 humans, no levels | 4 humans, 0 toggles | PASS |
| 54 | Bots, 4 seats | 1 human, 3 bots | Roles valid, 9 toggles | PASS |

## Controlled extension

DesignCheck.java adds a private SumTen implementation to a separate list of SlapPattern objects. Both lists receive identical ranks. Only 3,7 changes, from false to true. All seven comparisons passed. The live Match and its two original rules remain unchanged. See design-results.txt.

## Cross-process recovery

RecoveryCheck.java reads sample.txt after the first JVM exits. The restored King challenge has two attempts left for seat 2. Flipping the Queen transfers two attempts to seat 1. See recovery-results.txt.
