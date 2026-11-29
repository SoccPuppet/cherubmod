package org.lullaby.cherubmod.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lullaby.cherubmod.Cherubmod;
import org.lullaby.cherubmod.capability.Archangel;
import org.lullaby.cherubmod.capability.IRaceData;
import org.lullaby.cherubmod.capability.Race;
import org.lullaby.cherubmod.capability.RaceCapability;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = Cherubmod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WheelOfFortuneAbilityEvents {

    private static final float ATTACK_MIN_MULTIPLIER = 0.50F;
    private static final float ATTACK_MAX_MULTIPLIER = 1.80F;

    private static final float DAMAGE_TAKEN_MIN_MULTIPLIER = 1.00F;
    private static final float DAMAGE_TAKEN_MAX_MULTIPLIER = 2.00F;

    private static final int MAX_SCOPE_DEPTH = 32;
    private static final ThreadLocal<FortuneScope> FORTUNE_SCOPE =
            ThreadLocal.withInitial(FortuneScope::new);

    public static boolean isWheelOfFortuneCherub(@Nullable PlayerEntity player) {
        if (player == null) {
            return false;
        }
        IRaceData data = player.getCapability(RaceCapability.INSTANCE).orElse(null);
        return data != null
                && data.getRace() == Race.CHERUB
                && data.getArchangel() == Archangel.THE_WHEEL_OF_FORTUNE;
    }

    public static void enterFortuneScope(@Nullable Entity entity) {
        boolean active = entity instanceof PlayerEntity
                && !entity.level.isClientSide
                && isWheelOfFortuneCherub((PlayerEntity) entity);
        FORTUNE_SCOPE.get().push(active);
    }

    public static void exitFortuneScope() {
        FORTUNE_SCOPE.get().pop();
    }

    public static boolean isFortuneBoostActive() {
        return FORTUNE_SCOPE.get().isActive();
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            FORTUNE_SCOPE.get().reset();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntityLiving();
        if (target.level.isClientSide) {
            return;
        }

        float amount = event.getAmount();
        if (amount <= 0.0F) {
            return;
        }

        DamageSource source = event.getSource();
        if (source.isBypassInvul()) {
            return;
        }

        // 1. Offensive: attacks randomly deal -50% to +80% damage (0.5x to 1.8x)
        PlayerEntity attacker = resolveAttacker(source);
        if (attacker != null && attacker != target && isWheelOfFortuneCherub(attacker)) {
            float attackMult = ATTACK_MIN_MULTIPLIER
                    + target.level.random.nextFloat() * (ATTACK_MAX_MULTIPLIER - ATTACK_MIN_MULTIPLIER);
            amount *= attackMult;
        }

        // 2. Defensive downside: damage taken is randomly scaled 100% to 200% (1.0x to 2.0x)
        if (target instanceof PlayerEntity && isWheelOfFortuneCherub((PlayerEntity) target)) {
            float takenMult = DAMAGE_TAKEN_MIN_MULTIPLIER
                    + target.level.random.nextFloat() * (DAMAGE_TAKEN_MAX_MULTIPLIER - DAMAGE_TAKEN_MIN_MULTIPLIER);
            amount *= takenMult;
        }

        if (amount != event.getAmount()) {
            event.setAmount(amount);
        }
    }

    @Nullable
    private static PlayerEntity resolveAttacker(@Nullable DamageSource source) {
        return JudgementAbilityEvents.getPlayerEntity(source);
    }

    private static final class FortuneScope {
        private final boolean[] active = new boolean[MAX_SCOPE_DEPTH];
        private int depth = 0;
        private int activeCount = 0;

        void push(boolean isActive) {
            int idx = depth++;
            if (idx < MAX_SCOPE_DEPTH) {
                active[idx] = isActive;
                if (isActive) {
                    activeCount++;
                }
            }
        }

        void pop() {
            if (depth <= 0) {
                return;
            }
            int idx = --depth;
            if (idx < MAX_SCOPE_DEPTH) {
                if (active[idx]) {
                    activeCount = Math.max(0, activeCount - 1);
                }
                active[idx] = false;
            }
        }

        boolean isActive() {
            return activeCount > 0;
        }

        void reset() {
            int limit = Math.min(depth, MAX_SCOPE_DEPTH);
            for (int i = 0; i < limit; i++) {
                active[i] = false;
            }
            depth = 0;
            activeCount = 0;
        }
    }
}