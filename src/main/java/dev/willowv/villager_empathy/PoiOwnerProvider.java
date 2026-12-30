package dev.willowv.villager_empathy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Objects;
import java.util.Optional;

/**
 * Beds and villager workstations: "X's bed" / "X's workstation" (claiming villager's name), "Unclaimed",
 * "Claimed" (taken, but the claiming villager isn't loaded within SEARCH_RADIUS), or "Non-Villager" (the block
 * would be a POI but none is registered there, e.g. another mod was used to toggle the block's Poi status off).
 * <p>
 * POI records only hold a free-ticket count, not who took the ticket; the owner is found by scanning nearby
 * villagers' HOME / JOB_SITE / POTENTIAL_JOB_SITE memories. Toggle: Jade config "Bed/Workstation Owner".
 */
public enum PoiOwnerProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(VillagerEmpathyJadePlugin.MOD_ID, "poi_owner");
    /** Villagers claim POIs within 64 blocks but can wander off; look a bit further. */
    public static final int SEARCH_RADIUS = 128;

    public static final String KIND_KEY = "VillagerEmpathyPoiKind";
    public static final String STATUS_KEY = "VillagerEmpathyPoiStatus";
    public static final String OWNER_CUSTOM_NAME_KEY = "VillagerEmpathyPoiOwnerCustomName";
    public static final String OWNER_DISPLAY_NAME_KEY = "VillagerEmpathyPoiOwnerDisplayName";

    private enum KIND {
        NOT_SHOWN,
        BED,
        WORKSTATION
    }

    private enum STATUS {
        OWNED,
        CLAIMED_UNKNOWN,
        UNCLAIMED,
        DECORATIVE
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        BlockState state = accessor.getBlockState();
        // Either the block itself is POI or it's the foot of a bed
        return state.getBlock() instanceof BedBlock || PoiTypes.hasPoi(state);
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getLevel() instanceof ServerLevel level) {
            BlockPos pos = accessor.getPosition();
            BlockState state = accessor.getBlockState();

            // If this is the foot of a bed, get POI data from the head
            if (state.getBlock() instanceof BedBlock && state.getValue(BedBlock.PART) == BedPart.FOOT) {
                pos = pos.relative(BedBlock.getConnectedDirection(state));
                state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof BedBlock)) {
                    return; // no head on this bed! :O
                }
            }

            // Get the block's POI type if it has one
            Optional<Holder<PoiType>> registeredPoiType = level.getPoiManager().getType(pos);
            // If it doesn't, but it is a block that usually would, use that (these are our hypothetical Non-Villager blocks)
            Optional<Holder<PoiType>> poiType = registeredPoiType.isPresent()
                    ? registeredPoiType
                    : PoiTypes.forState(state);

            if(poiType.isEmpty()) return; // Not POI

            KIND kind;
            if(poiType.get().is(PoiTypes.HOME))
                kind = KIND.BED;
            else if(VillagerProfession.ALL_ACQUIRABLE_JOBS.test(poiType.get()))
                kind = KIND.WORKSTATION;
            else
                kind = KIND.NOT_SHOWN;
            data.putByte(KIND_KEY, (byte) kind.ordinal());

            STATUS status;
            if (registeredPoiType.isEmpty())
                status = STATUS.DECORATIVE;
            else //noinspection deprecation - PoiManager#getFreeTickets is @VisibleForDebug; read-only use
                if(level.getPoiManager().getFreeTickets(pos) > 0)
                // TODO: for Meeting Point functionality, need a different way to do this
                status = STATUS.UNCLAIMED;
            else {
                Villager owner = findOwner(level, pos, kind);
                if (owner == null)
                    status = STATUS.CLAIMED_UNKNOWN;
                else {
                    status = STATUS.OWNED;
                    if (owner.hasCustomName())
                        data.putString(OWNER_CUSTOM_NAME_KEY, Objects.requireNonNull(owner.getCustomName()).getString());
                    else
                        data.putString(OWNER_DISPLAY_NAME_KEY, owner.getDisplayName().getString());
                }
            }
            data.putByte(STATUS_KEY, (byte) status.ordinal());
        }
    }

    @Nullable
    private static Villager findOwner(ServerLevel level, BlockPos pos, KIND kind) {
        GlobalPos target = GlobalPos.of(level.dimension(), pos);
        AABB area = new AABB(pos).inflate(SEARCH_RADIUS);
        return level.getEntitiesOfClass(Villager.class, area, villager -> {
                    if (kind == KIND.BED) {
                        return remembers(villager, MemoryModuleType.HOME, target);
                    }
                    return remembers(villager, MemoryModuleType.JOB_SITE, target)
                            || remembers(villager, MemoryModuleType.POTENTIAL_JOB_SITE, target);
                })
                .stream().findFirst().orElse(null);
    }

    private static boolean remembers(Villager villager, MemoryModuleType<GlobalPos> memory, GlobalPos target) {
        return villager.getBrain().getMemory(memory).filter(target::equals).isPresent();
    }

    private static String locString(KIND kind, STATUS status) {
        assert kind != KIND.NOT_SHOWN;
        if(kind == KIND.BED)
        {
            return switch (status) {
                case STATUS.OWNED -> "jade.villager_empathy.bed_owner";
                case STATUS.CLAIMED_UNKNOWN -> "jade.villager_empathy.bed_claimed";
                case STATUS.UNCLAIMED -> "jade.villager_empathy.bed_unclaimed";
                case STATUS.DECORATIVE -> "jade.villager_empathy.bed_decorative";
            };
        }
        if(kind == KIND.WORKSTATION) {
            return switch (status) {
                case STATUS.OWNED -> "jade.villager_empathy.workstation_owner";
                case STATUS.CLAIMED_UNKNOWN -> "jade.villager_empathy.workstation_claimed";
                case STATUS.UNCLAIMED -> "jade.villager_empathy.workstation_unclaimed";
                case STATUS.DECORATIVE -> "jade.villager_empathy.workstation_decorative";
            };
        }
        return ""; // shouldn't be reachable
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(KIND_KEY, Tag.TAG_BYTE) || !data.contains(STATUS_KEY, Tag.TAG_BYTE)) {
            return;
        }
        KIND kind = KIND.values()[data.getByte(KIND_KEY)];
        STATUS status = STATUS.values()[data.getByte(STATUS_KEY)];
        String loc = locString(kind,status);
        if(status == STATUS.OWNED) {
            Component name = data.contains(OWNER_CUSTOM_NAME_KEY, Tag.TAG_STRING)
                    ? Component.literal(data.getString(OWNER_CUSTOM_NAME_KEY))
                    : Component.translatable(data.getString(OWNER_DISPLAY_NAME_KEY));

            tooltip.add(Component.translatable(loc, name));
        }
        else {
            tooltip.add(Component.translatable(loc));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
