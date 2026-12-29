package com.example.doors;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Collections;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = SmartDoors.MODID)
public class ClientSide {
    static void bindRenderer() {
        ClientRegistry.bindTileEntitySpecialRenderer(TilePanel.class, new PanelRenderer());
    }

    @SubscribeEvent
    public static void models(ModelRegistryEvent event) {
        // блоки рисует PanelRenderer, поэтому файлы моделей им не нужны
        ModelLoader.setCustomStateMapper(SmartDoors.DOOR, block -> Collections.emptyMap());
        ModelLoader.setCustomStateMapper(SmartDoors.GARAGE, block -> Collections.emptyMap());
        ModelLoader.setCustomStateMapper(SmartDoors.SLIDING, block -> Collections.emptyMap());
        // значки в инвентаре берём из игры
        ModelLoader.setCustomModelResourceLocation(SmartDoors.SLIDING_ITEM, 0,
                new ModelResourceLocation("minecraft:glass_pane", "inventory"));
        ModelLoader.setCustomModelResourceLocation(SmartDoors.DOOR_ITEM, 0,
                new ModelResourceLocation("minecraft:spruce_door", "inventory"));
        ModelLoader.setCustomModelResourceLocation(SmartDoors.GARAGE_ITEM, 0,
                new ModelResourceLocation("minecraft:iron_trapdoor", "inventory"));
    }
}
