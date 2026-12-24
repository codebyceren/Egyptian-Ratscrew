package view;

import static view.Art.*;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.prefs.Preferences;
import javax.swing.*;
import controller.TurnController;
import util.Languages;
import model.*;
import persistence.*;

public final class App extends JPanel {
  private final Map<String, String[]> strings = new HashMap<>();
  private final Preferences prefs = Preferences.userRoot().node("egyptian-ratscrew/ui");
  private final Path file = Path.of(System.getProperty("user.home"), ".egyptian-ratscrew", "match.txt");
  private final String[] languages = Languages.names();

  private final TurnController turns = new TurnController();
  private final Set<Integer> held = new HashSet<>();
  private int lang;
  private boolean learn, dirty, playing, busy;
  private int drill = -1;
  private Match m;
  private JButton flip;
  private JLabel notice;


  public App() throws IOException {
    this(null);
  }

  private final java.util.function.IntSupplier answer;

  App(java.util.function.IntSupplier answer) throws IOException {
    super(new BorderLayout());
    this.answer = answer;
    setBackground(MINT);
    for (String key : List.of("CheckBox.font", "ComboBox.font", "OptionPane.messageFont", "Button.font"))
      UIManager.put(key, symbols.deriveFont(15f));
    lang = answer == null ? prefs.getInt("language", Languages.ENGLISH) : Languages.ENGLISH;
    if (!Languages.valid(lang)) lang = Languages.ENGLISH;
    learn = answer == null && prefs.getBoolean("learn", false);
    try (var in =
        new BufferedReader(
            new InputStreamReader(
                util.Resources.open("text.tsv"),
                java.nio.charset.StandardCharsets.UTF_8))) {
      for (String s : in.lines().toList()) {
        String[] row = s.split("[|]");
        strings.put(row[0], row);
      }
    }
    home();
  }

  String t(String key) {
    return strings.get(key)[1 + lang];
  }

  @Override protected void paintComponent(Graphics raw) {
    super.paintComponent(raw);
    surface((Graphics2D) raw, getWidth(), getHeight());
  }

  private JLabel label(String s, int n) {
    JLabel l = new JLabel(s, SwingConstants.CENTER);
    l.putClientProperty("html.disable", true);
    l.setForeground(INK);
    l.setFont(font(n).canDisplayUpTo(s)<0 ? font(n) : symbols.deriveFont((float)n));
    return l;
  }

  private JPanel panel(LayoutManager layout) {
    var p = new JPanel(layout);
    p.setOpaque(false);
    return p;
  }

  private JPanel row(Component... cs) {
    var p = panel(new FlowLayout(FlowLayout.CENTER, 15, 11));
    for (var c : cs) p.add(c);
    return p;
  }

  private JPanel column(Component... cs) {
    var p = panel(new GridLayout(0, 1, 0, 14));
    for (var c : cs) p.add(c);
    return p;
  }

  private JPanel center(Component c) {
    var p = panel(new GridBagLayout());
    p.add(c);
    return p;
  }

  private JButton button(String title, Color color, Runnable job) {
    JButton b =
        new JButton(title) {
          protected void paintComponent(Graphics raw) {
            Graphics2D g = (Graphics2D) raw.create();
            smooth(g);
            int dy = getModel().isPressed() ? 3 : 0;
            Color c =
                isEnabled()
                    ? (getModel().isRollover() ? color.brighter() : color)
                    : new Color(0xe8d8c9);
            tile(g, 2, 2 + dy, getWidth() - 8, getHeight() - 10 - dy, c);
            g.setColor(!isEnabled()?new Color(0x78675e):color==MILK?INK:Color.WHITE);
            centered(g, getText(), getWidth() / 2 - 1, getHeight() / 2 + 3 + dy, 15);
            g.dispose();
          }
        };
    b.putClientProperty("html.disable", true);
    b.setFont(font(15).canDisplayUpTo(title)<0 ? font(15) : symbols.deriveFont(15f));
    b.setBorder(BorderFactory.createEmptyBorder(15, 23, 19, 23));
    b.setOpaque(false);
    b.setContentAreaFilled(false);
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    b.addActionListener(new Command(job));
    return b;
  }

  private final class Command implements ActionListener {
    private final Runnable task;

