package warhammermod.Commands;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

/**
 * /particleblocks - places one repeating command block per registered "simple" particle,
 * laid out 2 blocks above the executor and 2 blocks apart along +X (particle i at
 * x+2*i, y+2). Each block is Always Active and runs `particle <id> ~ ~ ~` every tick,
 * so the whole row shows every particle continuously. The ordered list is logged.
 * /particleblocks clear - removes the row again.
 * Parameterized particles (block/dust/item/...) need options and are skipped.
 * Requires moderator permissions (like /setblock).
 */
public class ParticleBlocksCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("particleblocks")
                        .requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                        .executes(ctx -> place(ctx.getSource()))
                        .then(Commands.literal("clear").executes(ctx -> clear(ctx.getSource())))));
    }

    private static List<SimpleParticleType> simpleParticles(List<String> idsOut) {
        List<SimpleParticleType> types = new ArrayList<>();
        for (ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE) {
            if (type instanceof SimpleParticleType simple) {
                types.add(simple);
                idsOut.add(String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(type)));
            }
        }
        return types;
    }

    private static int place(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos base = BlockPos.containing(source.getPosition());
        List<String> ids = new ArrayList<>();
        List<SimpleParticleType> types = simpleParticles(ids);
        int skipped = BuiltInRegistries.PARTICLE_TYPE.size() - types.size();

        StringBuilder log = new StringBuilder("particleblocks layout (index: id @ blockpos):\n");
        for (int i = 0; i < types.size(); i++) {
            BlockPos p = base.offset(2 * i, 2, 0);
            level.setBlock(p, Blocks.REPEATING_COMMAND_BLOCK.defaultBlockState(), 3);
            if (level.getBlockEntity(p) instanceof CommandBlockEntity cb) {
                cb.getCommandBlock().setCommand("particle " + ids.get(i) + " ~ ~ ~");
                cb.setAutomatic(true); // "Always Active": runs every tick without redstone
                cb.setChanged();
            }
            log.append(i).append(": ").append(ids.get(i)).append(" @ ").append(p.toShortString()).append('\n');
        }
        source.getServer().createCommandSourceStack().sendSystemMessage(Component.literal(log.toString()));
        source.sendSystemMessage(Component.literal("Placed " + types.size() + " repeating command blocks 2 blocks above, 2 apart along +X "
                + "(x+0 to x+" + (2 * (types.size() - 1)) + ", y+2), each running /particle <id> ~ ~ ~ every tick. "
                + skipped + " parameterized particles skipped. /particleblocks clear removes the row."));
        return types.size();
    }

    private static int clear(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos base = BlockPos.containing(source.getPosition());
        List<String> ids = new ArrayList<>();
        int n = simpleParticles(ids).size();
        for (int i = 0; i < n; i++) {
            level.setBlock(base.offset(2 * i, 2, 0), Blocks.AIR.defaultBlockState(), 3);
        }
        source.sendSystemMessage(Component.literal("Removed " + n + " command blocks."));
        return n;
    }
}
