package br.mush.doom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

public record AbilityPacket(int ability) {
    private static final DustParticleOptions NEON = new DustParticleOptions(new Vector3f(.12f, 1f, .035f), 1.8f);
    private static final DustParticleOptions SHADOW = new DustParticleOptions(new Vector3f(.01f, .12f, .025f), 2f);
    public void encode(FriendlyByteBuf buf) { buf.writeVarInt(ability); }
    public static AbilityPacket decode(FriendlyByteBuf buf) { return new AbilityPacket(buf.readVarInt()); }
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer p = ctx.get().getSender();
        if (p != null) ctx.get().enqueueWork(() -> cast(p, ability));
        ctx.get().setPacketHandled(true);
    }
    private static void cast(ServerPlayer p, int n) {
        if (n < 0 || n > 4 || !p.getPersistentData().getBoolean("doom_mask_active")) return;
        String key = "doom_cd_" + n;
        long now = p.level().getGameTime(), ready = p.getPersistentData().getLong(key);
        if (now < ready) { p.displayClientMessage(net.minecraft.network.chat.Component.literal("Poder recarregando: " + ((ready-now+19)/20) + "s"), true); return; }
        int cooldown = n <= 1 ? 40 : n <= 3 ? 120 : 200;
        p.getPersistentData().putLong(key, now + cooldown);
        int visualTicks = switch (n) { case 0 -> 12; case 1 -> 24; case 2 -> 14; case 3 -> 24; default -> 50; };
        DoomVisuals.begin(p, n, visualTicks);
        p.playSound(net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL, n == 4 ? 1.5f : .9f, n == 4 ? .55f : .8f);
        switch (n) {
            case 0 -> repulse(p);       // 2s: rajada leve
            case 1 -> raiseDead(p);     // 2s: sentinela espectral
            case 2 -> arcaneBolt(p);    // 6s: descarga
            case 3 -> flightBurst(p);   // 6s: impulso aéreo
            case 4 -> doomstorm(p);     // 10s: tempestade
        }
    }
    private static void repulse(ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        ring(p, 2.4, ParticleTypes.ELECTRIC_SPARK, 28, .7);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(NEON, p.getX(), p.getEyeY(), p.getZ(), 42, .4,.35,.4,.08);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(SHADOW, p.getX(), p.getY()+.4, p.getZ(), 26, .5,.2,.5,.025);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY()+.6, p.getZ(), 28, .55,.35,.55,.07);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getEyeY(), p.getZ(), 35, .35,.3,.35,.18);
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(7))) if (e != p && !e.isAlliedTo(p)) {
            Vec3 delta = e.position().subtract(p.position()); if (delta.lengthSqr() < 49 && delta.normalize().dot(look) > .25) { e.hurt(p.damageSources().indirectMagic(p,p), 5); e.push(look.x*.9,.35,look.z*.9); }
        }
    }
    private static void raiseDead(ServerPlayer p) {
        Zombie z = new Zombie(p.level()); z.moveTo(p.getX()+p.getLookAngle().x*2,p.getY(),p.getZ()+p.getLookAngle().z*2,p.getYRot(),0); z.setCustomName(net.minecraft.network.chat.Component.literal("Sentinela de Doom")); z.setCustomNameVisible(true); z.setPersistenceRequired(); z.getPersistentData().putUUID("doom_owner",p.getUUID()); p.level().addFreshEntity(z);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.SOUL, z.getX(),z.getY()+1,z.getZ(),45,.6,.8,.6,.06);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.SCULK_SOUL, z.getX(),z.getY()+.4,z.getZ(),22,.4,.5,.4,.03);
    }
    private static void arcaneBolt(ServerPlayer p) {
        Vec3 start=p.getEyePosition(), dir=p.getLookAngle();
        for(int i=1;i<=18;i++){ Vec3 at=start.add(dir.scale(i*.65)); ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(NEON,at.x,at.y,at.z,7,.08,.08,.08,.015); ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.WITCH,at.x,at.y,at.z,3,.12,.12,.12,.01); ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.ELECTRIC_SPARK,at.x,at.y,at.z,3,.08,.08,.08,.04); }
        LivingEntity target=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(18),e->e!=p&&!e.isAlliedTo(p)).stream().filter(e->e.getBoundingBox().inflate(.7).clip(start,start.add(dir.scale(18))).isPresent()).min(Comparator.comparingDouble(e->e.distanceToSqr(p))).orElse(null);
        if(target!=null){target.hurt(p.damageSources().indirectMagic(p,p),12);target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,60,1));target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING,50,0));}
    }
    private static void flightBurst(ServerPlayer p) {
        p.getAbilities().mayfly=true; p.getAbilities().flying=true; p.onUpdateAbilities(); p.setDeltaMovement(p.getLookAngle().scale(1.35).add(0,.45,0));
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.FLAME,p.getX(),p.getY()+.5,p.getZ(),50,.45,.5,.45,.12); ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY()+.5,p.getZ(),25,.4,.5,.4,.08);
    }
    private static void doomstorm(ServerPlayer p) {
        ring(p, 9.0, ParticleTypes.SOUL_FIRE_FLAME, 72, 1.8);
        ring(p, 6.0, ParticleTypes.PORTAL, 48, 1.2);
        AABB area=p.getBoundingBox().inflate(10); List<LivingEntity> targets=p.level().getEntitiesOfClass(LivingEntity.class,area,e->e!=p&&!e.isAlliedTo(p));
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(NEON,p.getX(),p.getY()+.5,p.getZ(),220,5,1.4,5,.09);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(SHADOW,p.getX(),p.getY()+.4,p.getZ(),140,4.5,.7,4.5,.025);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.LARGE_SMOKE,p.getX(),p.getY()+.7,p.getZ(),85,3.8,1.2,3.8,.04);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.SOUL_FIRE_FLAME,p.getX(),p.getY()+1,p.getZ(),180,5,2,5,.12);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.PORTAL,p.getX(),p.getY()+1,p.getZ(),120,4,1.5,4,.8);
        ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(ParticleTypes.ELECTRIC_SPARK,p.getX(),p.getY()+1,p.getZ(),100,4,2,4,.3);
        for(LivingEntity e:targets){e.hurt(p.damageSources().indirectMagic(p,p),18);e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER,100,1));e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING,80,0));e.push((e.getX()-p.getX())*.35,.45,(e.getZ()-p.getZ())*.35);}
        for(int i=0;i<3;i++) raiseDead(p);
    }
    private static void ring(ServerPlayer p, double radius, net.minecraft.core.particles.ParticleOptions type, int count, double speed) {
        for (int i=0;i<count;i++) {
            double a=(Math.PI*2*i)/count;
            double x=p.getX()+Math.cos(a)*radius, z=p.getZ()+Math.sin(a)*radius;
            ((net.minecraft.server.level.ServerLevel)p.level()).sendParticles(type,x,p.getY()+.15,z,2,.04,.04,.04,speed*.025);
        }
    }
}
