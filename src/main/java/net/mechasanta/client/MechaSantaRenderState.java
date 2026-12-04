package net.mechasanta.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Состояние для отрисовки: идёт ли огонь из пулемётов и вторая ли стадия (базуки и ранец). */
public class MechaSantaRenderState extends LivingEntityRenderState {
    public boolean aggressive;
    public boolean phaseTwo;
}
