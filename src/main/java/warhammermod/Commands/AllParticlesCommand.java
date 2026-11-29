package warhammermod.Commands;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * /allparticles - one-shot showcase: spawns every registered "simple" particle at the
 * same time, 2 blocks above the executor, laid out along +X with 2 blocks between each
 * (particle i at x + 2*i, y + 2, z unchanged), in registry order. The full ordered
 * id list is written to the server log so you can see which particle sits where.
 * Parameterized particles (block/dust/item/...) need options and are skipped.
 * Works from the console too (position = command position).
 */
public class AllParticlesCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("allparticles")
                        .executes(ctx -> start(ctx.getSource()))));
    }

    private static int start(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        Vec3 pos = player != null ? player.position() : source.getPosition();
        ServerLevel level = player != null ? (ServerLevel) player.level() : source.getServer().overworld();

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

        StringBuilder log = new StringBuilder("allparticles layout (index: id @ x+2*index, y+2):\n");
        for (int i = 0; i < types.size(); i++) {
            level.sendParticles(types.get(i), pos.x + 2.0 * i, pos.y + 2.0, pos.z, 8, 0.15, 0.15, 0.15, 0.0);
            log.append(i).append(": ").append(ids.get(i)).append('\n');
        }
        // full ordered list to the server log / console
        source.getServer().createCommandSourceStack().sendSystemMessage(Component.literal(log.toString()));

        Component summary = Component.literal("Spawned " + types.size() + " simple particles 2 blocks above, spaced 2 apart along +X "
                + "(from x+0 to x+" + (2 * (types.size() - 1)) + ", registry order - full list in the server log). "
                + skipped + " parameterized particles skipped (need options).");
        if (player != null) {
            player.sendSystemMessage(summary);
        } else {
            source.sendSystemMessage(summary);
        }
        return types.size();
    }
}
