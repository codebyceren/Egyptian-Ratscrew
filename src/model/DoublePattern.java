package model;

import java.util.List;

public final class DoublePattern implements SlapPattern {
  public boolean accepts(List<Card> cards) {
    int count = cards.size();
    return count >= 2 && cards.get(count - 2).rank() == cards.get(count - 1).rank();
  }
}
