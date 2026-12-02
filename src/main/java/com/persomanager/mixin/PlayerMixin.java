package com.persomanager.mixin;

import com.persomanager.PlayerSize;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hitbox à la taille du personnage pour TOUTES les vérifications de posture (vanilla les fait avec la
 * hitbox d'un joueur à 100 %), et plus jamais de passage automatique en position « crawl ».
 */
@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {
    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void persomanager$scaleDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        cir.setReturnValue(PlayerSize.scale((Player) (Object) this, pose, cir.getReturnValue()));
    }

    @Inject(method = "updatePlayerPose", at = @At("TAIL"))
    private void persomanager$noAutoCrawl(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        // SWIMMING sans nager = crawl forcé par un plafond bas : on reste debout ou accroupi
        if (getPose() == Pose.SWIMMING && !isSwimming() && !isSpectator() && !isPassenger()) {
            boolean sneaking = isShiftKeyDown() && !self.getAbilities().flying;
            setPose(!sneaking && canEnterPose(Pose.STANDING) ? Pose.STANDING : Pose.CROUCHING);
        }
    }
}
