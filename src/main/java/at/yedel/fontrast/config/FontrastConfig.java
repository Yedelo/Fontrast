package at.yedel.fontrast.config;



import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
    /*? if fabric {*/
import net.fabricmc.loader.api.FabricLoader;
/*?} elif neoforge {*/
/*import net.neoforged.fml.loading.FMLPaths;
*//*?}*/
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;



public class FontrastConfig {
    private static final Map<Integer, Integer> TINY_CAPS_REPLACEMENTS = new HashMap<>();
    /*? if fabric {*/
    private static final Path CONFIG_FILE_PATH = FabricLoader.getInstance().getConfigDir().resolve("fontrast.json");
    /*?} else if neoforge {*/
    /*private static final Path CONFIG_FILE_PATH = FMLPaths.CONFIGDIR.get().resolve("fontrast.json");
    *//*?}*/
    public static final ConfigClassHandler<FontrastConfig> HANDLER = ConfigClassHandler.createBuilder(FontrastConfig.class)
        .id(Identifier.fromNamespaceAndPath("fontrast", "fontrast-config"))
        .serializer(
            config -> GsonConfigSerializerBuilder.create(config)
                .setPath(CONFIG_FILE_PATH)
                .setJson5(false)
                .build()
        )
        .build();

    public static FontrastConfig getInstance() {
        return HANDLER.instance();
    }

    static {
        String tinyCaps = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢ";
        String regularCaps = "abcdefghijklmnopqrstuvwxyz";
        for (int i = 0; i < tinyCaps.length(); i ++) {
            TINY_CAPS_REPLACEMENTS.put(tinyCaps.codePointAt(i), regularCaps.codePointAt(i));
        }
    }

    public static void init() {
        HANDLER.load();
    }

    private static final Component FORMATTING_GUIDE = Component.literal(
        "§cC§6o§el§ao§9r §1c§5o§dd§be§3s§r:" + // "Color codes:" (in rainbow)
            "\n§8Black: §8&0     §4Dark Red: §4&4     §2Dark Green: §2&2     §1Dark Blue: §1&1" +
            "\n§3Dark Aqua: §3&3     §5Dark Purple: §5&5     §6Gold: §6&6     §7Gray: §7&7" +
            "\n§8Dark Gray: §8&8     §9Blue: §9&9     §aGreen: §a&a     §bAqua: §b&b" +
            "\n§cRed: §c&c     §dLight Purple: §d&d     §eYellow: §e&e     §fWhite: §f&f" +
            "\n" +
            "\n§lStyle §ncodes§r:" +
            "\n§kObfuscated§r: &k     §r§lBold: §l&l     §r§mStrikethrough: §m&m§r" +
            "\n§nUnderline: §n&n§r     §r§oItalic: §o&o    §rReset: §r&r"
    );

    @SerialEntry public boolean enabled = true;
    @SerialEntry public TextStyleControl textStyleControl = new TextStyleControl();
    @SerialEntry public TextColorControl textColorControl = new TextColorControl();
    @SerialEntry public AdvancedControl advancedControl = new AdvancedControl();

    public static Screen getScreen(Screen parent) {
        return YetAnotherConfigLib.create(HANDLER, (defaults, config, builder) -> {
                builder.title(Component.literal("Fontrast Config"));
                builder.category(ConfigCategory.createBuilder()
                    .name(Component.literal("General"))
                    .option(Option.<Boolean>createBuilder()
                        .name(Component.literal("Enabled"))
                        .description(OptionDescription.of(Component.literal("Global toggle for the mod.")))
                        .binding(
                            defaults.enabled,
                            () -> config.enabled,
                            (enabled) -> config.enabled = enabled
                        )
                        .controller(BooleanControllerBuilder::create)
                        .build()
                    )
                    .option(ButtonOption.createBuilder()
                        .name(Component.literal("Show Formatting Guide"))
                        .description(OptionDescription.of(FORMATTING_GUIDE))
                        .action((screen_, option_) -> {})
                        // ts says "EXECUTE" by default 😭😭😭
                        .text(Component.literal("Hover"))
                        .build()
                    )
                    .build()
                );
                builder.category(TextStyleControl.createCategory(defaults.textStyleControl, config.textStyleControl));
                builder.category(TextColorControl.createCategory(defaults.textColorControl, config.textColorControl));
                builder.category(AdvancedControl.createCategory(defaults.advancedControl, config.advancedControl));
                return builder;
            }
        ).generateScreen(parent);
    }

    public int modifyCodepoint(int codepoint) {
        if (FontrastConfig.getInstance().enabled) {
            int modified = codepoint;
            if (FontrastConfig.getInstance().textStyleControl.replaceTinyCaps && TINY_CAPS_REPLACEMENTS.containsKey(modified)) {
                modified = TINY_CAPS_REPLACEMENTS.get(modified);
            }
            switch (FontrastConfig.getInstance().textStyleControl.casingControl) {
                case LOWERCASE: modified = Character.toLowerCase(modified); break;
                case UPPERCASE: modified = Character.toUpperCase(modified);
            }
            return modified;
        }
        return codepoint;
    }

    public boolean isBold(boolean original) {
        if (enabled) {
            return textStyleControl.boldControl.shouldApply(original);
        }
        return original;
    }

    public boolean isItalic(boolean original) {
        if (enabled) {
            return textStyleControl.italicControl.shouldApply(original);
        }
        return original;
    }

    public boolean isStrikethrough(boolean original) {
        if (enabled) {
            return textStyleControl.strikethroughControl.shouldApply(original);
        }
        return original;
    }

    public boolean isUnderlined(boolean original) {
        if (enabled) {
            return textStyleControl.underlineControl.shouldApply(original);
        }
        return original;
    }

    public boolean isObfuscated(boolean original) {
        if (enabled) {
            return textStyleControl.obfuscationControl.shouldApply(original);
        }
        return original;
    }

    public int getTextColor(int original, int colorIdentifier) {
        if (enabled) {
            int color = original;
            if (textColorControl.customTextColors.enabled) {
                int customColor = textColorControl.customTextColors.getColor(color, colorIdentifier);
                int newAlpha = (ARGB.alpha(color) * ARGB.alpha(customColor)) / 255;
                color = ARGB.color(newAlpha, customColor);
            }
            if (textColorControl.multiplyColors) {
                color = ARGB.multiply(color, textColorControl.colorMultiplier);
            }
            return color;
        }
        return original;
    }

    public int getShadowColor(int original, int colorIdentifier) {
        if (enabled) {
            if (textColorControl.customShadowColors.enabled) {
                int customColor = textColorControl.customShadowColors.getColor(original, colorIdentifier);
                int newAlpha = (ARGB.alpha(original) * ARGB.alpha(customColor)) / 255;
                return ARGB.color(newAlpha, customColor);
            }
        }
        return original;
    }

    public float getShadowScale(float original) {
        if (enabled) {
            return textColorControl.shadowScale;
        }
        return original;
    }

    public float getShadowOffset(float original) {
        if (enabled) {
            if (advancedControl.enabled) {
                return original * advancedControl.shadowOffsetMultiplier;
            }
        }
        return original;
    }

    public float getBoldOffset(float original) {
        if (enabled) {
            if (advancedControl.enabled) {
                return original * advancedControl.boldOffsetMultiplier;
            }
        }
        return original;
    }

    public float getAdvance(float original) {
        if (enabled) {
            if (advancedControl.enabled) {
                return original * advancedControl.glyphAdvanceMultiplier;
            }
        }
        return original;
    }
}