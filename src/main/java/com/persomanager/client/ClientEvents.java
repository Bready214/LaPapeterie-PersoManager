package com.persomanager.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.persomanager.CharacterData;
import com.persomanager.CharacterStore;
import com.persomanager.PersoManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

@Mod.EventBusSubscriber(modid = PersoManager.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {
    private static boolean rendering;

    private ClientEvents() {}

    /** On annule le rendu vanilla et on le refait avec échelle + teinte appliquées. */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre e) {
        if (rendering || !(e.getEntity() instanceof AbstractClientPlayer p)) return;
        CharacterData d = CharacterStore.get(p);
        if (d == null || !d.hasVisualChanges()) return;

        e.setCanceled(true);
        // Morphologie : femme = bras fins (modèle "slim"), homme/autre = modèle large
        boolean slim = d.female();
        PlayerRenderer renderer = e.getRenderer();
        var skins = Minecraft.getInstance().getEntityRenderDispatcher().getSkinMap();
        if (skins.get(slim ? "slim" : "default") instanceof PlayerRenderer r) renderer = r;
        PoseStack ps = e.getPoseStack();
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();

        MultiBufferSource buffers = e.getMultiBufferSource();
        ResourceLocation skin = p.getSkinTextureLocation();
        ResourceLocation tinted = SkinTinter.get(p.getUUID(), skin, d, slim);
        if (tinted != null) {
            buffers = new TintedBuffers(buffers, Map.of(
                    model.renderType(skin), model.renderType(tinted),
                    RenderType.itemEntityTranslucentCull(skin), RenderType.itemEntityTranslucentCull(tinted)));
        }

        ps.pushPose();
        ps.scale(d.width, d.height, d.width);
        scaleHead(model, d.head);
        rendering = true;
        try {
            float yaw = Mth.lerp(e.getPartialTick(), p.yRotO, p.getYRot());
            renderer.render(p, yaw, e.getPartialTick(), ps, buffers, e.getPackedLight());
        } finally {
            rendering = false;
            scaleHead(model, 1f);
            ps.popPose();
        }
    }

    private static void scaleHead(PlayerModel<?> m, float s) {
        for (ModelPart part : new ModelPart[]{m.head, m.hat}) {
            part.xScale = s; part.yScale = s; part.zScale = s;
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) { CharacterStore.clearClient(); SkinTinter.clear(); }
}
