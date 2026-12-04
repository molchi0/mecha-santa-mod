package net.mechasanta.entity;

import net.mechasanta.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

/**
 * Ракета базуки Мехосанты (как череп визера): при попадании взрывается. Урон по площади с затуханием
 * к краю, отбрасывание, дым и огонь. Блоки не ломает (взрыв считается вручную, без разрушения мира).
 */
public class MechaRocket extends ThrowableItemProjectile {
    /** Урон в центре взрыва. 18 = 9 сердец. */
    public static final float DAMAGE = 18.0F;
    /** Радиус взрыва в блоках. */
    public static final double RADIUS = 4.5D;
    /** Через сколько тиков ракета сама взрывается в воздухе. */
    public static final int MAX_AGE = 120;

    public MechaRocket(EntityType<? extends MechaRocket> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.MECHA_ROCKET;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel) {
            // Дымный огненный след.
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 2, 0.05, 0.05, 0.05, 0.01);
            serverLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 1, 0.03, 0.03, 0.03, 0.01);
            if (this.tickCount > MAX_AGE) {
                this.explode(serverLevel);
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !(entity instanceof MechaSanta) && !(entity instanceof MechaBullet)
                && !(entity instanceof MechaRocket) && super.canHitEntity(entity);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            this.explode(serverLevel);
        }
    }

    private void explode(ServerLevel level) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 30, 1.2, 0.8, 1.2, 0.08);
        level.sendParticles(ParticleTypes.SMOKE, x, y, z, 30, 1.5, 1.0, 1.5, 0.05);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.85F + this.getRandom().nextFloat() * 0.3F);

        AABB area = this.getBoundingBox().inflate(RADIUS);
        DamageSource source = this.damageSources().thrown(this, this.getOwner());
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (victim instanceof MechaSanta) {
                continue;
            }
            double dist = Math.sqrt(victim.distanceToSqr(this));
            if (dist > RADIUS) {
                continue;
            }
            double falloff = 1.0D - dist / RADIUS;
            float damage = (float) Math.max(2.0D, DAMAGE * falloff);
            if (victim.hurtServer(level, source, damage)) {
                // Отбрасывание от центра взрыва (вектор от взрыва к жертве).
                MechaSanta.push(victim, victim.getX() - x, victim.getZ() - z, 0.4D + 1.2D * falloff, 0.35D);
            }
        }
        this.discard();
    }
}
