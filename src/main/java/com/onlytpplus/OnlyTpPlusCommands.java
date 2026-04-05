package com.onlytpplus;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.world.level.storage.LevelData;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class OnlyTpPlusCommands {
    public static void register(RegisterCommandsEvent event) {
        Map<Integer, PermissionCheck> map = new HashMap<>();
        map.put(0, Commands.LEVEL_ALL);
        map.put(1, Commands.LEVEL_MODERATORS);
        map.put(2, Commands.LEVEL_GAMEMASTERS);
        map.put(3, Commands.LEVEL_ADMINS);
        map.put(4, Commands.LEVEL_OWNERS);
        event.getDispatcher().register(Commands.literal("otp")
                .then(Commands.literal("back")
                        .requires(Commands.hasPermission(map.get(OnlyTpPlusConfig.BACK_PERMISSION_LEVEL.get())))
                        .executes(context -> commandTpBack(context.getSource())))
                .then(Commands.literal("spawn")
                        .requires(Commands.hasPermission(map.get(OnlyTpPlusConfig.SPAWN_PERMISSION_LEVEL.get())))
                        .executes(context -> commandTpSpawn(context.getSource())))
                .then(Commands.literal("worldspawn")
                        .requires(Commands.hasPermission(map.get(OnlyTpPlusConfig.WORLDSPAWN_PERMISSION_LEVEL.get())))
                        .executes(context -> commandTpWorldSpawn(context.getSource())))
                .then(Commands.argument("player", EntityArgument.player())
                        .requires(Commands.hasPermission(map.get(OnlyTpPlusConfig.PLAYER_PERMISSION_LEVEL.get())))
                        .executes(context -> commandTpPlayer(context.getSource(), EntityArgument.getPlayer(context, "player"))))
        );
    }

    private static int failure(CommandSourceStack source, String key) {
        source.sendFailure(Component.translatable(key));
        return 0;
    }

    private static int tpWorldSpawn(CommandSourceStack source, ServerPlayer player, boolean fallback) {
        ServerLevel level = source.getServer().overworld();
        LevelData.RespawnData data = level.getWorldBorderAdjustedRespawnData(level.getRespawnData());
        boolean success = player.teleportTo(level, data.pos().getX() + 0.5, data.pos().getY(), data.pos().getZ() + 0.5,
                Set.of(), data.yaw(), data.pitch(), false);
        if (!success) return failure(source, "command.otpp.worldspawn.fail");
        if (!fallback) source.sendSuccess(() -> Component.translatable("command.otpp.worldspawn.success",
                data.pos().getX() + 0.5, data.pos().getY(), data.pos().getZ() + 0.5), false);
        else source.sendSuccess(() -> Component.translatable("command.otpp.worldspawn.fallback",
                data.pos().getX() + 0.5, data.pos().getY(), data.pos().getZ() + 0.5), false);
        return 1;
    }

    private static int commandTpBack(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Optional<GlobalPos> deathPosOpt = player.getLastDeathLocation();
        if (deathPosOpt.isEmpty()) return failure(source, "command.otpp.back.no_death");
        GlobalPos deathPos = deathPosOpt.get();
        ServerLevel level = source.getServer().getLevel(deathPos.dimension());
        if (level == null) return failure(source, "command.otpp.back.dimension_unavailable");
        BlockPos pos = deathPos.pos();
        boolean success = player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                Set.of(), player.getYRot(), player.getXRot(), false);
        if (!success) return failure(source, "command.otpp.back.fail");
        source.sendSuccess(() -> Component.translatable("command.otpp.back.success",
                pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5), false);
        return 1;
    }

    private static int commandTpSpawn(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerPlayer.RespawnConfig config = player.getRespawnConfig();
        if (config == null) return tpWorldSpawn(source, player, true);
        LevelData.RespawnData data1 = config.respawnData();
        ServerLevel level = source.getServer().getLevel(data1.dimension());
        if (level == null) return failure(source, "command.otpp.spawn.dimension_unavailable");
        LevelData.RespawnData data = level.getWorldBorderAdjustedRespawnData(data1);
        boolean success = player.teleportTo(level, data.pos().getX() + 0.5, data.pos().getY(), data.pos().getZ() + 0.5,
                Set.of(), data.yaw(), data.pitch(), false);
        if (!success) return failure(source, "command.otpp.spawn.fail");
        source.sendSuccess(() -> Component.translatable("command.otpp.spawn.success",
                data.pos().getX() + 0.5, data.pos().getY(), data.pos().getZ() + 0.5), false);
        return 1;
    }

    private static int commandTpWorldSpawn(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        return tpWorldSpawn(source, player, false);
    }

    private static int commandTpPlayer(CommandSourceStack source, ServerPlayer target) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean success = player.teleportTo(target.level(), target.getX(), target.getY(), target.getZ(),
                Set.of(), target.getYRot(), target.getXRot(), false);
        if (!success) return failure(source, "command.otpp.player.fail");
        source.sendSuccess(() -> Component.translatable("command.otpp.player.success", target.getName().getString()), false);
        return 1;
    }
}
