package net.mechasanta.entity;

import net.mechasanta.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Пулемётная пуля Мехосанты: быстрая, летит прямо, бьёт на 2 сердца. */
public class MechaBullet extends ThrowableItemProjectile {
    /** 4.0 = 2 сердца. Из-за кадров неуязвимости игрока чаще раза в полсекунды урон не проходит. */
    public static final float DAMAGE = 4.0F;
    /** Через сколько тиков пуля исчезает, если ни во что не попала. */
    public static final int MAX_AGE = 40;

    public MechaBullet(EntityType<? extends MechaBullet> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.MECHA_BULLET;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > MAX_AGE && !this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        // Свои снаряды и сам босс друг друга не бьют.
        return !(entity instanceof MechaSanta) && !(entity instanceof MechaBullet)
                && !(entity instanceof MechaRocket) && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity target = result.getEntity();
        DamageSource source = this.damageSources().thrown(this, this.getOwner());
        target.hurtServer(serverLevel, source, DAMAGE);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    this.getX(), this.getY(), this.getZ(), 4, 0.05, 0.05, 0.05, 0.1);
            this.discard();
        }
    }
}
