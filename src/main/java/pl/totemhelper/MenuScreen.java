package pl.totemhelper;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("Totem Helper")); }

    @Override
    protected void init() {
        Config c = TotemHelper.CFG;
        int x = width / 2 - 100, y = height / 2 - 95;
        toggle(x, y, "Totem Helper", () -> c.totemHelper, v -> c.totemHelper = v);
        toggle(x, y + 22, "InvMove", () -> c.invMove, v -> c.invMove = v);
        toggle(x, y + 44, "ViewModel", () -> c.viewModel, v -> c.viewModel = v);
        toggle(x, y + 66, "AutoSprint", () -> c.autoSprint, v -> {
            c.autoSprint = v;
            client.options.sprintKey.setPressed(false);
        });
        slider(x, y + 96, "X", -1, 1, c.x, v -> c.x = v);
        slider(x, y + 118, "Y", -1, 1, c.y, v -> c.y = v);
        slider(x, y + 140, "Z", -1, 1, c.z, v -> c.z = v);
        slider(x, y + 162, "Rozmiar", 0.2f, 2, c.scale, v -> c.scale = v);
    }

    private void toggle(int x, int y, String name, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x, y, 200, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "§aON" : "§cOFF"));
    }

    private void slider(int x, int y, String name, float min, float max, float start, Consumer<Float> set) {
        addDrawableChild(new SliderWidget(x, y, 200, 20, Text.empty(), (start - min) / (max - min)) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Text.literal(name + ": " + String.format("%.2f", min + value * (max - min))));
            }
            @Override protected void applyValue() { set.accept((float) (min + value * (max - min))); }
        });
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 110, 0xFFFFFFFF);
    }

    @Override public void removed() { TotemHelper.CFG.save(); }

    @Override public boolean shouldPause() { return false; }
}