    Command(Runnable task) {
      this.task = task;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
      if (!busy) task.run();
    }
  }

  private JButton btn(String k, Runnable r) {
    return button(t(k), MILK, r);
  }

  private void showView(Component top, Component body, Component bottom) {
    removeAll();
    add(top, BorderLayout.NORTH);
    add(body);
    add(bottom, BorderLayout.SOUTH);
    revalidate();
    repaint();
  }

  private void stop() {
    playing = false;
    turns.cancel();
  }

  void home() {
    stop();
    drill = -1;
    m = null;
    dirty = false;
    var body = panel(new GridLayout(1,2));
    var title = label("Ratscrew",49);
    title.setForeground(SUN);
    var links = row(btn("demo", this::practice));
    if (Files.isRegularFile(file)) links.add(btn("load", this::load));
    var heading = panel(new GridLayout(2,1,0,-12));
    heading.add(label("Egyptian",49));
    heading.add(title);
    var choices = panel(new BorderLayout(0,24));
    choices.add(heading,BorderLayout.NORTH);
    choices.add(column(
        button(t("solo"),SUN,()->setup(true)),btn("friends",()->setup(false)),
        links));
    body.add(center(choices));
    body.add(new Art(null,this::t));
    var language = new JComboBox<>(languages);
    language.setSelectedIndex(lang);
    language.addActionListener(event -> {
      lang = language.getSelectedIndex();
      prefs.putInt("language", lang);
      home();
    });
    var bar = panel(new BorderLayout());
    bar.add(row(language), BorderLayout.WEST);
    bar.add(row(btn("help",()->rules(this::home)),btn("settings",this::settings)),BorderLayout.EAST);
    showView(bar,
        body,row(btn("quit",this::exit)));
  }

  private void settings() {
    stop();
    var choice = new JComboBox<>(languages);
    choice.setSelectedIndex(lang);
    JCheckBox guide = new JCheckBox(t("guide"), learn);
    guide.setOpaque(false);
    showView(
        row(label(t("settings"), 26)),
        center(column(row(label(t("lang"), 16), choice), row(guide), learningNote(guide))),
        row(
            btn("cancel", this::back),
            button(
                t("save"),
                SUN,
                () -> {
                  lang = choice.getSelectedIndex();
                  learn = guide.isSelected();
                  prefs.putInt("language", lang);
                  prefs.putBoolean("learn", learn);
                  if (m != null) {
                    m.guide(learn);
                    dirty = true;
                  }
                  back();
                })));
  }

  private void back() {
    if (m == null) home();
    else pauseView();
  }

  private String botName(int index) { return (lang == 4 ? "Бот " : "Bot ") + index; }

  private JLabel learningNote(JCheckBox guide) {
    var note = label(t(guide.isSelected() ? "guided" : "normal"), 14);
    note.setPreferredSize(new Dimension(510,26));
    guide.addActionListener(e -> note.setText(t(guide.isSelected() ? "guided" : "normal")));
    return note;
  }

  // Each choice is a keyboard-accessible Swing toggle with a single selected value.
  private JPanel options(String group, String[] labels, java.util.function.IntConsumer select) {
    var panel = panel(new GridLayout(1, labels.length, 6, 0));
    var buttons = new ButtonGroup();
    for (int i = 0; i < labels.length; i++) {
      int index = i;
      JToggleButton choice = new JToggleButton(labels[i], i == 0) {
        @Override protected void paintComponent(Graphics raw) {
          var g = (Graphics2D) raw.create();
          smooth(g);
          g.setColor(isSelected() ? SUN : MILK);
          g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
          g.setColor(isSelected() ? Color.WHITE : INK);
          centered(g, getText(), getWidth()/2, getHeight()/2+5, 15);
          if (hasFocus()) g.drawRoundRect(3,3,getWidth()-7,getHeight()-7,12,12);
          g.dispose();
        }
      };
      choice.setName(group+"-"+i);
      choice.setFont(symbols.deriveFont(Font.BOLD,15f));
      choice.setBorder(BorderFactory.createEmptyBorder(10,16,10,16));
      choice.setContentAreaFilled(false);
      choice.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      choice.addActionListener(e -> select.accept(index));
      buttons.add(choice);
      panel.add(choice);
    }
    return panel;
  }

