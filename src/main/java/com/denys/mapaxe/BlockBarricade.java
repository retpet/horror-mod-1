package com.denys.mapaxe;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockBarricade extends Block {
    // 0 = край, 1 = центр (вздовж X), 2 = центр (вздовж Z)
    public static final PropertyInteger TYPE = PropertyInteger.create("type", 0, 2);

    public BlockBarricade() {
        super(Material.WOOD);
        setRegistryName("mapaxe", "barricade");
        setUnlocalizedName("mapaxe.barricade");
        setCreativeTab(CreativeTabs.DECORATIONS);
        setBlockUnbreakable();
        setResistance(6000000.0F);
        setSoundType(SoundType.WOOD);
        setDefaultState(blockState.getBaseState().withProperty(TYPE, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TYPE);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(TYPE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(TYPE, Math.min(meta, 2));
    }

    private static BlockPos[] edges(BlockPos c, int type) {
        EnumFacing side = type == 1 ? EnumFacing.EAST : EnumFacing.SOUTH;
        return new BlockPos[] {
            c.offset(side).up(), c.offset(side).down(),
            c.offset(side.getOpposite()).up(), c.offset(side.getOpposite()).down()
        };
    }

    // ставиш один блок, а з'являється вся X-подібна загорожа
    @Override
    public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        if (world.isRemote) return;
        int type = placer.getHorizontalFacing().getAxis() == EnumFacing.Axis.Z ? 1 : 2;
        BlockPos center = pos.up();
        world.setBlockToAir(pos);
        world.setBlockState(center, getDefaultState().withProperty(TYPE, type), 3);
        for (BlockPos p : edges(center, type)) {
            if (world.getBlockState(p).getBlock().isReplaceable(world, p)) {
                world.setBlockState(p, getDefaultState(), 3);
            }
        }
    }

    @Override
    public void onBlockClicked(World world, BlockPos pos, EntityPlayer player) {
        if (world.isRemote) return;
        int type = world.getBlockState(pos).getValue(TYPE);
        ItemStack stack = player.getHeldItemMainhand();
        if (type == 0 || stack.getItem() != MapAxe.AXE) return;
        if (player.getCooldownTracker().hasCooldown(MapAxe.AXE)) return;

        debris(world, pos);
        for (BlockPos p : edges(pos, type)) {
            if (world.getBlockState(p).getBlock() == this) debris(world, p);
        }
        world.setBlockToAir(pos);
        world.playSound(null, pos, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 2.0F, 0.7F);

        int used = ItemMapAxe.used(stack) + 1;
        if (used >= ItemMapAxe.HITS) {
            used = 0;
            player.getCooldownTracker().setCooldown(MapAxe.AXE, ItemMapAxe.COOLDOWN);
        }
        if (stack.getTagCompound() == null) stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        stack.getTagCompound().setInteger("used", used);
    }

    // прибирає краї, коли зникає центр
    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        int type = state.getValue(TYPE);
        if (type != 0) {
            for (BlockPos p : edges(pos, type)) {
                IBlockState s = world.getBlockState(p);
                if (s.getBlock() == this && s.getValue(TYPE) == 0) world.setBlockToAir(p);
            }
        }
        super.breakBlock(world, pos, state);
    }

    private void debris(World world, BlockPos p) {
        EntityItem item = new EntityItem(world, p.getX() + 0.5, p.getY() + 0.2, p.getZ() + 0.5,
                new ItemStack(Blocks.LOG));
        item.motionX = (world.rand.nextDouble() - 0.5) * 0.25;
        item.motionY = 0.25;
        item.motionZ = (world.rand.nextDouble() - 0.5) * 0.25;
        item.setInfinitePickupDelay();
        item.lifespan = 60;
        world.spawnEntity(item);
    }
}
