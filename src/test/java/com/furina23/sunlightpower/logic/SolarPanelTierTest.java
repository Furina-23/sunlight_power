package com.furina23.sunlightpower.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SolarPanelTierTest {
    @Test
    void itemIdsUseLowercaseRomanNumeralsAndBlockIdsStayUnchanged() {
        String[] blockIds = {"solar_panel", "solar_panel_green", "solar_panel_red", "solar_panel_orange", "solar_panel_gold"};
        String[] itemIds = {"solar_panel_i", "solar_panel_ii", "solar_panel_iii", "solar_panel_iv", "solar_panel_v"};
        SolarPanelTier[] tiers = SolarPanelTier.values();
        assertEquals(itemIds.length, tiers.length);
        for (int i = 0; i < tiers.length; i++) {
            assertEquals(blockIds[i], tiers[i].blockId());
            assertEquals(itemIds[i], tiers[i].itemId());
        }
    }

    @Test
    void successiveTiersDoubleAllThreeConfiguredStats() {
        SolarPanelTier[] tiers = SolarPanelTier.values();
        assertEquals(5, tiers.length);
        long generation = 8;
        long capacity = 8000;
        long output = 16;
        for (SolarPanelTier tier : tiers) {
            assertEquals(generation, tier.scale(8), tier.blockId());
            assertEquals(capacity, tier.scale(8000), tier.blockId());
            assertEquals(output, tier.scale(16), tier.blockId());
            assertEquals(generation / 4, SolarGeneration.calculateOtherDimension(tier.scale(8)), tier.blockId());
            generation *= 2;
            capacity *= 2;
            output *= 2;
        }
    }

    @Test
    void zeroLimitsStayDisabledAndLargeLimitsDoNotOverflow() {
        assertEquals(0, SolarPanelTier.GOLD.scale(0));
        assertEquals(Long.MAX_VALUE, SolarPanelTier.GOLD.scale(Long.MAX_VALUE));
        assertEquals(Long.MAX_VALUE, SolarPanelTier.GOLD.scale(Long.MAX_VALUE / 16 + 1));
        assertEquals(Long.MAX_VALUE - 15, SolarPanelTier.GOLD.scale(Long.MAX_VALUE / 16));
    }
}
