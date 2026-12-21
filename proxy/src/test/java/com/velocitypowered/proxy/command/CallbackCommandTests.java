/*
 * Copyright (C) 2026 Velocity Contributors
 * Copyright (C) 2026 Village V Studio
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.velocitypowered.proxy.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.velocitypowered.api.permission.Tristate;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.proxy.adventure.ClickCallbackManager;
import com.velocitypowered.proxy.command.builtin.CallbackCommand;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.kyori.adventure.text.event.ClickCallback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that the internal click-callback command stays hidden.
 */
public class CallbackCommandTests extends CommandTestSuite {

  private Player player;

  @BeforeEach
  void registerCallbackCommand() {
    manager.register(CallbackCommand.create());
    player = mock(Player.class);
    when(player.getPermissionValue(any())).thenReturn(Tristate.UNDEFINED);
  }

  private boolean runAsPlayer(final String input) {
    return manager.executeAsync(player, input).join();
  }

  @Test
  void consoleIgnoresItSilently() {
    // Handled (so the console never prints "command does not exist") but nothing is executed.
    final AtomicInteger runs = new AtomicInteger();
    final UUID id = ClickCallbackManager.INSTANCE.register(
        audience -> runs.incrementAndGet(),
        ClickCallback.Options.builder().uses(1).build());

    assertHandled(CallbackCommand.NAME);
    assertHandled(CallbackCommand.NAME + " " + UUID.randomUUID());
    assertHandled(CallbackCommand.NAME + " " + id);
    assertEquals(0, runs.get());
    assertSuggestions("velocity:");
  }

  @Test
  void playersDoNotGetItSuggested() {
    assertPlayerSuggestions("velocity:");
    assertPlayerSuggestions("velocity:cal");
  }

  @Test
  void typedByHandDoesNothing() {
    // Handled by the proxy, so it is neither forwarded to the backend nor answered at all.
    assertTrue(runAsPlayer(CallbackCommand.NAME));
    assertTrue(runAsPlayer(CallbackCommand.NAME + " hello"));
    assertTrue(runAsPlayer(CallbackCommand.NAME + " hello world"));
    assertTrue(runAsPlayer(CallbackCommand.NAME + " " + UUID.randomUUID()));
  }

  @Test
  void clickingRunsTheCallbackOnce() {
    final AtomicInteger runs = new AtomicInteger();
    final UUID id = ClickCallbackManager.INSTANCE.register(
        audience -> runs.incrementAndGet(),
        ClickCallback.Options.builder().uses(1).build());

    assertTrue(runAsPlayer(CallbackCommand.NAME + " " + id));
    assertEquals(1, runs.get());

    // A used-up callback is silently ignored.
    assertTrue(runAsPlayer(CallbackCommand.NAME + " " + id));
    assertEquals(1, runs.get());
  }
}
