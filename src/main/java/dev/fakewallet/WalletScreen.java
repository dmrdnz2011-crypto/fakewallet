package dev.fakewallet;

import java.util.function.Consumer;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WalletScreen extends Screen {
    public WalletScreen() {
        super(Component.literal("Fake Wallet"));
    }

    @Override
    protected void init() {
        Config c = Config.current;
        int left = width / 2 - 100;
        int top = Math.max(8, height / 2 - 90);

        addRenderableWidget(new StringWidget(left, top, 200, 20, title, font));

        EditBox amount = new EditBox(font, left, top + 24, 200, 20, Component.literal("Amount"));
        amount.setMaxLength(20);
        amount.setValue(c.amount);
        amount.setResponder(v -> c.amount = v);
        addRenderableWidget(amount);

        addRenderableWidget(Button.builder(colorText(), b -> {
            c.color = Math.floorMod(c.color + 1, FakeWallet.COLOR_NAMES.length);
            b.setMessage(colorText());
        }).bounds(left, top + 48, 200, 20).build());

        addRenderableWidget(new Slider(left, top + 72, "Size", (c.size - 0.5f) / 2.5f, v -> c.size = 0.5f + v * 2.5f));
        addRenderableWidget(new Slider(left, top + 96, "Left / right", c.x, v -> c.x = v));
        addRenderableWidget(new Slider(left, top + 120, "Up / down", c.y, v -> c.y = v));

        addRenderableWidget(Button.builder(visibleText(), b -> {
            c.visible = !c.visible;
            b.setMessage(visibleText());
        }).bounds(left, top + 144, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 102, top + 144, 98, 20).build());
    }

    private static Component colorText() {
        return Component.literal("Color: " + FakeWallet.COLOR_NAMES[Math.floorMod(Config.current.color, FakeWallet.COLOR_NAMES.length)]);
    }

    private static Component visibleText() {
        return Component.literal("Shown: " + (Config.current.visible ? "ON" : "OFF"));
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    private static final class Slider extends AbstractSliderButton {
        private final String name;
        private final Consumer<Float> set;

        Slider(int x, int y, String name, float start, Consumer<Float> set) {
            super(x, y, 200, 20, Component.empty(), Math.clamp(start, 0.0f, 1.0f));
            this.name = name;
            this.set = set;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(name + ": " + Math.round(value * 100) + "%"));
        }

        @Override
        protected void applyValue() {
            set.accept((float) value);
        }
    }
}
