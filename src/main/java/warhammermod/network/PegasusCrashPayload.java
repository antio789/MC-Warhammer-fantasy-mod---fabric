package warhammermod.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import warhammermod.utils.reference;

/**
 * Client -> server: the ridden pegasus crashed into a wall while gliding.
 * The client simulates the glide (client-authoritative), so it detects the
 * impact and reports the damage; the server applies it authoritatively.
 */
public record PegasusCrashPayload(float damage) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PegasusCrashPayload> TYPE =
            new CustomPacketPayload.Type<>(reference.location("pegasus_crash"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PegasusCrashPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeFloat(payload.damage()),
            buf -> new PegasusCrashPayload(buf.readFloat()));

    @Override
    public CustomPacketPayload.Type<PegasusCrashPayload> type() {
        return TYPE;
    }
}
