package com.example.doors;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TilePanel extends TileEntity implements ITickable {
    boolean powered, byButton;
    private float progress = -1F, previous;

    void setPower(boolean powered, boolean byButton) {
        this.powered = powered;
        this.byButton = byButton;
        markDirty();
    }

    /** 0 закрыто, 1 открыто. */
    float progress(float partial) {
        if (progress < 0F) return world.getBlockState(pos).getValue(BlockPanel.OPEN) ? 1F : 0F;
        return previous + (progress - previous) * partial;
    }

    @Override
    public void update() {
        if (!world.isRemote) return;
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockPanel)) return;
        float target = state.getValue(BlockPanel.OPEN) ? 1F : 0F;
        if (progress < 0F) progress = target;
        previous = progress;
        float speed = ((BlockPanel) state.getBlock()).garage ? 0.025F : 0.1F;
        progress = progress < target ? Math.min(target, progress + speed) : Math.max(target, progress - speed);
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        powered = tag.getBoolean("powered");
        byButton = tag.getBoolean("byButton");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("powered", powered);
        tag.setBoolean("byButton", byButton);
        return tag;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos).grow(10);
    }
}
