package com.example.doors;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = SmartDoors.MODID, name = "Smart Doors", version = "1.1", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = SmartDoors.MODID)
public class SmartDoors {
    public static final String MODID = "smartdoors";

    static final BlockPanel DOOR = new BlockPanel("door", false);
    static final BlockPanel GARAGE = new BlockPanel("garage", true);
    static final BlockPanel SLIDING = new BlockPanel("sliding_door", false);
    static final Item DOOR_ITEM = new ItemPanel(DOOR, "\u0414\u0432\u043e\u0439\u043d\u0430\u044f \u0434\u0432\u0435\u0440\u044c");
    static final Item GARAGE_ITEM = new ItemPanel(GARAGE, "\u0413\u0430\u0440\u0430\u0436\u043d\u044b\u0435 \u0432\u043e\u0440\u043e\u0442\u0430");

    static final Item SLIDING_ITEM = new ItemPanel(SLIDING,
            "\u0420\u0430\u0437\u0434\u0432\u0438\u0436\u043d\u0430\u044f \u0434\u0432\u0435\u0440\u044c");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(TilePanel.class, new ResourceLocation(MODID, "panel"));
        if (event.getSide().isClient()) ClientSide.bindRenderer();
    }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(DOOR, GARAGE, SLIDING);
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(DOOR_ITEM, GARAGE_ITEM, SLIDING_ITEM);
    }

    @SubscribeEvent
    public static void recipes(RegistryEvent.Register<IRecipe> event) {
        ResourceLocation group = new ResourceLocation(MODID, "panels");
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID, "door"), group,
                new ItemStack(DOOR_ITEM, 2), "PP", "PI", "PP", 'P', Blocks.PLANKS, 'I', Items.IRON_INGOT);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID, "garage"), group,
                new ItemStack(GARAGE_ITEM, 8), "III", "IRI", "III", 'I', Items.IRON_INGOT, 'R', Items.REDSTONE);
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID, "sliding_door"), group,
                new ItemStack(SLIDING_ITEM, 2), "GG", "GI", "GG", 'G', Blocks.GLASS, 'I', Items.IRON_INGOT);
    }
}
