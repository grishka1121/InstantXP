package ru.instantxp;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** RGB-палитра: три ползунка и семь готовых цветов. */
public class ColorScreen extends Screen {
    private static final int[] PRESETS = {
            0xFF3030, 0xFF9020, 0xFFE030, 0x40FF40, 0x30D0FF, 0x4060FF, 0xC040FF
    };
    private static final String[] NAMES = {
            "Красный", "Оранж.", "Жёлтый", "Зелёный", "Голубой", "Синий", "Фиолет."
    };

    private StringWidget preview;

    public ColorScreen() {
        super(Component.literal("Цвет опыта"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 80;

        this.preview = new StringWidget(x, y, 200, 20, previewText(), this.font);
        this.addRenderableWidget(this.preview);

        this.addRenderableWidget(new ChannelSlider(x, y + 24, "R", 16));
        this.addRenderableWidget(new ChannelSlider(x, y + 48, "G", 8));
        this.addRenderableWidget(new ChannelSlider(x, y + 72, "B", 0));

        for (int i = 0; i < PRESETS.length; i++) {
            int color = PRESETS[i];
            int bx = x - 4 + (i % 4) * 52;
            int by = y + 100 + (i / 4) * 24;
            this.addRenderableWidget(Button.builder(
                    Component.literal(NAMES[i]).withColor(color),
                    button -> {
                        XpColor.set(color);
                        this.rebuildWidgets();
                    }).bounds(bx, by, 50, 20).build());
        }

        this.addRenderableWidget(Button.builder(Component.literal("Готово"), button -> this.onClose())
                .bounds(x, y + 152, 200, 20).build());
    }

    private static Component previewText() {
        return Component.literal("●●● Цвет опыта ●●●").withColor(XpColor.rgb());
    }

    @Override
    public void removed() {
        XpColor.save();
        super.removed();
    }

    private class ChannelSlider extends AbstractSliderButton {
        private final String name;
        private final int shift;

        ChannelSlider(int x, int y, String name, int shift) {
            super(x, y, 200, 20, Component.empty(), ((XpColor.rgb() >> shift) & 255) / 255.0);
            this.name = name;
            this.shift = shift;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(name + ": " + (int) Math.round(value * 255)));
        }

        @Override
        protected void applyValue() {
            int channel = (int) Math.round(value * 255);
            XpColor.set((XpColor.rgb() & ~(255 << shift)) | (channel << shift));
            preview.setMessage(previewText());
        }
    }
}
