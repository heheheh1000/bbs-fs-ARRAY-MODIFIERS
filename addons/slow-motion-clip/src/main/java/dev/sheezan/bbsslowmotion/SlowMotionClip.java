package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

/**
 * Keyframed speed remapping for the camera track.
 * Speed is source-film ticks per output tick: 1.0 is normal, 0.25 is quarter speed.
 *
 * This first integration remaps the underlying camera clip stack. Actor/replay-wide time
 * remapping is not claimed until it is connected to the film controller's shared clock.
 */
public final class SlowMotionClip extends CameraClip {
    public final KeyframeChannel<Double> speed = new KeyframeChannel<>("speed", KeyframeFactories.DOUBLE);

    public SlowMotionClip() {
        super();
        this.add(this.speed);
        this.speed.insert(0, 1D);
        this.speed.insert(BBSSettings.getDefaultDuration(), 1D);
    }

    @Override
    protected void applyClip(ClipContext context, Position position) {
        double localOutputTick = context.relativeTick + context.transition;
        double sourceOffset = integrateSpeed(localOutputTick);
        int clipDuration = Math.max(1, this.duration.get());
        sourceOffset = Math.max(0D, Math.min(sourceOffset, clipDuration - 0.0001D));

        int wholeTicks = (int) Math.floor(sourceOffset);
        float partialTick = (float) (sourceOffset - wholeTicks);
        context.applyUnderneath(this.tick.get() + wholeTicks, partialTick, position);
    }

    /** Integrate the speed curve with deterministic sub-tick trapezoid sampling. */
    public double integrateSpeed(double outputTick) {
        if (!Double.isFinite(outputTick) || outputTick <= 0D) return 0D;

        double end = Math.min(outputTick, Math.max(1, this.duration.get()));
        int steps = Math.max(1, (int) Math.ceil(end * 8D));
        double step = end / steps;
        double sum = 0D;
        double previous = safeSpeed(0F);

        for (int i = 1; i <= steps; i++) {
            double x = i * step;
            double current = safeSpeed((float) x);
            sum += (previous + current) * 0.5D * step;
            previous = current;
        }

        return sum;
    }

    private double safeSpeed(float tick) {
        Double value = this.speed.interpolate(tick, 1D);
        if (value == null || !Double.isFinite(value)) return 1D;
        return Math.max(0D, Math.min(value, 4D));
    }

    @Override
    public Clip create() {
        return new SlowMotionClip();
    }
}
