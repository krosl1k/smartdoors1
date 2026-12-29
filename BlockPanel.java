package com.example.doors;

import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

class BlockPanel extends Block {
    static final PropertyDirection FACING = BlockHorizontal.FACING;
    static final PropertyBool OPEN = PropertyBool.create("open");
    static final PropertyBool FLIP = PropertyBool.create("flip");
    final boolean garage;
    final boolean sliding;

    BlockPanel(String name, boolean garage) {
        super(garage ? Material.IRON : Material.WOOD);
        this.garage = garage;
        this.sliding = name.equals("sliding_door");
        setRegistryName(SmartDoors.MODID, name);
        setUnlocalizedName(SmartDoors.MODID + "." + name);
        setHardness(garage ? 3F : 2F);
        setSoundType(garage ? SoundType.METAL : SoundType.WOOD);
        setCreativeTab(CreativeTabs.REDSTONE);
        if (sliding) {
            setHardness(1F);
            setSoundType(SoundType.GLASS);
        }
        setLightOpacity(0);
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.SOUTH)
                .withProperty(OPEN, false).withProperty(FLIP, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty[] {FACING, OPEN, FLIP});
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta & 3))
                .withProperty(OPEN, (meta & 4) != 0).withProperty(FLIP, (meta & 8) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(OPEN) ? 4 : 0)
                | (state.getValue(FLIP) ? 8 : 0);
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float hitX, float hitY,
                                            float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing());
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TilePanel(); }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return world.getBlockState(pos).getValue(OPEN);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        EnumFacing f = state.getValue(FACING);
        if (garage) return box(f, 0, 1, 0.4375, 0.5625);
        if (sliding) {
            if (!state.getValue(OPEN)) return box(f, 0, 1, 0.4375, 0.5625);
            // от открытой створки остаётся узкий край, чтобы по нему можно было кликнуть
            return state.getValue(FLIP) ? box(f, 0.875, 1, 0.4375, 0.5625) : box(f, 0, 0.125, 0.4375, 0.5625);
        }
        if (!state.getValue(OPEN)) return box(f, 0, 1, 0, 0.1875);
        // открытая дверь стоит вдоль стороны с петлями
        return state.getValue(FLIP) ? box(f, 0.8125, 1, 0, 1) : box(f, 0, 0.1875, 0, 1);
    }

    /** x: вдоль двери, z: от игрока вглубь (0..1); поворачивает под направление блока. */
    private static AxisAlignedBB box(EnumFacing f, double x1, double x2, double z1, double z2) {
        switch (f) {
            case SOUTH: return new AxisAlignedBB(x1, 0, z1, x2, 1, z2);
            case NORTH: return new AxisAlignedBB(1 - x2, 0, 1 - z2, 1 - x1, 1, 1 - z1);
            case WEST: return new AxisAlignedBB(1 - z2, 0, x1, 1 - z1, 1, x2);
            default: return new AxisAlignedBB(z1, 0, 1 - x2, z2, 1, 1 - x1);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        if ((garage || sliding) && state.getValue(OPEN)) return NULL_AABB;
        return getBoundingBox(state, world, pos);
    }

    boolean isDoor(IBlockAccess world, BlockPos pos, EnumFacing facing, boolean flip) {
        IBlockState s = world.getBlockState(pos);
        return s.getBlock() == this && s.getValue(FACING) == facing && s.getValue(FLIP) == flip;
    }

    private boolean same(World world, BlockPos pos, IBlockState state) {
        IBlockState s = world.getBlockState(pos);
        return s.getBlock() == this && s.getValue(FACING) == state.getValue(FACING)
                && (garage || s.getValue(FLIP).booleanValue() == state.getValue(FLIP).booleanValue());
    }

    /** Блоки одной створки по вертикали. */
    List<BlockPos> column(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        BlockPos p = pos;
        while (same(world, p.down(), state)) p = p.down();
        List<BlockPos> result = new ArrayList<>();
        while (same(world, p, state)) {
            result.add(p);
            p = p.up();
        }
        return result;
    }

    /** Всё, что открывается вместе: полотно ворот целиком или обе створки двери. */
    private Set<BlockPos> group(World world, BlockPos start) {
        IBlockState state = world.getBlockState(start);
        Set<BlockPos> found = new LinkedHashSet<>();
        if (!garage) {
            found.addAll(column(world, start));
            EnumFacing plusX = state.getValue(FACING).rotateYCCW();
            boolean flip = state.getValue(FLIP);
            BlockPos partner = start.offset(flip ? plusX.getOpposite() : plusX);
            if (isDoor(world, partner, state.getValue(FACING), !flip)) found.addAll(column(world, partner));
            return found;
        }
        EnumFacing side = state.getValue(FACING).rotateY();
        EnumFacing[] dirs = {EnumFacing.UP, EnumFacing.DOWN, side, side.getOpposite()};
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        found.add(start);
        while (!queue.isEmpty() && found.size() < 128) {
            BlockPos p = queue.poll();
            for (EnumFacing d : dirs) {
                BlockPos n = p.offset(d);
                if (same(world, n, state) && found.add(n)) queue.add(n);
            }
        }
        return found;
    }

    private void setOpen(World world, Set<BlockPos> group, boolean open) {
        boolean changed = false;
        for (BlockPos p : group) {
            IBlockState s = world.getBlockState(p);
            if (s.getValue(OPEN) != open) {
                world.setBlockState(p, s.withProperty(OPEN, open), 2);
                changed = true;
            }
        }
        if (changed) {
            BlockPos first = group.iterator().next();
            world.playSound(null, first, garage ? SoundEvents.BLOCK_PISTON_EXTEND
                    : open ? SoundEvents.BLOCK_WOODEN_DOOR_OPEN : SoundEvents.BLOCK_WOODEN_DOOR_CLOSE,
                    SoundCategory.BLOCKS, 1F, garage ? 0.6F : 1F);
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                    EnumFacing side, float hitX, float hitY, float hitZ) {
        if (garage) return false; // ворота только от рычага или кнопки
        if (!world.isRemote) setOpen(world, group(world, pos), !state.getValue(OPEN));
        return true;
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (world.isRemote) return;
        // одна половина двери сломана: убираем вторую
        if (!garage && !same(world, pos.up(), state) && !same(world, pos.down(), state)) {
            world.setBlockToAir(pos);
            return;
        }
        Set<BlockPos> group = group(world, pos);
        boolean powered = false, was = false, byButton = false;
        for (BlockPos p : group) {
            powered |= world.isBlockPowered(p);
            TileEntity te = world.getTileEntity(p);
            if (te instanceof TilePanel) {
                was |= ((TilePanel) te).powered;
                byButton |= ((TilePanel) te).byButton;
            }
        }
        if (powered == was) return;
        if (powered) byButton = pressedButtonNear(world, group);
        for (BlockPos p : group) {
            TileEntity te = world.getTileEntity(p);
            if (te instanceof TilePanel) ((TilePanel) te).setPower(powered, byButton);
        }
        // кнопка переключает при нажатии, рычаг задаёт положение
        if (byButton) {
            if (powered) setOpen(world, group, !world.getBlockState(pos).getValue(OPEN));
        } else {
            setOpen(world, group, powered);
        }
    }

    private boolean pressedButtonNear(World world, Set<BlockPos> group) {
        for (BlockPos p : group) {
            for (BlockPos n : BlockPos.getAllInBox(p.add(-2, -2, -2), p.add(2, 2, 2))) {
                IBlockState s = world.getBlockState(n);
                if (s.getBlock() instanceof BlockButton && s.getValue(BlockButton.POWERED)) return true;
            }
        }
        return false;
    }
}
