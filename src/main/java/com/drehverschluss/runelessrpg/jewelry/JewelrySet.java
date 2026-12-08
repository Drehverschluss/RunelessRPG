package com.drehverschluss.runelessrpg.jewelry;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The two sets of ring and amulet. */
public enum JewelrySet {
    /** Casts add charges that give overcharge ({@link Ascendance}). */
    ASCENDANT("ascendant", 0xC77DFF),
    /** Missing mana is paid with health ({@link Bloodprice}). */
    BLOODPRICE("bloodprice", 0xE5484D);

    private final String id;
    private final int color;

    JewelrySet(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String id() {
        return id;
    }

    /** Color of the set name and the active bonus in tooltips. */
    public int color() {
        return color;
    }

    public List<JewelryPiece> pieces() {
        return JewelryPiece.ALL.stream().filter(piece -> piece.set() == this).toList();
    }

    /** Set bonus switched on (server config). */
    boolean enabled() {
        return this == ASCENDANT ? JewelryConfig.ASCENDANT_ENABLED.get() : JewelryConfig.BLOODPRICE_ENABLED.get();
    }

    /** @return the set with this id, null for an empty or unknown one */
    @Nullable
    public static JewelrySet byId(String id) {
        for (JewelrySet set : values()) {
            if (set.id.equals(id)) {
                return set;
            }
        }
        return null;
    }
}
