package com.vomiter.sophbp_minecolonies.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.core.network.messages.server.colony.building.TransferItemsRequestMessage;
import com.vomiter.sophbp_minecolonies.BPTransferToBuilding;
import com.vomiter.sophbp_minecolonies.util.SophisticatedUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(TransferItemsRequestMessage.class)
public class TransferItemsRequestMessageMixin {
    @Shadow
    @Final
    private ItemStack itemStack;

    @Shadow
    @Final
    private int quantity;

    @Shadow
    @Final
    private boolean attemptResolve;

    @WrapOperation(method = "onExecute", at = @At(value = "INVOKE", target = "Lcom/minecolonies/api/util/InventoryUtils;getItemCountInItemHandler(Lnet/neoforged/neoforge/items/IItemHandler;Ljava/util/function/Predicate;)I"))
    private int sophbpMinecolonies$countItem(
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


    @Inject(method = "onExecute", at = @At("TAIL"))
    private void sophbpMinecolonies$onExecute(
            IPayloadContext ctxIn,
            ServerPlayer player,
            IColony colony,
            IBuilding building,
            CallbackInfo ci,
            @Local(name = "toMove") int toMove,
            @Local(name = "leftOver") int leftOver
    ){
        int quantityForBackpack = quantity - toMove + leftOver;
        if (quantityForBackpack <= 0) return;
        var transfer = new BPTransferToBuilding(
                itemStack,
                quantity - toMove + leftOver,
                attemptResolve,
                building.getID(),
                player.level().dimension(),
                colony.getID()
        );
        if (ctxIn.player() instanceof ServerPlayer serverPlayer){
            transfer.handle(serverPlayer);
        }
    }
}
