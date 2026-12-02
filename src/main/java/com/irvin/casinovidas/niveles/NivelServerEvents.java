package com.irvin.casinovidas.niveles;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.minecraft.commands.arguments.EntityArgument;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.DoorBlock;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ButtonBlock;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraft.core.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

import java.util.Set;

public class NivelServerEvents {

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post e) {
        NivelManager.tick(e.getServer());
        NivelEstructuras.tick(e.getServer());
        NivelFinal.tick(e.getServer());
    }

    /** Al ganar el logro de DOPHINE, todos ven la imagen. */
    @SubscribeEvent
    public void onAdvancement(AdvancementEvent.AdvancementEarnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (e.getAdvancement().id().equals(ResourceLocation.fromNamespaceAndPath("casinovidas", "dophine"))) {
            NivelFinal.alGanarLogro(p);
        }
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent e) {
        NivelManager.clearPending();
        NivelEstructuras.limpiar();
        NivelManager.mobsSinSol = false;
        NivelManager.mobsDeDia = false;
        NivelCanon.reset();
        NivelCanon2.reset();
        NivelTareas.reset();
    }

        /** Tareas de matar mobs. */
    @SubscribeEvent
    public void onMobKilled(LivingDeathEvent e) {
        if (e.getEntity().level().isClientSide()) return;
        if (e.getSource().getEntity() instanceof ServerPlayer p) {
            NivelTareas.alMatar(p, e.getEntity());
        }
    }
    
    /** Cambio amarillo 11: cancela una parte de los spawns naturales de animales. */
    private static final float ANIMALES_CANCELADOS = 0.75f; // 0.75 = 3 de cada 4 animales no aparecen

    @SubscribeEvent
    public void onSpawn(FinalizeSpawnEvent e) {
        if (e.getSpawnType() != MobSpawnType.NATURAL) return;
        if (e.getEntity().getType().getCategory() != MobCategory.CREATURE) return;
        if (!NivelManager.active(e.getLevel().getLevel().getServer()).contains("amarillo_11")) return;
        if (e.getLevel().getRandom().nextFloat() < ANIMALES_CANCELADOS) e.setSpawnCancelled(true);
    }

    private static int estructuraAparecer(CommandSourceStack src, ResourceLocation id) {
        String c = NivelEstructuras.aparecerAleatoria(src.getServer(), NivelEstructuras.OVERWORLD, id);
        src.sendSuccess(() -> Component.literal("Estructura " + id + " generándose en " + c), true);
        return 1;
    }

    /** Cambio rojo 7: las puertas hacen daño. */
    @SubscribeEvent
    public void onRightClickDoor(PlayerInteractEvent.RightClickBlock e) {
        if (!NivelCanon2.puertasLetales || e.getLevel().isClientSide()) return;
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()) return;

        BlockState st = e.getLevel().getBlockState(e.getPos());
        if (!(st.getBlock() instanceof DoorBlock door) || !door.type().canOpenByHand()) return;

        p.hurt(p.damageSources().magic(), NivelCanon2.DANO_PUERTA);
    }

        /** Cambio rojo 9: detecta cuando abren el primer cofre del tesoro. */
    @SubscribeEvent
    public void onRightClickTesoro(PlayerInteractEvent.RightClickBlock e) {
        if (e.getLevel().isClientSide() || e.getHand() != InteractionHand.MAIN_HAND) return;
        if (e.getEntity() instanceof ServerPlayer p) NivelTesoro.alAbrirCofre(p, e.getPos());
    }

    private static int estructuraLista(CommandSourceStack src) {
        var regs = NivelEstructurasData.get(src.getServer()).estructuras;
        if (regs.isEmpty()) {
            src.sendSuccess(() -> Component.literal("No hay estructuras registradas"), false);
            return 0;
        }
        for (var r : regs) {
            BlockPos c = r.bb().getCenter();
            src.sendSuccess(() -> Component.literal("#" + r.id() + " " + r.estructura()
                    + " en " + c.getX() + ", " + c.getY() + ", " + c.getZ()), false);
        }
        return regs.size();
    }

    /** Final: reaparecer tras los créditos. */
    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.isEndConquered()) {
            NivelFinal.alReaparecer(p);
        }
    }

    /** Final: entrar al servidor durante la cuenta regresiva o después del cierre. */
    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            NivelFinal.alEntrar(p);
        }
    }

    private static int estructuraBorrar(CommandSourceStack src, int id) {
        var r = NivelEstructurasData.get(src.getServer()).buscar(id);
        if (r == null) {
            src.sendFailure(Component.literal("No existe la estructura #" + id));
            return 0;
        }
        if (!NivelEstructuras.borrar(src.getServer(), r)) {
            src.sendFailure(Component.literal("Esa estructura ya se está borrando"));
            return 0;
        }
        src.sendSuccess(() -> Component.literal("Borrando la estructura #" + id + "..."), true);
        return 1;
    }

    /** Cambio rojo 6: los monstruos también pueden aparecer de día. */
    @SubscribeEvent
    public void onSpawnCheck(MobSpawnEvent.PositionCheck e) {
        if (!NivelManager.mobsDeDia) return;
        if (e.getSpawnType() != MobSpawnType.NATURAL) return;

        Mob mob = e.getEntity();
        if (mob.getType().getCategory() != MobCategory.MONSTER) return;

        ServerLevelAccessor level = e.getLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        if (!level.getLevel().isDay()) return;

        BlockPos pos = mob.blockPosition();
        if (level.getBrightness(LightLayer.BLOCK, pos) > 7) return;

        BlockPos below = pos.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return;

        e.setResult(MobSpawnEvent.PositionCheck.Result.SUCCEED);
    }

    private static int tesoroInfo(CommandSourceStack src) {
        NivelTesoroData d = NivelTesoroData.get(src.getServer());
        if (d.etapa == 0) {
            src.sendSuccess(() -> Component.literal("Todavía no hay cofres colocados"), false);
            return 0;
        }
        BlockPos a = BlockPos.of(d.pos1);
        BlockPos b = BlockPos.of(d.pos2);
        src.sendSuccess(() -> Component.literal("Cofre 1 (mapa): " + a.toShortString()
                + (d.cofre1Abierto ? " [abierto]" : "")), false);
        src.sendSuccess(() -> Component.literal("Cofre 2 (llave): " + b.toShortString()), false);
        return 1;
    }

    /** Tareas de picar bloques. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel().isClientSide()) return;
        if (e.getPlayer() instanceof ServerPlayer p) {
            NivelTareas.alMinar(p, e.getPos(), e.getState());
        }
    }

    /** Recuerda los bloques que ponen los jugadores. */
    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent e) {
        if (e.getLevel().isClientSide()) return;
        if (e.getEntity() instanceof Player) {
            NivelTareas.alColocar(e.getPos());
        }
    }
    
    @SubscribeEvent
    public void onEntityTick(EntityTickEvent.Post e) {
        if (!NivelManager.mobsSinSol) return;
        if (e.getEntity() instanceof Mob mob
                && !mob.level().isClientSide
                && mob.isOnFire()
                && mob.level().isDay()
                && mob.level().canSeeSky(mob.blockPosition())
                && !mob.isInLava()) {
            mob.clearFire();
        }
    }

        /** Tareas de domesticar animales. */
    @SubscribeEvent
    public void onAnimalTame(AnimalTameEvent e) {
        if (e.getAnimal().level().isClientSide()) return;
        if (e.getTamer() instanceof ServerPlayer p) {
            NivelTareas.alDomesticar(p, e.getAnimal());
        }
    }
    
    /** Cambio rojo 4: más creepers eléctricos. */
    @SubscribeEvent
    public void onJoinLevel(EntityJoinLevelEvent e) {
        if (!NivelCanon.creeperElectrico || e.getLevel().isClientSide() || e.loadedFromDisk()) return;
        if (e.getEntity() instanceof Creeper c && !c.isPowered()
                && c.getRandom().nextFloat() < NivelCanon.PROB_CREEPER_ELECTRICO) {
            CompoundTag tag = c.saveWithoutId(new CompoundTag());
            tag.putBoolean("powered", true);
            c.load(tag);
        }
    }

    /** Cambio rojo 4: los botones casi matan. */
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock e) {
        if (!NivelCanon.botonesLetales || e.getLevel().isClientSide()) return;
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()) return;
        if (!(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof ButtonBlock)) return;

        p.hurt(p.damageSources().magic(), p.getMaxHealth() * NivelCanon.DANO_BOTON);
    }
    
    private static int estructuraBorrarTodas(CommandSourceStack src) {
        int n = 0;
        for (var r : List.copyOf(NivelEstructurasData.get(src.getServer()).estructuras)) {
            if (NivelEstructuras.borrar(src.getServer(), r)) n++;
        }
        int total = n;
        src.sendSuccess(() -> Component.literal("Borrando " + total + " estructuras..."), true);
        return n;
    }

    private static int baseAgregar(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        NivelEstructurasData d = NivelEstructurasData.get(src.getServer());
        d.bases.add(p.blockPosition().asLong());
        d.setDirty();
        src.sendSuccess(() -> Component.literal("Base registrada en " + p.blockPosition().toShortString()), true);
        return 1;
    }

    private static int baseLista(CommandSourceStack src) {
        var bases = NivelEstructurasData.get(src.getServer()).bases;
        if (bases.isEmpty()) {
            src.sendSuccess(() -> Component.literal("No hay bases registradas"), false);
            return 0;
        }
        for (long b : bases) {
            src.sendSuccess(() -> Component.literal("Base en " + BlockPos.of(b).toShortString()), false);
        }
        return bases.size();
    }

    private static int baseLimpiar(CommandSourceStack src) {
        NivelEstructurasData d = NivelEstructurasData.get(src.getServer());
        d.bases.clear();
        d.setDirty();
        src.sendSuccess(() -> Component.literal("Bases borradas"), true);
        return 1;
    }
    
    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("nivel")
                .requires(src -> src.hasPermission(2));

        // /nivel verde cambio1, /nivel amarillo cambio2, ...
        for (NivelColor c : NivelColor.values()) {
            LiteralArgumentBuilder<CommandSourceStack> colorNode = Commands.literal(c.id);
            for (NivelEvents.Def d : NivelEvents.of(c)) {
                colorNode.then(Commands.literal("cambio" + d.numero())
                        .executes(ctx -> run(ctx.getSource(), d)));
            }
            root.then(colorNode);
        }
        root.then(Commands.literal("estructura")
                .then(Commands.literal("lista").executes(ctx -> estructuraLista(ctx.getSource())))
                .then(Commands.literal("aparecer")
                        .then(Commands.argument("id", ResourceLocationArgument.id())
                                .suggests((c, b) -> SharedSuggestionProvider.suggestResource(
                                        c.getSource().registryAccess().registryOrThrow(Registries.STRUCTURE).keySet(), b))
                                .executes(ctx -> estructuraAparecer(ctx.getSource(),
                                        ResourceLocationArgument.getId(ctx, "id")))))
                .then(Commands.literal("borrar")
                        .then(Commands.literal("todas").executes(ctx -> estructuraBorrarTodas(ctx.getSource())))
                        .then(Commands.argument("n", IntegerArgumentType.integer(1))
                                .executes(ctx -> estructuraBorrar(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx, "n"))))));

        root.then(Commands.literal("base")
                .then(Commands.literal("agregar").executes(ctx -> baseAgregar(ctx.getSource())))
                .then(Commands.literal("lista").executes(ctx -> baseLista(ctx.getSource())))
                .then(Commands.literal("limpiar").executes(ctx -> baseLimpiar(ctx.getSource()))));
        root.then(Commands.literal("lista").executes(ctx -> lista(ctx.getSource())));

        root.then(Commands.literal("tarea")
                .then(Commands.literal("completar")
                        .then(Commands.argument("jugador", EntityArgument.player())
                                .then(Commands.argument("tarea", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(NivelTareas.claves(), b))
                                        .executes(ctx -> tareaCompletar(ctx.getSource(),
                                                EntityArgument.getPlayer(ctx, "jugador"),
                                                StringArgumentType.getString(ctx, "tarea")))))));

        // /tareas lo puede usar cualquier jugador
        e.getDispatcher().register(Commands.literal("tareas")
                .executes(ctx -> tareasJugador(ctx.getSource())));

        root.then(Commands.literal("final")
                .then(Commands.literal("pozo")
                        .then(Commands.argument("desde", BlockPosArgument.blockPos())
                                .then(Commands.argument("hasta", BlockPosArgument.blockPos())
                                        .executes(ctx -> finalPozo(ctx.getSource(),
                                                BlockPosArgument.getBlockPos(ctx, "desde"),
                                                BlockPosArgument.getBlockPos(ctx, "hasta"))))))
                .then(Commands.literal("estado").executes(ctx -> finalEstado(ctx.getSource())))
                .then(Commands.literal("logro")
                        .then(Commands.argument("jugador", EntityArgument.player())
                                .executes(ctx -> finalLogro(ctx.getSource(), EntityArgument.getPlayer(ctx, "jugador")))))
                .then(Commands.literal("imagen")
                        .executes(ctx -> {
                            NivelFinal.mostrarImagen(ctx.getSource().getServer());
                            return 1;
                        })
                        .then(Commands.literal("reiniciar").executes(ctx -> {
                            NivelFinal.reiniciarImagen(ctx.getSource().getServer());
                            ctx.getSource().sendSuccess(() -> Component.literal("La imagen de DOPHINE volverá a salir con el próximo logro"), true);
                            return 1;
                        })))
                .then(Commands.literal("iniciar").executes(ctx -> {
                    NivelFinal.iniciarCreditos(ctx.getSource().getServer());
                    return 1;
                }))
                .then(Commands.literal("fin").executes(ctx -> {
                    NivelFinal.terminar(ctx.getSource().getServer());
                    return 1;
                })));
        
        root.then(Commands.literal("tesoro")
                .then(Commands.literal("info").executes(ctx -> tesoroInfo(ctx.getSource()))));
        e.getDispatcher().register(root);
    }

        @SubscribeEvent
    public void onTravel(EntityTravelToDimensionEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel level)) return;
        String dim = e.getDimension().location().toString();
        if (NivelDims.isOpen(level.getServer(), dim)) return;

        e.setCanceled(true);
        if (e.getEntity() instanceof ServerPlayer p) {
            p.displayClientMessage(Component.literal("Esta dimensión está cerrada por ahora"), true);
        }
    }

        private static int tareaCompletar(CommandSourceStack src, ServerPlayer p, String key) {
        int r = NivelTareas.completarManual(src.getServer(), p, key);
        switch (r) {
            case 1 -> src.sendSuccess(() -> Component.literal("Tarea " + key + " completada para " + p.getName().getString()), true);
            case -1 -> src.sendFailure(Component.literal("Ese jugador ya completó esa tarea"));
            case -2 -> src.sendFailure(Component.literal("Ese cambio todavía no está activo"));
            default -> src.sendFailure(Component.literal("No existe la tarea " + key));
        }
        return r == 1 ? 1 : 0;
    }

    private static int finalPozo(CommandSourceStack src, BlockPos a, BlockPos b) {
        NivelFinalData d = NivelFinalData.get(src.getServer());
        d.pozo = new int[]{
                Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()),
                Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ())};
        d.pozoDim = src.getLevel().dimension().location().toString();
        d.tienePozo = true;
        d.setDirty();
        String dimTxt = d.pozoDim;
        src.sendSuccess(() -> Component.literal("Zona del pozo guardada en " + dimTxt), true);
        return 1;
    }

    private static int finalEstado(CommandSourceStack src) {
        NivelFinalData d = NivelFinalData.get(src.getServer());
        int con = 0;
        int total = 0;
        for (ServerPlayer p : src.getServer().getPlayerList().getPlayers()) {
            if (p.isSpectator() || p.isCreative()) continue;
            total++;
            if (NivelFinal.tieneLogro(p)) con++;
        }
        String texto = "Fase " + d.fase + " (0 misión, 1 créditos, 2 cuenta regresiva, 3 terminado)"
                + " | pozo: " + (d.tienePozo ? "definido" : "SIN DEFINIR")
                + " | con logro: " + con + "/" + total
                + (d.fase == 2 ? " | restan " + Math.max(0, d.finMs - System.currentTimeMillis()) / 1000 + " s" : "");
        src.sendSuccess(() -> Component.literal(texto), false);
        return 1;
    }

    private static int finalLogro(CommandSourceStack src, ServerPlayer p) {
        NivelFinal.darLogro(p);
        src.sendSuccess(() -> Component.literal("Logro dado a " + p.getName().getString()), true);
        return 1;
    }
    
    private static int tareasJugador(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Set<String> activos = NivelManager.active(src.getServer());
        int n = 0;
        for (String key : NivelTareas.claves()) {
            if (!activos.contains(key)) continue;
            NivelTareas.Tarea t = NivelTareas.get(key);
            String progreso = NivelTareas.progreso(src.getServer(), p, t);
            src.sendSuccess(() -> Component.literal("- " + t.resumen() + ": " + progreso
                    + " (" + t.monedas() + " monedas)"), false);
            n++;
        }
        if (n == 0) src.sendSuccess(() -> Component.literal("No hay tareas activas"), false);
        return n;
    }
    
    private static int run(CommandSourceStack src, NivelEvents.Def d) {
        if (!NivelManager.activate(src.getServer(), d)) {
            src.sendFailure(Component.literal("Ese cambio ya está activo o en camino"));
            return 0;
        }
        return 1;
    }

    private static int lista(CommandSourceStack src) {
        Set<String> act = NivelManager.active(src.getServer());
        if (act.isEmpty()) {
            src.sendSuccess(() -> Component.literal("No hay cambios activos"), false);
            return 0;
        }
        for (NivelEvents.Def d : NivelEvents.ALL) {
            if (act.contains(d.key())) {
                src.sendSuccess(() -> Component.literal("[" + d.color().id + " cambio" + d.numero() + "] " + d.titulo()), false);
            }
        }
        return act.size();
    }
}
