package space.sableorbit;

import com.hbm.api.energymk2.IEnergyProviderMK2;
import com.hbm.api.energymk2.IEnergyReceiverMK2;
import com.hbm.api.fluidmk2.IFluidProviderMK2;
import com.hbm.api.fluidmk2.IFluidReceiverMK2;
import com.hbm.blocks.network.BlockFluidDuct;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.lib.ForgeDirection;
import com.hbm.uninos.graph.LevelNodeGraph;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

final class DockingPortExtenderTile extends BlockEntity
        implements IEnergyReceiverMK2, IEnergyProviderMK2, IFluidReceiverMK2, IFluidProviderMK2 {
    static final int MAX_CHAIN_LENGTH = 5;
    private static final int FLUID_CAPACITY = 8_000;
    private static final int ENERGY_CAPACITY = 100_000;
    private static final int[] PRESSURES = {0, HIGHEST_VALID_PRESSURE};
    private static final Direction[] FACES = Direction.values();

    // An insertion writes to the receiving ship's buffer. Extraction only reads this ship's buffer.
    private final ItemStackHandler items = new ItemStackHandler(4) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final FluidTank forgeFluid = new FluidTank(FLUID_CAPACITY) {
        @Override protected void onContentsChanged() { setChanged(); }
    };
    private final AdjustableFuselageTank nativeFluid = new AdjustableFuselageTank(FLUID_CAPACITY);
    private final FluidTankNTM[] nativeTanks = {nativeFluid};
    private long he;
    private int fe;

    DockingPortExtenderTile(BlockPos pos, BlockState state) { super(DockingPorts.EXTENDER_ENTITY.get(), pos, state); }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) server.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }

    void refreshContacts(ServerLevel server) {
        server.invalidateCapabilities(worldPosition);
        LevelNodeGraph.invalidateEndpointsAround(server, worldPosition);
        for (var side : FACES) {
            var adjacent = worldPosition.relative(side);
            if (server.hasChunkAt(adjacent)) BlockFluidDuct.portChanged(server, adjacent);
        }
    }

    private DockingPortTile portAt(BlockPos pos, Direction direction, SubLevel hull) {
        var port = DockingPortBlock.tileAt(level, pos);
        return port != null && port.facing() == direction && Sable.HELPER.getContaining(level, pos) == hull
            && Sable.HELPER.getContaining(level, port.getBlockPos()) == hull ? port : null;
    }

    private DockingPortExtenderTile extenderAt(BlockPos pos, SubLevel hull) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).is(DockingPorts.EXTENDER.get())
            && Sable.HELPER.getContaining(level, pos) == hull
            && level.getBlockEntity(pos) instanceof DockingPortExtenderTile extender && extender.isLoaded() ? extender : null;
    }

    private List<BlockEntity> contacts(SubLevel hull, BlockEntity previous) {
        var contacts = new ArrayList<BlockEntity>(2);
        for (Direction side : FACES) {
            var next = contactAt(side, hull);
            if (next != null && next != previous) contacts.add(next);
        }
        return contacts;
    }

    private BlockEntity contactAt(Direction side, SubLevel hull) {
        var pos = worldPosition.relative(side);
        var extender = extenderAt(pos, hull);
        return extender != null ? extender : portAt(pos, side, hull);
    }

    private DockingPortTile mountedPort() {
        var hull = Sable.HELPER.getContaining(level, worldPosition);
        var neighbors = contacts(hull, null);
        if (neighbors.size() > 2) return null;
        DockingPortTile found = null;
        for (var neighbor : neighbors) {
            var next = neighbor;
            var previous = this;
            for (int length = 1; length <= MAX_CHAIN_LENGTH; length++) {
                if (next instanceof DockingPortTile port) {
                    if (found != null) return null;
                    found = port;
                    break;
                }
                var extender = (DockingPortExtenderTile)next;
                if (extender == this) break;
                var onward = extender.contacts(hull, previous);
                if (onward.size() != 1) break;
                previous = extender;
                next = onward.getFirst();
            }
        }
        return found;
    }

    private DockingPortExtenderTile receiver() {
        if (!isLoaded()) return null;
        var port = mountedPort();
        if (port == null) return null;
        var peer = port.partner();
        if (peer == null || !chainAtPort(port).contains(this)) return null;
        var chain = chainAtPort(peer);
        return chain.isEmpty() ? null : chain.getLast();
    }

    private List<DockingPortExtenderTile> chainAtPort(DockingPortTile port) {
        var state = port.getBlockState();
        var behind = port.facing().getOpposite();
        var cells = ((DockingPortBlock)state.getBlock()).cells(port.getBlockPos(), state);
        var hull = Sable.HELPER.getContaining(level, port.getBlockPos());
        DockingPortExtenderTile first = null;
        for (var cell : cells) {
            var extender = extenderAt(cell.relative(behind), hull);
            if (extender == null) continue;
            if (first != null) return List.of();
            first = extender;
        }
        if (first == null) return List.of();

        var chain = new ArrayList<DockingPortExtenderTile>(MAX_CHAIN_LENGTH);
        var next = first;
        BlockEntity previous = port;
        while (chain.size() < MAX_CHAIN_LENGTH) {
            chain.add(next);
            var onward = next.contacts(hull, previous);
            if (onward.isEmpty()) break;
            if (onward.size() != 1 || !(onward.getFirst() instanceof DockingPortExtenderTile extender)
                    || chain.contains(extender)) return List.of();
            previous = next;
            next = extender;
        }
        // The terminal cell can see another inlet past this port's limit. Never share a destination buffer.
        return chain.getLast().mountedPort() == port ? chain : List.of();
    }

    private DockingPortExtenderTile incomingBuffer() {
        var port = mountedPort();
        if (port == null) return this;
        var chain = chainAtPort(port);
        return chain.contains(this) ? chain.getLast() : this;
    }

    boolean externalFace(Direction side) {
        if (!isLoaded()) return false;
        if (side == null) return true;
        var hull = Sable.HELPER.getContaining(level, worldPosition);
        return contactAt(side, hull) == null;
    }
    @Override public boolean isLoaded() { return level instanceof ServerLevel && !isRemoved(); }
    @Override public boolean canConnect(ForgeDirection side) { return externalFace(side == null ? null : side.toDirection()); }
    @Override public boolean canConnect(FluidType fluid, ForgeDirection side) { return canConnect(side); }

    @Override public long getPower() { return isLoaded() ? he : 0; }
    @Override public long getProviderSpeed() { return getPower(); }
    // A network with inbound power can supply its consumers without feeding the same power back across the dock.
    @Override public boolean bufferedEndpoint() { return isLoaded() && (he > 0 || incomingBuffer().he > 0); }
    @Override public ConnectionPriority getPriority() { return ConnectionPriority.LOW; }

    @Override public long getReceiverSpeed() {
        var receiver = receiver();
        return receiver != null ? ENERGY_CAPACITY - receiver.he : 0;
    }

    // HBM's power network measures incoming room as getMaxPower() minus getPower().
    @Override public long getMaxPower() { return getPower() + getReceiverSpeed(); }

    @Override public void setPower(long amount) {
        long next = Math.clamp(amount, 0, ENERGY_CAPACITY);
        if (isLoaded() && he != next) {
            he = next;
            setChanged();
        }
    }

    @Override public long transferPower(long amount, boolean simulate) {
        var receiver = receiver();
        if (amount <= 0 || receiver == null) return amount;
        long accepted = Math.min(amount, ENERGY_CAPACITY - receiver.he);
        if (!simulate) receiver.setPower(receiver.he + accepted);
        return amount - accepted;
    }

    @Override public FluidTankNTM[] getAllTanks() { return nativeTanks; }
    @Override public int[] getReceivingPressureRange(FluidType fluid) { return PRESSURES; }
    @Override public int[] getProvidingPressureRange(FluidType fluid) { return PRESSURES; }

    private int nativeRoom(FluidType fluid, int pressure) {
        if (fluid == null || fluid == Fluids.NONE || pressure < 0 || pressure > HIGHEST_VALID_PRESSURE) return 0;
        if (nativeFluid.getFill() != 0 && (nativeFluid.getDeclaredFluid() != fluid || nativeFluid.getPressure() != pressure)) return 0;
        return FLUID_CAPACITY - nativeFluid.getFill();
    }

    @Override public long getDemand(FluidType fluid, int pressure) {
        var receiver = receiver();
        return receiver == null ? 0 : receiver.nativeRoom(fluid, pressure);
    }

    @Override public long getReceiverSpeed(FluidType fluid, int pressure) {
        long demand = getDemand(fluid, pressure);
        return demand == 0 || getFluidAvailable(fluid, pressure) > 0 || incomingBuffer().getFluidAvailable(fluid, pressure) > 0
            ? 0 : demand;
    }

    @Override public ConnectionPriority getFluidPriority() { return ConnectionPriority.LOW; }

    @Override public long transferFluid(FluidType fluid, int pressure, long amount) {
        var receiver = receiver();
        return receiver == null || amount <= 0 ? amount : amount - receiver.fillNative(fluid, pressure, amount, false);
    }

    private int fillNative(FluidType fluid, int pressure, long amount, boolean simulate) {
        int accepted = (int)Math.min(amount, nativeRoom(fluid, pressure));
        if (!simulate && accepted > 0) {
            nativeFluid.withPressure(pressure);
            accepted = nativeFluid.receive(fluid, accepted);
            if (accepted > 0) setChanged();
        }
        return accepted;
    }

    @Override public long getFluidAvailable(FluidType fluid, int pressure) {
        return isLoaded() && nativeFluid.getFluid() == fluid && nativeFluid.getPressure() == pressure ? nativeFluid.getFill() : 0;
    }

    @Override public void useUpFluid(FluidType fluid, int pressure, long amount) {
        if (amount <= 0) return;
        int extracted = (int)Math.min(amount, getFluidAvailable(fluid, pressure));
        if (extracted > 0) {
            nativeFluid.setFill(nativeFluid.getFill() - extracted);
            setChanged();
        }
    }

    IItemHandler itemHandler(Direction side) {
        if (!externalFace(side)) return null;
        return new IItemHandler() {
            @Override public int getSlots() { return items.getSlots(); }
            @Override public ItemStack getStackInSlot(int slot) { return externalFace(side) ? items.getStackInSlot(slot) : ItemStack.EMPTY; }
            @Override public int getSlotLimit(int slot) { return items.getSlotLimit(slot); }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return externalFace(side); }

            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                var receiver = externalFace(side) ? receiver() : null;
                return receiver == null ? stack : receiver.items.insertItem(slot, stack, simulate);
            }

            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return externalFace(side) ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }
        };
    }

    IEnergyStorage energyHandler(Direction side) {
        if (!externalFace(side)) return null;
        return new IEnergyStorage() {
            @Override public boolean canExtract() { return externalFace(side); }
            @Override public boolean canReceive() { return externalFace(side); }
            @Override public int getEnergyStored() { return externalFace(side) ? fe : 0; }
            @Override public int getMaxEnergyStored() { return ENERGY_CAPACITY; }

            @Override public int receiveEnergy(int amount, boolean simulate) {
                var receiver = externalFace(side) ? receiver() : null;
                if (receiver == null || amount <= 0) return 0;
                int accepted = Math.min(amount, ENERGY_CAPACITY - receiver.fe);
                if (accepted > 0 && !simulate) {
                    receiver.fe += accepted;
                    receiver.setChanged();
                }
                return accepted;
            }

            @Override public int extractEnergy(int amount, boolean simulate) {
                if (!externalFace(side) || amount <= 0) return 0;
                int extracted = Math.min(amount, fe);
                if (extracted > 0 && !simulate) {
                    fe -= extracted;
                    setChanged();
                }
                return extracted;
            }
        };
    }

    private FluidStack nativeAsForge(int amount) {
        var fluid = nativeFluid.getFluid().getFluid();
        int count = Math.min(amount, nativeFluid.getFill());
        return count > 0 && nativeFluid.getPressure() == 0 && fluid != null ? new FluidStack(fluid, count) : FluidStack.EMPTY;
    }

    IFluidHandler fluidHandler(Direction side) {
        if (!externalFace(side)) return null;
        return new IFluidHandler() {
            @Override public int getTanks() { return 2; }
            @Override public int getTankCapacity(int tank) { return FLUID_CAPACITY; }
            @Override public FluidStack getFluidInTank(int tank) {
                if (!externalFace(side)) return FluidStack.EMPTY;
                return tank == 0 ? nativeAsForge(FLUID_CAPACITY) : forgeFluid.getFluid();
            }

            @Override public boolean isFluidValid(int tank, FluidStack stack) {
                return externalFace(side) && !stack.isEmpty() && (tank == 0) == (nativeType(stack) != Fluids.NONE);
            }

            @Override public int fill(FluidStack stack, FluidAction action) {
                var receiver = externalFace(side) ? receiver() : null;
                if (receiver == null || stack.isEmpty()) return 0;
                var type = nativeType(stack);
                return type == Fluids.NONE ? receiver.forgeFluid.fill(stack, action)
                    : receiver.fillNative(type, 0, stack.getAmount(), action.simulate());
            }

            @Override public FluidStack drain(FluidStack stack, FluidAction action) {
                if (!externalFace(side) || stack.isEmpty()) return FluidStack.EMPTY;
                var nativeStack = nativeAsForge(stack.getAmount());
                if (nativeStack.isEmpty() || !FluidStack.isSameFluidSameComponents(stack, nativeStack)) return forgeFluid.drain(stack, action);
                if (action.execute()) useUpFluid(nativeFluid.getFluid(), 0, nativeStack.getAmount());
                return nativeStack;
            }

            @Override public FluidStack drain(int amount, FluidAction action) {
                if (!externalFace(side) || amount <= 0) return FluidStack.EMPTY;
                var nativeStack = nativeAsForge(amount);
                if (nativeStack.isEmpty()) return forgeFluid.drain(amount, action);
                if (action.execute()) useUpFluid(nativeFluid.getFluid(), 0, nativeStack.getAmount());
                return nativeStack;
            }
        };
    }

    private static FluidType nativeType(FluidStack stack) {
        var type = Fluids.fromVanillaExact(stack.getFluid());
        return type != null && type.getFluid() == stack.getFluid() && stack.getComponentsPatch().isEmpty() ? type : Fluids.NONE;
    }

    void dropItems() {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            Block.popResource(level, worldPosition, items.extractItem(slot, items.getSlotLimit(slot), false));
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.put("forgeFluid", forgeFluid.writeToNBT(registries, new CompoundTag()));
        Fluids.write(tag, "nativeFluid", nativeFluid.getDeclaredFluid());
        tag.putInt("nativeAmount", nativeFluid.getFill());
        tag.putInt("nativePressure", nativeFluid.getPressure());
        tag.putLong("he", he);
        tag.putInt("fe", fe);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("items")) items.deserializeNBT(registries, tag.getCompound("items"));
        forgeFluid.readFromNBT(registries, tag.getCompound("forgeFluid"));
        nativeFluid.setFill(0);
        var type = Fluids.readExact(tag, "nativeFluid");
        if (type != null && type != Fluids.NONE) {
            nativeFluid.withPressure(Math.clamp(tag.getInt("nativePressure"), 0, HIGHEST_VALID_PRESSURE));
            nativeFluid.receive(type, Math.clamp(tag.getInt("nativeAmount"), 0, FLUID_CAPACITY));
        }
        he = Math.clamp(tag.getLong("he"), 0, ENERGY_CAPACITY);
        fe = Math.clamp(tag.getInt("fe"), 0, ENERGY_CAPACITY);
    }
}
