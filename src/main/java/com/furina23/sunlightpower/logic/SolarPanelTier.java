package com.furina23.sunlightpower.logic;

/** A panel's registry IDs and multiplier over the blue panel's configured stats. */
public enum SolarPanelTier {
    BLUE("solar_panel", "solar_panel_i", 1),
    GREEN("solar_panel_green", "solar_panel_ii", 2),
    RED("solar_panel_red", "solar_panel_iii", 4),
    ORANGE("solar_panel_orange", "solar_panel_iv", 8),
    GOLD("solar_panel_gold", "solar_panel_v", 16);

    private final String blockId;
    private final String itemId;
    private final int multiplier;

    SolarPanelTier(String blockId, String itemId, int multiplier) {
        this.blockId = blockId;
        this.itemId = itemId;
        this.multiplier = multiplier;
    }

    public String blockId() {
        return blockId;
    }

    public String itemId() {
        return itemId;
    }

    public long scale(long base) {
        return base > Long.MAX_VALUE / multiplier ? Long.MAX_VALUE : base * multiplier;
    }
}
