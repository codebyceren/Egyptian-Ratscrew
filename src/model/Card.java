package model;

public record Card(int id) {
  public Card {
    if (id < 0 || id > 51) throw new IllegalArgumentException("deck");
  }

  public int rank() {
    return id / 4 + 2;
  }

  public int owed() {
    return Math.max(0, rank() - 10);
  }

  public String value() {
    return rank() <= 10 ? String.valueOf(rank()) : String.valueOf("JQKA".charAt(owed() - 1));
  }

  public String suit() {
    return String.valueOf("♠♥♣♦".charAt(id % 4));
  }

  public boolean red() {
    return id % 2 == 1;
  }

  public String toString() {
    return value() + suit();
  }
}
