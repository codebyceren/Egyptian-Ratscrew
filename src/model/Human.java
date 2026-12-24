package model;

public final class Human extends Player {
  public Human(String name) {
    super(name);
  }

  public int type() {
    return 0;
  }

  public int responseTime() {
    return -1;
  }
}
