package controller;

import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;
import model.Match;
import java.util.function.Consumer;

/** Schedules a single turn on the Swing event thread. */
public final class TurnController {
    private final List<Timer> timers = new ArrayList<>();
    private int generation;

    public void cancel() {
        generation++;
        for (Timer timer : timers) timer.stop();
        timers.clear();
    }

    private void later(int delay, Runnable task) {
        int token = generation;
        Timer timer = new Timer(delay, event -> {
            if (token == generation) task.run();
        });
        timer.setRepeats(false);
        timers.add(timer);
        timer.start();
    }

    public void schedule(Match game, boolean guidedMatch, boolean practice,
                         Consumer<Character> action, Runnable enableFlip) {
        cancel();
        if (!guidedMatch && game.pattern() > 0) {
            for (int i = 0; i < game.size(); i++) {
                int seat = i;
                int delay = game.player(i).responseTime();
                if (delay > 0 && game.player(i).size() > 0)
                    later(delay, () -> action.accept((char) ('0' + seat)));
            }
        }
        if (game.pending()) {
            later(guidedMatch ? 4800 : 1900, () -> action.accept('T'));
        } else if (game.player(game.turn()).type() != 0) {
            if (!practice || !guidedMatch)
                later(guidedMatch ? 4800 : game.exposed() == 0 ? 2800 : 1350,
                      () -> action.accept('F'));
        } else {
            later(350, enableFlip);
        }
    }
}
