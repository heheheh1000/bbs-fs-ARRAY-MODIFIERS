package dev.sheezan.bbsslowmotion;

import mchorse.bbs_mod.api.BBSAddonMod;
import mchorse.bbs_mod.api.BBSApi;
import mchorse.bbs_mod.api.Subscribe;
import mchorse.bbs_mod.api.client.events.BBSClientReadyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry point. The time-warp engine is deliberately isolated from BBS internals. */
public final class SlowMotionAddon implements BBSAddonMod {
    public static final String MOD_ID = "bbsslowmotion";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Subscribe
    public void onClientReady(BBSClientReadyEvent event) {
        BBSApi.requireVersion(MOD_ID, 2);
        LOGGER.info("BBS Slow Motion Clip core loaded. Time-warp curve engine is ready.");
    }
}
