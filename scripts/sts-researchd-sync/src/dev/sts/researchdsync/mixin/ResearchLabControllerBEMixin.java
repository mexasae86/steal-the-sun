package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.api.research.packs.ResearchPack;
import com.portingdeadmods.researchd.content.blockentities.ResearchLabControllerBE;
import com.portingdeadmods.researchd.data.saved.TeamSavedData;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The lab takes a pack out of its slot when it starts burning it. Researchd 1.2.5 only looks at that burning pack
 * while the slot still holds another one, so the last pack never burned: ten packs gave nine packs of progress.
 * A pack that is still burning now counts on its own. Missing packs fall through to the original slot check.
 */
@Mixin(value = ResearchLabControllerBE.class, remap = false)
public abstract class ResearchLabControllerBEMixin {
    @Shadow
    public Map<ResourceKey<ResearchPack>, Float> researchPackUsage;

    @Shadow
    public abstract boolean containsNecessaryPacks(List<ResourceKey<ResearchPack>> packs);

    @Inject(method = "containsNecessaryPacks", at = @At("HEAD"), cancellable = true, remap = false)
    private void sts$countBurningPacks(List<ResourceKey<ResearchPack>> packs, CallbackInfoReturnable<Boolean> cir) {
        List<ResourceKey<ResearchPack>> missing = packs.stream()
                .filter(pack -> this.researchPackUsage.getOrDefault(pack, 0.0f) <= 0.0f)
                .toList();
        if (missing.isEmpty()) {
            cir.setReturnValue(true);
        } else if (missing.size() < packs.size()) {
            cir.setReturnValue(this.containsNecessaryPacks(missing));
        }
    }

    /**
     * Researchd marks neither the lab's chunk nor the team data as changed while the lab burns packs, so the game may
     * skip saving either one. After a restart the burned packs were back in the lab, or the progress was gone. Mark
     * both every tick the lab burns, so that they are always saved together.
     */
    @Inject(method = "decreaseNecessaryPackCount", at = @At("RETURN"), remap = false)
    private void sts$saveBurning(List<ResourceKey<ResearchPack>> packs, CallbackInfo ci) {
        BlockEntity lab = (BlockEntity) (Object) this;
        if (lab.getLevel() instanceof ServerLevel level) {
            level.blockEntityChanged(lab.getBlockPos());
            TeamSavedData.getData(level).setChanged();
        }
    }
}
