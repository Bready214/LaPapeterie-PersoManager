package com.persomanager.clothing;

/** Emplacements de vêtements (= emplacements Curios du même nom), dans l'ordre du tableau CharacterData.worn. */
public enum ClothingSlot {
    HEAD("Tête", "clothing_head"), TOP("Haut", "clothing_top"), LEGS("Bas", "clothing_legs"), FEET("Chaussures", "clothing_feet");

    public final String label;
    public final String curiosId;

    ClothingSlot(String label, String curiosId) {
        this.label = label;
        this.curiosId = curiosId;
    }
}
