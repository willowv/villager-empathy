/**
 * Villager Empathy - a Minecraft mod/Jade Plug-in surfacing basic villager info
 *     Copyright (C) 2026  willowv
 * <p>
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 * <p>
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 * <p>
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 * <p>
 * To contact me: eps.willow@gmail.com
 */

package dev.willowv.villager_empathy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Checks server-side Villager brain memories to determine whether the villager has a bed.
 * Brain memories aren't synced to clients, so the server sends a flag through Jade's server data.
 * Shows nothing when the villager has a bed, or when the server doesn't have villager_empathy (no flag sent).
 * Toggle: Jade config, "Villager Bed" (villager_empathy:villager_bed).
 */
public enum VillagerBedProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(VillagerEmpathyJadePlugin.MOD_ID, "villager_bed");
    public static final String HAS_BED = "VillagerEmpathyHasBed";
    public static final String NEEDS_BED_KEY = "jade.villager_empathy.needs_bed";

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        if (accessor.getEntity() instanceof Villager villager) {
            data.putBoolean(
                    HAS_BED,
                    villager.getBrain().getMemory(MemoryModuleType.HOME).isPresent());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (data.contains(HAS_BED, Tag.TAG_BYTE) && !data.getBoolean(HAS_BED)) {
            tooltip.add(Component.translatable(NEEDS_BED_KEY));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
