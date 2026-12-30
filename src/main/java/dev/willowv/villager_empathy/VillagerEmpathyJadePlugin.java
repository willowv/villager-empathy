/**
 * Villager Empathy - a Minecraft mod/Jade Plug-in surfacing basic villager info
 *     Copyright (C) 2026  willowv
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * To contact me: eps.willow@gmail.com
 */

package dev.willowv.villager_empathy;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class VillagerEmpathyJadePlugin implements IWailaPlugin {
    public static final String MOD_ID = "villager_empathy";

    @Override
    public void register(IWailaCommonRegistration registration) {
        // stub
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // stub
    }
}
