package ru.instantxp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Выбранный цвет; хранится в config/instantxp.txt. */
public final class XpColor {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("instantxp.txt");

    public static int red = 0;
    public static int green = 200;
    public static int blue = 255;

    private XpColor() {
    }

    public static int rgb() {
        return (red << 16) | (green << 8) | blue;
    }

    public static void set(int rgb) {
        red = (rgb >> 16) & 255;
        green = (rgb >> 8) & 255;
        blue = rgb & 255;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                set(Integer.parseInt(Files.readString(FILE).trim(), 16));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[instantxp] не удалось прочитать цвет: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, String.format("%06X", rgb()));
        } catch (IOException e) {
            System.err.println("[instantxp] не удалось сохранить цвет: " + e);
        }
    }
}
