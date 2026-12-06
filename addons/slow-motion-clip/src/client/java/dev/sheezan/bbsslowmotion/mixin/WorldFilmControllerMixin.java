package dev.sheezan.bbsslowmotion.mixin;

import dev.sheezan.bbsslowmotion.SlowMotionTimeMapper;
import mchorse.bbs_mod.film.WorldFilmController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps replay actors and camera evaluation on the same remapped source clock. */
@Mixin(WorldFilmController.class)
public abstract class WorldFilmControllerMixin {
    @Inject(method = "getTick", at = @At("RETURN"), cancellable = true)
    private void bbsslowmotion$mapActorTick(CallbackInfoReturnable<Integer> cir) {
        WorldFilmController controller = (WorldFilmController) (Object) this;
        cir.setReturnValue(SlowMotionTimeMapper.map(controller.film, cir.getReturnValue()));
    }

    @ModifyVariable(method = "render", at = @At(value = "STORE"), ordinal = 0)
    private int bbsslowmotion$mapCameraTick(int outputTick) {
        WorldFilmController controller = (WorldFilmController) (Object) this;
        return SlowMotionTimeMapper.map(controller.film, outputTick);
    }

    @ModifyArg(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lmchorse/bbs_mod/camera/clips/CameraClipContext;setup(IF)Lmchorse/bbs_mod/utils/clips/ClipContext;"
        ),
        index = 1
    )
    private float bbsslowmotion$scaleCameraSubTick(float transition) {
        WorldFilmController controller = (WorldFilmController) (Object) this;
        return transition * SlowMotionTimeMapper.speedAt(controller.film, controller.tick + 0.5F);
    }
}
