package dev.fischcraft.mixin;

import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FishingRodItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingBobberEntity.class)
public abstract class FishingBobberEntityMixin {
    @Inject(method = "removeIfInvalid", at = @At("HEAD"), cancellable = true)
    private void fischcraft$keepCustomRodBobber(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
        // Vanilla checks for the exact vanilla fishing-rod item. Accept any FishingRodItem
        // in either hand so every FischCraft rod keeps its bobber alive.
        boolean hasFishingRod =
            player.getMainHandStack().getItem() instanceof FishingRodItem
            || player.getOffHandStack().getItem() instanceof FishingRodItem;

        if (hasFishingRod && player.isAlive() && !player.isRemoved()
                && player.getWorld() == ((FishingBobberEntity)(Object)this).getWorld()) {
            cir.setReturnValue(false);
        }
    }
}
