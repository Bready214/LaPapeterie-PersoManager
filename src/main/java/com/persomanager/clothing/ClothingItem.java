package com.persomanager.clothing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/** Vêtement : se range dans son emplacement Curios (inventaire &gt; onglet Curios), ou s'enfile par clic droit. */
public class ClothingItem extends Item implements ICurioItem {
    public final ClothingSlot slot;
    public final String id;

    public ClothingItem(ClothingSlot slot, String id, Properties props) {
        super(props);
        this.slot = slot;
        this.id = id;
    }

    @Override
    public boolean canEquipFromUse(SlotContext ctx, ItemStack stack) { return !((reversible() || hoodable()) && ctx.entity().isShiftKeyDown()); }

    @NotNull
    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext ctx, ItemStack stack) {
        return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_LEATHER, 1f, 1f);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Vêtement — " + slot.label).withStyle(ChatFormatting.GRAY));
        String brand = Clothes.BRAND.get(id);
        if (brand != null) tip.add(Component.literal("Marque : " + brand).withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Clic droit sur un PNJ pour l'habiller").withStyle(ChatFormatting.DARK_GRAY));
        tip.add(Component.literal("Clic droit pour l'enfiler").withStyle(ChatFormatting.DARK_GRAY));
        if (reversible()) tip.add(Component.literal("Maj + clic droit : visière devant / derrière").withStyle(ChatFormatting.DARK_GRAY));
        if (hoodable()) tip.add(Component.literal("Maj + clic droit : capuche " + (hooded(stack) ? "relevée" : "baissée")).withStyle(ChatFormatting.DARK_GRAY));
    }

    /** Sweats à capuche : Maj + clic droit relève ou baisse la capuche (gardé sur l'objet). */
    public boolean hoodable() { return id.matches("(sweat|veste_tech|veste_adidos|veste_lezard|veste_volta).*"); }

    /** Casquette rangée (touche) : reste dans son emplacement mais n'est plus dessinée. */
    public static boolean stowed(ItemStack stack) {
        return stack.getItem() instanceof ClothingItem && stack.hasTag() && stack.getTag().getBoolean("Rangee");
    }

    /** Touche du joueur : 0 = relever/baisser la capuche du haut porté, 1 = mettre/enlever le couvre-chef porté. */
    public static void toggleWorn(net.minecraft.server.level.ServerPlayer p, int what) {
        ClothingSlot slot = what == 0 ? ClothingSlot.TOP : ClothingSlot.HEAD;
        ItemStack worn = Clothes.worn(p, slot);
        if (!(worn.getItem() instanceof ClothingItem ci)) { p.displayClientMessage(Component.literal(what == 0 ? "Aucun haut porté" : "Aucun couvre-chef porté"), true); return; }
        if (what == 0 && !ci.hoodable()) { p.displayClientMessage(Component.literal("Ce haut n'a pas de capuche"), true); return; }
        ItemStack s = worn.copy();
        String key = what == 0 ? "Capuche" : "Rangee";
        boolean on = !s.getOrCreateTag().getBoolean(key);
        s.getOrCreateTag().putBoolean(key, on);
        Clothes.equip(p, slot, s);
        p.displayClientMessage(Component.literal(what == 0 ? (on ? "Capuche relevée" : "Capuche baissée") : (on ? "Couvre-chef enlevé" : "Couvre-chef remis")), true);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER, net.minecraft.sounds.SoundSource.PLAYERS, 0.6f, 1.1f);
    }

    public static boolean hooded(ItemStack stack) {
        return stack.getItem() instanceof ClothingItem ci && ci.hoodable() && stack.hasTag() && stack.getTag().getBoolean("Capuche");
    }

    /** Casquettes : Maj + clic droit les tourne (visière devant ou derrière) ; l'état est gardé sur l'objet. */
    public boolean reversible() { return id.startsWith("casquette"); }

    public static boolean reversed(ItemStack stack) {
        return stack.getItem() instanceof ClothingItem ci && ci.reversible() && stack.hasTag() && stack.getTag().getBoolean("Envers");
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (reversible() && player.isShiftKeyDown()) {
            stack.getOrCreateTag().putBoolean("Envers", !stack.getOrCreateTag().getBoolean("Envers"));
            if (level.isClientSide) player.displayClientMessage(Component.literal(reversed(stack) ? "Casquette tournée" : "Casquette remise droite"), true);
            player.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 0.6f, 1.3f);
            return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (hoodable() && player.isShiftKeyDown()) {
            stack.getOrCreateTag().putBoolean("Capuche", !stack.getOrCreateTag().getBoolean("Capuche"));
            if (level.isClientSide) player.displayClientMessage(Component.literal(hooded(stack) ? "Capuche relevée" : "Capuche baissée"), true);
            player.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 0.6f, 0.9f);
            return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }
}
