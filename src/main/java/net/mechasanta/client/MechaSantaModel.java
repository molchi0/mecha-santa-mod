package net.mechasanta.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Мехосанта: огромный механический Санта на гусеницах. Голова Санты в шапке, борода, красное «пальто»
 * с гирляндой, на спине два пулемёта. Во второй стадии появляются две базуки и реактивный ранец с пламенем.
 * Текстура 256x256 (сгенерирована скриптом; раскладка UV зашита в texOffs ниже).
 */
public class MechaSantaModel extends EntityModel<MechaSantaRenderState> {
    private final ModelPart head;
    private final ModelPart armLeft;
    private final ModelPart armRight;
    private final ModelPart gunLeft;
    private final ModelPart gunRight;
    private final ModelPart bazookaLeft;
    private final ModelPart bazookaRight;
    private final ModelPart jetpack;
    private final ModelPart flameLongLeft;
    private final ModelPart flameLongRight;
    private final ModelPart flameShortLeft;
    private final ModelPart flameShortRight;
    private final ModelPart[] leftWheels;
    private final ModelPart[] rightWheels;

    public MechaSantaModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.armLeft = root.getChild("arm_left");
        this.armRight = root.getChild("arm_right");
        this.gunLeft = root.getChild("gun_left");
        this.gunRight = root.getChild("gun_right");
        this.bazookaLeft = root.getChild("bazooka_left");
        this.bazookaRight = root.getChild("bazooka_right");
        this.jetpack = root.getChild("jetpack");
        this.flameLongLeft = root.getChild("flame_long_left");
        this.flameLongRight = root.getChild("flame_long_right");
        this.flameShortLeft = root.getChild("flame_short_left");
        this.flameShortRight = root.getChild("flame_short_right");
        this.leftWheels = new ModelPart[] {root.getChild("wheel_l0"), root.getChild("wheel_l1"), root.getChild("wheel_l2")};
        this.rightWheels = new ModelPart[] {root.getChild("wheel_r0"), root.getChild("wheel_r1"), root.getChild("wheel_r2")};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition p_chassis = root.addOrReplaceChild("chassis",
                CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-12.0F, -10.0F, -12.0F, 24.0F, 10.0F, 24.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition p_track_left = root.addOrReplaceChild("track_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, 0.0F, -15.0F, 6.0F, 8.0F, 30.0F),
                PartPose.offset(13.0F, 16.0F, 0.0F));
        PartDefinition p_track_right = root.addOrReplaceChild("track_right",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, 0.0F, -15.0F, 6.0F, 8.0F, 30.0F),
                PartPose.offset(-13.0F, 16.0F, 0.0F));
        PartDefinition p_wheel_l0 = root.addOrReplaceChild("wheel_l0",
                CubeListBuilder.create()
                        .texOffs(190, 93).addBox(-1.0F, -3.5F, -3.5F, 2.0F, 7.0F, 7.0F),
                PartPose.offset(16.5F, 20.0F, -10.0F));
        PartDefinition p_wheel_l1 = root.addOrReplaceChild("wheel_l1",
                CubeListBuilder.create()
                        .texOffs(190, 93).addBox(-1.0F, -3.5F, -3.5F, 2.0F, 7.0F, 7.0F),
                PartPose.offset(16.5F, 20.0F, 0.0F));
        PartDefinition p_wheel_l2 = root.addOrReplaceChild("wheel_l2",
                CubeListBuilder.create()
                        .texOffs(190, 93).addBox(-1.0F, -3.5F, -3.5F, 2.0F, 7.0F, 7.0F),
                PartPose.offset(16.5F, 20.0F, 10.0F));
        PartDefinition p_wheel_r0 = root.addOrReplaceChild("wheel_r0",
                CubeListBuilder.create()
                        .texOffs(190, 93).addBox(-1.0F, -3.5F, -3.5F, 2.0F, 7.0F, 7.0F),
                PartPose.offset(-16.5F, 20.0F, -10.0F));
        PartDefinition p_wheel_r1 = root.addOrReplaceChild("wheel_r1",
                CubeListBuilder.create()
                        .texOffs(190, 93).addBox(-1.0F, -3.5F, -3.5F, 2.0F, 7.0F, 7.0F),
                PartPose.offset(-16.5F, 20.0F, 0.0F));
        PartDefinition p_wheel_r2 = root.addOrReplaceChild("wheel_r2",
                CubeListBuilder.create()
                        .texOffs(190, 93).addBox(-1.0F, -3.5F, -3.5F, 2.0F, 7.0F, 7.0F),
                PartPose.offset(-16.5F, 20.0F, 10.0F));
        PartDefinition p_body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-13.0F, -12.0F, -10.0F, 26.0F, 12.0F, 20.0F)
                        .texOffs(156, 38).addBox(-13.5F, -8.0F, -10.5F, 27.0F, 3.0F, 21.0F)
                        .texOffs(0, 70).addBox(-13.5F, -2.0F, -10.5F, 27.0F, 2.0F, 21.0F)
                        .texOffs(20, 129).addBox(-3.0F, -9.0F, -11.0F, 6.0F, 4.0F, 1.0F)
                        .texOffs(208, 93).addBox(-17.0F, -14.0F, -5.0F, 6.0F, 4.0F, 10.0F)
                        .texOffs(208, 93).addBox(11.0F, -14.0F, -5.0F, 6.0F, 4.0F, 10.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(92, 38).addBox(-8.0F, -13.0F, -8.0F, 16.0F, 13.0F, 16.0F)
                        .texOffs(136, 115).addBox(-2.0F, -8.0F, -13.0F, 4.0F, 4.0F, 5.0F)
                        .texOffs(204, 115).addBox(-6.0F, -5.0F, -12.0F, 12.0F, 3.0F, 4.0F)
                        .texOffs(28, 115).addBox(-7.0F, -3.0F, -11.0F, 14.0F, 9.0F, 4.0F)
                        .texOffs(192, 115).addBox(-10.0F, -9.0F, -2.0F, 2.0F, 4.0F, 4.0F)
                        .texOffs(192, 115).addBox(8.0F, -9.0F, -2.0F, 2.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, -6.0F, 0.0F));
        PartDefinition p_hat = p_head.addOrReplaceChild("hat",
                CubeListBuilder.create()
                        .texOffs(142, 70).addBox(-9.5F, -3.0F, -9.5F, 19.0F, 3.0F, 19.0F)
                        .texOffs(0, 93).addBox(-7.5F, -10.0F, -7.5F, 15.0F, 7.0F, 15.0F),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition p_hat_tip = p_hat.addOrReplaceChild("hat_tip",
                CubeListBuilder.create()
                        .texOffs(154, 93).addBox(-4.5F, -6.0F, -4.5F, 9.0F, 6.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition p_pompom = p_hat_tip.addOrReplaceChild("pompom",
                CubeListBuilder.create()
                        .texOffs(154, 115).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, -6.0F, 0.0F));
        PartDefinition p_arm_left = root.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(60, 93).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 14.0F, 5.0F)
                        .texOffs(76, 115).addBox(-3.0F, 14.0F, -3.0F, 6.0F, 4.0F, 6.0F),
                PartPose.offset(15.5F, -4.0F, 0.0F));
        PartDefinition p_arm_right = root.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(60, 93).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 14.0F, 5.0F)
                        .texOffs(76, 115).addBox(-3.0F, 14.0F, -3.0F, 6.0F, 4.0F, 6.0F),
                PartPose.offset(-15.5F, -4.0F, 0.0F));
        PartDefinition p_gun_left = root.addOrReplaceChild("gun_left",
                CubeListBuilder.create()
                        .texOffs(96, 70).addBox(-1.5F, -1.5F, -20.0F, 3.0F, 3.0F, 20.0F)
                        .texOffs(0, 115).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 8.0F)
                        .texOffs(8, 129).addBox(-2.0F, -2.0F, -22.0F, 4.0F, 4.0F, 2.0F)
                        .texOffs(100, 115).addBox(-2.0F, 3.0F, 1.0F, 4.0F, 5.0F, 5.0F),
                PartPose.offset(11.0F, -9.0F, 11.0F));
        PartDefinition p_gun_right = root.addOrReplaceChild("gun_right",
                CubeListBuilder.create()
                        .texOffs(96, 70).addBox(-1.5F, -1.5F, -20.0F, 3.0F, 3.0F, 20.0F)
                        .texOffs(0, 115).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 8.0F)
                        .texOffs(8, 129).addBox(-2.0F, -2.0F, -22.0F, 4.0F, 4.0F, 2.0F)
                        .texOffs(100, 115).addBox(-2.0F, 3.0F, 1.0F, 4.0F, 5.0F, 5.0F),
                PartPose.offset(-11.0F, -9.0F, 11.0F));
        PartDefinition p_bazooka_left = root.addOrReplaceChild("bazooka_left",
                CubeListBuilder.create()
                        .texOffs(80, 93).addBox(-2.5F, -2.5F, -14.0F, 5.0F, 5.0F, 14.0F)
                        .texOffs(236, 115).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 3.0F)
                        .texOffs(174, 115).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, -14.0F, 21.0F, -0.2F, 0.0F, 0.0F));
        PartDefinition p_bazooka_right = root.addOrReplaceChild("bazooka_right",
                CubeListBuilder.create()
                        .texOffs(80, 93).addBox(-2.5F, -2.5F, -14.0F, 5.0F, 5.0F, 14.0F)
                        .texOffs(236, 115).addBox(-2.0F, -2.0F, -17.0F, 4.0F, 4.0F, 3.0F)
                        .texOffs(174, 115).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, -14.0F, 21.0F, -0.2F, 0.0F, 0.0F));
        PartDefinition p_jetpack = root.addOrReplaceChild("jetpack",
                CubeListBuilder.create()
                        .texOffs(118, 93).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 12.0F, 6.0F)
                        .texOffs(118, 115).addBox(1.0F, 12.0F, 0.5F, 4.0F, 5.0F, 5.0F)
                        .texOffs(118, 115).addBox(-5.0F, 12.0F, 0.5F, 4.0F, 5.0F, 5.0F),
                PartPose.offset(0.0F, -4.0F, 10.0F));
        PartDefinition p_flame_long_left = root.addOrReplaceChild("flame_long_left",
                CubeListBuilder.create()
                        .texOffs(64, 115).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(3.0F, 13.0F, 12.5F));
        PartDefinition p_flame_long_right = root.addOrReplaceChild("flame_long_right",
                CubeListBuilder.create()
                        .texOffs(64, 115).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-3.0F, 13.0F, 12.5F));
        PartDefinition p_flame_short_left = root.addOrReplaceChild("flame_short_left",
                CubeListBuilder.create()
                        .texOffs(0, 129).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(3.0F, 13.0F, 12.5F));
        PartDefinition p_flame_short_right = root.addOrReplaceChild("flame_short_right",
                CubeListBuilder.create()
                        .texOffs(0, 129).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-3.0F, 13.0F, 12.5F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(MechaSantaRenderState state) {
        super.setupAnim(state);
        float walk = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float age = state.ageInTicks;
        boolean flying = state.phaseTwo;

        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        // Колёса крутятся от пройденного пути.
        for (ModelPart wheel : this.leftWheels) {
            wheel.xRot = walk * 1.2F;
        }
        for (ModelPart wheel : this.rightWheels) {
            wheel.xRot = walk * 1.2F;
        }

        // Во второй стадии добавляются базуки и реактивный ранец с пламенем.
        this.bazookaLeft.visible = flying;
        this.bazookaRight.visible = flying;
        this.jetpack.visible = flying;
        boolean flickerA = (int) (age * 0.8F) % 2 == 0;
        this.flameLongLeft.visible = flying && flickerA;
        this.flameLongRight.visible = flying && !flickerA;
        this.flameShortLeft.visible = flying && !flickerA;
        this.flameShortRight.visible = flying && flickerA;

        // Рывок: при большой скорости лапы-манипуляторы выброшены вперёд (скорость модели растёт только при рывке).
        float dash = Mth.clamp((speed - 0.8F) / 0.2F, 0.0F, 1.0F);
        float sway = Mth.sin(age * 0.08F) * 0.06F;
        this.armLeft.xRot = -1.3F * dash + sway;
        this.armRight.xRot = -1.3F * dash - sway;
        this.armLeft.zRot = -0.08F;
        this.armRight.zRot = 0.08F;

        // Пулемёты ведут огонь: отдача и дрожь стволов.
        float shake = state.aggressive && !flying ? Mth.sin(age * 3.0F) * 0.7F : 0.0F;
        this.gunLeft.z = 11.0F + shake;
        this.gunRight.z = 11.0F - shake;
    }
}
