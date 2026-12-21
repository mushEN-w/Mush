package br.mush.doom;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Server-synchronized, tick-by-tick spell choreography using a restrained neon-green/black palette. */
@Mod.EventBusSubscriber(modid = DoomMaskMod.MOD_ID)
public final class DoomVisuals {
    private static final DustParticleOptions NEON = new DustParticleOptions(new Vector3f(.12f, 1.0f, .035f), 1.45f);
    private static final DustParticleOptions TOXIC = new DustParticleOptions(new Vector3f(.015f, .22f, .035f), 1.8f);
    private static final DustParticleOptions GLINT = new DustParticleOptions(new Vector3f(.55f, 1.0f, .16f), .8f);

    private DoomVisuals() {}

    public static void begin(ServerPlayer player, int effect, int ticks) {
        player.getPersistentData().putInt("doom_vfx", effect);
        player.getPersistentData().putLong("doom_vfx_until", player.level().getGameTime() + ticks);
        player.getPersistentData().putLong("doom_vfx_started", player.level().getGameTime());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        long now = player.level().getGameTime();
        long until = player.getPersistentData().getLong("doom_vfx_until");
        if (until <= now) {
            if (player.getPersistentData().getBoolean("doom_mask_active") && now % 5 == 0) aura(player, now);
            return;
        }
        int effect = player.getPersistentData().getInt("doom_vfx");
        int age = (int)(now - player.getPersistentData().getLong("doom_vfx_started"));
        // Keep particle traffic bounded while preserving a deliberate animated sequence.
        if (age % 2 != 0) return;
        switch (effect) {
            case 0 -> repulse(player, age);
            case 1 -> resurrection(player, age);
            case 2 -> arcaneBeam(player, age);
            case 3 -> flightTrail(player, age);
            case 4 -> storm(player, age);
        }
    }

    private static ServerLevel level(Player p) { return (ServerLevel)p.level(); }
    private static void point(Player p, ParticleOptions type, double x, double y, double z) {
        level(p).sendParticles(type, x, y, z, 1, 0, 0, 0, 0);
    }

    private static void aura(ServerPlayer p, long tick) {
        double spin=tick*.12;
        for(int i=0;i<8;i++) {
            double a=spin+i*Math.PI/4;
            double y=p.getY()+1.45+Math.sin(spin*1.7+i)*.18;
            point(p,i%2==0?GLINT:NEON,p.getX()+Math.cos(a)*.48,y,p.getZ()+Math.sin(a)*.48);
        }
        if(tick%10==0) {
            level(p).sendParticles(ParticleTypes.SOUL_FIRE_FLAME,p.getX(),p.getY()+.9,p.getZ(),4,.24,.55,.24,.015);
            level(p).sendParticles(ParticleTypes.LARGE_SMOKE,p.getX(),p.getY()+.12,p.getZ(),3,.28,.12,.28,.005);
        }
    }

