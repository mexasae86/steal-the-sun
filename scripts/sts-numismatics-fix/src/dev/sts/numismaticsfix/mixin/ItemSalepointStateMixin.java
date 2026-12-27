package dev.sts.numismaticsfix.mixin;

import dev.ithundxr.createnumismatics.content.salepoint.states.ItemSalepointState;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * An item Salepoint asks for the full item tooltip on the server. That fires ItemTooltipEvent, which mods
 * handle as client code (TaCZ reads its client config there and crashes the server). Only the item name is sent now.
 * Applied on dedicated servers only (the "server" list in the mixin config).
 */
@Mixin(value = ItemSalepointState.class, remap = false)
public abstract class ItemSalepointStateMixin {
    @Redirect(method = "createTooltip", remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/item/ItemStack;getTooltipLines(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;)Ljava/util/List;"))
    private List<Component> sts$nameOnly(ItemStack stack, Item.TooltipContext context, Player player, TooltipFlag flag) {
        return List.of(stack.getHoverName());
    }
}
