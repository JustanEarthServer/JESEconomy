package net.tnemc.paper.hook.economy;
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

import net.tnemc.paper.PaperCore;
import org.bukkit.Bukkit;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

// item gold lives in inventories, a change from another thread reads the inv and edits it later so moving coins in between could dupe
public final class MainThread {

  private static final long TIMEOUT_SECONDS = 10;

  private MainThread() {
  }

  public static <T> T call(final Supplier<T> action, final Supplier<T> fallback) {

    if(Bukkit.isPrimaryThread()) {
      return action.get();
    }

    final Future<T> future = Bukkit.getScheduler().callSyncMethod(PaperCore.instance().getPlugin(), action::get);
    try {
      return future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    } catch(final Exception e) {

      // only give up if it never started, otherwise wait for it
      if(future.cancel(false)) {
        return fallback.get();
      }

      try {
        return future.get();
      } catch(final Exception ignore) {
        return fallback.get();
      }
    }
  }
}
