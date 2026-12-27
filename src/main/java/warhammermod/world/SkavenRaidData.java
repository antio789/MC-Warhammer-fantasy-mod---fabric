package warhammermod.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import warhammermod.utils.reference;

public class SkavenRaidData extends SavedData {
    private static final Codec<SkavenRaidData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.listOf().optionalFieldOf("raid_ids", List.of()).forGetter(data -> List.copyOf(data.raidIds))
    ).apply(instance, ids -> new SkavenRaidData(new HashSet<>(ids))));
    private static final SavedDataType<SkavenRaidData> TYPE = new SavedDataType<>(
            reference.location("skaven_raids"), SkavenRaidData::new, CODEC, DataFixTypes.SAVED_DATA_RAIDS);
    private static final ThreadLocal<Boolean> CREATING_SKAVEN_RAID = ThreadLocal.withInitial(() -> false);

    private final Set<Integer> raidIds;

    public SkavenRaidData() {
        this(new HashSet<>());
    }

    private SkavenRaidData(Set<Integer> raidIds) {
        this.raidIds = raidIds;
    }

    public static void beginSkavenRaidCreation() {
        CREATING_SKAVEN_RAID.set(true);
    }

    public static void endSkavenRaidCreation() {
        CREATING_SKAVEN_RAID.remove();
    }

    public static boolean isCreatingSkavenRaid() {
        return CREATING_SKAVEN_RAID.get();
    }

    public static void mark(ServerLevel level, Raid raid) {
        int id = level.getRaids().getId(raid).orElse(-1);
        if (id < 0) {
            return;
        }
        SkavenRaidData data = level.getDataStorage().computeIfAbsent(TYPE);
        if (data.raidIds.add(id)) {
            data.setDirty();
        }
    }

    public static boolean isSkavenRaid(ServerLevel level, Raid raid) {
        int id = level.getRaids().getId(raid).orElse(-1);
        if (id < 0) {
            return false;
        }
        SkavenRaidData data = level.getDataStorage().get(TYPE);
        return data != null && data.raidIds.contains(id);
    }
}
