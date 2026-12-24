package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.*;
import persistence.*;

public class Run {
  static void check(boolean value) {
    if (!value) throw new AssertionError();
  }

  static int checks;

  static void test(String name, boolean ok) {
    check(ok);
    System.out.println(++checks + " | " + name + " | PASS");
  }

  static List<Match.Seat> seats = List.of(new Match.Seat("Ceren", 0), new Match.Seat("Muslima", 0));

  static List<Integer> order(int... ids) {
    var deck = Match.standard();
    for (int i = ids.length - 1; i >= 0; i--) {
      deck.remove(Integer.valueOf(ids[i]));
      deck.add(0, ids[i]);
    }
    return deck;
  }

  static Match finalPair() {
    var m = new Match(seats, order(40, 0, 4, 1), false);
    for (int i = 0; i < 3; i++) m.action((char) 70);
    return m;
  }

  static Match played(int... ids) {
    var m = new Match(seats, order(ids), false);
    for (int c : ids) m.action('F');
    return m;
  }

  static boolean rejects(Runnable job) {
    try {
      job.run();
      return false;
    } catch (IllegalStateException | IllegalArgumentException ex) {
      return true;
    }
  }

  static void layout(Container c) {
    c.doLayout();
    for (Component item : c.getComponents()) if (item instanceof Container sub) layout(sub);
  }

  static JButton find(Container c, String s) {
    for (Component item : c.getComponents()) {
      if (item instanceof JButton b && b.getText().startsWith(s)) return b;
      if (item instanceof Container sub) {
        var result = find(sub, s);
        if (result != null) return result;
      }
    }
    return null;
  }

  static void fields(Container c, java.util.List<JTextField> names) {
    for(Component item:c.getComponents()) {
      if(!item.isVisible()) continue;
      if(item instanceof JTextField f) names.add(f);
      else if(item instanceof Container sub) fields(sub,names);
    }
  }

  static <T> List<T> visible(Container parent, Class<T> type) {
    var items = new ArrayList<T>();
    for (var item : parent.getComponents()) {
      if (!item.isVisible()) continue;
      if (type.isInstance(item)) items.add(type.cast(item));
      if (item instanceof Container child) items.addAll(visible(child,type));
    }
    return items;
  }

  static void choose(String name) {
    visible(app,JToggleButton.class).stream()
        .filter(b -> name.equals(b.getName())).findFirst().orElseThrow().doClick(0);
  }

  static void checkSetup(boolean bots, int size) {
    click(bots ? "Play against bots" : "Play with friends");
    choose("players-"+(size-2));
    var names = visible(app,JTextField.class);
    check(names.size()==size && visible(app,JComboBox.class).isEmpty());
    long choices = visible(app,JToggleButton.class).stream().filter(b ->
        b.getName()!=null && b.getName().startsWith("difficulty")).count();
    check(choices == (bots ? 3*(size-1) : 0));
    names.get(0).setText("Deniz");
    for(int i=1;i<size;i++) {
      if (bots) choose("difficulty"+i+"-"+(i-1));
      if (!bots || i==2) names.get(i).setText("Guest "+i);
    }
    choose("players-0");
    choose("players-"+(size-2));
    if(size==4) shot(bots?"Bots":"Friends");
    click("Next");
    click("Back");
    click("Next");
    click("Start game");
    var seats = app.currentSeats();
    check(seats.size()==size && seats.get(0).type()==0);
    for(int i=1;i<size;i++) {
      check(seats.get(i).type()==(bots?i:0));
      check(seats.get(i).name().equals(!bots||i==2?"Guest "+i:"Bot "+i));
    }
    click("How to play");
    click("Back");
    test((bots?"Bot":"Local")+" setup with "+size+" seats",find(app,"Flip card")!=null);
    app.home();
  }

  static void click(String key) {
    find(app, key).doClick(0);
  }

