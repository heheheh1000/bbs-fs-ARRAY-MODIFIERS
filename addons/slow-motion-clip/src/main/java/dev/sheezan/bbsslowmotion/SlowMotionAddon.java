package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.api.BBSAddonMod;
import mchorse.bbs_mod.api.BBSApi;
import mchorse.bbs_mod.api.Subscribe;
import mchorse.bbs_mod.api.events.RegisterCameraClipsEvent;
import mchorse.bbs_mod.camera.clips.ClipFactoryData;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Colors;

/** Common-side registry for the addon's camera clip. */
public final class SlowMotionAddon implements BBSAddonMod {
    public static final String MOD_ID = "bbsslowmotion";
    public static final Link CLIP_ID = Link.create(MOD_ID + ":slow_motion");

    @Subscribe
    public void onRegisterCameraClips(RegisterCameraClipsEvent event) {
        BBSApi.requireVersion(MOD_ID, 2);
        event.factory.register(CLIP_ID, SlowMotionClip.class,
            new ClipFactoryData(Icons.CURVES, Colors.CYAN));
    }
}
