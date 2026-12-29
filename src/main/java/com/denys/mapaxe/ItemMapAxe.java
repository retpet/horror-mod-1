package com.denys.mapaxe;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;

public class ItemMapAxe extends Item {
    public static final int HITS = 4;
    public static final int COOLDOWN = 600; // 20 = 1 секунда

    public ItemMapAxe() {
        setRegistryName("mapaxe", "axe");
        setUnlocalizedName("mapaxe.axe");
        setCreativeTab(CreativeTabs.TOOLS);
        setMaxStackSize(1);
        setFull3D();
    }

    public static int used(ItemStack stack) {
        return stack.hasTagCompound() ? stack.getTagCompound().getInteger("used") : 0;
    }

    // дозволяє бити загорожу в режимі пригод
    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isRemote) return;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        if (!stack.getTagCompound().hasKey("CanDestroy")) {
            NBTTagList list = new NBTTagList();
            list.appendTag(new NBTTagString("mapaxe:barricade"));
            stack.getTagCompound().setTag("CanDestroy", list);
        }
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return used(stack) > 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return used(stack) / (double) HITS;
    }
}
