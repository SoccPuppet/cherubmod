package org.lullaby.cherubmod.mixin;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.lullaby.cherubmod.event.WheelOfFortuneAbilityEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @Inject(
            method = "getItemEnchantmentLevel(Lnet/minecraft/enchantment/Enchantment;Lnet/minecraft/item/ItemStack;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void cherubmod_boostWheelOfFortuneMining(
            Enchantment enchantment,
            ItemStack stack,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (enchantment == Enchantments.BLOCK_FORTUNE
                && WheelOfFortuneAbilityEvents.isFortuneBoostActive()) {
            cir.setReturnValue(cir.getReturnValueI() + 1);
        }
    }

    @Inject(
            method = "getEnchantmentLevel(Lnet/minecraft/enchantment/Enchantment;Lnet/minecraft/entity/LivingEntity;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void cherubmod_boostWheelOfFortuneLooting(
            Enchantment enchantment,
            LivingEntity entity,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (enchantment == Enchantments.MOB_LOOTING
                && entity instanceof PlayerEntity
                && WheelOfFortuneAbilityEvents.isWheelOfFortuneCherub((PlayerEntity) entity)) {
            cir.setReturnValue(cir.getReturnValueI() + 1);
        }
    }
}
