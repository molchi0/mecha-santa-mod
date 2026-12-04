package net.mechasanta.entity;

import java.util.EnumSet;
import java.util.UUID;

import net.mechasanta.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Мехосанта: босс. Огромный механический Санта на гусеницах.
 *
 * <p>Стадия 1 (здоровье больше половины): стоит и расстреливает игрока из двух пулемётов на спине, медленно
 * идёт за ним. Магазин кончается, начинается перезарядка: босс бросается на игрока рывками и наносит
 * сокрушающий урон. Потом снова стрельба.
 *
 * <p>Стадия 2 (половина здоровья и меньше): пулемёты и рывки отключаются, на спине базуки и реактивный ранец.
 * Босс летает невысоко, держится близко, но на дистанции, и обстреливает взрывными ракетами, как визер.
 */
public class MechaSanta extends Monster {
    /** Здоровье как у визера (в Java-версии 300). */
    public static final double MAX_HEALTH = 300.0D;
    /** Скорость ходьбы: медленная, тяжёлая машина. */
    public static final double MOVEMENT_SPEED = 0.18D;
    /** Урон рывка. 16 = 8 сердец, на «Тяжёлой» больше. */
    public static final double ATTACK_DAMAGE = 16.0D;
    /** Вторая стадия начинается, когда здоровье не больше этой доли. */
    public static final float PHASE_TWO_FRACTION = 0.5F;

    // ---- стадия 1: пулемёты ----
    /** Выстрелов в магазине. */
    public static final int MAGAZINE = 90;
    /** Тиков между выстрелами (два ствола стреляют по очереди: 2 = очень быстро). */
    public static final int FIRE_INTERVAL = 2;
    /** Дальность стрельбы в блоках. */
    public static final double FIRE_RANGE = 28.0D;
    public static final float BULLET_SPEED = 3.2F;
    public static final float BULLET_INACCURACY = 3.0F;
    /** Перезарядка: тиков (6 секунд). */
    public static final int RELOAD_TICKS = 120;
    /** Рывок: подготовка, длительность, скорость (блоков за тик), пауза между рывками. */
    public static final int DASH_WINDUP = 14;
    public static final int DASH_TICKS = 12;
    public static final double DASH_SPEED = 1.0D;
    public static final int DASH_PAUSE = 30;

    // ---- стадия 2: базуки и полёт ----
    /** Тиков между ракетами (два ствола по очереди). */
    public static final int ROCKET_INTERVAL = 24;
    public static final float ROCKET_SPEED = 1.1F;
    /** На какой дистанции от игрока держится в воздухе (в блоках). */
    public static final double HOVER_RANGE = 11.0D;
    /** Высота над ногами игрока: летает невысоко. */
    public static final double HOVER_HEIGHT = 3.0D;
    public static final double HOVER_SPEED = 0.22D;
    public static final double ORBIT_SPEED = 0.10D;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            UUID.randomUUID(), this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private boolean wasPhaseTwo;

