package net.tnemc.bukkit.depend.towny;

/*
 * The New Economy
 * Copyright (C) 2022 - 2024 Daniel "creatorfromhell" Vidmar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

import com.palmergames.bukkit.towny.TownyAPI;
import com.palmergames.bukkit.towny.TownySettings;
import com.palmergames.bukkit.towny.object.Nation;
import net.tnemc.core.account.NonPlayerAccount;
import net.tnemc.plugincore.PluginCore;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Represents an account linked to a Nation in the Towny Plugin.
 *
 * @author creatorfromhell
 * @since 0.1.2.0
 */
public class NationAccount extends NonPlayerAccount {

  // keep the id we got. swapping it for whatever nation has this name now merged every old copy into one on load
  public NationAccount(final UUID identifier, final String name) {

    super(identifier, name);

    PluginCore.log().debug("Nation Account created with Name: " + name + " and UUID: " + identifier + ".");
  }

  /**
   * Used to get the type of account that this is. This is for data-purposes only.
   *
   * @return The account type.
   */
  @Override
  public String type() {

    return "nation";
  }

  public static Optional<UUID> currentNation(final String name) {

    try {

      final String prefix = TownySettings.getNationAccountPrefix();
      if(name == null || !name.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))) {
        return Optional.empty();
      }

      final Nation nation = TownyAPI.getInstance().getNation(name.substring(prefix.length()));
      return (nation == null)? Optional.empty() : Optional.of(nation.getUUID());
    } catch(final Throwable ignore) {

      // towny not up yet
      return Optional.empty();
    }
  }

  @Override
  public UUID generateIdentifier(final String name) {

    return currentNation(name).orElse(identifier);
  }
}