package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.api.BBSAddonMod;
import mchorse.bbs_mod.api.Subscribe;
import mchorse.bbs_mod.api.client.events.RegisterClipPanelsEvent;

/** Client-side registration of the custom clip editor. */
public final class SlowMotionAddonClient implements BBSAddonMod {
    @Subscribe
    public void onRegisterClipPanels(RegisterClipPanelsEvent event) {
        event.register(SlowMotionClip.class, UISlowMotionClip::new);
    }
}
