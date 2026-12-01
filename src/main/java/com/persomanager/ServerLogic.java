package com.persomanager;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ServerLogic {
    private ServerLogic() {}

    public static boolean canEdit(CharacterData d) { return !d.created || d.editAllowed; }

    public static void applyFromClient(ServerPlayer p, CharacterData incoming) {
        CharacterData cur = CharacterStore.get(p);
        if (!canEdit(cur)) {
            p.sendSystemMessage(Component.literal("Tu n'as pas l'autorisation de modifier ton personnage. Demande à un admin.").withStyle(ChatFormatting.RED));
            Network.syncAround(p);
            return;
        }
        CharacterData d = incoming.copy();
        d.clamp();
        d.created = true;
        d.editAllowed = false; // l'autorisation est à usage unique
        CharacterStore.save(p, d);
        refresh(p);
        p.sendSystemMessage(Component.literal("Personnage enregistré !").withStyle(ChatFormatting.GREEN));
    }

    /** Recalcule hitbox + nom affiché et diffuse la nouvelle apparence. */
    public static void refresh(ServerPlayer p) {
        p.refreshDimensions();
        p.refreshDisplayName();
        p.refreshTabListName();
        Network.syncAround(p);
    }

    public static void openEditor(ServerPlayer p) {
        CharacterData d = CharacterStore.get(p);
        Network.sendTo(p, new Network.OpenEditor(d, !d.created));
    }
}
