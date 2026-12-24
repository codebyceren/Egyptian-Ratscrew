package persistence;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import model.*;

public final class Archive {
  public record Snapshot(Match match, int language) {}

  public static String encode(Match m, int lang) {
    StringBuilder out =
        new StringBuilder("ERS1\n" + lang + "\n" + (m.guided() ? 1 : 0) + "\n" + m.size() + "\n");
    for (var s : m.seats()) out.append(s.type()).append(s.name()).append('\n');
    out.append(m.order().stream().map(String::valueOf).collect(Collectors.joining(",")));
    return out + "\n" + m.actions() + "\nEND\n";
  }

  public static Snapshot parse(String source) throws IOException {
    try {
      if (source.length() > 150000) throw new IllegalArgumentException();
      var rows = source.split("\n", -1);
      int count = Integer.parseInt(rows[3]), lang = Integer.parseInt(rows[1]);
      if (!util.Languages.valid(lang) || count < 2 || count > 4 || rows.length != count + 8)
        throw new IllegalArgumentException();
      List<Match.Seat> seats = new ArrayList<>();
      for (int i = 4; i < 4 + count; i++)
        seats.add(new Match.Seat(rows[i].substring(1), rows[i].charAt(0) - 48));
      List<Integer> order =
          Arrays.stream(rows[count + 4].split(",")).map(Integer::parseInt).toList();
      Match next = new Match(seats, order, false);
      for (char a : rows[count + 5].toCharArray()) next.action(a);
      next.guide(rows[2].equals("1"));
      if (!encode(next, lang).equals(source)) throw new IllegalArgumentException();
      return new Snapshot(next, lang);
    } catch (RuntimeException e) {
      throw new IOException("bad", e);
    }
  }

  public static Snapshot read(Path path) throws IOException {
    if (Files.size(path) > 151000) throw new IOException("bad");
    return parse(Files.readString(path));
  }

  public static void write(Path path, String text) throws IOException {
    parse(text);
    Path folder = Files.createDirectories(path.toAbsolutePath().getParent());
    Path tmp = Files.createTempFile(folder, "ers", ".tmp");
    try {
      Files.writeString(tmp, text);
      Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(tmp);
    }
  }
}
