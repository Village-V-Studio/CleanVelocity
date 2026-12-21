/*
 * Copyright (C) 2024 Velocity Contributors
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

package com.velocitypowered.proxy.command.builtin;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.proxy.adventure.ClickCallbackManager;
import java.util.UUID;

/**
 * Internal command that runs Adventure click callbacks
 * ({@code ClickEvent.callback(...)}) when a player clicks them.
 *
 * <p>It is completely hidden. It is never sent to clients, never offered in tab completion, and
 * never shown anywhere. If anything other than a live callback click reaches it (typed by hand
 * by a player, or entered in the console, with or without arguments) it is silently ignored: no
 * message, no error, nothing is forwarded to the backend and nothing is executed. Only a valid,
 * unexpired callback ID issued to a player runs anything.</p>
 */
public final class CallbackCommand implements Command<CommandSource> {

  /**
   * The name of the hidden callback command.
   */
  public static final String NAME = "velocity:callback";

  @SuppressWarnings("checkstyle:MissingJavadocMethod")
  public static BrigadierCommand create() {
    final LiteralCommandNode<CommandSource> node = BrigadierCommand
        .literalArgumentBuilder(NAME)
        // Swallow the bare command too, so it never falls through as "unknown".
        .executes(context -> Command.SINGLE_SUCCESS)
        .then(BrigadierCommand.requiredArgumentBuilder("id", StringArgumentType.greedyString())
                .executes(new CallbackCommand()))
        .build();

    return new BrigadierCommand(node);
  }

  @Override
  public int run(final CommandContext<CommandSource> context) {
    // Only real players can run callbacks; everything else is silently ignored.
    if (!(context.getSource() instanceof Player)) {
      return Command.SINGLE_SUCCESS;
    }

    final String providedId = StringArgumentType.getString(context, "id");
    final UUID id;
    try {
      id = UUID.fromString(providedId.trim());
    } catch (final IllegalArgumentException ignored) {
      return Command.SINGLE_SUCCESS;
    }

    ClickCallbackManager.INSTANCE.runCallback(context.getSource(), id);
    return Command.SINGLE_SUCCESS;
  }
}
