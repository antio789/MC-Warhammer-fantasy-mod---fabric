package warhammermod.Commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * /allparticles - showcase command: plays every registered "simple" particle one block
 * above the executor, one every TICKS_BETWEEN ticks, and messages what is playing.
 * /allparticles stop - cancels. Works from console too (position = command position,
 * messages go to the log). Parameterized particles (block/dust/item/...) need options
 * and are skipped; their count is reported.
 */
public class AllParticlesCommand {

    private static final int TICKS_BETWEEN = 10;
    private static final Map<UUID, Queue> ACTIVE = new LinkedHashMap<>();
    private static int tick;

    private static final class Queue {
        final @Nullable UUID playerUUID; // null = console, fixed position
        final Vec3 pos;
        final List<SimpleParticleType> types;
        final List<String> ids;
        int index;

        Queue(@Nullable UUID playerUUID, Vec3 pos, List<SimpleParticleType> types, List<String> ids) {
            this.playerUUID = playerUUID;
            this.pos = pos;
            this.types = types;
            this.ids = ids;
        }
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("allparticles")
                        .executes(ctx -> start(ctx.getSource()))
                        .then(Commands.literal("stop").executes(ctx -> stop(ctx.getSource())))));
        ServerTickEvents.END_SERVER_TICK.register(AllParticlesCommand::tick);
    }

    private static int start(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayer();
        Vec3 pos = player != null ? player.position() : source.getPosition();
        List<SimpleParticleType> types = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        int skipped = 0;
        for (ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE) {
            if (type instanceof SimpleParticleType simple) {
                types.add(simple);
                ids.add(String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(type)));
            } else {
                skipped++;
            }
        }
        UUID key = player != null ? player.getUUID() : UUID.randomUUID();
        ACTIVE.put(key, new Queue(player != null ? player.getUUID() : null, pos, types, ids));
        message(source.getServer(), player, Component.literal(
                "Playing " + types.size() + " simple particles one block above you, one every "
                        + TICKS_BETWEEN + " ticks (" + skipped + " parameterized particles skipped). /allparticles stop to cancel."));
        return types.size();
    }

    private static int stop(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        UUID key = player != null ? player.getUUID() : null;
        // console: stop the single running showcase if any
        boolean removed = false;
        if (key != null) {
            removed = ACTIVE.remove(key) != null;
        } else if (!ACTIVE.isEmpty()) {
            ACTIVE.clear();
            removed = true;
        }
        message(source.getServer(), player, Component.literal(removed ? "Stopped particle showcase." : "No showcase running."));
        return removed ? 1 : 0;
    }

    private static void tick(MinecraftServer server) {
        if (++tick % TICKS_BETWEEN != 0 || ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Queue>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Queue q = it.next().getValue();
            ServerPlayer player = q.playerUUID == null ? null : server.getPlayerList().getPlayer(q.playerUUID);
            Vec3 pos = player != null ? player.position() : q.pos;
            if (player == null && q.playerUUID != null) {
                it.remove(); // player left
                continue;
            }
            if (q.index >= q.types.size()) {
                message(server, player, Component.literal("Done - played all " + q.types.size() + " particles."));
                it.remove();
                continue;
            }
            SimpleParticleType type = q.types.get(q.index);
            String id = q.ids.get(q.index);
            ServerLevel level = player != null ? (ServerLevel) player.level() : server.overworld();
            level.sendParticles(type, pos.x, pos.y + 1.0, pos.z, 5, 0.3, 0.3, 0.3, 0.0);
            message(server, player, Component.literal(id + "  (" + (q.index + 1) + "/" + q.types.size() + ")"));
            q.index++;
        }
    }

    private static void message(MinecraftServer server, @Nullable ServerPlayer player, Component text) {
        if (player != null) {
            player.sendSystemMessage(text);
        } else {
            server.createCommandSourceStack().sendSystemMessage(text);
        }
    }
}
