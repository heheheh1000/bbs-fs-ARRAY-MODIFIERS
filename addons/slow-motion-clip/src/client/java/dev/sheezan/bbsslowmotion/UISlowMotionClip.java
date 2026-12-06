package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.clips.UIClip;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

/** In-panel horizontal speed timeline for the slow-motion clip. */
public final class UISlowMotionClip extends UIClip<SlowMotionClip> {
    private UISlowMotionTimeline timeline;
    private UITrackpad speedInput;

    public UISlowMotionClip(SlowMotionClip clip, IUIClipsDelegate editor) {
        super(clip, editor);
    }

    @Override
    protected void registerUI() {
        super.registerUI();

        this.timeline = new UISlowMotionTimeline(this.clip);
        this.timeline.setUndoId("slow_motion_speed_timeline");

        this.speedInput = new UITrackpad((value) -> {
            Keyframe<Double> selected = this.timeline.getSelected();
            if (selected != null) selected.setValue(value, true);
        });
        this.speedInput.limit(0D, 4D).increment(0.05D).values(0.1D, 0.05D, 0.25D);
        this.speedInput.tooltip(mchorse.bbs_mod.l10n.keys.IKey.constant(
            "Selected keyframe speed: 1x = normal, 0.5x = half speed, 0x = freeze"));
        this.speedInput.valueBinding(() -> {
            Keyframe<Double> selected = this.timeline.getSelected();
            if (selected != null && !this.speedInput.isUserEditing()) {
                this.speedInput.setValue(selected.getValue());
            }
        });
    }

    @Override
    protected void registerPanels() {
        super.registerPanels();
        this.panels.add(this.section(
            mchorse.bbs_mod.ui.UIKeys.CAMERA_PANELS_KEYFRAMES,
            this.timeline,
            this.speedInput
        ));
    }

    @Override
    public void fillData() {
        super.fillData();
        if (this.timeline != null) {
            this.speedInput.setValue(1D);
        }
    }

    @Override
    public void applyUndoData(MapType data) {
        super.applyUndoData(data);
    }
}
