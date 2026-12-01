package com.persomanager.client;

import com.persomanager.CharacterData;
import com.persomanager.CharacterStore;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public final class ClientHandlers {
    private ClientHandlers() {}

    public static void openEditor(CharacterData data, boolean firstTime) {
        Minecraft.getInstance().setScreen(new CharacterScreen(data, firstTime));
    }

    private static final java.lang.reflect.Field CROUCHING =
            net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(net.minecraft.client.player.LocalPlayer.class, "f_108601_");

    /** LocalPlayer.isCrouching() lit son propre drapeau "crouching" (calculé avec la hitbox vanilla) : on le force. */
    public static void forceLocalCrouch(Player p) {
        if (p instanceof net.minecraft.client.player.LocalPlayer lp) {
            try { CROUCHING.setBoolean(lp, true); } catch (IllegalAccessException ignored) {}
        }
    }

    public static void sync(UUID id, CharacterData data) {
        CharacterStore.putClient(id, data);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Player p = mc.level.getPlayerByUUID(id);
        if (p != null) {
            p.refreshDimensions();
            p.refreshDisplayName();
        }
    }
}
