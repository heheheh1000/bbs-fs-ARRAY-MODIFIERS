package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.film.Film;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Maps output-film time to source-film time. Slow-motion clips are time-warp markers;
 * the highest-layer enabled marker wins where sections overlap.
 */
public final class SlowMotionTimeMapper {
    private static final int SUBSTEPS_PER_TICK = 8;

    private SlowMotionTimeMapper() {}

    public static int map(Film film, int outputTick) {
        if (film == null || outputTick <= 0) return Math.max(0, outputTick);

        List<SlowMotionClip> clips = film.camera.getClips(SlowMotionClip.class).stream()
            .filter(clip -> clip.enabled.get() && clip.tick.get() < outputTick)
            .toList();

        if (clips.isEmpty()) return outputTick;

        List<Double> boundaries = new ArrayList<>();
        boundaries.add(0D);
        boundaries.add((double) outputTick);

        for (SlowMotionClip clip : clips) {
            boundaries.add((double) Math.max(0, clip.tick.get()));
            boundaries.add((double) Math.min(outputTick, clip.tick.get() + clip.duration.get()));
        }

        boundaries.sort(Comparator.naturalOrder());

        double mapped = 0D;
        for (int i = 0; i < boundaries.size() - 1; i++) {
            double start = boundaries.get(i);
            double end = boundaries.get(i + 1);
            if (end <= start) continue;

            double midpoint = (start + end) * 0.5D;
            SlowMotionClip active = highestLayerAt(clips, midpoint);

            if (active == null) {
                mapped += end - start;
                continue;
            }

            int steps = Math.max(1, (int) Math.ceil((end - start) * SUBSTEPS_PER_TICK));
            double step = (end - start) / steps;
            for (int sample = 0; sample < steps; sample++) {
                double outputTime = start + (sample + 0.5D) * step;
                SlowMotionClip selected = highestLayerAt(clips, outputTime);
                mapped += (selected == null ? 1D : selected.speedAt((float) (outputTime - selected.tick.get()))) * step;
            }
        }

        return Math.max(0, (int) Math.floor(mapped));
    }

    public static float speedAt(Film film, float outputTick) {
        if (film == null) return 1F;
        List<SlowMotionClip> clips = film.camera.getClips(SlowMotionClip.class);
        SlowMotionClip active = highestLayerAt(clips, outputTick);
        return active == null ? 1F : (float) active.speedAt(outputTick - active.tick.get());
    }

    private static SlowMotionClip highestLayerAt(List<SlowMotionClip> clips, double outputTime) {
        SlowMotionClip active = null;
        for (SlowMotionClip clip : clips) {
            double start = clip.tick.get();
            double end = start + clip.duration.get();
            if (clip.enabled.get() && outputTime >= start && outputTime < end
                && (active == null || clip.layer.get() > active.layer.get())) {
                active = clip;
            }
        }
        return active;
    }
}
