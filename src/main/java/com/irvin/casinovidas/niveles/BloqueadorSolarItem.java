package com.irvin.casinovidas.niveles;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Se aplica y da protección contra el sol (cambio rojo 4). Cada aplicación gasta 1 de durabilidad. */
public class BloqueadorSolarItem extends Item {

    public BloqueadorSolarItem(Properties props) {
        super(props);
    }

    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer sp) {
            NivelCanon.aplicarBloqueador(sp);
            level.playSound(null, sp.blockPosition(), SoundEvents.HONEYCOMB_WAX_ON, SoundSource.PLAYERS, 1.0f, 1.0f);
            stack.hurtAndBreak(1, sp, LivingEntity.getSlotForHand(sp.getUsedItemHand()));
        }
        return stack;
    }
}
