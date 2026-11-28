package com.example.donutlocalsim;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class DonutLocalSim implements ClientModInitializer {
    private static BigDecimal balance = new BigDecimal("4100000");
    private static String notice = "";
    private static int noticeTicks = 0;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("fakebalance")
                .then(ClientCommandManager.argument("amount", StringArgumentType.word())
                    .executes(context -> {
                        BigDecimal amount = parseAmount(StringArgumentType.getString(context, "amount"));
                        if (amount == null || amount.signum() < 0) {
                            context.getSource().sendError(Text.literal("Use: /fakebalance <amount> (e.g. 4.1M, 10B)"));
                            return 0;
                        }
                        balance = amount;
                        context.getSource().sendFeedback(Text.literal("[LOCAL SIM] Balance set to " + money(balance)).formatted(Formatting.GREEN));
                        return 1;
                    })));

            dispatcher.register(ClientCommandManager.literal("fakebal")
                .executes(context -> {
                    context.getSource().sendFeedback(Text.literal("[LOCAL SIM] Balance: " + money(balance)).formatted(Formatting.GREEN));
                    return 1;
                }));

            dispatcher.register(ClientCommandManager.literal("pay")
                .then(ClientCommandManager.argument("player", StringArgumentType.word())
                    .then(ClientCommandManager.argument("amount", StringArgumentType.word())
                        .executes(context -> {
                            String player = StringArgumentType.getString(context, "player");
                            BigDecimal amount = parseAmount(StringArgumentType.getString(context, "amount"));
                            if (amount == null || amount.signum() <= 0) {
                                context.getSource().sendError(Text.literal("Use: /pay <player> <amount> (e.g. 500K, 1M, 1B)"));
                                return 0;
                            }
                            notice = "[LOCAL SIM] You paid " + player + " " + money(amount);
                            noticeTicks = 100;
                            context.getSource().sendFeedback(Text.literal(notice).formatted(Formatting.YELLOW));
                            return 1;
                        }))));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (noticeTicks > 0) noticeTicks--;
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            if (client.player == null) return;
            String playerName = client.player.getName().getString();
            String title = "LOCAL SIM";
            String name = playerName;
            String amount = money(balance);
            int width = Math.max(client.textRenderer.getWidth(title),
                    Math.max(client.textRenderer.getWidth(name), client.textRenderer.getWidth("$ " + amount))) + 12;
            int x = client.getWindow().getScaledWidth() - width - 8;
            int y = 52;
            drawContext.fill(x, y, x + width, y + 42, 0x99000000);
            drawContext.drawText(client.textRenderer, title, x + 6, y + 4, 0xFFFFC04D, false);
            drawContext.drawText(client.textRenderer, name, x + 6, y + 16, 0xFFFFD6C0, false);
            drawContext.drawText(client.textRenderer, "$ " + amount, x + 6, y + 28, 0xFF80FF50, false);
            if (noticeTicks > 0 && !notice.isEmpty()) {
                int noticeWidth = client.textRenderer.getWidth(notice) + 12;
                int nx = (client.getWindow().getScaledWidth() - noticeWidth) / 2;
                int ny = client.getWindow().getScaledHeight() - 62;
                drawContext.fill(nx, ny - 4, nx + noticeWidth, ny + 14, 0xCC000000);
                drawContext.drawText(client.textRenderer, notice, nx + 6, ny, 0xFFFFFF55, false);
            }
        });
    }

    private static BigDecimal parseAmount(String raw) {
        try {
            String value = raw.toUpperCase(Locale.ROOT).replace(",", "").replace("$", "");
            BigDecimal multiplier = BigDecimal.ONE;
            if (value.endsWith("K")) { multiplier = new BigDecimal("1000"); value = value.substring(0, value.length() - 1); }
            else if (value.endsWith("M")) { multiplier = new BigDecimal("1000000"); value = value.substring(0, value.length() - 1); }
            else if (value.endsWith("B")) { multiplier = new BigDecimal("1000000000"); value = value.substring(0, value.length() - 1); }
            return new BigDecimal(value).multiply(multiplier);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String money(BigDecimal value) {
        BigDecimal abs = value.abs();
        if (abs.compareTo(new BigDecimal("1000000000")) >= 0)
            return scaled(value, "1000000000") + "B";
        if (abs.compareTo(new BigDecimal("1000000")) >= 0)
            return scaled(value, "1000000") + "M";
        if (abs.compareTo(new BigDecimal("1000")) >= 0)
            return scaled(value, "1000") + "K";
        return value.stripTrailingZeros().toPlainString();
    }

    private static String scaled(BigDecimal value, String divisor) {
        return value.divide(new BigDecimal(divisor), 2, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }
}
