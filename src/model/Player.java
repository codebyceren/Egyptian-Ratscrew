package model;

import java.util.*;

public abstract class Player {
  private final String name;
  private final Deque<Card> deck = new ArrayDeque<>();
  private int good, bad, automatic;

  protected Player(String value) {
    name = value.strip();
    if (name.isEmpty() || name.length() > 14 || name.codePoints().anyMatch(Character::isISOControl))
      throw new IllegalArgumentException("name");
  }

  public String name() {
    return name;
  }

  public int size() {
    return deck.size();
  }

  public int hits() {
    return good;
  }

  public int errors() {
    return bad;
  }

  public int awards() {
    return automatic;
  }

  public abstract int type();

  public abstract int responseTime();

  Card draw() {
    return deck.removeFirst();
  }

  void receive(Card c) {
    deck.addLast(c);
  }

  void won(boolean slap) {
    if (slap) good++;
    else automatic++;
  }

  void penalty() {
    bad++;
  }
}
