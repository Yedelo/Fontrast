package at.yedel.fontrast.mixin;



import at.yedel.fontrast.config.FontrastConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.font.GlyphInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;



@Mixin(GlyphInfo.class)
public interface GlyphInfoMixin {
    @ModifyReturnValue(method = "getShadowOffset", at = @At("RETURN"))
    private float fontrast$getShadowOffset(float original) {
        return FontrastConfig.getInstance().getShadowOffset(original);
    }

    @ModifyReturnValue(method = "getBoldOffset", at = @At("RETURN"))
    private float fontrast$getBoldOffset(float original) {
        return FontrastConfig.getInstance().getBoldOffset(original);
    }

    @ModifyReturnValue(method = "getAdvance(Z)F", at = @At("RETURN"))
    private float fontrast$getAdvance(float original) {
        return FontrastConfig.getInstance().getAdvance(original);
    }
}
