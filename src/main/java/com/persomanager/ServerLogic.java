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
        boolean first = !cur.created;
        String pass = d.mailPass;
        d.mailPass = "";
        if (!first) {
            // l'état civil ne change pas après la création
            d.birth = cur.birth;
            d.place = cur.place;
            d.sex = cur.sex;
        }
        d.created = true;
        d.editAllowed = false; // l'autorisation est à usage unique
        CharacterStore.save(p, d);
        refresh(p);
        p.sendSystemMessage(Component.literal("Personnage enregistré !").withStyle(ChatFormatting.GREEN));
        if (first) createPapers(p, d, pass);
    }

    /** Avec MinePhone : boîte mail particulière + carte d'identité (Info.gouv / ANTS + carte physique). */
    private static void createPapers(ServerPlayer p, CharacterData d, String pass) {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("minephone") || d.firstName.isEmpty() || d.lastName.isEmpty()) return;
        try {
            Class<?> api = Class.forName("com.minephone.api.Identity");
            int cm = Math.round(180 * d.height);
            Object email = api.getMethod("createCharacter", ServerPlayer.class, String.class, String.class, String.class, String.class,
                    String.class, int.class, String.class).invoke(null, p, d.firstName, d.lastName,
                    d.birth.isEmpty() ? "01/01/2000" : d.birth, d.place.isEmpty() ? "Inconnu" : d.place,
                    d.sex.isEmpty() ? "X" : d.sex, cm, pass);
            p.sendSystemMessage(Component.literal("Carte d'identité créée et remise.").withStyle(ChatFormatting.AQUA));
            if (email != null && !email.toString().isEmpty())
                p.sendSystemMessage(Component.literal("Ta boîte mail : " + email).withStyle(ChatFormatting.AQUA));
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("Création des papiers MinePhone impossible : {}", e.toString());
        }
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
