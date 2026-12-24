package model;

import java.util.List;

public interface SlapPattern {
  boolean accepts(List<Card> cards);
}
