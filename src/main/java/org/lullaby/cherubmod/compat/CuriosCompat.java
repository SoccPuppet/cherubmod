package org.lullaby.cherubmod.compat;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import org.lullaby.cherubmod.capability.IRaceData;
import org.lullaby.cherubmod.capability.Race;
import org.lullaby.cherubmod.capability.RaceCapability;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;

public class CuriosCompat {

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CuriosCompat::onDropRules);
    }

    private static void onDropRules(DropRulesEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) {
            return;
        }

        PlayerEntity player = (PlayerEntity) event.getEntityLiving();
        IRaceData data = player.getCapability(RaceCapability.INSTANCE).orElse(null);
        if (data != null && (data.getRace() == Race.CHERUB || data.getPendingRace() != Race.NONE)) {
            event.addOverride(stack -> true, ICurio.DropRule.ALWAYS_KEEP);
        }
    }
}