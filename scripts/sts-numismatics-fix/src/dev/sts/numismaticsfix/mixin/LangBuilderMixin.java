package dev.sts.numismaticsfix.mixin;

import java.util.List;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * SalepointBlockEntity.createTooltip runs on the server and calls forGoggles, which reads
 * Minecraft.getInstance().font to size the indent. That class does not exist on a dedicated server.
 * Applied on dedicated servers only (the "server" list in the mixin config).
 */
@Mixin(value = LangBuilder.class, remap = false)
public abstract class LangBuilderMixin {
    @Shadow
    public abstract MutableComponent component();

    @Inject(method = "forGoggles(Ljava/util/List;I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$indentWithoutFont(List<? super MutableComponent> tooltip, int indents, CallbackInfo ci) {
        // 4 + indents is what the original uses with the default font
        tooltip.add(Component.literal(" ".repeat(4 + indents)).append(component()));
        ci.cancel();
    }
}