    private static void repulse(ServerPlayer p, int age) {
        double radius = .45 + age * .22;
        ring(p, radius, p.getY() + .15, NEON, 20, age * .035);
        ring(p, radius * .72, p.getY() + .4, ParticleTypes.SQUID_INK, 14, -age * .05);
        if (age % 4 == 0) {
            level(p).sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 1, p.getZ(), 9, .35, .45, .35, .035);
            level(p).sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getEyeY(), p.getZ(), 14, .3, .25, .3, .16);
        }
    }

    private static void resurrection(ServerPlayer p, int age) {
        double spin = age * .42;
        double radius = 1.05 - Math.min(age, 16) * .035;
        for (int i = 0; i < 8; i++) {
            double a = spin + i * Math.PI / 4;
            double y = p.getY() + .15 + ((age * .09 + i * .19) % 1.85);
            point(p, (i & 1) == 0 ? NEON : ParticleTypes.SOUL, p.getX() + Math.cos(a) * radius, y, p.getZ() + Math.sin(a) * radius);
        }
        if (age % 6 == 0) {
            level(p).sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + .1, p.getZ(), 5, .4, .08, .4, .015);
            level(p).sendParticles(ParticleTypes.SCULK_SOUL, p.getX(), p.getY() + .8, p.getZ(), 5, .3, .5, .3, .02);
        }
    }

    private static void arcaneBeam(ServerPlayer p, int age) {
        Vec3 start = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        double wobble = Math.sin(age * .9) * .045;
        for (int i = 1; i <= 15; i++) {
            Vec3 at = start.add(dir.scale(i * .72)).add(0, wobble * i, 0);
            point(p, i % 3 == 0 ? GLINT : NEON, at.x, at.y, at.z);
            if (i % 3 == 0) point(p, ParticleTypes.WITCH, at.x, at.y + .03, at.z);
        }
        if (age % 4 == 0) {
            point(p, ParticleTypes.ELECTRIC_SPARK, start.x + dir.x * 3, start.y + dir.y * 3, start.z + dir.z * 3);
            level(p).sendParticles(ParticleTypes.SMOKE, start.x, start.y, start.z, 4, .1, .1, .1, .01);
        }
    }

    private static void flightTrail(ServerPlayer p, int age) {
        Vec3 back = p.getLookAngle().scale(-.55);
        double wobble = Math.sin(age * .7) * .32;
        level(p).sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + back.x, p.getY() + .6, p.getZ() + back.z, 4, .18, .2, .18, .015);
        level(p).sendParticles(NEON, p.getX() + back.x + wobble, p.getY() + .5, p.getZ() + back.z, 4, .12, .25, .12, .01);
        level(p).sendParticles(ParticleTypes.END_ROD, p.getX() + back.x - wobble, p.getY() + .45, p.getZ() + back.z, 2, .1, .15, .1, .015);
    }

    private static void storm(ServerPlayer p, int age) {
        double pulse = 1 + .16 * Math.sin(age * .35);
        double rotation = age * .13;
        ring(p, (3.2 + age * .14) * pulse, p.getY() + .12, NEON, 24, rotation);
        ring(p, (6.2 + age * .07) * pulse, p.getY() + .22, TOXIC, 18, -rotation * 1.35);
        // Eight rotating infernal spires make the ultimate read as a towering ritual, not a flat puff.
        for (int pillar=0;pillar<8;pillar++) {
            double a=rotation+pillar*Math.PI/4;
            double r=7.3+Math.sin(age*.22+pillar)*.55;
            double x=p.getX()+Math.cos(a)*r, z=p.getZ()+Math.sin(a)*r;
            double y=p.getY()+.3+((age*.34+pillar*.43)%5.8);
            point(p,ParticleTypes.SOUL_FIRE_FLAME,x,y,z);
            point(p,NEON,x+Math.cos(a)*.12,y+.18,z+Math.sin(a)*.12);
            if(age%8==0) level(p).sendParticles(ParticleTypes.LARGE_SMOKE,x,y,z,3,.12,.25,.12,.01);
        }
        for (int i = 0; i < 5; i++) {
            double a = rotation * 2 + i * Math.PI * 2 / 5;
            double r = 2.4 + 2.0 * Math.sin(age * .24 + i);
            double x = p.getX() + Math.cos(a) * r;
            double z = p.getZ() + Math.sin(a) * r;
            double y = p.getY() + .2 + (age * .13 + i * .37) % 3.4;
            point(p, i % 2 == 0 ? ParticleTypes.SOUL_FIRE_FLAME : GLINT, x, y, z);
        }
        if (age % 6 == 0) {
            level(p).sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + .35, p.getZ(), 18, 2.3, .2, 2.3, .015);
            level(p).sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1.1, p.getZ(), 18, 1.2, 1.0, 1.2, .55);
            level(p).sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 12, 3.2, .5, 3.2, .17);
        }
    }

    private static void ring(ServerPlayer p, double radius, double y, ParticleOptions type, int points, double rotation) {
        for (int i = 0; i < points; i++) {
            double a = rotation + Math.PI * 2 * i / points;
            point(p, type, p.getX() + Math.cos(a) * radius, y, p.getZ() + Math.sin(a) * radius);
        }
    }
}
