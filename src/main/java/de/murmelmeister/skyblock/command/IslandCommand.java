package de.murmelmeister.skyblock.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import de.murmelmeister.skyblock.islands.IslandProvider;
import de.murmelmeister.skyblock.islands.templates.IslandTemplate;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.HashMap;
import java.util.Map;

public class IslandCommand {
    private final Map<String, IslandPositions> islandPositions = new HashMap<>();
    private final IslandProvider provider;

    public IslandCommand(IslandProvider provider) {
        this.provider = provider;
    }

    public LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("island")
                .requires(stack -> stack.getSender().hasPermission("skyblock.command.island"))
                .executes(this::executeTp)
                .then(Commands.literal("create")
                        .executes(this::executeCreate)
                )
                .then(Commands.literal("delete")
                        .executes(this::executeDelete)
                )
                .then(Commands.literal("setup")
                        .requires(stack -> stack.getSender().hasPermission("skyblock.command.island.admin"))
                        .then(Commands.literal("pos1")
                                .executes(this::executePos1)
                        )
                        .then(Commands.literal("pos2")
                                .executes(this::executePos2)
                        )
                        .then(Commands.literal("setspawn")
                                .executes(this::executeSetSpawn)
                        )
                        .then(Commands.literal("save")
                                .executes(this::executeSave)
                        )
                )
                /*.then(Commands.literal("zip")
                        .executes(this::executeZip)
                )
                .then(Commands.literal("test")
                        .executes(this::executeTest)
                )*/
                ;
    }

    /*private int executeTest(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        sender.sendRichMessage("Worlds: " + sender.getServer().getWorlds().toString());
        return Command.SINGLE_SUCCESS;
    }*/

    private int executeTp(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        Location islandSpawn = provider.getIsland(player.getUniqueId());
        if (islandSpawn == null) {
            player.sendRichMessage("<red>First create a island with /island create");
            return Command.SINGLE_SUCCESS;
        }

        player.teleport(islandSpawn, PlayerTeleportEvent.TeleportCause.COMMAND);
        return Command.SINGLE_SUCCESS;
    }

    private int executeCreate(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        provider.create(player.getUniqueId());
        player.sendRichMessage("<green>Successfully created your island.");
        return Command.SINGLE_SUCCESS;
    }

    private int executeDelete(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        provider.delete(player.getUniqueId());
        player.sendRichMessage("<green>Successfully deleted your island.");
        return Command.SINGLE_SUCCESS;
    }

    /*private int executeZip(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        provider.zip(player.getUniqueId());
        player.sendRichMessage("<green>Successfully zipped your island.");
        return Command.SINGLE_SUCCESS;
    }*/

    private int executePos1(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        islandPositions.compute(player.getUniqueId().toString(), (k, positions) ->
                new IslandPositions(player.getLocation(), positions == null ? null : positions.pos2()));
        player.sendRichMessage("<green>Successfully set the first position of the island. (Location: " + player.getLocation() + ")");
        return Command.SINGLE_SUCCESS;
    }

    private int executePos2(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        islandPositions.computeIfPresent(player.getUniqueId().toString(), (k, positions) ->
                new IslandPositions(positions.pos1() == null ? null : positions.pos1(), player.getLocation()));
        player.sendRichMessage("<green>Successfully set the second position of the island. (Location: " + player.getLocation() + ")");
        return Command.SINGLE_SUCCESS;
    }

    private int executeSetSpawn(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        IslandTemplate.setSpawnPoint(player.getLocation());
        player.sendRichMessage("<green>Successfully set the spawn point of the island. (Location: " + player.getLocation() + ")");
        return Command.SINGLE_SUCCESS;
    }

    private int executeSave(CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>This command work only as a player.");
            return Command.SINGLE_SUCCESS;
        }

        IslandPositions positions = islandPositions.get(player.getUniqueId().toString());
        if (positions == null || positions.pos1() == null || positions.pos2() == null) {
            player.sendRichMessage("<red>You need to set both positions of the island first.");
            return Command.SINGLE_SUCCESS;
        }

        long blocks = IslandTemplate.write(positions.pos1(), positions.pos2());
        player.sendRichMessage("<green>Successfully saved the island template. (Blocks: " + blocks + ")");
        return Command.SINGLE_SUCCESS;
    }

    private record IslandPositions(Location pos1, Location pos2) {
    }
}
