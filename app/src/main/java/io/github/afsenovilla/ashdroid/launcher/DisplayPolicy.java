package io.github.afsenovilla.ashdroid.launcher;

/** Pure selection policy, independently tested without Android or hardware assumptions. */
public final class DisplayPolicy {
  private DisplayPolicy() {}

  public static int select(int[][] screens, int preferred, int excluded, boolean largest) {
    int best = -1;
    long area = largest ? -1 : Long.MAX_VALUE;
    for (int[] s : screens) {
      if (s[0] == excluded) continue;
      if (s[0] == preferred) return s[0];
      long size = (long) s[1] * s[2];
      if ((largest ? size > area : size < area) || (size == area && s[0] == 0)) {
        area = size;
        best = s[0];
      }
    }
    return best;
  }
}
