package fr.starling;

/** Client-only timeline. The server has already granted every result in order. */
final class RevealSequence {
  private int size;
  int cursor;
  private long started = -1, settled = -1;
  double fraction;
  boolean justLanded;
  private boolean reveal;

  void begin(int count, boolean instant) {
    size = count;
    cursor = instant ? size : 0;
    reset();
  }

  private void reset() {
    started = settled = -1;
    fraction = 0;
    justLanded = reveal = false;
  }

  boolean playing() {
    return cursor < size;
  }

  boolean landed() {
    return settled >= 0;
  }

  void finish() {
    cursor = size;
    reset();
  }

  void skipOne() {
    if (!playing()) return;
    if (!landed()) reveal = true;
    else {
      cursor++;
      reset();
    }
  }

  boolean frame(long now, int duration) {
    justLanded = false;
    // Switch by at most one result per frame, even after a pause or a long lag spike.
    if (landed() && now - settled >= 1200) skipOne();
    if (!playing()) return false;
    if (started < 0) started = now;
    fraction = reveal || landed() ? 1 : Math.min(1, Math.max(0, now - started) / (double) duration);
    if (fraction == 1 && !landed()) {
      settled = now;
      justLanded = true;
    }
    return true;
  }
}
