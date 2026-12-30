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

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Checks server-side Villager brain activity. Brains aren't synced to clients, so the server sends tje activity's
 * registry id through Jade's server data.
 * Toggle: Jade config, "Villager Bed" (villager_empathy:villager_bed).
 */
public enum VillagerActivityProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(VillagerEmpathyJadePlugin.MOD_ID, "villager_activity");
    public static final String ACTIVITY = "VillagerEmpathyActivity";
    public static final String LINE_KEY = "jade.villager_empathy.activity";

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        if (accessor.getEntity() instanceof Villager villager) {
            villager.getBrain().getActiveNonCoreActivity()
                    .map(BuiltInRegistries.ACTIVITY::getKey)
                    .ifPresent(id -> data.putString(ACTIVITY, id.toString()));
        }
    }

    /** Lang key for one activity, e.g. jade.villager_empathy.activity.minecraft.work. */
    public static String activityKey(ResourceLocation id) {
        return LINE_KEY + "." + id.getNamespace() + "." + id.getPath();
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(ACTIVITY, Tag.TAG_STRING)) {
            return;
        }
        ResourceLocation id = ResourceLocation.tryParse(data.getString(ACTIVITY));
        if (id == null) {
            return;
        }
        Component name = Component.translatableWithFallback(activityKey(id), id.getPath());
        tooltip.add(Component.translatable(LINE_KEY, name));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
