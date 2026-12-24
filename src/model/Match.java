package model;

import java.util.*;
import java.util.stream.*;

public final class Match {
  public record Seat(String name, int type) {}

  public record Entry(String key, int who, String data) {}

  private final List<Player> team = new ArrayList<>();
  private final List<Card> open = new ArrayList<>();
  private final Deque<Card> covered = new ArrayDeque<>();
  private final List<SlapPattern> rules = List.of(new DoublePattern(), new SandwichPattern());
  private final List<Entry> events = new ArrayList<>();
  private final List<Integer> order;
  private final StringBuilder actions = new StringBuilder();
  private int current, creditor = -1, remaining, scheduled = -1, champion = -1;
  private Card special;
  private boolean guided;

  public static List<Integer> standard() {
    return IntStream.range(0, 52).boxed().collect(Collectors.toCollection(ArrayList::new));
  }

  public static Match deal(List<Seat> seats, boolean guided) {
    var order = standard();
    Collections.shuffle(order);
    return new Match(seats, order, guided);
  }

  public Match(List<Seat> seats, List<Integer> order, boolean guided) {
    if (seats.size() < 2 || seats.size() > 4 || seats.stream().noneMatch(s -> s.type() == 0))
      throw new IllegalArgumentException("players");
    if (order.size() != 52 || !new HashSet<>(order).containsAll(standard()))
      throw new IllegalArgumentException("deck");
    var unique = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
    for (Seat s : seats) {
      Player p = s.type() == 0 ? new Human(s.name) : new Computer(s.name, s.type);
      if (!unique.add(p.name())) throw new IllegalArgumentException("name");
      team.add(p);
    }
    this.order = List.copyOf(order);
    this.guided = guided;
    for (int i = 0; i < 52; i++) player(i % size()).receive(new Card(order.get(i)));
    log("start", 0, "");
  }

  public List<Seat> seats() {
    return team.stream().map(p -> new Seat(p.name(), p.type())).toList();
  }

  public Player player(int i) {
    return team.get(i);
  }

  public int size() {
    return team.size();
  }

  public int turn() {
    return current;
  }

  public int left() {
    return remaining;
  }

  public int owner() {
    return creditor;
  }

  public Card special() {
    return special;
  }

  public boolean pending() {
    return scheduled >= 0;
  }

  public int winner() {
    return champion;
  }

  public int pile() {
    return open.size() + covered.size();
  }

  public int exposed() {
    return open.size();
  }

  public List<Card> recent() {
    return List.copyOf(open.subList(Math.max(0, open.size() - 3), open.size()));
  }

  public List<Entry> events() {
    return List.copyOf(events);
  }

  public Entry last() {
    return events.get(events.size() - 1);
  }

  public List<Integer> order() {
    return order;
  }

  public String actions() {
    return actions.toString();
  }

  public boolean guided() {
    return guided;
  }

  public void guide(boolean flag) {
    guided = flag;
  }

  public int pattern() {
    List<Card> top = recent();
    for (int i = 0; i < rules.size(); i++) if (rules.get(i).accepts(top)) return i + 2;
    return 0;
  }

  private int alive() {
    return (int) team.stream().filter(p -> p.size() > 0).count();
  }

  private int following(int i) {
    for (int step = 1; step <= size(); step++) {
      int j = (i + step) % size();
      if (player(j).size() > 0) return j;
    }
    throw new IllegalStateException("empty");
  }

  private void log(String key, int seat, String detail) {
    events.add(new Entry(key, seat, detail));
  }

  public record CollectionEvent(
      int recipient, int count, List<Card> visible, Card source, String reason) {}

  private CollectionEvent collection;

  public CollectionEvent collection() {
    return collection;
  }

  private void transfer(int i, int pattern) {
    Player p = player(i);
    String key = pattern == 2 ? "double" : pattern == 3 ? "sandwich" : "auto";
    collection = new CollectionEvent(i, pile(), recent(), special, key);
    String why =
        pattern == 0 && special != null
            ? special.toString()
            : recent().stream().map(Card::toString).collect(Collectors.joining(" "));
    log(key, i, why + "   +" + pile());
    p.won(pattern > 0);
    covered.forEach(p::receive);
    open.forEach(p::receive);
    open.clear();
    covered.clear();
    special = null;
    remaining = 0;
    scheduled = creditor = -1;
    current = i;
    if (p.size() == 52) {
      champion = i;
      log("win", i, "52");
    }
  }

  private void automatic(int i) {
    if (pattern() == 0) transfer(i, 0);
    else {
      scheduled = i;
      remaining = 0;
      log("window", i, "");
    }
  }

  public void flip(int i) {
    if (champion >= 0 || pending() || i != current || player(i).size() == 0)
      throw new IllegalStateException("turn");
    actions.append('F');
    Card card = player(i).draw();
    open.add(card);
    log("played", i, card.toString());
    if (player(i).size() == 0) log("out", i, "");
    if (card.owed() > 0) {
      log(remaining > 0 ? "switch" : "face", i, card + " · " + card.owed());
      special = card;
      creditor = i;
      remaining = card.owed();
      current = following(i);
    } else if (remaining > 0) {
      remaining--;
      log("left", i, String.valueOf(remaining));
      if (remaining == 0 || player(i).size() == 0) {
        automatic(creditor);
        return;
      }
    } else current = following(i);
    if (alive() == 1) automatic(following(i));
  }

  public void settle() {
    if (!pending()) throw new IllegalStateException("window");
    actions.append('T');
    transfer(scheduled, 0);
  }

  public void slap(int i) {
    if (champion >= 0 || i < 0 || i >= size() || player(i).size() == 0 || open.isEmpty())
      throw new IllegalStateException("empty");
    int kind = pattern();
    if (kind == 0 && guided) throw new IllegalStateException("blocked");
    actions.append(i);
    if (kind != 0) {
      transfer(i, kind);
      return;
    }
    var p = player(i);
    p.penalty();
    covered.addFirst(p.draw());
    log("miss", i, "−1");
    if (p.size() == 0) {
      log("out", i, "");
      if (i == current) {
        if (remaining > 0) {
          transfer(creditor, 0);
          return;
        }
        current = following(i);
      }
      if (alive() == 1) transfer(following(i), 0);
    }
  }

  public void action(char code) {
    switch (code) {
      case 'F' -> flip(current);
      case 'T' -> settle();
      case '0', '1', '2', '3' -> slap(code - '0');
      case 'P', 'R', 'S', 'L', 'N' -> {
        actions.append(code);
        log(
            switch (code) {
              case 'P' -> "pause";
              case 'R' -> "resume";
              case 'S' -> "save";
              case 'L' -> "load";
              default -> "restart";
            },
            current,
            "");
      }
      default -> throw new IllegalArgumentException("bad");
    }
  }
}
