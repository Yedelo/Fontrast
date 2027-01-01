package at.yedel.fontrast.mixin;



import at.yedel.fontrast.config.FontrastConfig;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;



@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class PreparedTextBuilderMixin {
    @Unique private int fontrast$colorIdentifier;

    @ModifyExpressionValue(method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font$PreparedTextBuilder;getTextColor(Lnet/minecraft/network/chat/TextColor;)I"))
    private int fontrast$getTextColor(int original) {
        fontrast$colorIdentifier = original & 0x00FFFFFF;
        return FontrastConfig.getInstance().getTextColor(original, fontrast$colorIdentifier);
    }

    @Definition(id = "shadow", local = @Local(type = Integer.class))
    @Expression("shadow != null")
    @ModifyExpressionValue(method = "getShadowColor", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean fontrast$disableCustomShadowColors(boolean original) {
        if (FontrastConfig.getInstance().enabled && FontrastConfig.getInstance().textColorControl.disableCustomShadowColors) {
            return false;
        }
        return original;
    }

    @ModifyExpressionValue(method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font$PreparedTextBuilder;getShadowColor(Lnet/minecraft/network/chat/Style;I)I"))
    private int fontrast$getShadowColor(int original) {
        return FontrastConfig.getInstance().getShadowColor(original, fontrast$colorIdentifier);
    }

    @ModifyArg(method = "getShadowColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;scaleRGB(IF)I"), index = 1)
    private float fontrast$getShadowScale(float original) {
        return FontrastConfig.getInstance().getShadowScale(original);
    }

    @ModifyArgs(method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;", ordinal = 0))
    private void fontrast$customStrikethroughOpacity$text(Args args) {
        if (FontrastConfig.getInstance().enabled) {
            args.set(5, ARGB.multiplyAlpha(args.get(5), FontrastConfig.getInstance().textStyleControl.strikethroughOpacity));
            args.set(6, ARGB.multiplyAlpha(args.get(6), FontrastConfig.getInstance().textStyleControl.strikethroughOpacity));
        }
    }
}
