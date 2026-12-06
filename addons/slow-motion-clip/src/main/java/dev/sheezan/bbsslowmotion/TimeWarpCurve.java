package dev.sheezan.bbsslowmotion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Maps output/playback time to source-film time. Key times are expressed in output ticks;
 * source times are expressed in original film ticks. The curve is monotonic so playback
 * never jumps backwards unless a future explicit reverse mode is added.
 */
public final class TimeWarpCurve {
    public enum Interpolation { LINEAR, EASE_IN, EASE_OUT, EASE_IN_OUT, STEP }

    public record Key(double outputTick, double sourceTick, Interpolation interpolation) {
        public Key {
            if (!Double.isFinite(outputTick) || !Double.isFinite(sourceTick)) {
                throw new IllegalArgumentException("Keyframe times must be finite");
            }
            if (outputTick < 0 || sourceTick < 0) {
                throw new IllegalArgumentException("Keyframe times cannot be negative");
            }
            Objects.requireNonNull(interpolation, "interpolation");
        }
    }

    private final List<Key> keys = new ArrayList<>();

    public TimeWarpCurve(List<Key> initialKeys) {
        if (initialKeys != null) keys.addAll(initialKeys);
        keys.sort(Comparator.comparingDouble(Key::outputTick));
        validate();
    }

    public synchronized void setKeys(List<Key> newKeys) {
        keys.clear();
        if (newKeys != null) keys.addAll(newKeys);
        keys.sort(Comparator.comparingDouble(Key::outputTick));
        validate();
    }

    public synchronized List<Key> getKeys() { return List.copyOf(keys); }

    /** Evaluate source time at an output/playback time. */
    public synchronized double map(double outputTick) {
        if (!Double.isFinite(outputTick)) throw new IllegalArgumentException("outputTick must be finite");
        if (keys.isEmpty()) return Math.max(0, outputTick);
        if (keys.size() == 1) return keys.get(0).sourceTick();
        if (outputTick <= keys.get(0).outputTick()) return keys.get(0).sourceTick();

        for (int i = 0; i < keys.size() - 1; i++) {
            Key a = keys.get(i), b = keys.get(i + 1);
            if (outputTick <= b.outputTick()) {
                double span = b.outputTick() - a.outputTick();
                if (span <= 0) return b.sourceTick();
                double t = clamp01((outputTick - a.outputTick()) / span);
                t = ease(t, a.interpolation());
                return lerp(a.sourceTick(), b.sourceTick(), t);
            }
        }

        Key last = keys.get(keys.size() - 1);
        Key previous = keys.get(keys.size() - 2);
        double outputSpan = last.outputTick() - previous.outputTick();
        double sourceSpan = last.sourceTick() - previous.sourceTick();
        if (outputSpan <= 0) return last.sourceTick();
        return last.sourceTick() + (outputTick - last.outputTick()) * sourceSpan / outputSpan;
    }

    public synchronized double getOutputDuration() {
        return keys.isEmpty() ? 0 : keys.get(keys.size() - 1).outputTick();
    }

    private void validate() {
        for (int i = 1; i < keys.size(); i++) {
            Key a = keys.get(i - 1), b = keys.get(i);
            if (b.outputTick() <= a.outputTick()) throw new IllegalArgumentException("Output keyframe times must be strictly increasing");
            if (b.sourceTick() < a.sourceTick()) throw new IllegalArgumentException("Source keyframe times must be non-decreasing");
        }
    }

    private static double ease(double t, Interpolation interpolation) {
        return switch (interpolation) {
            case LINEAR -> t;
            case STEP -> 0;
            case EASE_IN -> t * t;
            case EASE_OUT -> 1 - (1 - t) * (1 - t);
            case EASE_IN_OUT -> t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
        };
    }

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    private static double clamp01(double value) { return Math.max(0, Math.min(1, value)); }
}
