package view;

import java.awt.*;
import java.awt.image.*;
import java.util.function.Function;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.*;

public final class Art extends JPanel {
  static final Color INK = new Color(0x30242a), MINT = new Color(0xe6d1bd),
      SUN = new Color(0x992638), MILK = new Color(0xfffaf1), PINK = new Color(0xbe3346);
  private static BufferedImage hand, back, wood;
  private static Font base, bold;
  static Font symbols;

  static void load() throws Exception {
    symbols = loadFont("symbols.ttf");
    hand = loadImage("hand.png");
    back = loadImage("back.png");
    wood = loadImage("wood.png");
    base = loadFont("ui.ttf");
    bold = loadFont("bold.ttf");
  }

  private static Font loadFont(String name) throws Exception {
    try (var input = util.Resources.open("fonts/" + name)) {
      return Font.createFont(Font.TRUETYPE_FONT, input);
    }
  }

  private static BufferedImage loadImage(String name) throws java.io.IOException {
    try (var input = util.Resources.open("images/" + name)) {
      return ImageIO.read(input);
    }
  }

  static Font font(int n) {
    return (n >= 15 ? bold : base).deriveFont((float)n);
  }

  static void surface(Graphics2D g, int w, int h) {
    g.drawImage(wood, 0, 0, w, h, null);
    g.setColor(new Color(82, 43, 18, 23));
    g.fillRect(0, 0, w, h);
  }

  private final Match match;
  private final Function<String, String> text;

  Art(Match m, Function<String, String> t) {
    setOpaque(false);
    match = m;
    text = t;
    setPreferredSize(new Dimension(m == null ? 390 : 890, m == null ? 370 : 436));
  }

  static void smooth(Graphics2D g) {
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  }

  static void centered(Graphics2D g, String value, int x, int y, int size) {
    g.setFont(font(size).canDisplayUpTo(value)<0?font(size):symbols.deriveFont((float)size));
    g.drawString(value, x - g.getFontMetrics().stringWidth(value) / 2, y);
  }

  static void tile(Graphics2D g, int x, int y, int w, int h, Color fill) {
    g.setColor(new Color(70,32,20,55));
    g.fillRoundRect(x, y+3, w, h, 18, 18);
    g.setColor(fill);
    g.fillRoundRect(x, y, w, h, 18, 18);
    g.setColor(new Color(77,34,20,95));
    g.drawRoundRect(x, y, w, h, 18, 18);
  }

  private void card(Graphics2D canvas, Card c, int x, int y, int width, double angle) {
    Graphics2D g = (Graphics2D) canvas.create();
    g.translate(x,y);
    g.rotate(Math.toRadians(angle));
    g.scale(width/200.,width/200.);
    g.setColor(new Color(42,25,20,45));
    g.fillRoundRect(-98,-134,201,281,14,14);
    g.setColor(Color.WHITE);
    g.fillRoundRect(-100,-140,200,280,14,14);
    g.setColor(INK);
    g.setStroke(new BasicStroke(2.4f));
    g.drawRoundRect(-100,-140,200,280,14,14);
    if (c == null) g.drawImage(back,-100,-140,200,280,null);
    else {
      g.setColor(c.red() ? PINK : INK);
      for (int i=0;i<2;i++) {
        centered(g,c.value(),-77,-103,31);
        suit(g,c,-77,-76,27);
        g.rotate(Math.PI);
      }
      int n=c.rank();
      if (n>10) {
        if (n<14) centered(g,c.value(),0,13,96);
        suit(g,c,0,n==14?40:69,n==14?112:54);
      } else {
        int rows=n<=3?n:n<=5?2:n<=8?3:4;
        for(int j=0;j<rows;j++) {
          int yy=-92+184*j/(rows-1);
          suit(g,c,n<=3?0:-44,yy+15,45);
          if(n>3) suit(g,c,44,yy+15,45);
        }
        int extra=n<=3?0:n-2*rows;
        if(extra==1) suit(g,c,0,n==7?-31:15,44);
        if(extra==2) for(int yy:new int[]{-32,62}) suit(g,c,0,yy,44);
      }
    }
    g.dispose();
  }

  private void suit(Graphics2D g, Card c,int x,int y,int size) {
    g.setFont(symbols.deriveFont((float)size));
    g.drawString(c.suit(),x-g.getFontMetrics().stringWidth(c.suit())/2,y);
  }

  private void stack(Graphics2D g,int x,int y,int width,int count) {
    for(int j=Math.min(4,count)-1;j>=0;j--)
      card(g,null,x+(j%2==0?1:-1)*j*width/32,y+j*width/42,width,new int[]{-3,5,-6,2}[j]);
  }

  // Rotate the complete illustration around the fingertips, preserving its proportions.
  private void reach(Graphics2D canvas,int seat,int x,int y,int width) {
    Graphics2D g=(Graphics2D)canvas.create();
    g.translate(x,y);
    if(seat==0) g.scale(-1,1);
    if(seat>=2) g.rotate(seat==2?-Math.PI/2:Math.PI/2);
    double scale=width/315.;
    g.scale(scale,scale);
    g.drawImage(hand,0,-197,null);
    g.dispose();
  }

  protected void paintComponent(Graphics raw) {
    super.paintComponent(raw);
    Graphics2D g=(Graphics2D)raw.create();
    smooth(g);
    int w=getWidth(),h=getHeight();
    if(match==null) {
      int x=w/2,y=h/2,d=Math.min(w/5,h/5);
      for(int i:new int[]{-1,1}) {
        stack(g,x+i*d*8/5,y,d,4);
        stack(g,x,y+i*d*8/5,d,4);
      }
      card(g,new Card(20),x-17,y,d,-9);
      card(g,new Card(21),x+8,y,d,7);
      reach(g,1,x-d*3/4,y,d);
    } else board(g,w,h);
    g.dispose();
  }

