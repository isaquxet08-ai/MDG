package com.example.fission.command;

import com.example.fission.FissionMod;
import com.example.fission.physics.NeutronLimits;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * M1 安全指令：/fission purge
 * 一键清除世界内所有中子投掷物，并复位 SCRAM 状态。
 * 反馈文本走 lang key（command.fission.purge），不写死。
 */
// RegisterCommandsEvent 发布在 NeoForge.EVENT_BUS；NeoForge 21 中该总线枚举名为 GAME（旧版 FORGE 已改名）
@EventBusSubscriber(modid = FissionMod.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class FissionCommands {
    private FissionCommands() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("fission")
                .then(Commands.literal("purge")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            CommandSourceStack src = ctx.getSource();
                            ServerLevel level = src.getLevel();
                            int removed = NeutronLimits.count(level);
                            NeutronLimits.clearAll(level);
                            NeutronLimits.resetScram();
                            src.sendSuccess(() -> Component.translatable(
                                    "command.fission.purge", removed), true);
                            return removed;
                        })));
    }
}
