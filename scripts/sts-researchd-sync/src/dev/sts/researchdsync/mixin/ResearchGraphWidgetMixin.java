package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.client.ResearchGraph;
import com.portingdeadmods.researchd.api.research.Research;
import com.portingdeadmods.researchd.client.screens.research.graph.ResearchNode;
import com.portingdeadmods.researchd.client.screens.research.graph.lines.ResearchLine;
import com.portingdeadmods.researchd.client.screens.research.widgets.ResearchGraphWidget;
import com.portingdeadmods.researchd.impl.research.effect.RecipeUnlockEffect;
import dev.sts.researchdsync.TreeLayout;
import dev.sts.researchdsync.client.Unlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Researchd 1.2.5 draws the lines of the research tree straight through other
 * researches. Its last step when a graph is shown is calculateLines(), with
 * the root already in the middle of the screen. Place everything around that
 * root with our own TreeLayout instead. Also remembers which items the research
 * under the mouse unlocks, for its tooltip.
 */
@Mixin(value = ResearchGraphWidget.class, remap = false)
public abstract class ResearchGraphWidgetMixin {
    @Shadow private ResearchGraph graph;
    @Shadow @Final private List<ResearchLine> researchLines;

    @Inject(method = "renderWidget", at = @At("HEAD"), remap = false)
    private void sts$forgetIcons(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Unlocks.hovered = List.of();
    }

    @Inject(method = "renderNodeTooltips", at = @At("TAIL"), remap = false)
    private void sts$findIcons(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!((AbstractWidget) (Object) this).isHovered() || this.graph == null) return;
        for (ResearchNode node : this.graph.nodes().values()) {
            if (!node.isHovered()) continue;
            Research research = node.getInstance().lookup(Minecraft.getInstance().level);
            if (research != null && research.researchEffect() instanceof RecipeUnlockEffect effect) Unlocks.hovered = Unlocks.of(effect);
            break;
        }
    }

    @Inject(method = "calculateLines", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$ownLayout(CallbackInfo ci) {
        ci.cancel();
        this.researchLines.clear();
        if (this.graph == null || this.graph.nodes().isEmpty()) return;

        List<ResearchNode> nodes = new ArrayList<>(this.graph.nodes().values());
        nodes.sort(Comparator.comparing(node -> node.getInstance().getResearch().location()));
        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++)
            for (ResearchNode child : nodes.get(i).getChildren()) {
                int c = nodes.indexOf(child);
                if (c >= 0) edges.add(new int[] {i, c});
            }

        int root = nodes.indexOf(this.graph.rootNode());
        // The root is drawn 1.75 times bigger around the same middle: 8 px more to the sides, 9 px up and down
        TreeLayout.Result layout = TreeLayout.compute(nodes.size(), edges, root, 8, 9);
        int dx = this.graph.rootNode().getX() - layout.x()[root];
        int dy = this.graph.rootNode().getY() - layout.y()[root];
        for (int i = 0; i < nodes.size(); i++) {
            nodes.get(i).setXExt(layout.x()[i] + dx);
            nodes.get(i).setYExt(layout.y()[i] + dy);
        }
        for (TreeLayout.Piece p : layout.pieces()) {
            int end = p.x1() == p.x2() ? 1 : 0; // the game leaves out both end pixels of a vertical line
            this.researchLines.add(ResearchLine.start(p.x1() + dx, p.y1() + dy - end).then(p.x2() + dx, p.y2() + dy + end));
        }
    }
}
