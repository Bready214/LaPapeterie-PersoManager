package com.persomanager.client;

import com.persomanager.CharacterData;
import com.persomanager.api.PersoApi;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Côté client de {@link PersoApi} : la texture générée d'un PNJ (null = garder la sienne). */
public final class PersoClientApi {
    private PersoClientApi() {}

    /**
     * Ouvre l'éditeur de personnage sur un PNJ (prénom/nom, sexe, morphologie, visage, peau, tenue ; sans état civil ni mail).
     * {@code onSave} reçoit l'apparence au format {@link CharacterData} ; au mod appelant de l'envoyer à son serveur.
     */
    public static void openEditor(LivingEntity e, java.util.function.Consumer<net.minecraft.nbt.CompoundTag> onSave) {
        CharacterData d = PersoApi.lookOf(e);
        if (d == null) { d = new CharacterData(); d.created = true; d.sex = "F"; }
        net.minecraft.client.Minecraft.getInstance().setScreen(new CharacterScreen(d, e, onSave));
    }

    public static ResourceLocation skin(LivingEntity e, boolean slim) {
        CharacterData d = PersoApi.lookOf(e);
        if (d == null) return null;
        return SkinTinter.get(e.getUUID(), DefaultPlayerSkin.getDefaultSkin(), d, slim);
    }
}
