package dev.sheezan.bbsslowmotion;

import java.util.List;

import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

/**
 * Compact, single-row speed timeline. Click empty space to add a speed key,
 * drag a key horizontally to retime it, and right-click a key to remove it.
 */
final class UISlowMotionTimeline extends UIElement {
    private final SlowMotionClip clip;
    private Keyframe<Double> selected;
    private Keyframe<Double> dragging;
    private int pressX;
    private float originalTick;
    private boolean notifying;

    UISlowMotionTimeline(SlowMotionClip clip) {
        this.clip = clip;
        this.h(54);
        this.tooltip(mchorse.bbs_mod.l10n.keys.IKey.constant(
            "Click to add a speed key • drag to retime • right-click to delete"));
    }

    Keyframe<Double> getSelected() {
        return this.selected;
    }

    private KeyframeChannel<Double> channel() {
        return this.clip.speed;
    }

    private float tickAt(int mouseX) {
        int width = Math.max(1, this.area.w - 12);
        float fraction = Math.max(0F, Math.min(1F, (mouseX - this.area.x - 6F) / width));
        return fraction * Math.max(1, this.clip.duration.get());
    }

    private int xAt(float tick) {
        float duration = Math.max(1, this.clip.duration.get());
        return this.area.x + 6 + Math.round((this.area.w - 12) * tick / duration);
    }

    private Keyframe<Double> findNear(int mouseX) {
        List<Keyframe<Double>> keys = this.channel().getKeyframes();
        Keyframe<Double> nearest = null;
        int distance = 9;

        for (Keyframe<Double> key : keys) {
            int d = Math.abs(this.xAt(key.getTick()) - mouseX);
            if (d < distance) {
                nearest = key;
                distance = d;
            }
        }

        return nearest;
    }

    @Override
    protected boolean subMouseClicked(UIContext context) {
        if (!this.area.isInside(context) || (context.mouseButton != 0 && context.mouseButton != 1)) {
            return false;
        }

        Keyframe<Double> key = this.findNear(context.mouseX);
        if (context.mouseButton == 1) {
            if (key != null && this.channel().getKeyframes().size() > 1) {
                this.channel().remove(this.channel().indexOf(key));
                if (this.selected == key) this.selected = null;
            }
            return true;
        }

        if (key == null) {
            float tick = this.tickAt(context.mouseX);
            double speed = this.clip.speed.interpolate(tick, 1D);
            int index = this.channel().insert(tick, speed);
            key = this.channel().get(index);
        }

        this.selected = key;
        this.dragging = key;
        this.pressX = context.mouseX;
        this.originalTick = key.getTick();
        this.notifying = false;
        return true;
    }

    private void updateDrag(int mouseX) {
        if (this.dragging == null) return;
        if (!this.notifying && Math.abs(mouseX - this.pressX) > 2) {
            this.channel().preNotify();
            this.notifying = true;
        }
        if (this.notifying) {
            float tick = Math.max(0F, Math.min(this.clip.duration.get(), this.tickAt(mouseX)));
            this.dragging.setTick(tick, false);
            this.channel().sort();
        }
    }

    private void finishDrag() {
        if (this.notifying) this.channel().postNotify();
        this.dragging = null;
        this.notifying = false;
    }

    @Override
    protected boolean subMouseReleased(UIContext context) {
        if (this.dragging != null && context.mouseButton == 0) {
            this.finishDrag();
            return true;
        }
        return false;
    }

    @Override
    public void render(UIContext context) {
        super.render(context);

        if (this.dragging != null) {
            if (Window.isMouseButtonPressed(0)) this.updateDrag(context.mouseX);
            else this.finishDrag();
        }

        int center = this.area.my();
        context.batcher.box(this.area.x, this.area.y, this.area.ex(), this.area.ey(), Colors.A50);
        context.batcher.box(this.area.x + 6, center - 1, this.area.ex() - 6, center + 1, Colors.A100);

        for (Keyframe<Double> key : this.channel().getKeyframes()) {
            int x = this.xAt(key.getTick());
            int color = key == this.selected ? Colors.WHITE : Colors.CYAN;
            context.batcher.box(x - 4, center - 8, x + 4, center + 8, color);
            context.batcher.text(String.format(java.util.Locale.ROOT, "%.2fx", key.getValue()),
                x + 6, center - 5, color);
        }

        context.batcher.text("SLOW MOTION", this.area.x + 7, this.area.y + 4, Colors.WHITE);
    }
}
