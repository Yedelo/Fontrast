package at.yedel.fontrast.mixin;



import at.yedel.fontrast.config.FontrastConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;



@Mixin(targets = "net.minecraft.client.gui.font.providers.UnihexProvider$Glyph$1")
public abstract class UnihexProviderGlyphInfoMixin {
    @ModifyReturnValue(method = "getShadowOffset", at = @At("RETURN"))
    private float fontrast$getShadowOffset(float original) {
        return FontrastConfig.getInstance().getShadowOffset(original);
    }

    @ModifyReturnValue(method = "getBoldOffset", at = @At("RETURN"))
    private float fontrast$getBoldOffset(float original) {
        return FontrastConfig.getInstance().getBoldOffset(original);
    }
}
