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

import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class VillagerEmpathyJadePlugin implements IWailaPlugin {
    public static final String MOD_ID = "villager_empathy";

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(VillagerBedProvider.INSTANCE, Villager.class);
        registration.registerEntityDataProvider(VillagerMeetingPointProvider.INSTANCE, Villager.class);
        registration.registerEntityDataProvider(VillagerActivityProvider.INSTANCE, Villager.class);
        // Block.class: workstations are many block classes (vanilla and modded); shouldRequestData filters.
        registration.registerBlockDataProvider(PoiOwnerProvider.INSTANCE, Block.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(VillagerBedProvider.INSTANCE, Villager.class);
        registration.registerEntityComponent(VillagerMeetingPointProvider.INSTANCE, Villager.class);
        registration.registerEntityComponent(VillagerActivityProvider.INSTANCE, Villager.class);
        registration.registerBlockComponent(PoiOwnerProvider.INSTANCE, Block.class);
    }
}
