package org.lullaby.cherubmod.mixin;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import org.lullaby.cherubmod.event.WheelOfFortuneAbilityEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInteractionManager.class)
public abstract class PlayerInteractionManagerMixin {

    @Shadow
    public ServerPlayerEntity player;

    @Inject(
            method = "destroyBlock(Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At("HEAD")
    )
    private void cherubmod_enterWheelOfFortuneDestroy(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        WheelOfFortuneAbilityEvents.enterFortuneScope(this.player);
    }

    @Inject(
            method = "destroyBlock(Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At("RETURN")
    )
    private void cherubmod_exitWheelOfFortuneDestroy(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        WheelOfFortuneAbilityEvents.exitFortuneScope();
    }
}