package view;

import java.util.List;
import model.*;

/** Compare rule sets against identical inputs, outside the live match. */
public final class DesignCheck {
    private static final class SumTen implements SlapPattern {
        @Override public boolean accepts(List<Card> cards) {
            int n = cards.size();
            return n >= 2 && cards.get(n - 2).rank() + cards.get(n - 1).rank() == 10;
        }
    }

    private static void compare(String name, boolean before, boolean after, Card... cards) {
        SlapPattern pair = new DoublePattern();
        SlapPattern sandwich = new SandwichPattern();
        List<SlapPattern> base = List.of(pair, sandwich);
        List<SlapPattern> expanded = List.of(pair, sandwich, new SumTen());
        var input = List.of(cards);
        boolean a = base.stream().anyMatch(rule -> rule.accepts(input));
        boolean b = expanded.stream().anyMatch(rule -> rule.accepts(input));
        if (a != before || b != after) throw new AssertionError(name);
        System.out.printf("%s | %s | %s | PASS%n", name, a, b);
    }

    public static void main(String[] args) {
        System.out.println("Ranks | Original | With SumTen | Result");
        compare("empty", false, false);
        compare("3", false, false, new Card(4));
        compare("3,7", false, true, new Card(4), new Card(20));
        compare("2,2", true, true, new Card(0), new Card(1));
        compare("7,3,7", true, true, new Card(20), new Card(4), new Card(21));
        compare("7,4,7", true, true, new Card(20), new Card(8), new Card(21));
        compare("3,6", false, false, new Card(4), new Card(16));
    }
}
