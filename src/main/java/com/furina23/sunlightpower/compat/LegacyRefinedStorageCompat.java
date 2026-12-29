package com.furina23.sunlightpower.compat;

import com.furina23.sunlightpower.SunlightPower;
import com.furina23.sunlightpower.block.entity.SolarPanelBlockEntity;
import com.furina23.sunlightpower.logic.SolarEnergyBuffer;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/** Fallback for Refined Storage Fabric builds that only publish their own energy lookups. */
final class LegacyRefinedStorageCompat {
    private LegacyRefinedStorageCompat() { }

    static long transfer(SolarPanelBlockEntity panel, BlockEntity target, Direction side, long gameTime, long amount) {
        Api api = OptionalApi.INSTANCE;
        if (api == null) return 0;
        SolarEnergyBuffer buffer = panel.getEnergyBuffer();
        long limit = panel.getMaxOutputPerSide();
        int channel = side.ordinal();
        long offered = Math.min(amount, buffer.getAvailableOutput(channel, gameTime, limit));
        if (offered <= 0) return 0;
        Object storage = api.blocks.find(panel.getLevel(), target.getBlockPos(), target.getBlockState(),
                target, side.getOpposite());
        // The legacy API is non-transactional. Debit only what it accepted, on the server tick thread.
        int accepted = api.receive(storage, offered);
        return buffer.extract(channel, gameTime, accepted, limit, null);
    }

    static boolean canChargeItem(ItemStack stack) {
        Api api = OptionalApi.INSTANCE;
        return api != null && api.canReceive(api.items.find(stack, null));
    }

    static long chargeItem(SolarPanelBlockEntity panel, long amount) {
        Api api = OptionalApi.INSTANCE;
        if (api == null) return 0;
        // Legacy item storage attaches to the supplied stack. Only publish the changed copy after the debit commits.
        ItemStack updated = panel.getChargingStack().copy();
        Object storage = api.items.find(updated, null);
        if (storage == null) return 0;
        long accepted = panel.getEnergyBuffer().transferToItem(amount, (offered, transaction) -> api.receive(storage, offered));
        if (accepted > 0) panel.setChargingStack(updated);
        return accepted;
    }

    private static final class OptionalApi {
        private static final Api INSTANCE = discover();

        private static Api discover() {
            if (!FabricLoader.getInstance().isModLoaded("refinedstorage")) return null;
            try {
                Class<?> type = Class.forName("com.refinedmods.refinedstorage.transfer.energy.IEnergyStorage");
                Method canReceive = type.getMethod("canReceive");
                Method receiveEnergy = type.getMethod("receiveEnergy", int.class, boolean.class);
                if (canReceive.getReturnType() != boolean.class || receiveEnergy.getReturnType() != int.class) return null;
                return new Api(
                        BlockApiLookup.get(new ResourceLocation("refinedstorage", "energy_storage"), type, Direction.class),
                        ItemApiLookup.get(new ResourceLocation("refinedstorage", "item_energy_storage"), type, Void.class),
                        canReceive, receiveEnergy);
            } catch (ReflectiveOperationException | IllegalArgumentException | LinkageError incompatible) {
                SunlightPower.LOGGER.debug("未找到兼容的精致存储旧版能量接口", incompatible);
                return null;
            }
        }
    }

    private record Api(BlockApiLookup<?, Direction> blocks, ItemApiLookup<?, Void> items,
                       Method canReceiveMethod, Method receiveEnergyMethod, AtomicBoolean warned) {
        private Api(BlockApiLookup<?, Direction> blocks, ItemApiLookup<?, Void> items,
                    Method canReceive, Method receiveEnergy) {
            this(blocks, items, canReceive, receiveEnergy, new AtomicBoolean());
        }

        private boolean canReceive(Object storage) {
            if (storage == null) return false;
            try {
                return (boolean) canReceiveMethod.invoke(storage);
            } catch (ReflectiveOperationException failure) {
                warn(failure);
                return false;
            }
        }

        private int receive(Object storage, long amount) {
            if (amount <= 0 || !canReceive(storage)) return 0;
            int offered = (int) Math.min(amount, Integer.MAX_VALUE);
            try {
                int accepted = (int) receiveEnergyMethod.invoke(storage, offered, false);
                return Math.min(offered, Math.max(accepted, 0));
            } catch (ReflectiveOperationException failure) {
                warn(failure);
                return 0;
            }
        }

        private void warn(ReflectiveOperationException failure) {
            if (warned.compareAndSet(false, true)) {
                SunlightPower.LOGGER.warn("精致存储旧版能量接口调用失败", failure);
            }
        }
    }
}
