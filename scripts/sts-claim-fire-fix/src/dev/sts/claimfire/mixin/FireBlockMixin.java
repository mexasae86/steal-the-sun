package dev.sts.claimfire.mixin;

import dev.ftb.mods.ftbchunks.util.FireSpreadHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FTB Chunks' fire_spread_protection only covers fire that jumps through the air. Fire also burns the block it touches,
 * and that way it still crossed claim borders. NeoForge passes the face that looks at the fire, so the fire is at pos + face.
 */
@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
    @Inject(method = "checkBurnOut", at = @At("HEAD"), cancellable = true)
    private void sts$stopAtClaimBorder(Level level, BlockPos pos, int chance, RandomSource random, int age, Direction face, CallbackInfo ci) {
        if (FireSpreadHelper.shouldPreventFireSpread(level, pos.relative(face), pos)) {
            ci.cancel();
        }
    }
}
