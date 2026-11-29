package org.lullaby.cherubmod.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import org.lullaby.cherubmod.event.WheelOfFortuneAbilityEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(Block.class)
public abstract class BlockMixin {

    @Inject(
            method = "getDrops(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/server/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/tileentity/TileEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
            at = @At("HEAD")
    )
    private static void cherubmod_enterWheelOfFortuneDrops(
            BlockState state,
            ServerWorld world,
            BlockPos pos,
            @Nullable TileEntity tileEntity,
            @Nullable Entity entity,
            ItemStack stack,
            CallbackInfoReturnable<List<ItemStack>> cir
    ) {
        WheelOfFortuneAbilityEvents.enterFortuneScope(entity);
    }

    @Inject(
            method = "getDrops(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/server/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/tileentity/TileEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN")
    )
    private static void cherubmod_exitWheelOfFortuneDrops(
            BlockState state,
            ServerWorld world,
            BlockPos pos,
            @Nullable TileEntity tileEntity,
            @Nullable Entity entity,
            ItemStack stack,
            CallbackInfoReturnable<List<ItemStack>> cir
    ) {
        WheelOfFortuneAbilityEvents.exitFortuneScope();
    }
}