  private void setup(boolean solo) {
    var names = new ArrayList<JTextField>();
    var rows = new ArrayList<JPanel>();
    int[] difficulty = {0,1,1,1};
    int[] count = {2};
    var guide = new JCheckBox(t("guide"), learn);
    guide.setOpaque(false);
    var error = label(" ", 14);
    error.setForeground(SUN);
    if (lang == 4) error.setFont(symbols.deriveFont(14f));
    var lines = panel(new GridLayout(0,1,0,12));
    var form = panel(new BorderLayout(0,18));
    var number = options("players", new String[]{"2","3","4"}, index -> {
      count[0] = index+2;
      error.setText(" ");
      lines.removeAll();
      for (int j=0; j<count[0]; j++) lines.add(rows.get(j));
      form.revalidate();
      form.repaint();
    });
    form.add(row(label(t("count"),16),number), BorderLayout.NORTH);
    for (int i=0; i<4; i++) {
      int seat = i;
      boolean bot = solo && i>0;
      String caption = solo ? (bot ? botName(i) : t("yourName")) : t("person")+" "+(i+1);
      var name = new JTextField(15) {
        @Override protected void paintComponent(Graphics raw) {
          super.paintComponent(raw);
          if (bot && getText().isEmpty() && !hasFocus()) {
            var g = (Graphics2D)raw.create();
            smooth(g);
            g.setColor(new Color(0x79675c));
            g.setFont(symbols.deriveFont(14f));
            g.drawString(t("optional"), 12, getHeight()/2+5);
            g.dispose();
          }
        }
      };
      names.add(name);
      name.setFont(symbols.deriveFont(16f));
      name.setBackground(MILK);
      name.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(0xb99b88)),
          BorderFactory.createEmptyBorder(9,12,9,12)));
      var fieldLabel = label(caption,15);
      fieldLabel.setLabelFor(name);
      fieldLabel.setHorizontalAlignment(SwingConstants.LEFT);
      fieldLabel.setPreferredSize(new Dimension(125,40));
      var line = panel(new BorderLayout(14,0));
      line.add(fieldLabel, BorderLayout.WEST);
      line.add(name);
      if (bot) {
        line.add(options("difficulty"+i, new String[]{t("low"),t("mid"),t("high")},
            index -> difficulty[seat]=index+1), BorderLayout.EAST);
      }
      rows.add(line);
      if (i<2) lines.add(line);
    }
    form.add(lines);
    var footer = panel(new BorderLayout(0,6));
    footer.add(row(guide),BorderLayout.NORTH);
    footer.add(learningNote(guide));
    footer.add(error,BorderLayout.SOUTH);
    form.add(footer,BorderLayout.SOUTH);
    Runnable next = () -> {
      var specs = new ArrayList<Match.Seat>();
      for (int j=0; j<count[0]; j++) {
        boolean bot = solo && j>0;
        String name = names.get(j).getText().strip();
        if (bot && name.isEmpty()) name = botName(j);
        specs.add(new Match.Seat(name,bot ? difficulty[j] : 0));
      }
      try {
        Match fresh = Match.deal(specs,guide.isSelected());
        error.setText(" ");
        Component[] original = getComponents();
        guideView(() -> begin(fresh,true), () -> showView(original[0],original[1],original[2]),fresh);
      } catch (IllegalArgumentException ex) {
        error.setText(t(ex.getMessage()));
      }
    };
    showView(row(label(t(solo ? "solo" : "friends"),28)),center(form),
        row(btn("back",this::home),button(t("next"),SUN,next)));
  }

  private void rules(Runnable finish) {
    stop();
    guideView(finish,finish,m);
  }

  private void guideView(Runnable finish, Runnable back, Match game) {
    String keys="";
    if(game!=null) for(int j=0;j<game.size();j++)
      if(game.player(j).type()==0) keys+=game.player(j).name()+"  ["+"ALVN".charAt(j)+"]    ";
    String[] examples={"52   /   SPACE","7 – 7      7 – 3 – 7","J × 1     Q × 2     K × 3     A × 4",
        keys.isBlank()?"A     L     V     N":keys.strip()};
    var content=panel(new GridLayout(0,1,0,12));
    for(int i=0;i<4;i++) {
      var rule=panel(new BorderLayout(0,4));
      var title=label(examples[i],17);
      if (i==3 && title.getPreferredSize().width>620) {
        title.setFont(symbols.deriveFont(13f));
        if (title.getPreferredSize().width>620)
          title.setText("A     L     V     N");
      }
      title.setForeground(SUN);
      rule.add(title,BorderLayout.NORTH);
      var desc=new JTextArea(t("how"+(i+1)),4,36);
      desc.setFont(lang == 4 ? symbols.deriveFont(14f) : font(14));
      desc.setLineWrap(true);
      desc.setWrapStyleWord(true);
      desc.setEditable(false);
      desc.setOpaque(false);
      desc.setForeground(INK);
      rule.add(desc);
      content.add(rule);
    }
    content.setPreferredSize(new Dimension(642,460));
    var scroll=new JScrollPane(content,JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setPreferredSize(new Dimension(700,436));
    scroll.setBorder(BorderFactory.createEmptyBorder(0,0,0,10));
    scroll.setOpaque(false);
    scroll.getViewport().setOpaque(false);
    scroll.getVerticalScrollBar().setUnitIncrement(24);
    showView(row(label(t("help"),28)),center(scroll),
        game==null||game==m ? row(button(t("back"),MILK,back)) : row(button(t("back"),MILK,back),button(t("start"),SUN,finish)));
  }

  private void practice() {
    stop();
    var name=new JTextField(16);
    name.setFont(symbols.deriveFont(18f));
    var error=label(" ",14);
    error.setForeground(SUN);
    if (lang==4) error.setFont(symbols.deriveFont(14f));
    showView(row(label(t("demo"),28)), center(column(label(t("yourName"),17),name,label(t("practiceTip"),14),error)),
        row(btn("back",this::home),button(t("start"),SUN,()->{
          try { startPractice(name.getText()); }
          catch(IllegalArgumentException ex) { error.setText(t(ex.getMessage())); }
        })));
  }

  private void startPractice(String name) {
    List<Integer> cards = Match.standard();
    cards.removeAll(List.of(20, 4, 21));
    cards.addAll(0, List.of(20, 4, 21));
    m = new Match(List.of(new Match.Seat(name,0),new Match.Seat(botName(1),1)),cards,true);
    drill=0;
    draw();
  }

  List<Match.Seat> currentSeats() { return m.seats(); }

  void begin(Match match, boolean changed) {
    m = match;
    learn = m.guided();
    dirty = changed;
    drill = -1;
    draw();
  }

  private String event(Match.Entry e) {
    return m.player(e.who()).name() + "   ·   " + t(e.key()) + "   " + e.data();
  }

  private String hint() {
    var last = m.last();
    if (drill == 1) return t("done");
    if (m.guided() && m.pattern() != 0)
      return t("match" + m.pattern())
          + (m.left() > 0 ? "  •  " + m.special() + "  " + t("left") + " " + m.left() : "");
    if (Set.of("double", "sandwich", "auto").contains(last.key())) return event(last);
    if (last.key().equals("miss")) return t(m.guided() ? "blocked" : "lost");
    if (m.pending()) return t("window");
    if (m.left() > 0)
      return m.special()
          + "    •    "
          + m.player(m.turn()).name()
          + "    •    "
          + t("left")
          + "   "
          + m.left()
          + " / "
          + m.special().owed();
    return t(m.player(m.turn()).type() != 0 ? "wait" : m.pile() == 0 ? "ready" : "go");
  }

  private void draw() {
    draw(-1, null);
  }

  private void draw(int origin, Match.CollectionEvent award) {
    stop();
    if (m.winner() >= 0 && award == null) {
      results();
      return;
    }
    playing = true;
    Player active = m.player(m.turn());
    boolean assisted =
        m.guided()
            && m.pattern() != 0
            && m.seats().stream()
                .anyMatch(s -> s.type() == 0 && m.player(m.seats().indexOf(s)).size() > 0);
    var top =
        drill >= 0
            ? row(label(t("demo"), 21), btn("menu", this::home))
            : row(
                label(t("title"), 21),
                btn("log", this::history),
                btn("help", () -> rules(this::draw)),
                btn("pause", this::pause));
    flip = button(t("flip") + "   [ SPACE ]", MILK, this::humanFlip);
    flip.setEnabled(false);
    var controls = row(flip);
    for (int i = 0; i < m.size(); i++) {
      if (m.player(i).type() != 0) continue;
      int seat = i;
      var b =
          button(
              t("slap") + "   [ " + "ALVN".charAt(i) + " ]",
              assisted ? PINK : SUN,
              () -> claim(seat));
      b.setEnabled(m.exposed() > 0 && m.player(i).size() > 0);
      controls.add(b);
    }
    notice = label(hint(), 16);
    var body = panel(new BorderLayout());
    Art canvas = new Art(m, this::t);
    body.add(canvas);
    if (lang==4) notice.setFont(symbols.deriveFont(16f));
    notice.getAccessibleContext().setAccessibleName(t("turn")+" "+active.name()+" "+hint());
    showView(
        top,
        body,
        column(
            row(notice),
            drill == 1 ? row(btn("menu", this::home), btn("restart", () -> startPractice(m.player(0).name()))) : controls));
    if (award != null) {
      stop();
      busy = true;
      notice.setText(" ");
      canvas.animate(
          origin,
          award,
          () -> {
            busy = false;
            draw();
          });
      return;
    }
    if (origin >= 0) canvas.animate(origin, null, () -> {});
    if (drill == 1) { playing=false; return; }
    turns.schedule(m, assisted, drill >= 0, this::perform, () -> flip.setEnabled(true));
  }

  private void humanFlip() {
    if (playing && flip.isEnabled() && drill != 1) perform('F');
  }

  private void claim(int seat) {
    if (!playing
        || seat >= m.size()
        || m.player(seat).type() != 0
        || m.player(seat).size() == 0
        || drill == 1) return;
    perform((char) ('0' + seat));
  }

  private void perform(char cmd) {
    var previous = m.collection();
    int origin = cmd == 'F' ? m.turn() : -1;
    try {
      m.action(cmd);
    } catch (IllegalStateException e) {
      notice.setText(t(e.getMessage()));
      return;
    }
    if (drill >= 0) {
      if (m.player(0).hits() > 0) drill = 1;
    } else dirty = true;
    draw(origin, previous == m.collection() ? null : m.collection());
  }

  private void results() {
    int champ = m.winner();
    JPanel grid = panel(new GridLayout(0, 4, 20, 24));
    grid.setOpaque(true);
    grid.setBackground(MILK);
    grid.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
    for (String k : List.of("person", "hit", "miss", "auto")) grid.add(label(t(k), 16));
    for (int i = 0; i < m.size(); i++) {
      var p = m.player(i);
      for (String v : List.of(p.name(), "" + p.hits(), "" + p.errors(), "" + p.awards()))
        grid.add(label(v, 18));
    }
    var wrap = panel(new BorderLayout(0, 26));
    wrap.add(row(label(t("win") + "   ·   " + m.player(champ).name(), 32)), BorderLayout.NORTH);
    wrap.add(grid);
    wrap.add(label(t("note"), 15), BorderLayout.SOUTH);
    showView(
        row(label(t("stats"), 21)),
        center(wrap),
        row(
            btn("menu", () -> leave(this::home)),
            btn("log", this::history),
            btn("restart", this::restart)));
  }

  private void pause() {
    if (drill >= 0) return;
    stop();
    m.action('P');
    pauseView();
  }

  private void resume() {
    m.action('R');
    draw();
  }

  private void pauseView() {
    stop();
    var saves = row(btn("save", () -> save(this::pauseView)));
    if (Files.isRegularFile(file)) saves.add(btn("load",this::load));
    showView(
        row(label(t("pause"), 27)),
        center(
            column(
                button(t("resume"), SUN, this::resume),
                saves,
                row(btn("settings", this::settings), btn("help", () -> rules(this::pauseView))),
                row(btn("newRound", this::restart), btn("log", this::history)))),
        row(btn("menu", () -> leave(this::home)), btn("quit", this::exit)));
  }

  private void history() {
    boolean live = playing;
    stop();
    JTextArea list = new JTextArea(16, 42);
    list.setEditable(false);
    list.setFont(symbols.deriveFont(14f));
    var events = m.events();
    for (int i = events.size() - 1; i >= 0; i--)
      list.append((i + 1) + "    " + event(events.get(i)) + "\n");
    list.setCaretPosition(0);
    alert(new JScrollPane(list));
    if (live) draw();
  }

  private void alert(Object o) {
    JOptionPane.showMessageDialog(this, o, "Egyptian Ratscrew", JOptionPane.PLAIN_MESSAGE);
  }

  private int ask(String key, String... options) {
    if (answer != null) return answer.getAsInt();
    return JOptionPane.showOptionDialog(
        this,
        t(key),
        "Egyptian Ratscrew",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.PLAIN_MESSAGE,
        null,
        options,
        options[0]);
  }

  private void restart() {
    if (ask("confirm", t("restart"), t("cancel")) != 0) return;
    leave(
        () -> {
          Match fresh = Match.deal(m.seats(), m.guided());
          fresh.action('N');
          begin(fresh, true);
        });
  }

  private void leave(Runnable next) {
    if (busy) return;
    boolean live = playing;
    stop();
    if (!dirty) {
      next.run();
      return;
    }
    int pick = ask("dirty", t("save"), t("discard"), t("cancel"));
    if (pick == 0) save(next);
    else if (pick == 1) next.run();
    else if (live) draw();
  }

  private void exit() {
    leave(() -> System.exit(0));
  }

  private <T> void io(Callable<T> operation, Consumer<T> then, String error) {
    busy = true;
    setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    new SwingWorker<T, Void>() {
      protected T doInBackground() throws Exception {
        return operation.call();
      }

      protected void done() {
        busy = false;
        setCursor(Cursor.getDefaultCursor());
        try {
          then.accept(get());
        } catch (Exception ex) {
          alert(t(error));
          if (m != null && flip != null && SwingUtilities.isDescendingFrom(flip,App.this)) draw();
        }
      }
    }.execute();
  }

  private void save(Runnable next) {
    boolean live = playing;
    stop();
    if (Files.exists(file) && ask("overwrite", t("save"), t("cancel")) != 0) {
      if (live || flip != null && flip.isShowing()) draw();
      return;
    }
    String data = Archive.encode(m, lang);
    data = data.substring(0, data.length() - 5) + "S\nEND\n";
    String snapshot = data;
    io(
        () -> {
          Archive.write(file, snapshot);
          return true;
        },
        ok -> {
          m.action('S');
          dirty = false;
          alert(t("saved"));
          next.run();
        },
        "fail");
  }

  private void load() {
    io(
        () -> Archive.read(file),
        snapshot ->
            leave(
                () -> {
                  lang = snapshot.language();
                  Match loaded = snapshot.match();
                  loaded.action('L');
                  begin(loaded, true);
                }),
        "bad");
  }

  private final class Keys implements KeyEventDispatcher {
    public boolean dispatchKeyEvent(KeyEvent e) {
      int code = e.getKeyCode();
      if (e.getID() == KeyEvent.KEY_RELEASED) {
        held.remove(code);
        return false;
      }
      if (!playing
          || busy
          || e.getID() != KeyEvent.KEY_PRESSED
          || !SwingUtilities.getWindowAncestor(App.this).isActive()) return false;
      int seat = "ALVN".indexOf(code);
      if (code != KeyEvent.VK_SPACE && code != KeyEvent.VK_ESCAPE && seat < 0) return false;
      if (!held.add(code)) return true;
      if (code == KeyEvent.VK_SPACE) humanFlip();
      else if (seat >= 0) claim(seat);
      else pause();
      return true;
    }
  }

  public static void launch() throws Exception {
    Art.load();
    SwingUtilities.invokeLater(
        () -> {
          try {
            App app = new App();
            JFrame f = new JFrame("Egyptian Ratscrew");
            f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            f.addWindowListener(
                new WindowAdapter() {
                  public void windowClosing(WindowEvent e) {
                    app.exit();
                  }
                });
            KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(app.new Keys());
            f.addWindowFocusListener(new WindowAdapter() {
              @Override public void windowLostFocus(WindowEvent e) {
                app.held.clear();
                if (app.playing && !app.busy && app.drill < 0) app.pause();
              }
            });
            f.setContentPane(new JScrollPane(app));
            f.setSize(1150, 805);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        });
  }
}
