package dev.sheezan.bbsslowmotion.mixin;

import dev.sheezan.bbsslowmotion.SlowMotionTimeMapper;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.WorldFilmController;
import mchorse.bbs_mod.forms.entities.IEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Scales fractional actor rendering time so replay poses interpolate smoothly in slow motion. */
@Mixin(BaseFilmController.class)
public abstract class BaseFilmControllerMixin {
    @Inject(method = "getTransition", at = @At("RETURN"), cancellable = true)
    private void bbsslowmotion$scaleActorTransition(
        IEntity entity,
        float transition,
        CallbackInfoReturnable<Float> cir
    ) {
        if ((Object) this instanceof WorldFilmController controller) {
            cir.setReturnValue(cir.getReturnValue()
                * SlowMotionTimeMapper.speedAt(controller.film, controller.tick + 0.5F));
        }
    }
}
