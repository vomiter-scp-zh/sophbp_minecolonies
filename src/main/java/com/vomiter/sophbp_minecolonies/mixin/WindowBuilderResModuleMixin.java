package com.vomiter.sophbp_minecolonies.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.core.client.gui.modules.building.WindowBuilderResModule;
import com.vomiter.sophbp_minecolonies.util.SophisticatedUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(value = WindowBuilderResModule.class, remap = false)
public class WindowBuilderResModuleMixin {
    @WrapOperation(method = "pullResourcesFromHut", at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;getItemCountInItemHandler(Lnet/neoforged/neoforge/items/IItemHandler;Ljava/util/function/Predicate;)I"))
    private int sophbpMinecolonies$pullResourcesFromHut(
            @Nullable IItemHandler itemHandler,
            @NotNull Predicate<ItemStack> itemStackSelectionPredicate,
            Operation<Integer> original){
        Player player = Minecraft.getInstance().player;
        int[] count = {original.call(itemHandler, itemStackSelectionPredicate)};
        SophisticatedUtil.runOnBackpack(
                player,
                backpackWrapper -> {
                    count[0] += InventoryUtils.getItemCountInItemHandler(
                            backpackWrapper.getInventoryHandler(),
                            itemStackSelectionPredicate
                    );
                    return false;
                }
        );
        return count[0];
    }

}
