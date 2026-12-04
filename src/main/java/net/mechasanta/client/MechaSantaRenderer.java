package net.mechasanta.client;

import net.mechasanta.MechaSantaMod;
import net.mechasanta.entity.MechaSanta;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class MechaSantaRenderer extends MobRenderer<MechaSanta, MechaSantaRenderState, MechaSantaModel> {
    private static final Identifier TEXTURE = MechaSantaMod.id("textures/entity/mecha_santa.png");

    public MechaSantaRenderer(EntityRendererProvider.Context context) {
        // Модель запекается напрямую, без регистрации слоя: так меньше зависимостей от API Fabric.
        super(context, new MechaSantaModel(MechaSantaModel.createBodyLayer().bakeRoot()), 1.8F);
    }

    @Override
    public MechaSantaRenderState createRenderState() {
        return new MechaSantaRenderState();
    }

    @Override
    public void extractRenderState(MechaSanta entity, MechaSantaRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
        // Стадия считается по здоровью: оно синхронизируется с клиентом само, отдельные данные не нужны.
        state.phaseTwo = entity.isPhaseTwo();
    }

    @Override
    public Identifier getTextureLocation(MechaSantaRenderState state) {
        return TEXTURE;
    }
}
