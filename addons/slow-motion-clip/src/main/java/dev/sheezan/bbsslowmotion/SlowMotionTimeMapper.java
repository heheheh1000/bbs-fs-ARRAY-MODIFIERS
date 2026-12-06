package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.utils.clips.Clip;

import java.util.List;

/**
 * Shared output-film-tick to source-film-tick mapping. Slow-motion clips are time-warp
 * markers on the camera timeline; the highest-layer enabled marker wins when sections overlap.
 */
public final class SlowMotionTimeMapper {
    private static final int SUBSTEPS = 8;

    private SlowMotionTimeMapper() {}

    public static int map(Film film, int outputTick) {
        if (film == null || outputTick <= 0) return Math.max(0, outputTick);

        List<SlowMotionClip> clips = film.camera.getClips(SlowMotionClip.class);
        if (clips.isEmpty()) return outputTick;

        double mapped = 0D;
        double step = 1D / SUBSTEPS;

        for (int i = 0; i < outputTick * SUBSTEPS; i++) {
            double sample = (i + 0.5D) * step;
            SlowMotionClip active = null;

            for (SlowMotionClip clip : clips) {
                if (!clip.enabled.get()) continue;
                double start = clip.tick.get();
                double end = start + clip.duration.get();

                if (sample >= start && sample < end
                    && (active == null || clip.layer.get() > active.layer.get())) {
                    active = clip;
                }
            }

            double speed = active == null ? 1D : active.speedAt((float) (sample - active.tick.get()));
            mapped += speed * step;
        }

        return Math.max(0, (int) Math.floor(mapped));
    }

    /** Instantaneous speed at an output timeline position, for sub-tick render interpolation. */
    public static float speedAt(Film film, int outputTick) {
        if (film == null) return 1F;

        SlowMotionClip active = null;
        for (SlowMotionClip clip : film.camera.getClips(SlowMotionClip.class)) {
            if (clip.enabled.get() && clip.isInside(outputTick)
                && (active == null || clip.layer.get() > active.layer.get())) {
                active = clip;
            }
        }

        return active == null ? 1F : (float) active.speedAt(outputTick - active.tick.get());
    }
}
