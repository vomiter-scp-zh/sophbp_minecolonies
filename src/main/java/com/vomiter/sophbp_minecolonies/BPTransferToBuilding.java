package com.vomiter.sophbp_minecolonies;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.api.util.Log;
import com.vomiter.sophbp_minecolonies.util.SophisticatedUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BPTransferToBuilding{
    private final ItemStack itemStack;
    private final int quantity;
    private final boolean attemptResolve;
    private final BlockPos buildingId;
    private final ResourceKey<Level> dimensionId;
    private final int colonyId;


    public BPTransferToBuilding(ItemStack itemStack, int quantity, boolean attemptResolve, BlockPos buildingId, ResourceKey<Level> dimensionId, int colonyId) {
        this.itemStack = itemStack;
        this.quantity = quantity;
        this.attemptResolve = attemptResolve;
        this.buildingId = buildingId;
        this.dimensionId = dimensionId;
        this.colonyId = colonyId;
    }

    public void handle(ServerPlayer player) {
        IColony colony = IColonyManager.getInstance().getColonyByDimension(this.colonyId, this.dimensionId);
        if (colony == null) return;
        IBuilding building = colony.getServerBuildingManager().getBuilding(this.buildingId);
        if (building == null) return;
        if (this.quantity <= 0) {
            Log.getLogger().warn("BPTransferToBuildingRequest quantity below 0");
        } else {
            int[] remained = {this.quantity};
            boolean isCreative = player.isCreative();
            boolean[] success = {false};
            if (isCreative) {
                return;
            } else {
                SophisticatedUtil.runOnBackpack(
                        player,
                        (wrapper) -> {
                            int leftOver = InventoryUtils.transferItemStackFromItemHandlerToBuilding(wrapper.getInventoryHandler(), building, this.itemStack, remained[0]);
                            if (remained[0] > leftOver) success[0] = true;
                            remained[0] = leftOver;
                            return remained[0] <= 0;
                        }
                );
            }

            if (success[0]) {
                building.getTileEntity().setChanged();
                if (this.attemptResolve) {
                    building.overruleNextOpenRequestWithStack(this.itemStack);
                }
            }

        }

    }
}
