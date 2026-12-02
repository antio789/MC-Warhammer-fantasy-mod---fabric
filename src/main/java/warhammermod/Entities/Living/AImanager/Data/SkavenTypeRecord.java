package warhammermod.Entities.Living.AImanager.Data;

import java.util.List;
import warhammermod.utils.reference;

/**
 * Per-skaven-type properties, previously parallel lists in SkavenEntity
 * (Types / SkavenSize / Spawnchance / reinforcementchance / firerate).
 * Order matters: the index in {@link #ALL} is the equipment-table index in
 * SkavenEntity.getSkavenEquipment().
 */
public record SkavenTypeRecord(String name, float size, int spawnChance, float reinforcementChance, int fireRate) {

    public static final SkavenTypeRecord SLAVE = new SkavenTypeRecord(reference.slave, 1F, 57, 0.08F, 28);
    public static final SkavenTypeRecord CLANRAT = new SkavenTypeRecord(reference.clanrat, 1.7F / 1.6F, 33, 0.1F, 38);
    public static final SkavenTypeRecord STORMVERMIN = new SkavenTypeRecord(reference.stormvermin, 1.8F / 1.6F, 5, 0.14F, 0);
    public static final SkavenTypeRecord GUTTER_RUNNER = new SkavenTypeRecord(reference.gutter_runner, 1.7F / 1.6F, 2, 0F, 0);
    public static final SkavenTypeRecord GLOBADIER = new SkavenTypeRecord(reference.globadier, 1.7F / 1.6F, 2, 0.08F, 55);
    public static final SkavenTypeRecord RATLING_GUNNER = new SkavenTypeRecord(reference.ratling_gunner, 1.7F / 1.6F, 1, 0.11F, 5);

    public static final List<SkavenTypeRecord> ALL = List.of(SLAVE, CLANRAT, STORMVERMIN, GUTTER_RUNNER, GLOBADIER, RATLING_GUNNER);

    public static SkavenTypeRecord byName(String name) {
        for (SkavenTypeRecord type : ALL) {
            if (type.name().equals(name)) {
                return type;
            }
        }
        return SLAVE;
    }

    public int index() {
        return ALL.indexOf(this);
    }
}
