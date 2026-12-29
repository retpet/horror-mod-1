package com.denys.mapaxe;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "mapaxe", name = "Map Axe", version = "1.0")
@Mod.EventBusSubscriber(modid = "mapaxe")
public class MapAxe {
    public static final Block BARRICADE = new BlockBarricade();
    public static final Item AXE = new ItemMapAxe();

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> e) {
        e.getRegistry().register(BARRICADE);
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> e) {
        e.getRegistry().register(AXE);
        e.getRegistry().register(new ItemBlock(BARRICADE).setRegistryName(BARRICADE.getRegistryName()));
    }
}
