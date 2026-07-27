package de.murmelmeister.skyblock.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

public class WorldCommand {
    public LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("world")
                .requires(stack -> stack.getSender().hasPermission("skyblock.command.world"))
                .then(Commands.argument("worldName", ArgumentTypes.world())
                        .executes(this::runWorld)
                );
    }

    private int runWorld(CommandContext<CommandSourceStack> context) {
        final World world = context.getArgument("worldName", World.class);
        final CommandSender sender = context.getSource().getSender();
        final Entity executor = context.getSource().getExecutor();

        if (executor instanceof Player player) {
            player.teleport(world.getSpawnLocation(), PlayerTeleportEvent.TeleportCause.COMMAND);
            sender.sendRichMessage("Successfully teleported <player> to <aqua><world></aqua>",
                    Placeholder.component("player", player.name()),
                    Placeholder.unparsed("world", world.getName())
            );
            return Command.SINGLE_SUCCESS;
        }

        sender.sendRichMessage("<red>This command requires a player!");
        return Command.SINGLE_SUCCESS;
    }
}
