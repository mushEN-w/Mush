package br.mush.doom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=DoomMaskMod.MOD_ID)
public class DoomEvents {
    @SubscribeEvent public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(net.minecraft.world.item.CreativeModeTabs.COMBAT)) event.accept(DoomMaskMod.MASK);
    }

    // Passive: a nearby active mask raises a fallen foe as a spectral minion.
    @SubscribeEvent public static void onDeath(LivingDeathEvent event) {
        LivingEntity fallen=event.getEntity();
        if(fallen.level().isClientSide || fallen instanceof Player) return;
        Player master=fallen.level().getNearestPlayer(fallen,16);
        if(master==null || !master.getPersistentData().getBoolean("doom_mask_active")) return;
        Zombie z=new Zombie(fallen.level());
        z.moveTo(fallen.getX(),fallen.getY(),fallen.getZ(),fallen.getYRot(),0);
        z.setPersistenceRequired();
        z.setCustomName(net.minecraft.network.chat.Component.literal("Sentinela de Doom"));
        z.setCustomNameVisible(true);
        z.getPersistentData().putUUID("doom_owner",master.getUUID());
        fallen.level().addFreshEntity(z);
        ((net.minecraft.server.level.ServerLevel)fallen.level()).sendParticles(new DustParticleOptions(new Vector3f(.12f,1f,.035f),1.5f),fallen.getX(),fallen.getY()+.7,fallen.getZ(),46,.5,.7,.5,.05);
        ((net.minecraft.server.level.ServerLevel)fallen.level()).sendParticles(ParticleTypes.SCULK_SOUL,fallen.getX(),fallen.getY()+.5,fallen.getZ(),22,.3,.5,.3,.03);
        ((net.minecraft.server.level.ServerLevel)fallen.level()).sendParticles(ParticleTypes.LARGE_SMOKE,fallen.getX(),fallen.getY()+.15,fallen.getZ(),12,.4,.15,.4,.02);
        ((net.minecraft.server.level.ServerLevel)fallen.level()).sendParticles(ParticleTypes.PORTAL,fallen.getX(),fallen.getY()+.7,fallen.getZ(),16,.35,.6,.35,.35);
    }
}
