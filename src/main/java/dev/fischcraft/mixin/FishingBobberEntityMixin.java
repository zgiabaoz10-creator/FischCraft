package dev.fischcraft.mixin;

import dev.fischcraft.FischCraft;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingBobberEntity.class)
public abstract class FishingBobberEntityMixin {
    @Inject(method = "removeIfInvalid", at = @At("HEAD"), cancellable = true)
    private void fischcraft$keepBobberForCustomRod(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
        if (player.getMainHandStack().isOf(FischCraft.FISCH_ROD)
                || player.getOffHandStack().isOf(FischCraft.FISCH_ROD)) {
            cir.setReturnValue(false);
        }
    }
}
