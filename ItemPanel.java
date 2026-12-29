package com.example.doors;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class ItemPanel extends ItemBlock {
    private final String title;

    ItemPanel(BlockPanel block, String title) {
        super(block);
        this.title = title;
        setRegistryName(block.getRegistryName());
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return title;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                float hitX, float hitY, float hitZ, IBlockState state) {
        BlockPanel panel = (BlockPanel) getBlock();
        if (panel.garage) return super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, state);

        // дверь занимает два блока
        BlockPos top = pos.up();
        if (!world.getBlockState(top).getBlock().isReplaceable(world, top)) return false;
        EnumFacing facing = state.getValue(BlockPanel.FACING);
        EnumFacing plusX = facing.rotateYCCW();
        boolean flip = panel.isDoor(world, pos.offset(plusX.getOpposite()), facing, false);
        BlockPos right = pos.offset(plusX);
        if (!flip && panel.isDoor(world, right, facing, false)
                && !panel.isDoor(world, right.offset(plusX), facing, true)) {
            // сосед справа одиночный: разворачиваем его петли наружу
            for (BlockPos p : panel.column(world, right)) {
                world.setBlockState(p, world.getBlockState(p).withProperty(BlockPanel.FLIP, true), 2);
            }
        }
        IBlockState placed = state.withProperty(BlockPanel.FLIP, flip);
        world.setBlockState(pos, placed, 2);
        world.setBlockState(top, placed, 2);
        return true;
    }
}
