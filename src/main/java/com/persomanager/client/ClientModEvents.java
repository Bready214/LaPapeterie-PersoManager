package com.persomanager.client;

import com.persomanager.PersoManager;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = PersoManager.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientModEvents {

    private ClientModEvents() {}

    public static final net.minecraft.client.KeyMapping HOOD = new net.minecraft.client.KeyMapping("key.persomanager.hood", org.lwjgl.glfw.GLFW.GLFW_KEY_H, "key.categories.persomanager");
    public static final net.minecraft.client.KeyMapping CAP = new net.minecraft.client.KeyMapping("key.persomanager.cap", org.lwjgl.glfw.GLFW.GLFW_KEY_J, "key.categories.persomanager");

    @SubscribeEvent
    public static void onKeys(net.minecraftforge.client.event.RegisterKeyMappingsEvent e) { e.register(HOOD); e.register(CAP); }

    @SubscribeEvent
    public static void onItemColors(net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e) {
        for (var en : com.persomanager.clothing.Clothes.TINT.entrySet()) {
            int c = en.getValue();
            e.register((s, i) -> i == 1 ? c : -1, com.persomanager.clothing.Clothes.BY_ID.get(en.getKey()).get());
        }
    }

    @SubscribeEvent
    public static void onLayerDefs(EntityRenderersEvent.RegisterLayerDefinitions e) { ClothingLayer.registerDefinitions(e); }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onAddLayers(EntityRenderersEvent.AddLayers e) {
        for (String skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof PlayerRenderer r) {
                r.addLayer(new HeadLayer<>(r));
                r.addLayer(new BustLayer(r));
                r.addLayer(new HairLayer(r));
                r.addLayer(new MouthLayer<>(r));
                r.addLayer(new ClothingLayer<>(r, e.getEntityModels(), "slim".equals(skin)));
            }
        }
        // Toutes les entités au modèle humanoïde (zombies, citoyens MineColonies, PNJ d'autres mods…)
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            if (type == EntityType.PLAYER || type == EntityType.ARMOR_STAND) continue;
            try {
                LivingEntityRenderer r = e.getRenderer((EntityType) type);
                if (r != null && r.getModel() instanceof HumanoidModel) {
                    // poitrine et cheveux : seulement pour les entités qui ont une apparence PersoManager (PNJ CinemaTV…)
                    r.addLayer(new BustLayer(r));
                    r.addLayer(new HairLayer(r));
                    r.addLayer(new ClothingLayer(r, e.getEntityModels(), false));
                }
            } catch (Exception ignored) {
                // pas un rendu d'entité vivante
            }
        }
    }
}
