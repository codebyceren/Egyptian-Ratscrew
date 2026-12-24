package model;

import java.util.concurrent.ThreadLocalRandom;

public final class Computer extends Player {
  private final int level;

  public Computer(String name, int level) {
    super(name);
    if (level < 1 || level > 3) throw new IllegalArgumentException("type");
    this.level = level;
  }

  public int type() {
    return level;
  }

  public int responseTime() {
    int low =
        switch (level) {
          case 1 -> 1200;
          case 2 -> 700;
          default -> 350;
        };
    int high =
        switch (level) {
          case 1 -> 1800;
          case 2 -> 1100;
          default -> 650;
        };
    return ThreadLocalRandom.current().nextInt(low, high + 1);
  }
}
