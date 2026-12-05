package com.persomanager.mixin;

import com.persomanager.client.ClientEvents;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tête redimensionnée : la tête du modèle est cachée (visible = false) et HeadLayer la dessine à la bonne taille.
 * skipDraw ne suffit pas : Smooth Player Animations dessine son propre maillage et ne regarde que visible.
 */
@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {
    @Inject(method = "setModelProperties", at = @At("TAIL"))
    private void persomanager$hideHead(AbstractClientPlayer p, CallbackInfo ci) {
        ClientEvents.hideScaledHead(((PlayerRenderer) (Object) this).getModel());
    }
}
