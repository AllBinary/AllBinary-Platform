package org.allbinary.graphics.opengles;

/** Sample only consecutive frames from the same driving scene. Times are monotonic milliseconds. */
public final class FrameQuality {
    public static final int LEGACY = 0;
    public static final int LOW = 1;
    public static final int MEDIUM = 2;
    public static final int HIGH = 3;
    public static final int ULTRA = 4;
    public static final int NONE = 0;
    public static final int DEMO = 1;
    public static final int GAME_START = 2;
    private static final String[] NAMES = {"Legacy", "Low", "Medium", "High", "Ultra"};
    private static final int WINDOW_MS = 3000;
    private int scene;
    private long previous;
    private long readyAt;
    private long elapsed;
    private int count;
    private int late;
    private int slowWindows;
    private int averageMs;
    private int latePercent;

    int averageMs() { return this.averageMs; }
    int latePercent() { return this.latePercent; }

    public static String name(final int level) {
        return FrameQuality.NAMES[level];
    }

    void reset() {
        this.scene = FrameQuality.NONE;
        this.slowWindows = 0;
    }

    int sample(final long now, final int currentScene, final int targetMs, final int level) {
        final long delta = now - this.previous;
        this.previous = now;
        if (currentScene == FrameQuality.NONE || currentScene != this.scene || delta <= 0 || delta > 500) {
            this.scene = currentScene;
            this.readyAt = now + FrameQuality.WINDOW_MS;
            this.elapsed = 0;
            this.count = 0;
            this.late = 0;
            this.slowWindows = 0;
            return -1;
        }
        if (now < this.readyAt) {
            return -1;
        }
        this.elapsed += delta;
        this.count++;
        if (delta > targetMs + targetMs / 5) {
            this.late++;
        }
        if (this.elapsed < FrameQuality.WINDOW_MS) {
            return -1;
        }
        this.averageMs = (int) ((this.elapsed + this.count / 2) / this.count);
        this.latePercent = this.late * 100 / this.count;
        final boolean slow = this.elapsed * 10 > 11L * targetMs * this.count && this.late * 4 >= this.count;
        this.elapsed = 0;
        this.count = 0;
        this.late = 0;
        if (!slow) {
            this.slowWindows = 0;
            return level;
        }
        this.slowWindows++;
        // A real race has sporadic stalls, so require a second slow window there.
        if (currentScene == FrameQuality.GAME_START && this.slowWindows < 2) {
            return -1;
        }
        this.slowWindows = 0;
        this.readyAt = now + 750;
        return Math.max(FrameQuality.LEGACY, level - 1);
    }
}
