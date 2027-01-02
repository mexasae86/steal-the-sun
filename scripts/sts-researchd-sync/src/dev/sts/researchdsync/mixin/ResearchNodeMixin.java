package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.client.screens.research.graph.ResearchNode;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Our lines reach the boxes by themselves, so the short stubs Researchd draws on every box are left out. */
@Mixin(value = ResearchNode.class, remap = false)
public abstract class ResearchNodeMixin {
    @Inject(method = "renderWidget",
            at = @At(value = "INVOKE", target = "Lcom/portingdeadmods/researchd/client/screens/research/graph/ResearchNode;refreshHeads()V"),
            cancellable = true, remap = false)
    private void sts$noStubs(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ci.cancel();
    }
}
