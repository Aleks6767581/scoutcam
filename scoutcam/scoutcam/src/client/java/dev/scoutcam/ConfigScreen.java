package dev.scoutcam;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Small in-game menu (default key: Right Shift) with cycle/toggle buttons. */
public class ConfigScreen extends Screen {
    private static final int W = 200, H = 20, GAP = 24;

    public ConfigScreen() {
        super(Component.translatable("scoutcam.menu.title"));
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        int left = this.width / 2 - W - 5;
        int right = this.width / 2 + 5;
        int y = 40;

        // ---- Left column: ESP ----
        toggle(left, y, () -> label("ESP", c.espEnabled), () -> { c.espEnabled = !c.espEnabled; if (!c.espEnabled) EspScanner.clear(); }); y += GAP;
        toggle(left, y, () -> label("Storage", c.showStorage), () -> c.showStorage = !c.showStorage); y += GAP;
        toggle(left, y, () -> label("Spawners", c.showSpawners), () -> c.showSpawners = !c.showSpawners); y += GAP;
        toggle(left, y, () -> label("Beds", c.showBeds), () -> c.showBeds = !c.showBeds); y += GAP;
        toggle(left, y, () -> label("Furnaces", c.showFurnaces), () -> c.showFurnaces = !c.showFurnaces); y += GAP;
        toggle(left, y, () -> label("Base clusters", c.showClusters), () -> c.showClusters = !c.showClusters); y += GAP;
        toggle(left, y, () -> label("Tracers", c.tracers), () -> c.tracers = !c.tracers);

        // ---- Right column: numbers + freecam ----
        y = 40;
        toggle(right, y, () -> Component.literal("Scan range: " + c.espRangeChunks + " chunks"),
                () -> c.espRangeChunks = c.espRangeChunks >= 16 ? 2 : c.espRangeChunks + 2); y += GAP;
        toggle(right, y, () -> Component.literal("Base threshold: " + c.clusterThreshold),
                () -> c.clusterThreshold = c.clusterThreshold >= 15 ? 3 : c.clusterThreshold + 1); y += GAP;
        toggle(right, y, () -> Component.literal("Line width: " + c.lineWidth),
                () -> c.lineWidth = c.lineWidth >= 4f ? 1f : c.lineWidth + 0.5f); y += GAP;
        toggle(right, y, () -> Component.literal("Freecam speed: " + c.freecamSpeed + "x"),
                () -> c.freecamSpeed = c.freecamSpeed >= 4f ? 0.25f : c.freecamSpeed + 0.25f); y += GAP;
        toggle(right, y, () -> Component.literal("Freecam: " + (Freecam.isActive() ? "ON" : "OFF")),
                Freecam::toggle); y += GAP;

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(this.width / 2 - 50, this.height - 40, 100, H).build());
    }

    private void toggle(int x, int y, Supplier<Component> text, Runnable action) {
        addRenderableWidget(Button.builder(text.get(), b -> {
            action.run();
            b.setMessage(text.get());
            Config.save();
        }).bounds(x, y, W, H).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
