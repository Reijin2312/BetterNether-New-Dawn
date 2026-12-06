package org.betterx.betternether.blockentities;

import org.betterx.betternether.registry.BlockEntitiesRegistry;
import org.betterx.betternether.registry.BrewingRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.betterx.betternether.menu.NetherBrewingStandMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Iterator;

public class BNBrewingStandBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    private static final int BREW_TIME_TICKS = 400;
    private static final int BREW_TIME_STEP = 2;
    private static final int FUEL_USES = 20;
    private static final int[] TOP_SLOTS = new int[]{3};
    private static final int[] BOTTOM_SLOTS = new int[]{0, 1, 2, 3};
    private static final int[] SIDE_SLOTS = new int[]{0, 1, 2, 4};
    private NonNullList<ItemStack> inventory;
    private int brewTime;
    private int totalBrewTime = BREW_TIME_TICKS;
    private boolean[] slotsEmptyLastTick;
    private Item itemBrewing;
    private int fuel;
    private int totalFuel = FUEL_USES;
    private final RecipeManager.CachedCheck<BrewingInput, BrewingRecipe> quickCheck =
            RecipeManager.createCheck(RecipeType.BREWING);
    protected final ContainerData propertyDelegate;

    public BNBrewingStandBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntitiesRegistry.NETHER_BREWING_STAND, blockPos, blockState);
        this.inventory = NonNullList.withSize(5, ItemStack.EMPTY);
        this.propertyDelegate = new ContainerData() {
            public int get(int index) {
                switch (index) {
                    case 0:
                        return BNBrewingStandBlockEntity.this.brewTime;
                    case 1:
                        return BNBrewingStandBlockEntity.this.fuel;
                    case 2:
                        return BNBrewingStandBlockEntity.this.totalBrewTime;
                    case 3:
                        return BNBrewingStandBlockEntity.this.totalFuel;
                    default:
                        return 0;
                }
            }

            public void set(int index, int value) {
                switch (index) {
                    case 0:
                        BNBrewingStandBlockEntity.this.brewTime = value;
                        break;
                    case 1:
                        BNBrewingStandBlockEntity.this.fuel = value;
                        break;
                    case 2:
                        BNBrewingStandBlockEntity.this.totalBrewTime = value;
                        break;
                    case 3:
                        BNBrewingStandBlockEntity.this.totalFuel = value;
                }

            }

            public int getCount() {
                return 4;
            }
        };
    }

    protected NonNullList<ItemStack> getItems() {
        return this.inventory;
    }

    protected void setItems(NonNullList<ItemStack> nonNullList) {
        this.inventory = nonNullList;
    }

    protected Component getDefaultName() {
        return Component.translatable("container.brewing", new Object[0]);
    }

    public int getContainerSize() {
        return this.inventory.size();
    }

    public boolean isEmpty() {
        Iterator<ItemStack> var1 = this.inventory.iterator();

        ItemStack itemStack;
        do {
            if (!var1.hasNext()) {
                return true;
            }

            itemStack = var1.next();
        }
        while (itemStack.isEmpty());

        return false;
    }

    public static void tick(Level world, BlockPos pos, BlockState state, BNBrewingStandBlockEntity blockEntity) {
        ItemStack itemStack = blockEntity.inventory.get(4);
        if (blockEntity.fuel <= 0 && itemStack.getItem() == Items.BLAZE_POWDER) {
            blockEntity.fuel = FUEL_USES;
            blockEntity.totalFuel = FUEL_USES;
            itemStack.shrink(1);
            setChanged(world, pos, state);
        }

        ServerLevel serverLevel = world instanceof ServerLevel sl ? sl : null;
        boolean bl = blockEntity.canCraft(serverLevel);
        boolean bl2 = blockEntity.brewTime > 0;
        ItemStack itemStack2 = blockEntity.inventory.get(3);
        if (bl2) {
            blockEntity.brewTime = Math.max(0, blockEntity.brewTime - BREW_TIME_STEP);
            boolean bl3 = blockEntity.brewTime == 0;
            if (bl3 && bl) {
                blockEntity.craft();
                setChanged(world, pos, state);
            } else if (!bl) {
                blockEntity.brewTime = 0;
                setChanged(world, pos, state);
            } else if (blockEntity.itemBrewing != itemStack2.getItem()) {
                blockEntity.brewTime = 0;
                setChanged(world, pos, state);
            }
        } else if (bl && blockEntity.fuel > 0) {
            --blockEntity.fuel;
            blockEntity.brewTime = BREW_TIME_TICKS;
            blockEntity.totalBrewTime = BREW_TIME_TICKS;
            blockEntity.itemBrewing = itemStack2.getItem();
            setChanged(world, pos, state);
        }

        if (!blockEntity.level.isClientSide()) {
            boolean[] bls = blockEntity.getSlotsEmpty();
            if (!Arrays.equals(bls, blockEntity.slotsEmptyLastTick)) {
                blockEntity.slotsEmptyLastTick = bls;
                //BlockState blockState = blockEntity.world.getBlockState(blockEntity.getPos());
                BlockState blockState = state;
                if (!(blockState.getBlock() instanceof BrewingStandBlock)) {
                    return;
                }

                for (int i = 0; i < BrewingStandBlock.HAS_BOTTLE.length; ++i) {
                    blockState = blockState.setValue(BrewingStandBlock.HAS_BOTTLE[i], bls[i]);
                }

                blockEntity.level.setBlock(pos, blockState, Block.UPDATE_CLIENTS);
            }
        }

    }

    public boolean[] getSlotsEmpty() {
        boolean[] bls = new boolean[3];

        for (int i = 0; i < 3; ++i) {
            if (!this.inventory.get(i).isEmpty()) {
                bls[i] = true;
            }
        }

        return bls;
    }

    private static boolean isBrewingReagent(@Nullable Level level, ItemStack stack) {
        return BrewingRegistry.isValidIngridient(stack)
                || level != null && level.recipeAccess().propertySet(RecipePropertySet.BREWING_REAGENTS).test(stack);
    }

    private boolean canCraft(@Nullable ServerLevel level) {
        ItemStack source = this.inventory.get(3);
        if (source.isEmpty()) {
            return false;
        } else if (!isBrewingReagent(level, source)) {
            return false;
        } else {
            for (int i = 0; i < 3; ++i) {
                ItemStack bottle = this.inventory.get(i);
                if (!bottle.isEmpty()) {
                    if (BrewingRegistry.getResult(source, bottle) != null)
                        return true;
                    else if (level != null && quickCheck.getRecipeFor(new BrewingInput(bottle, source), level).isPresent())
                        return true;
                }
            }

            return false;
        }
    }

    private void craft() {
        craft(this.level, this.worldPosition, this.getBlockState());
    }

    private void craft(Level world, BlockPos blockPos, BlockState state) {
        ItemStack source = this.inventory.get(3);
        if (world instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 3; ++i) {
                ItemStack bottle = this.inventory.get(i);
                if (!bottle.isEmpty()) {
                    ItemStack result = BrewingRegistry.getResult(source, bottle);
                    if (result != null) {
                        this.inventory.set(i, result.copy());
                    } else {
                        BrewingInput input = new BrewingInput(bottle, source);
                        this.inventory.set(i, quickCheck.getRecipeFor(input, serverLevel)
                                .map(holder -> holder.value().assemble(input))
                                .orElse(bottle));
                    }
                }
            }
        }

        source.shrink(1);
        ItemStackTemplate remainderTemplate = source.getItem().getCraftingRemainder();
        ItemStack itemStack2 = remainderTemplate != null ? remainderTemplate.create() : ItemStack.EMPTY;
        if (!itemStack2.isEmpty()) {
            if (source.isEmpty()) {
                source = itemStack2;
            } else if (!world.isClientSide()) {
                Containers.dropItemStack(world, blockPos.getX(), blockPos.getY(),
                        blockPos.getZ(), itemStack2
                );
            }
        }

        this.inventory.set(3, source);
        this.level.levelEvent(1035, blockPos, 0);
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        this.inventory = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.inventory);
        this.brewTime = tag.getShortOr("BrewTime", (short) 0);
        this.totalBrewTime = tag.getIntOr("total_brew_time", BREW_TIME_TICKS);
        this.fuel = tag.getByteOr("Fuel", (byte) 0);
        this.totalFuel = tag.getIntOr("total_fuel", FUEL_USES);
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        tag.putShort("BrewTime", (short) this.brewTime);
        tag.putInt("total_brew_time", this.totalBrewTime);
        ContainerHelper.saveAllItems(tag, this.inventory);
        tag.putByte("Fuel", (byte) this.fuel);
        tag.putInt("total_fuel", this.totalFuel);
    }

    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.inventory.size() ? this.inventory.get(slot) : ItemStack.EMPTY;
    }

    public ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(this.inventory, slot, amount);
    }

    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.inventory, slot);
    }

    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < this.inventory.size()) {
            this.inventory.set(slot, stack);
        }

    }

    public boolean stillValid(Player player) {
        if (this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        } else {
            return player.distanceToSqr(
                    (double) this.worldPosition.getX() + 0.5D,
                    (double) this.worldPosition.getY() + 0.5D,
                    (double) this.worldPosition.getZ() + 0.5D
            ) <= 64.0D;
        }
    }

    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == 3) {
            return isBrewingReagent(this.level, stack);
        } else {
            Item item = stack.getItem();
            if (slot == 4) {
                if (item == Items.BLAZE_POWDER) {
                    return true;
                }
                Identifier id = BuiltInRegistries.ITEM.getKey(item);
                return id.getNamespace().equals("biomemakeover") && id.getPath().equals("soul_embers");
            } else {
                return (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION || item == Items.GLASS_BOTTLE) && this
                        .getItem(
                                slot)
                        .isEmpty();
            }
        }
    }

    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) {
            return TOP_SLOTS;
        } else {
            return side == Direction.DOWN ? BOTTOM_SLOTS : SIDE_SLOTS;
        }
    }

    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        return this.canPlaceItem(slot, stack);
    }

    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        if (slot == 3) {
            return stack.getItem() == Items.GLASS_BOTTLE;
        } else {
            return true;
        }
    }

    public void clearContent() {
        this.inventory.clear();
    }

    @Override
    protected AbstractContainerMenu createMenu(int syncId, Inventory playerInventory) {
        return new NetherBrewingStandMenu(syncId, playerInventory, this, this.propertyDelegate);
    }
}
