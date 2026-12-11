package com.irvin.casinovidas.tienda;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** NPC vendedor: no se mueve, no recibe daño y al hacerle clic derecho abre su tienda. */
public class TiendaNpc extends Mob {
    public static final String TIENDA_POR_DEFECTO = "default";

    private String tienda = TIENDA_POR_DEFECTO;

    public TiendaNpc(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(1, new RandomLookAroundGoal(this));
    }

    public String getTienda() {
        return tienda;
    }

    public void setTienda(String id) {
        this.tienda = (id == null || id.isBlank()) ? TIENDA_POR_DEFECTO : id;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level().isClientSide && player instanceof ServerPlayer sp) {
            TiendaServer.abrir(sp, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Inmune a todo salvo /kill, el vacío y jugadores en creativo (para poder quitarlo). */
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || (source.getEntity() instanceof Player p && p.getAbilities().instabuild)) {
            return super.isInvulnerableTo(source);
        }
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    /**
     * /summon (y cargar NBT) deja PersistenceRequired en false y el mob despawnea al alejarte.
     * Se fuerza siempre a true y se anula el chequeo de despawn.
     */
    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    @Override
    public void checkDespawn() {
        // nunca despawnea
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Shop", tienda);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Shop", 8)) setTienda(tag.getString("Shop"));
        setPersistenceRequired();
    }
}
