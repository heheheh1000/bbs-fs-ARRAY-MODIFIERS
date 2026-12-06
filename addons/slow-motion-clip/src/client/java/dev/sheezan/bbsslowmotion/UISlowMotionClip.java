package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.UIClipsPanel;
import mchorse.bbs_mod.ui.film.clips.UIClip;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.film.utils.keyframes.UIFilmKeyframes;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.colors.Colors;

/** In-BBS keyframe editor for the slow-motion speed curve. */
public final class UISlowMotionClip extends UIClip<SlowMotionClip> {
    private UIKeyframeEditor keyframes;
    private UIButton edit;

    public UISlowMotionClip(SlowMotionClip clip, IUIClipsDelegate editor) {
        super(clip, editor);
    }

    @Override
    protected void registerUI() {
        super.registerUI();
        this.keyframes = new UIKeyframeEditor((consumer) -> new UIFilmKeyframes(this.editor, consumer));
        this.keyframes.view.rulerRenderer((context) ->
            UIReplaysEditor.renderRuler(context, this.keyframes.view,
                (UIClipsPanel) this.editor, (Clips) this.clip.getParent(), this.clip.tick.get()));
        this.keyframes.view.single().duration(() -> this.clip.duration.get());
        this.keyframes.setUndoId("slow_motion_speed_keyframes");

        this.edit = new UIButton(UIKeys.CAMERA_PANELS_EDIT_KEYFRAMES, (b) -> {
            this.editor.embedView(this.keyframes);
            this.keyframes.view.resetView();
            this.keyframes.view.editSheet(this.keyframes.view.getGraph().getSheets().get(0));
            this.keyframes.view.getGraph().clearSelection();
        });
        this.edit.keys().register(Keys.FORMS_EDIT, () -> this.edit.clickItself());
    }

    @Override
    protected void registerPanels() {
        super.registerPanels();
        this.panels.add(this.section(UIKeys.CAMERA_PANELS_KEYFRAMES, this.edit));
    }

    @Override
    public void fillData() {
        super.fillData();
        this.keyframes.setChannel(this.clip.speed, Colors.CYAN);
    }

    @Override
    public void applyUndoData(MapType data) {
        super.applyUndoData(data);
        if ("slow_motion".equals(data.getString("embed"))) {
            this.editor.embedView(this.keyframes);
            this.keyframes.view.editSheet(this.keyframes.view.getGraph().getSheets().get(0));
            this.keyframes.view.resetView();
        }
    }

    @Override
    public void collectUndoData(MapType data) {
        super.collectUndoData(data);
        if (this.keyframes.hasParent()) data.putString("embed", "slow_motion");
    }
}
