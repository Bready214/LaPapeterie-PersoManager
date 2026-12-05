package com.persomanager.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.persomanager.CharacterData;
import com.persomanager.CharacterStore;
import com.persomanager.PersoManager;
import com.persomanager.clothing.ClothingItem;
import com.persomanager.clothing.ClothingSlot;
import com.persomanager.clothing.Clothes;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.EntityRenderersEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dessine les vêtements portés comme une armure, sur les joueurs et sur toute entité au modèle humanoïde
 * (citoyens MineColonies, zombies…) : un modèle de joueur légèrement gonflé par emplacement, texturé au format skin 64x64
 * (textures/clothing/&lt;id&gt;.png, variante _slim pour les hauts sur bras fins), plus des volumes en relief
 * (visière, bord de chapeau, capuche, semelles…) et la poitrine pour les personnages féminins.
 */
public class ClothingLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    /** Gonflement par emplacement (HEAD, TOP, LEGS, FEET) : au-dessus de la couche "veste" du skin (0,25), sous l'armure (≥0,5). */
    private static final float[] INFLATE = {0.62f, 0.36f, 0.28f, 0.32f};
    private static final ResourceLocation FABRIC = new ResourceLocation(PersoManager.MODID, "textures/clothing/_fabric.png");

    private static ModelLayerLocation loc(ClothingSlot slot, boolean slim) {
        return new ModelLayerLocation(new ResourceLocation(PersoManager.MODID, "clothing_" + slot.name().toLowerCase() + (slim ? "_slim" : "")), "main");
    }

    public static void registerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions e) {
        for (ClothingSlot slot : ClothingSlot.values())
            for (boolean slim : new boolean[]{false, true}) {
                float f = INFLATE[slot.ordinal()];
                e.registerLayerDefinition(loc(slot, slim), () -> LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(f), slim), 64, 64));
            }
    }

    // ------------------------------------------------------------------ Volumes en relief

    private static final Map<String, List<ModelPart[]>> EXTRA_PARTS = new HashMap<>();

    /** Pour chaque volume : [support qui suit la partie du corps, boîte]. Construit une fois par vêtement. */
    private static List<ModelPart[]> extras(String id) {
        return EXTRA_PARTS.computeIfAbsent(id, k -> {
            List<ModelPart[]> out = new ArrayList<>();
            for (Clothes.Extra x : Clothes.EXTRAS.getOrDefault(k, List.of())) {
                MeshDefinition mesh = new MeshDefinition();
                float[] b = x.box();
                mesh.getRoot().addOrReplaceChild("x", CubeListBuilder.create().texOffs(0, 0).addBox(b[0], b[1], b[2], b[3], b[4], b[5]),
                        PartPose.rotation((float) Math.toRadians(x.rot()[0]), (float) Math.toRadians(x.rot()[1]), (float) Math.toRadians(x.rot()[2])));
                out.add(new ModelPart[]{LayerDefinition.create(mesh, 64, 64).bakeRoot()});
            }
            return out;
        });
    }

    private static ModelPart partOf(HumanoidModel<?> m, String name) {
        return switch (name) {
            case "head" -> m.head;
            case "right_arm" -> m.rightArm;
            case "left_arm" -> m.leftArm;
            case "right_leg" -> m.rightLeg;
            case "left_leg" -> m.leftLeg;
            default -> m.body;
        };
    }

    // ------------------------------------------------------------------ Couche

    private final PlayerModel<T>[] models;
    private final boolean slim;

    @SuppressWarnings("unchecked")
    public ClothingLayer(RenderLayerParent<T, M> parent, net.minecraft.client.model.geom.EntityModelSet set, boolean slim) {
        super(parent);
        this.slim = slim;
        models = new PlayerModel[ClothingSlot.values().length];
        for (ClothingSlot slot : ClothingSlot.values())
            models[slot.ordinal()] = new PlayerModel<>(set.bakeLayer(loc(slot, slim)), slim);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buffers, int light, T entity, float limbSwing,
                       float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
        if (entity.isInvisible()) return;
        // Dans l'éditeur, l'aperçu montre la tenue en cours de choix ; sinon, ce qui est dans les emplacements Curios.
        CharacterData preview = entity.getUUID().equals(CharacterStore.previewOwner) ? CharacterStore.preview : null;
        if (preview != null && preview.created) preview = null; // en modification, on montre les vrais vêtements
        CharacterData pd = CharacterStore.of(entity);
        boolean female = pd != null && pd.female();
        M parent = getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0f);
        for (ClothingSlot slot : ClothingSlot.values()) {
            String id = wornId(entity, pd, slot);
            if (id == null || id.isEmpty()) continue;
            HumanoidModel<T> rig = SpaCompat.clothing(parent, slot, INFLATE[slot.ordinal()]);
            HumanoidModel<T> m = rig != null ? rig : models[slot.ordinal()];
            parent.copyPropertiesTo(m); // Smooth Player Animations : plie aussi le modèle du vêtement
            copyScale(parent.head, m.head);
            m.setAllVisible(false);
            switch (slot) {
                case HEAD -> m.head.visible = true;
                case TOP -> { m.body.visible = true; m.leftArm.visible = true; m.rightArm.visible = true; }
                case LEGS, FEET -> { m.leftLeg.visible = true; m.rightLeg.visible = true; }
            }
            String file = slot == ClothingSlot.TOP && slim && rig == null ? id + "_slim" : id; // le maillage plié de SPA est à bras larges
            ResourceLocation tex = new ResourceLocation(PersoManager.MODID, "textures/clothing/" + file + ".png");
            VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(tex));
            m.renderToBuffer(ps, vc, light, overlay, 1f, 1f, 1f, 1f);
            if (slot == ClothingSlot.TOP && female && pd.bust > 0.1f) { // collée à la poitrine (petite marge) : le haut et son logo suivent le relief
                Bust.render(parent.body, pd.bust, 0.14f, ps, vc, light, overlay);
            }

            // Volumes en relief, teintés sur une texture de tissu neutre
            List<Clothes.Extra> defs = Clothes.EXTRAS.getOrDefault(id, List.of());
            List<ModelPart[]> parts = extras(id);
            if (defs.isEmpty()) continue;
            VertexConsumer fv = buffers.getBuffer(RenderType.entityCutoutNoCull(FABRIC));
            for (int i = 0; i < defs.size(); i++) {
                Clothes.Extra x = defs.get(i);
                ModelPart holder = parts.get(i)[0];
                ModelPart src = partOf(parent, x.part());
                // repère du membre appliqué à part, pose neutre : Smooth Player Animations prendrait sinon le volume pour une armure
                ps.pushPose();
                src.translateAndRotate(ps);
                holder.resetPose();
                int c = x.color();
                holder.render(ps, fv, light, overlay, ((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, 1f);
                ps.popPose();
            }
        }
    }

    /**
     * Vêtement porté sur un emplacement : tenue en cours de choix dans l'éditeur (création), sinon l'objet Curios,
     * sinon (PNJ d'autres mods) la tenue enregistrée dans son apparence.
     */
    static String wornId(LivingEntity e, CharacterData pd, ClothingSlot slot) {
        CharacterData preview = e.getUUID().equals(CharacterStore.previewOwner) ? CharacterStore.preview : null;
        if (preview != null && !preview.created) return preview.worn[slot.ordinal()];
        if (Clothes.worn(e, slot).getItem() instanceof ClothingItem ci) return ci.id;
        if (!(e instanceof Player) && pd != null) return pd.worn[slot.ordinal()];
        return "";
    }

    private static final Map<Boolean, PlayerModel<LivingEntity>> ARM_MODELS = new HashMap<>();

    /** Vue à la 1re personne : la manche du haut porté, posée sur le bras déjà dessiné (manche longue jusqu'au poignet, courte en haut). */
    static void renderArm(PoseStack ps, MultiBufferSource buffers, int light, LivingEntity p, CharacterData d, boolean slim, ModelPart skinArm, boolean right) {
        String id = wornId(p, d, ClothingSlot.TOP);
        if (id == null || id.isEmpty()) return;
        PlayerModel<LivingEntity> m = ARM_MODELS.computeIfAbsent(slim, s -> new PlayerModel<>(net.minecraft.client.Minecraft.getInstance().getEntityModels().bakeLayer(loc(ClothingSlot.TOP, s)), s));
        ModelPart a = right ? m.rightArm : m.leftArm;
        a.copyFrom(skinArm);
        a.visible = true;
        ResourceLocation tex = new ResourceLocation(PersoManager.MODID, "textures/clothing/" + (slim ? id + "_slim" : id) + ".png");
        a.render(ps, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
    }

    private static void copyScale(ModelPart from, ModelPart to) {
        to.xScale = from.xScale; to.yScale = from.yScale; to.zScale = from.zScale;
    }
}
