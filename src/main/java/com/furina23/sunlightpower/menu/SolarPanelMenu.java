package com.furina23.sunlightpower.menu;

import com.furina23.sunlightpower.SunlightPower;
import com.furina23.sunlightpower.block.entity.SolarPanelBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SolarPanelMenu extends AbstractContainerMenu {
    public static final int CHARGE_SLOT = 0;
    public static final int CHARGE_SLOT_X = 9;
    public static final int CHARGE_SLOT_Y = 62;
    private static final int PLAYER_INVENTORY_START = CHARGE_SLOT + 1;
    private static final int HOTBAR_START = PLAYER_INVENTORY_START + 27;
    private static final int DATA_SIZE = 5 * MenuLongs.WORDS;
    private final Container container;
    private final ContainerData data;

    public SolarPanelMenu(int syncId, Inventory playerInventory, SolarPanelBlockEntity panel) {
        this(syncId, playerInventory, panel,
                new ContainerData() {
                    @Override public int get(int index) {
                        long value = switch (index / MenuLongs.WORDS) {
                            case 0 -> panel.getEnergy();
                            case 1 -> panel.getCapacity();
                            case 2 -> panel.getCurrentGeneration();
                            case 3 -> panel.getMaxOutputPerSide();
                            case 4 -> panel.getPeakGeneration();
                            default -> 0;
                        };
                        return MenuLongs.word(value, index % MenuLongs.WORDS);
                    }
                    @Override public void set(int index, int value) { }
                    @Override public int getCount() { return DATA_SIZE; }
                });
    }

    private SolarPanelMenu(int syncId, Inventory playerInventory, Container container, ContainerData data) {
        super(SunlightPower.SOLAR_PANEL_MENU, syncId);
        this.container = container;
        this.data = data;
        checkContainerSize(container, 1);
        addSlot(new ChargeSlot(container, CHARGE_SLOT, CHARGE_SLOT_X, CHARGE_SLOT_Y));
        addPlayerInventory(playerInventory);
        addDataSlots(data);
    }

    public static SolarPanelMenu fromClient(int syncId, Inventory inventory, FriendlyByteBuf buffer) {
        buffer.readBlockPos();
        return new SolarPanelMenu(syncId, inventory, new SimpleContainer(1), new SimpleContainerData(DATA_SIZE));
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 98 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 156));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack original = slot.getItem();
        ItemStack copy = original.copy();
        if (index == CHARGE_SLOT) {
            if (!moveItemStackTo(original, PLAYER_INVENTORY_START, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            Slot charging = getSlot(CHARGE_SLOT);
            // Vanilla quick-move can merge into occupied slots without honoring their slot-specific limit.
            if (charging.hasItem() || charging.safeInsert(original, 1).getCount() == copy.getCount()) {
                boolean moved = index < HOTBAR_START
                        ? moveItemStackTo(original, HOTBAR_START, slots.size(), false)
                        : moveItemStackTo(original, PLAYER_INVENTORY_START, HOTBAR_START, false);
                if (!moved) return ItemStack.EMPTY;
            }
        }
        if (original.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, original);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    private long readValue(int index) {
        return MenuLongs.read(data::get, index * MenuLongs.WORDS);
    }

    public long energy() { return readValue(0); }
    public long capacity() { return readValue(1); }
    public long generation() { return readValue(2); }
    public long output() { return readValue(3); }
    public long peakGeneration() { return readValue(4); }

    private static final class ChargeSlot extends Slot {
        private ChargeSlot(Container container, int index, int x, int y) { super(container, index, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return SunlightPower.canChargeItem(stack); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public int getMaxStackSize(ItemStack stack) { return 1; }
    }
}
