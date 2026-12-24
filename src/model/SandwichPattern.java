package model;

import java.util.List;

public final class SandwichPattern implements SlapPattern {
  public boolean accepts(List<Card> cards) {
    int count = cards.size();
    return count >= 3 && cards.get(count - 3).rank() == cards.get(count - 1).rank();
  }
}