  private int origin = -1, elapsed;
  private Match.CollectionEvent award;

  private int startGather() {
    return origin < 0 ? 420 : 695;
  }

  void animate(int from, Match.CollectionEvent won, Runnable done) {
    origin = from;
    award = won;
    long start = System.nanoTime();
    int duration = won == null ? 265 : startGather() + 1820;
    Timer timer = new Timer(16, null);
    timer.addActionListener(
        e -> {
          elapsed = (int) ((System.nanoTime() - start) / 1000000);
          repaint();
          if (elapsed >= duration) {
            timer.stop();
            done.run();
          }
        });
    timer.start();
  }

  String summary(Match.CollectionEvent a) {
    return text.apply("took")
        .replace("{n}", "" + a.count())
        .replace("{p}", match.player(a.recipient()).name());
  }

  private String reason() {
    if (award.reason().equals("auto"))
      return award.source() == null
          ? text.apply("lastDeck")
          : text.apply("expired").replace("{c}", award.source().toString());
    return text.apply(award.reason())
        + "   "
        + award.visible().stream()
            .map(Card::toString)
            .collect(java.util.stream.Collectors.joining(" "));
  }

  private double ease(double f) {
    f = Math.min(1, Math.max(0, f));
    return f * f * (3 - 2 * f);
  }

  private int mix(int a, int b, double f) {
    return (int) Math.round(a + (b - a) * f);
  }

  private String cardUnit(int count) {
    String unit = text.apply("cards");
    if (unit.equals("cards") && count == 1) return "card";
    if (!unit.equals("Карты")) return unit;
    if (count >= 11 && count <= 14) return "карт";
    int d = count % 10;
    return d == 1 ? "карта" : d >= 2 && d <= 4 ? "карты" : "карт";
  }

  private void board(Graphics2D g, int w, int h) {
    int mid=w/2, cy=h/2, n=match.size();
    int width=Math.max(48, Math.min(w/7, n==2 ? (h-174)/2 : h/5));
    int side=Math.min(w/6+8,w/5);
    Point[] packs={new Point(side,cy),new Point(w-side,cy),
        new Point(mid,h/6),new Point(mid,h-h/6)};
    boolean landed=award!=null && elapsed>=startGather()+660;
    int active=award==null?match.turn():award.recipient();
    for(int i=0;i<n;i++) {
      Player p=match.player(i);
      int x=packs[i].x,y=packs[i].y;
      int count=p.size()-(award!=null && active==i && !landed?award.count():0);
      stack(g,x,y,width,count);
      int tx=i<2?x:x+(i==2?-1:1)*(width/2+122);
      int ty=i<2?y-width*3/4-44:y-3;
      g.setColor(active==i?SUN:INK);
      int size=23;
      while(size>13 && g.getFontMetrics(font(size)).stringWidth(p.name())>214) size--;
      centered(g,p.name(),tx,ty,size);
      centered(g,count+" "+cardUnit(count)+(active==i&&landed?"   +"+award.count():""),tx,ty+24,16);
      if(active==i) g.fillRoundRect(tx-21,ty+32,42,3,3,3);
      if(p.type()==0 && match.seats().stream().filter(a->a.type()==0).count()>1)
        centered(g,text.apply("slap")+"   "+ "ALVN".charAt(i),tx,i<2?y+width*3/4+35:ty+55,15);
    }
    var top=award==null?match.recent():award.visible();
    g.setColor(INK);
    int pile=award==null?match.pile():landed?0:award.count();
    if(landed) {
      int size=20;
      while(size>12 && g.getFontMetrics(font(size)).stringWidth(summary(award))>w/2-60) size--;
      centered(g,summary(award),mid,cy-2,size);
      centered(g,reason(),mid,cy+25,15);
    } else {
      if(n==2) centered(g,text.apply("pile")+"   "+pile,mid,cy-width*7/10-16,16);
      else centered(g,text.apply("pile")+"   "+pile,mid+width/2+109,h/6+5,16);
      if(top.isEmpty()) {
        g.setColor(new Color(96,48,30,81));
        g.setStroke(new BasicStroke(2,0,0,10,new float[]{6,6},0));
        g.drawRoundRect(mid-width/2,cy-width*7/10,width,width*14/10,12,12);
      }
    }
    Point dest=packs[active];
    double gather=award==null?0:ease((elapsed-startGather())/650.);
    for(int i=0;!landed && i<top.size();i++) {
      int x=mid+(2*i-top.size()+1)*width/6;
      int y=cy;
      if(i==top.size()-1 && origin>=0 && elapsed<260) {
        double f=ease(elapsed/260.);
        x=mix(packs[origin].x,x,f);
        y=mix(packs[origin].y,y,f);
      }
      card(g,top.get(i),mix(x,dest.x,gather),mix(y,dest.y,gather),width,(i-1)*3);
    }
    int dx=Integer.signum(dest.x-mid),dy=Integer.signum(dest.y-cy);
    double contact=award==null?0:ease(elapsed/260.)*(1-gather);
    int tip=mix(width/4,-width*2/3,contact);
    reach(g,active,mix(dest.x,mid,contact)+dx*tip,mix(dest.y,cy,contact)+dy*tip,width);
  }
}
