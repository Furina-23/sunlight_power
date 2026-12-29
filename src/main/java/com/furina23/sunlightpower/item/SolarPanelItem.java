package com.furina23.sunlightpower.item;

import com.furina23.sunlightpower.SunlightPower;
import com.furina23.sunlightpower.block.SolarPanelBlock;
import com.furina23.sunlightpower.logic.SolarPanelTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class SolarPanelItem extends BlockItem {
    private final SolarPanelTier tier;

    public SolarPanelItem(SolarPanelBlock block, Properties properties) {
        super(block, properties);
        this.tier = block.tier();
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sunlight_power.generation", tier.scale(SunlightPower.CONFIG.generationPerTick))
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.sunlight_power.capacity", tier.scale(SunlightPower.CONFIG.capacity))
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.sunlight_power.output", tier.scale(SunlightPower.CONFIG.maxOutputPerSide))
                .withStyle(ChatFormatting.GRAY));
    }
}
