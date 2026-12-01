package com.persomanager;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(PersoManager.MODID)
public class PersoManager {
    public static final String MODID = "persomanager";

    public PersoManager() {
        Network.register();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) { PersoCommand.register(e.getDispatcher()); }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ServerLogic.refresh(p);
        if (!CharacterStore.get(p).created) ServerLogic.openEditor(p);
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) ServerLogic.refresh(p);
    }

    @SubscribeEvent
    public void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) ServerLogic.refresh(p);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer target && e.getEntity() instanceof ServerPlayer viewer)
            Network.sendTo(viewer, new Network.SyncCharacter(target.getUUID(), CharacterStore.get(target)));
    }

    /** Hitbox + hauteur des yeux proportionnelles à la taille du personnage (client et serveur). */
    @SubscribeEvent
    public void onSize(EntityEvent.Size e) {
        if (!(e.getEntity() instanceof Player p)) return;
        CharacterData d;
        try { d = CharacterStore.get(p); } catch (Exception ex) { return; } // joueur pas encore construit
        if (d == null || (d.height == 1f && d.width == 1f)) return;
        float eye = e.getNewEyeHeight();
        EntityDimensions dims = e.getNewSize().scale(d.width, d.height);
        float eyeScale = d.height;
        if (e.getPose() == Pose.CROUCHING && canSneakUnder(d) && dims.height > SNEAK_HEIGHT) {
            eyeScale *= SNEAK_HEIGHT / dims.height;
            dims = EntityDimensions.scalable(dims.width, SNEAK_HEIGHT);
        }
        e.setNewSize(dims, false);
        e.setNewEyeHeight(eye * eyeScale);
    }

    /** Hauteur accroupie des petits personnages : passe sous un bloc. */
    private static final float SNEAK_HEIGHT = 0.95f;

    /** Personnages de 85 % (≈1,53 m) ou moins. */
    private static boolean canSneakUnder(CharacterData d) { return d.height <= 0.85f; }

    /** Vanilla force le "crawl" sous un bloc ; un petit perso accroupi qui tient dans l'espace reste accroupi. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Player p = e.player;
        if (p.getPose() != Pose.SWIMMING || p.isSwimming() || p.isInWater() || p.isFallFlying() || p.isSleeping()) return;
        CharacterData d = CharacterStore.get(p);
        if (d == null || !canSneakUnder(d)) return;
        float w = EntityDimensions.scalable(0.6f, 1f).scale(d.width).width;
        AABB box = AABB.ofSize(p.position().add(0, SNEAK_HEIGHT / 2, 0), w, SNEAK_HEIGHT, w).deflate(1.0E-7);
        if (!p.level().noCollision(p, box)) return;
        p.setPose(Pose.CROUCHING);
        if (p.level().isClientSide)
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.persomanager.client.ClientHandlers.forceLocalCrouch(p));
    }

    /** Nom RP (prénom nom) affiché au-dessus de la tête et dans le chat. */
    @SubscribeEvent
    public void onNameFormat(PlayerEvent.NameFormat e) {
        CharacterData d = CharacterStore.get(e.getEntity());
        if (d != null && !d.rpName().isEmpty()) e.setDisplayname(Component.literal(d.rpName()));
    }

    @SubscribeEvent
    public void onTabName(PlayerEvent.TabListNameFormat e) {
        CharacterData d = CharacterStore.get(e.getEntity());
        if (d != null && !d.rpName().isEmpty())
            e.setDisplayName(Component.literal(d.rpName() + " (" + e.getEntity().getGameProfile().getName() + ")"));
    }
}
