package com.persomanager;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

/** Apparence d'un personnage + droits de modification. */
public class CharacterData {
    public static final float MIN_HEIGHT = 0.7f, MAX_HEIGHT = 1.3f;
    public static final float MIN_WIDTH = 0.8f, MAX_WIDTH = 1.25f;
    public static final float MIN_HEAD = 0.8f, MAX_HEAD = 1.3f;

    public boolean created = false;
    public boolean editAllowed = false;
    public float height = 1f;
    public float width = 1f;
    public float head = 1f;
    public int skinColor = 0xFFFFFF;
    public String firstName = "";
    public String lastName = "";
    /** État civil (rempli à la création, sert à la carte d'identité MinePhone). */
    public String birth = "", place = "", sex = "";
    /** Mot de passe de la boîte mail : seulement transmis à la création, jamais enregistré. */
    public String mailPass = "";

    public CharacterData copy() {
        CharacterData d = new CharacterData();
        d.created = created; d.editAllowed = editAllowed;
        d.height = height; d.width = width; d.head = head;
        d.skinColor = skinColor; d.firstName = firstName; d.lastName = lastName;
        d.birth = birth; d.place = place; d.sex = sex; d.mailPass = mailPass;
        return d;
    }

    public void clamp() {
        height = Mth.clamp(height, MIN_HEIGHT, MAX_HEIGHT);
        width = Mth.clamp(width, MIN_WIDTH, MAX_WIDTH);
        head = Mth.clamp(head, MIN_HEAD, MAX_HEAD);
        skinColor &= 0xFFFFFF;
        firstName = cleanName(firstName);
        lastName = cleanName(lastName);
        place = cleanName(place);
        if (!birth.matches("\\d{2}/\\d{2}/\\d{4}")) birth = "";
        if (!sex.equals("M") && !sex.equals("F") && !sex.equals("X")) sex = "";
        if (mailPass.length() > 30) mailPass = mailPass.substring(0, 30);
    }

    private static String cleanName(String s) {
        if (s == null) return "";
        s = s.replaceAll("[^\\p{L}\\p{N} '\\-]", "").trim();
        return s.length() > 16 ? s.substring(0, 16) : s;
    }

    public boolean hasVisualChanges() {
        return height != 1f || width != 1f || head != 1f || skinColor != 0xFFFFFF;
    }

    public String rpName() {
        return (firstName + " " + lastName).trim();
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putBoolean("created", created);
        t.putBoolean("editAllowed", editAllowed);
        t.putFloat("height", height);
        t.putFloat("width", width);
        t.putFloat("head", head);
        t.putInt("skinColor", skinColor);
        t.putString("firstName", firstName);
        t.putString("lastName", lastName);
        t.putString("birth", birth);
        t.putString("place", place);
        t.putString("sex", sex);
        if (!mailPass.isEmpty()) t.putString("mailPass", mailPass);
        return t;
    }

    public static CharacterData load(CompoundTag t) {
        CharacterData d = new CharacterData();
        if (t == null || t.isEmpty()) return d;
        d.created = t.getBoolean("created");
        d.editAllowed = t.getBoolean("editAllowed");
        d.height = t.contains("height") ? t.getFloat("height") : 1f;
        d.width = t.contains("width") ? t.getFloat("width") : 1f;
        d.head = t.contains("head") ? t.getFloat("head") : 1f;
        d.skinColor = t.contains("skinColor") ? t.getInt("skinColor") : 0xFFFFFF;
        d.firstName = t.getString("firstName");
        d.lastName = t.getString("lastName");
        d.birth = t.getString("birth");
        d.place = t.getString("place");
        d.sex = t.getString("sex");
        d.mailPass = t.getString("mailPass");
        d.clamp();
        return d;
    }

    public void write(FriendlyByteBuf b) { b.writeNbt(save()); }
    public static CharacterData read(FriendlyByteBuf b) { return load(b.readNbt()); }
}
