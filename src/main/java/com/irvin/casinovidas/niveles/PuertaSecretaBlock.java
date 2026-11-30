package com.irvin.casinovidas.niveles;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Puerta secreta del Spawn: con la llave en la mano, se abren todos los bloques conectados. */
public class PuertaSecretaBlock extends Block {
    public static final MapCodec<PuertaSecretaBlock> CODEC = simpleCodec(PuertaSecretaBlock::new);

    /** Máximo de bloques conectados que se abren de una vez. */
    private static final int MAX_BLOQUES = 256;

    public PuertaSecretaBlock(Properties props) {
        super(props);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(NivelItems.LLAVE_SECRETA.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            abrir(level, pos, player, stack);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.literal("Está sellada. Necesitas la llave secreta.")
                    .withStyle(ChatFormatting.GRAY), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void abrir(Level level, BlockPos origen, Player player, ItemStack llave) {
        Set<BlockPos> grupo = new HashSet<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        grupo.add(origen);
        cola.add(origen);

        while (!cola.isEmpty() && grupo.size() < MAX_BLOQUES) {
            BlockPos p = cola.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (grupo.contains(n)) continue;
                if (level.getBlockState(n).getBlock() instanceof PuertaSecretaBlock) {
                    grupo.add(n);
                    cola.add(n);
                }
            }
        }

        for (BlockPos p : grupo) {
            level.destroyBlock(p, false);
        }

        if (!player.getAbilities().instabuild) {
            llave.shrink(1);
        }

        if (level.getServer() != null) {
            level.getServer().getPlayerList().broadcastSystemMessage(
                    Component.literal("¡La puerta secreta del Spawn se ha abierto!")
                            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
        }
    }
}
