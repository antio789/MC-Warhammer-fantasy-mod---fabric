package warhammermod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import warhammermod.world.SkavenPatrolSpawner;
import warhammermod.Entities.Living.PegasusEntity;
import warhammermod.network.PegasusCrashPayload;

import warhammermod.Enchantements.ModEnchantements;
import warhammermod.Items.ItemsInit;
import warhammermod.utils.Registry.Entityinit;
import warhammermod.utils.Registry.WHRegistry;

public class mainInit implements ModInitializer {
    @Override
    public void onInitialize() {
        ItemsInit.registeritems();
        Entityinit.initializeEntities();
        WHRegistry.initialize();
        ModEnchantements.initialize();

        SkavenPatrolSpawner skavenPatrolSpawner = new SkavenPatrolSpawner();
        ServerTickEvents.START_LEVEL_TICK.register(level -> skavenPatrolSpawner.tick(level, level.isSpawningMonsters()));

        PayloadTypeRegistry.serverboundPlay().register(PegasusCrashPayload.TYPE, PegasusCrashPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PegasusCrashPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player != null && player.getVehicle() instanceof PegasusEntity pegasus) {
                    pegasus.hurt(pegasus.damageSources().flyIntoWall(), payload.damage());
                }
            });
        });
    }
}
