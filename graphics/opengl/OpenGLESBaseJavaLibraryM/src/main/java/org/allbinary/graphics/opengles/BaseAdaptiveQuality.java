package org.allbinary.graphics.opengles;

import org.allbinary.logic.string.StringMaker;
import org.allbinary.logic.communication.log.LogUtil;

public class BaseAdaptiveQuality {
    private final String QUALITY = " quality=";
    private final String CACHED = " cached=";
    private final String START_METHOD = "start";
    private final String MEASURED = " measured=";
    private final String SCENE = " scene=";
    private final String DEMO = "demo";
    private final String AVERAGE_MS = " averageMs=";
    private final String TARGET_MS = " targetMs=";
    private final String LATE_PERCENT = " latePercent=";
    private final String STABLE = " stable=";
    private final String NEXT_LAUNCH = " nextLaunch=";
    private final String MEASURE_METHOD = "measure";

    public interface Scene {
        int scene();
        int targetMs();
    }

    private final FrameQuality sampler = new FrameQuality();
    private final Scene source;
    private final String tag;
    private int saved;
    private int qualityLevel;
    private boolean reportedStable;
    private int lastScene;
    private boolean pendingLegacy;

    protected BaseAdaptiveQuality(final Scene source, final String tag) {
        this.source = source;
        this.tag = tag;
    }

    protected final void restore(final int saved) {
        this.saved = saved;
        this.qualityLevel = saved >= FrameQuality.LEGACY && saved <= FrameQuality.ULTRA ? saved : FrameQuality.ULTRA;
    }

    protected void save(final int level) {
        
    }

    public final int qualityLevel() {
        return this.qualityLevel;
    }

    public final boolean legacy() {
        return this.qualityLevel == FrameQuality.LEGACY;
    }

    protected final void start(final int maximum) {
        this.qualityLevel = Math.min(maximum, this.qualityLevel);
        this.sampler.reset();
        this.lastScene = FrameQuality.NONE;
        this.reportedStable = false;
        LogUtil.getInstance().putF(new StringMaker().append(this.tag).append(this.QUALITY).append(FrameQuality.name(this.qualityLevel))
                .append(this.CACHED).appendboolean(this.saved == this.qualityLevel).toString(), this, this.START_METHOD);
    }

    // Gate the platform clock and discard partial windows when the demo ends.
    protected final boolean samplingDemo() {
        if (this.source.scene() == FrameQuality.DEMO) {
            return true;
        }
        if (this.lastScene != FrameQuality.NONE) {
            this.lastScene = FrameQuality.NONE;
            this.sampler.reset();
            this.reportedStable = false;
        }
        return false;
    }

    protected final boolean measure(final long now, final boolean drewScene, final boolean canRestartDemo) {
        if (this.legacy() || this.pendingLegacy) {
            return false;
        }
        final int scene = drewScene ? this.source.scene() : FrameQuality.NONE;
        if (scene != this.lastScene) {
            this.lastScene = scene;
            this.reportedStable = false;
            this.sampler.reset();
        }
        if (scene != FrameQuality.DEMO) {
            return false;
        }
        final int target = this.source.targetMs();
        final int result = this.sampler.sample(now, scene, target, this.qualityLevel);
        if (result < 0) {
            return false;
        }
        final boolean stable = result == this.qualityLevel;
        // Continue sampling throughout the demo, but suppress repeated stable log lines and writes.
        if (stable && this.reportedStable) {
            return false;
        }
        this.reportedStable = stable;
        this.pendingLegacy = result == FrameQuality.LEGACY && !canRestartDemo;
        LogUtil.getInstance().putF(new StringMaker().append(this.tag).append(this.MEASURED).append(FrameQuality.name(this.qualityLevel))
                .append(this.SCENE).append(this.DEMO)
                .append(this.AVERAGE_MS).appendint(this.sampler.averageMs()).append(this.TARGET_MS).appendint(target)
                .append(this.LATE_PERCENT).appendint(this.sampler.latePercent()).append(this.QUALITY).append(FrameQuality.name(result))
                .append(this.STABLE).appendboolean(stable).append(this.NEXT_LAUNCH).appendboolean(this.pendingLegacy).toString(), this, this.MEASURE_METHOD);
        if (result != this.saved) {
            this.save(result);
            this.saved = result;
        }
        if (stable || this.pendingLegacy) {
            return false;
        }
        this.qualityLevel = result;
        return true;
    }

    public static int scaledSize(final int size, final int level) {
        if (level == FrameQuality.LOW || level == FrameQuality.MEDIUM) {
            return Math.max(1, size * (level == FrameQuality.MEDIUM ? 3 : 2) / 4);
        }
        return size;
    }
}
