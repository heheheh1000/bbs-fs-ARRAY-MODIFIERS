package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

/**
 * Keyframed speed marker on the camera timeline.
 * Speed is source-film ticks per output tick: 1.0 is normal, 0.25 is quarter speed.
 * The client controller mixin consumes this marker to remap both replay and camera clocks.
 */
public final class SlowMotionClip extends CameraClip {
    public final KeyframeChannel<Double> speed = new KeyframeChannel<>("speed", KeyframeFactories.DOUBLE);

    public SlowMotionClip() {
        super();
        this.add(this.speed);
        this.speed.insert(0, 1D);
        this.speed.insert(BBSSettings.getDefaultDuration(), 1D);
    }

    /** Speed is clamped to a safe range; zero is allowed for a freeze-frame hold. */
    public double speedAt(float localOutputTick) {
        Double value = this.speed.interpolate(localOutputTick, 1D);
        if (value == null || !Double.isFinite(value)) return 1D;
        return Math.max(0D, Math.min(value, 4D));
    }

    /** This clip is a time-remapping marker; the shared controller clock does the remapping. */
    @Override
    protected void applyClip(ClipContext context, Position position) {
        /* Intentionally empty: applying a second local remap here would double-slow the camera. */
    }

    @Override
    public Clip create() {
        return new SlowMotionClip();
    }
}
