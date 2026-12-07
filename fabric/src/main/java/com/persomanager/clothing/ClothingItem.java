package com.persomanager.clothing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Vêtement : se range dans son emplacement Trinkets (inventaire), ou s'enfile par clic droit. */
public class ClothingItem extends dev.emi.trinkets.api.TrinketItem {
    public final ClothingSlot slot;
    public final String id;

    public ClothingItem(ClothingSlot slot, String id, Properties props) {
        super(props);
        this.slot = slot;
        this.id = id;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Vêtement — " + slot.label).withStyle(ChatFormatting.GRAY));
        String brand = Clothes.BRAND.get(id);
        if (brand != null) tip.add(Component.literal("Marque : " + brand).withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Clic droit sur un PNJ pour l'habiller").withStyle(ChatFormatting.DARK_GRAY));
        tip.add(Component.literal("Clic droit pour l'enfiler").withStyle(ChatFormatting.DARK_GRAY));
    }
}