  static void shot(String name) {
    try {
      app.setSize(1140, 760);
      layout(app);
      var img = new BufferedImage(1140, 760, BufferedImage.TYPE_INT_RGB);
      var g = img.createGraphics();
      app.printAll(g);
      g.dispose();
      ImageIO.write(img, "png", Path.of("docs/" + name + ".png").toFile());
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }

  static App app;
  static Match bot, finished;

  public static void main(String[] args) throws Exception {
    var rng = new Random(2029);
    test("52 distinct cards", new HashSet<>(Match.standard()).size() == 52);
    for (int n = 2; n <= 4; n++) {
      var group = new ArrayList<>(seats);
      for (int i = 2; i < n; i++) group.add(new Match.Seat("P" + i, 0));
      var m = Match.deal(group, false);
      test(
          "Deal " + n + " seats",
          m.player(0).size() == (52 + n - 1) / n && m.player(n - 1).size() == 52 / n);
    }
    test("Reject empty name", rejects(() -> new Human("  ")));
    test(
        "Reject duplicate seats",
        rejects(() -> Match.deal(List.of(seats.get(0), seats.get(0)), true)));
    test("Reject one player", rejects(() -> Match.deal(List.of(seats.get(0)), true)));
    test(
        "Reject all bots",
        rejects(() -> Match.deal(List.of(new Match.Seat("A", 1), new Match.Seat("B", 2)), true)));
    var zero = played();
    test(
        "Reject wrong turn and empty slap",
        rejects(() -> zero.flip(1)) && rejects(() -> zero.slap(1)) && zero.actions().isEmpty());
    var ordinary = played(0, 4, 8, 12, 16, 20);
    test("Six ordinary flips", ordinary.turn() == 0 && ordinary.pile() == 6);
    var d = played(0, 2);
    d.slap(1);
    test("Double to seat 2", d.player(1).hits() == 1 && d.player(1).size() == 27);
    test("Repeat rejected", rejects(() -> d.slap(0)));
    var sand = played(20, 4, 21);
    sand.slap(0);
    test("Sandwich", sand.player(0).size() == 27);
    var falseHit = played(0, 4);
    falseHit.slap(0);
    test(
        "Penalty buried",
        falseHit.player(0).size() == 24
            && falseHit.pile() == 3
            && falseHit.exposed() == 2
            && falseHit.player(0).hits() == 0);
    falseHit.guide(true);
    test(
        "Guided miss protected",
        rejects(() -> falseHit.slap(0)) && falseHit.player(0).size() == 24);
    for (int i = 1; i <= 4; i++) test("Payment " + i, played(32 + 4 * i).left() == i);
    var change = new Match(seats, order(44, 12, 1, 40), false);
    for (int k = 0; k < 3; k++) change.action((char) 70);
    test("King then Queen transfers", change.turn() == 0 && change.left() == 2);
    var auto = played(36, 4);
    test(
        "Jack expires automatically",
        auto.player(0).awards() == 1 && auto.player(0).hits() == 0 && auto.pile() == 0);
    var late = finalPair();
    check(late.pending());
    late.slap(1);
    test("Final match overrides", late.player(1).hits() == 1 && late.player(1).size() == 27);
    var expire = finalPair();
    expire.settle();
    test("Unclaimed award", expire.player(0).awards() == 1);
    var skip = played(4, 5);
    skip.flip(0);
    test("Skip double", skip.pile() == 3 && skip.pattern() == 0);
    Player human = new Human("A");
    test("Human has no timer", human.responseTime() < 0);
    for (int i = 1; i <= 3; i++) {
      Player cpu = new Computer("B", i);
      int r = cpu.responseTime();
      test(
          "Bot level " + i,
          r >= new int[] {0, 1200, 700, 350}[i] && r <= new int[] {0, 1800, 1100, 650}[i]);
    }
    var path = Files.createTempDirectory("ers").resolve("match");
    try {
      Archive.read(path);
      throw new AssertionError();
    } catch (IOException ok) {
      test("Missing save", true);
    }
    var fixture =
        new Match(
            List.of(new Match.Seat("İpek ♥", 0), new Match.Seat("Bot 1", 1)),
            order(44, 12, 1, 40),
            true);
    fixture.flip(0);
    fixture.flip(1);
    String data = Archive.encode(fixture, 3);
    Archive.write(path, data);
    var snap = Archive.read(path);
    test(
        "UTF8 replay",
        snap.language() == 3
            && snap.match().left() == 2
            && Archive.encode(snap.match(), 3).equals(data));
    Files.writeString(Path.of("docs/sample.txt"), data);
    for (String bad :
        List.of(
            "",
            data.replace("ERS1", "ERS2"),
            data.replace("FF", "FT"),
            data.replace("44,12", "44,44"))) {
      try {
        Archive.write(path, bad);
        throw new AssertionError();
      } catch (IOException ok) {
        check(Files.readString(path).equals(data));
      }
    }
    test("Invalid writes preserve file", true);
    var pending = finalPair();
    test("Pending reload", Archive.parse(Archive.encode(pending, 0)).match().pending());
    int wins = 0;
    for (int j = 0; j < 90; j++) {
      var specs = new ArrayList<>(seats);
      for (int i = 0; i < j % 3; i++) specs.add(new Match.Seat("X" + i, 0));
      var deck = Match.standard();
      Collections.shuffle(deck, rng);
      var m = new Match(specs, deck, false);
      for (int turn = 0; turn < 5000 && m.winner() < 0; turn++) {
        int seat = rng.nextInt(m.size());
        if (m.exposed() > 0
            && m.player(seat).size() > 0
            && (rng.nextInt(20) == 0 || m.pattern() > 0 && rng.nextBoolean())) m.slap(seat);
        else if (m.pending()) m.settle();
        else m.flip(m.turn());
        int total = m.pile();
        for (int i = 0; i < m.size(); i++) total += m.player(i).size();
        check(total == 52);
      }
      if (m.winner() >= 0) {
        check(m.player(m.winner()).size() == 52);
        wins++;
        finished = m;
      }
    }
    test("90 complete games, all cards conserved", wins == 90);
    test("End rejects flip", rejects(() -> finished.flip(finished.turn())));
    List<SlapPattern> patterns =
        new ArrayList<>(List.of(new DoublePattern(), new SandwichPattern()));
    var ten = List.of(new Card(4), new Card(20));
    check(patterns.stream().noneMatch(p -> p.accepts(ten)));
    SlapPattern sumTen =
        cards ->
            cards.size() >= 2
                && cards.get(cards.size() - 1).rank() + cards.get(cards.size() - 2).rank() == 10;
    patterns.add(sumTen);
    test(
        "Extension 3 plus 7",
        patterns.stream().anyMatch(p -> p.accepts(ten))
            && patterns.get(0).accepts(played(0, 1).recent())
            && patterns.get(1).accepts(played(0, 4, 1).recent()));
    Art.load();
    SwingUtilities.invokeAndWait(
        () -> {
          try {
            app = new App(() -> 2);
            shot("Home");
            click("Play against bots");
            var names=new ArrayList<JTextField>();
            fields(app,names);
            check(names.size()==2 && names.get(0).getText().isEmpty());
            shot("Setup");
            click("Next");
            check(SwingUtilities.isDescendingFrom(names.get(0),app));
            names.get(0).setText("Deniz");
            click("Next");
            shot("Guide");
            check(Art.symbols.canDisplayUpTo("♠♥♣♦")<0);
            click("Back");
            names.clear();
            fields(app,names);
            check(names.get(0).getText().equals("Deniz"));
            click("Next");
            click("Start game");
            test("Setup and tutorial", find(app, "Flip card") != null);
            app.home();
            click("Practice");
            names.clear();
            fields(app,names);
            check(names.size()==1 && names.get(0).getText().isEmpty());
            names.get(0).setText("Deniz");
            click("Start game");
          } catch (Exception ex) {
            throw new RuntimeException(ex);
          }
        });
    Thread.sleep(550);
    SwingUtilities.invokeAndWait(() -> click("Flip card"));
    Thread.sleep(1950);
    SwingUtilities.invokeAndWait(
        () -> {
          click("Flip card");
        });
    Thread.sleep(400);
    SwingUtilities.invokeAndWait(
        () -> {
          shot("Play");
          click("Slap");
          click("Home");
          check(find(app, "Play again") != null);
        });
    Thread.sleep(1270);
    SwingUtilities.invokeAndWait(() -> shot("Award"));
    Thread.sleep(1250);
    SwingUtilities.invokeAndWait(
        () -> {
          test("Interactive practice", find(app, "Play again") != null);
          app.begin(finished, false);
          shot("Scores");
          test("Scoreboard rendered", find(app, "Play again") != null);
          bot = new Match(List.of(seats.get(0), new Match.Seat("Bot", 3)), order(0, 1), false);
          bot.flip(0);
          bot.flip(1);
          app.begin(bot, true);
          click("Pause");
        });
    Thread.sleep(850);
    SwingUtilities.invokeAndWait(
        () -> {
          test("Pause cancels bot", bot.pile() == 2);
          click("Resume");
        });
    Thread.sleep(3200);
    SwingUtilities.invokeAndWait(
        () -> {
          test("Resume bot claims", bot.player(1).hits() == 1);
          click("Pause");
          var before = bot.actions();
          click("Home");
          test(
              "Cancel departure keeps paused game",
              find(app, "Resume") != null && before.equals(bot.actions()));
          app.home();
        });
    SwingUtilities.invokeAndWait(()->{
      click("Play with friends");
      var names=new ArrayList<JTextField>();
      fields(app,names);
      test("Local seats start blank",names.size()==2 && names.stream().allMatch(f->f.getText().isEmpty()));
      names.get(0).setText("  ");
      names.get(1).setText("Deniz");
      click("Next");
      test("Whitespace blocked",SwingUtilities.isDescendingFrom(names.get(0),app));
      names.get(0).setText("deniz");
      click("Next");
      test("Case-insensitive duplicate blocked",SwingUtilities.isDescendingFrom(names.get(0),app));
      names.get(0).setText("Güneş");
      click("Next");
      click("Back");
      test("Guide back keeps typed names",SwingUtilities.isDescendingFrom(names.get(0),app)
          && names.get(0).getText().equals("Güneş"));
      var four=new Match(List.of(new Match.Seat("Güneş",0),new Match.Seat("Deniz",0),
          new Match.Seat("Ege",0),new Match.Seat("Ada",0)),order(0,4,8,12),false);
      four.flip(0);
      four.flip(1);
      app.begin(four,true);
      shot("Four");
      test("Four local seats, third turn",four.turn()==2 && find(app,"Slap   [ N ]")!=null);
      app.home();
    });
    for (int lang = 0; lang < 5; lang++) {
      var saved = Archive.parse(Archive.encode(pending, lang));
      check(saved.language() == lang && saved.match().pending());
    }
    test("All five languages survive save and load", true);
    boolean complete = Files.readAllLines(Path.of("assets/text.tsv")).stream()
        .allMatch(line -> line.split("[|]").length == 6);
    test("Five columns for every localized message", complete);
    SwingUtilities.invokeAndWait(() -> {
      for (int n=2; n<=4; n++) {
        checkSetup(false,n);
        checkSetup(true,n);
      }
    });
    System.out.println("TOTAL " + checks);
  }
}
