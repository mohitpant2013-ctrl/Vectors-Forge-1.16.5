package dev.fyredeft.vectors;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

/** Compact in-game settings page for the legacy-safe Vectors options. */
public final class VectorConfigScreen extends Screen {
    private final Screen parent;

    public VectorConfigScreen(Screen parent) {
        super(new StringTextComponent("Vectors Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 102;
        int y = 42;
        addToggle(left, y, "Entity distance culling", () -> ClientRuntime.CONFIG.entities,
                value -> ClientRuntime.CONFIG.entities = value); y += 24;
        addToggle(left, y, "Particle module", () -> ClientRuntime.CONFIG.particles,
                value -> ClientRuntime.CONFIG.particles = value); y += 24;
        addToggle(left, y, "Weather module", () -> ClientRuntime.CONFIG.weather,
                value -> ClientRuntime.CONFIG.weather = value); y += 24;
        addToggle(left, y, "Chunk scheduling", () -> ClientRuntime.CONFIG.chunkScheduling,
                value -> ClientRuntime.CONFIG.chunkScheduling = value); y += 24;
        addToggle(left, y, "Adaptive quality", () -> ClientRuntime.CONFIG.adaptive,
                value -> ClientRuntime.CONFIG.adaptive = value); y += 24;
        addToggle(left, y, "Performance overlay", () -> ClientRuntime.CONFIG.overlay,
                value -> ClientRuntime.CONFIG.overlay = value); y += 30;
        addButton(new Button(left, y, 98, 20, new StringTextComponent("Performance"),
                button -> applyProfile("performance")));
        addButton(new Button(left + 104, y, 98, 20, new StringTextComponent("Balanced"),
                button -> applyProfile("balanced")));
        addButton(new Button(left, this.height - 28, 202, 20, new StringTextComponent("Done"),
                button -> closeAndSave()));
    }

    private interface BooleanGetter { boolean get(); }
    private interface BooleanSetter { void set(boolean value); }

    private void addToggle(int x, int y, String label, BooleanGetter getter, BooleanSetter setter) {
        final Button[] holder = new Button[1];
        holder[0] = new Button(x, y, 202, 20, message(label, getter.get()), button -> {
            setter.set(!getter.get());
            button.setMessage(message(label, getter.get()));
        });
        addButton(holder[0]);
    }

    private StringTextComponent message(String label, boolean enabled) {
        return new StringTextComponent(label + ": " + (enabled ? "ON" : "OFF"));
    }

    private void applyProfile(String profile) {
        ClientRuntime.CONFIG.applyProfile(profile);
        clearButtons();
        init();
    }

    private void closeAndSave() {
        ClientRuntime.saveConfig();
        minecraft.displayGuiScreen(parent);
    }

    @Override
    public void onClose() {
        closeAndSave();
    }

    @Override
    public void render(net.minecraft.client.gui.matrix.MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrixStack);
        drawCenteredString(matrixStack, font, title, width / 2, 18, 0xFFFFFF);
        drawCenteredString(matrixStack, font, "Forge 1.16.5 • OpenGL 2.1-safe controls", width / 2, height - 43, 0xAAAAAA);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }
}
