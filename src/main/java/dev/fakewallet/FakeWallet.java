package dev.fakewallet;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public class FakeWallet implements ClientModInitializer {
    public static final String[] COLOR_NAMES = {"Green", "Gold", "Aqua", "Pink", "White"};
    private static final int[] COLORS = {0xFF55FF55, 0xFFFFAA00, 0xFF55FFFF, 0xFFFF55FF, 0xFFFFFFFF};
    private static final String TAG = "FAKE ";

    @Override
    public void onInitializeClient() {
        Config.load();

        // Its own command, so the server's /bal is left alone.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
                ClientCommands.literal("fakebal")
                        .executes(ctx -> show(ctx.getSource()))
                        .then(ClientCommands.argument("amount", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    String value = StringArgumentType.getString(ctx, "amount").trim();
                                    Config.current.amount = value.substring(0, Math.min(value.length(), 20));
                                    Config.save();
                                    return show(ctx.getSource());
                                }))));

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("fakewallet", "main"));
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fakewallet.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new WalletScreen());
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("fakewallet", "wallet"), (graphics, delta) -> {
                    Config c = Config.current;
                    Minecraft client = Minecraft.getInstance();
                    if (!c.visible || client.player == null) return;

                    String money = "$" + c.amount;
                    int tagWidth = client.font.width(TAG);
                    int w = tagWidth + client.font.width(money) + 8;
                    int left = Math.round(c.x * Math.max(0, graphics.guiWidth() - w * c.size));
                    int top = Math.round(c.y * Math.max(0, graphics.guiHeight() - 16 * c.size));

                    graphics.pose().pushMatrix();
                    graphics.pose().translate(left, top);
                    graphics.pose().scale(c.size, c.size);
                    graphics.fill(0, 0, w, 16, 0x90000000);
                    // The FAKE tag is part of the panel on purpose.
                    graphics.text(client.font, TAG, 4, 4, 0xFFFF5555);
                    graphics.text(client.font, money, 4 + tagWidth, 4, COLORS[Math.floorMod(c.color, COLORS.length)]);
                    graphics.pose().popMatrix();
                });
    }

    private static int show(FabricClientCommandSource source) {
        source.sendFeedback(Component.literal("FAKE balance: $" + Config.current.amount));
        return 1;
    }
}