    public MechaSanta(EntityType<? extends MechaSanta> type, Level level) {
        super(type, level);
        // Босс не исчезает, когда игрок далеко.
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE);
    }

    /** Вторая стадия: по здоровью, оно само синхронизируется с клиентом (для модели). */
    public boolean isPhaseTwo() {
        return this.getHealth() <= this.getMaxHealth() * PHASE_TWO_FRACTION;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MechaCombatGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ---- полоса босса ----

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        boolean phaseTwo = this.isPhaseTwo();
        if (phaseTwo != this.wasPhaseTwo) {
            this.wasPhaseTwo = phaseTwo;
            if (phaseTwo) {
                // Переход во вторую стадию: рёв, взрыв и дым, включаются реактивный ранец и базуки.
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.7F);
                this.playSound(SoundEvents.IRON_GOLEM_DEATH, 2.0F, 0.5F);
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                        this.getX(), this.getY() + 1.5D, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        this.getX(), this.getY() + 1.5D, this.getZ(), 40, 1.0, 1.0, 1.0, 0.05);
            }
        }
        // Реактивный ранец: пока есть цель и вторая стадия, босс парит и гравитация не действует.
        this.setNoGravity(phaseTwo && !this.isDeadOrDying() && this.getTarget() != null);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    // ---- стрельба ----

    /**
     * Толчок жертвы: в сторону (dx, dz) с силой strength и небольшим подбрасыванием.
     * Вызывать после успешного урона: тогда скорость сама уйдёт игроку на клиент (в 26.2 у knockback другая сигнатура).
     */
    public static void push(LivingEntity victim, double dx, double dz, double strength, double lift) {
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) {
            return;
        }
        var m = victim.getDeltaMovement();
        victim.setDeltaMovement(m.x + dx / len * strength, Math.max(m.y, lift), m.z + dz / len * strength);
    }

    /** Положение точки на теле: сбоку (влево +, вправо -), вперёд, на высоте от ног. */
    private double[] mount(double side, double forward, double height) {
        double yaw = Math.toRadians(this.getYRot());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double lx = Math.cos(yaw);
        double lz = Math.sin(yaw);
        return new double[] {
                this.getX() + lx * side + fx * forward,
                this.getY() + height,
                this.getZ() + lz * side + fz * forward};
    }

    private void fireBullet(ServerLevel level, LivingEntity target, boolean left) {
        double[] p = this.mount(left ? 0.69D : -0.69D, 0.6D, 2.06D);
        MechaBullet bullet = new MechaBullet(ModEntities.MECHA_BULLET, level);
        bullet.setOwner(this);
        bullet.setNoGravity(true);
        bullet.setPos(p[0], p[1], p[2]);
        bullet.shoot(target.getX() - p[0], target.getEyeY() - 0.2D - p[1], target.getZ() - p[2],
                BULLET_SPEED, BULLET_INACCURACY);
        level.addFreshEntity(bullet);
        this.playSound(SoundEvents.CROSSBOW_SHOOT, 0.6F, 1.7F + this.getRandom().nextFloat() * 0.3F);
    }

    private void fireRocket(ServerLevel level, LivingEntity target, boolean left) {
        double[] p = this.mount(left ? 0.31D : -0.31D, -0.2D, 2.6D);
        MechaRocket rocket = new MechaRocket(ModEntities.MECHA_ROCKET, level);
        rocket.setOwner(this);
        rocket.setNoGravity(true);
        rocket.setPos(p[0], p[1], p[2]);
        rocket.shoot(target.getX() - p[0], target.getEyeY() - 0.4D - p[1], target.getZ() - p[2],
                ROCKET_SPEED, 1.5F);
        level.addFreshEntity(rocket);
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.5F, 0.45F);
        this.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 0.6F);
    }

    // ---- боевое поведение ----

    static class MechaCombatGoal extends Goal {
        private final MechaSanta boss;

        // стадия 1
        private int shotsLeft = MAGAZINE;
        private int fireCooldown;
        private boolean leftGun = true;
        private int reloadTicks;
        private int dashPhase;       // 0 ждёт, 1 подготовка, 2 рывок
        private int dashTimer;
        private int dashCooldown;
        private boolean dashHit;
        private double dashX;
        private double dashZ;

        // стадия 2
        private int rocketCooldown = 20;
        private boolean leftBazooka = true;
        private int orbitDir = 1;
        private int orbitTimer = 100;

        MechaCombatGoal(MechaSanta boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.boss.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            this.boss.setAggressive(false);
            this.boss.getNavigation().stop();
            this.dashPhase = 0;
        }

        @Override
        public void tick() {
            if (!(this.boss.level() instanceof ServerLevel level)) {
                return;
            }
            LivingEntity target = this.boss.getTarget();
            if (target == null) {
                return;
            }
            this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.boss.isPhaseTwo()) {
                this.tickPhaseTwo(level, target);
            } else {
                this.tickPhaseOne(level, target);
            }
        }

        private void faceTowards(double dx, double dz) {
            this.boss.setYRot((float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        }

        // ---------- стадия 1 ----------

        private void tickPhaseOne(ServerLevel level, LivingEntity target) {
            if (this.reloadTicks > 0) {
                this.tickReload(level, target);
                return;
            }
            double distSq = this.boss.distanceToSqr(target);
            boolean sees = this.boss.getSensing().hasLineOfSight(target);
            boolean inRange = sees && distSq < FIRE_RANGE * FIRE_RANGE;

            if (!inRange) {
                // Медленно идёт на игрока, пока не увидит его в зоне огня.
                this.boss.setAggressive(false);
                this.boss.getNavigation().moveTo(target, 1.0D);
                return;
            }
            this.boss.getNavigation().stop();
            this.boss.setAggressive(true);
            if (this.fireCooldown > 0) {
                this.fireCooldown--;
                return;
            }
            this.boss.fireBullet(level, target, this.leftGun);
            this.leftGun = !this.leftGun;
            this.fireCooldown = FIRE_INTERVAL - 1;
            this.shotsLeft--;
            if (this.shotsLeft <= 0) {
                this.startReload();
            }
        }

        private void startReload() {
            this.reloadTicks = RELOAD_TICKS;
            this.dashPhase = 0;
            this.dashCooldown = 20;
            this.boss.setAggressive(false);
            this.boss.playSound(SoundEvents.CROSSBOW_LOADING_START.value(), 2.0F, 0.6F);
        }

        /** Перезарядка: босс бросается на игрока рывками и наносит сокрушающий урон. */
        private void tickReload(ServerLevel level, LivingEntity target) {
            this.reloadTicks--;
            if (this.reloadTicks <= 0) {
                this.shotsLeft = MAGAZINE;
                this.dashPhase = 0;
                this.boss.getNavigation().stop();
                this.boss.playSound(SoundEvents.CROSSBOW_LOADING_START.value(), 2.0F, 0.9F);
                return;
            }
            double dx = target.getX() - this.boss.getX();
            double dz = target.getZ() - this.boss.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4D) {
                return;
            }
            switch (this.dashPhase) {
                case 0 -> {
                    // Подкрадывается к игроку и ждёт следующего рывка.
                    if (this.dashCooldown > 0) {
                        this.dashCooldown--;
                        this.boss.getNavigation().moveTo(target, 1.0D);
                    } else {
                        this.dashPhase = 1;
                        this.dashTimer = DASH_WINDUP;
                        this.boss.getNavigation().stop();
                        this.boss.playSound(SoundEvents.IRON_GOLEM_HURT, 2.0F, 0.5F);
                    }
                }
                case 1 -> {
                    // Подготовка: разворачивается к игроку и «берёт разгон».
                    this.faceTowards(dx, dz);
                    this.dashTimer--;
                    if (this.dashTimer <= 0) {
                        this.dashX = dx / len;
                        this.dashZ = dz / len;
                        this.dashPhase = 2;
                        this.dashTimer = DASH_TICKS;
                        this.dashHit = false;
                        this.boss.playSound(SoundEvents.CROSSBOW_SHOOT, 1.5F, 0.5F);
                    }
                }
                default -> {
                    // Рывок: мчится по прямой, на ходу бьёт.
                    this.faceTowards(this.dashX, this.dashZ);
                    var motion = this.boss.getDeltaMovement();
                    this.boss.setDeltaMovement(this.dashX * DASH_SPEED, motion.y, this.dashZ * DASH_SPEED);
                    if (!this.dashHit && this.boss.getBoundingBox().inflate(0.6D).intersects(target.getBoundingBox())) {
                        this.dashHit = true;
                        this.boss.doHurtTarget(level, target);
                        // Сокрушающий удар: сильное отбрасывание вперёд по ходу рывка.
                        MechaSanta.push(target, this.dashX, this.dashZ, 1.8D, 0.4D);
                        this.dashTimer = Math.min(this.dashTimer, 4);
                    }
                    this.dashTimer--;
                    if (this.dashTimer <= 0) {
                        this.dashPhase = 0;
                        this.dashCooldown = DASH_PAUSE;
                    }
                }
            }
        }

        // ---------- стадия 2 ----------

        private void tickPhaseTwo(ServerLevel level, LivingEntity target) {
            this.boss.setAggressive(false);
            this.dashPhase = 0;
            this.boss.getNavigation().stop();

            double dx = target.getX() - this.boss.getX();
            double dz = target.getZ() - this.boss.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            double nx = horiz > 1.0E-4D ? dx / horiz : 0.0D;
            double nz = horiz > 1.0E-4D ? dz / horiz : 0.0D;
            this.faceTowards(dx, dz);

            // Держится близко, но на дистанции: приближается, если далеко, отходит, если слишком близко,
            // и понемногу кружит вокруг игрока.
            double vx = 0.0D;
            double vz = 0.0D;
            if (horiz > HOVER_RANGE + 3.0D) {
                vx += nx * HOVER_SPEED;
                vz += nz * HOVER_SPEED;
            } else if (horiz < HOVER_RANGE - 3.0D) {
                vx -= nx * HOVER_SPEED;
                vz -= nz * HOVER_SPEED;
            }
            if (--this.orbitTimer <= 0) {
                this.orbitDir = -this.orbitDir;
                this.orbitTimer = 100 + this.boss.getRandom().nextInt(100);
            }
            vx += -nz * this.orbitDir * ORBIT_SPEED;
            vz += nx * this.orbitDir * ORBIT_SPEED;

            // Невысокий полёт: держится чуть выше игрока.
            double dy = target.getY() + HOVER_HEIGHT - this.boss.getY();
            double vy = Math.max(-0.25D, Math.min(0.25D, dy * 0.1D));

            var m = this.boss.getDeltaMovement();
            this.boss.setDeltaMovement(m.x * 0.8D + vx * 0.2D, m.y * 0.8D + vy * 0.2D, m.z * 0.8D + vz * 0.2D);

            // Ракеты из базук по очереди.
            if (this.rocketCooldown > 0) {
                this.rocketCooldown--;
            } else if (this.boss.getSensing().hasLineOfSight(target) && horiz < 48.0D) {
                this.boss.fireRocket(level, target, this.leftBazooka);
                this.leftBazooka = !this.leftBazooka;
                this.rocketCooldown = ROCKET_INTERVAL;
            }
        }
    }
}
