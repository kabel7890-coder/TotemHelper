package pl.totemhelper;

import java.util.Random;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.*;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import pl.totemhelper.mixin.HandledScreenAccessor;
import pl.totemhelper.mixin.MouseAccessor;

public class TotemHelper implements ClientModInitializer {
    public static final Config CFG = Config.load();
    private final Random random = new Random();
    private Screen lastScreen;

    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.totemhelper.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P,
                KeyBinding.Category.create(Identifier.of("totemhelper", "main"))));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            if (CFG.autoSprint) mc.options.sprintKey.setPressed(true);
            if (CFG.invMove) invMove(mc);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            Screen screen = mc.currentScreen;
            if (CFG.totemHelper && screen != lastScreen && screen instanceof InventoryScreen inv) pointAtTotem(mc, inv);
            lastScreen = screen;
        });
    }

    private static void invMove(MinecraftClient mc) {
        Screen s = mc.currentScreen;
        boolean allowed = s instanceof MenuScreen || (s instanceof HandledScreen<?>
                && !(s instanceof AnvilScreen) && !(s instanceof CreativeInventoryScreen));
        if (!allowed) return;
        GameOptions o = mc.options;
        for (KeyBinding k : new KeyBinding[]{o.forwardKey, o.backKey, o.leftKey, o.rightKey, o.jumpKey}) {
            InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(k);
            if (key.getCategory() == InputUtil.Type.KEYSYM) {
                k.setPressed(InputUtil.isKeyPressed(mc.getWindow(), key.getCode()));
            }
        }
    }

    private void pointAtTotem(MinecraftClient mc, InventoryScreen screen) {
        // sloty 9-44: ekwipunek + hotbar
        var totems = screen.getScreenHandler().slots.stream()
                .filter(s -> s.id >= 9 && s.id < 45 && s.getStack().isOf(Items.TOTEM_OF_UNDYING))
                .toList();
        if (totems.isEmpty()) return;
        Slot slot = totems.get(random.nextInt(totems.size()));
        HandledScreenAccessor pos = (HandledScreenAccessor) screen;
        Window w = mc.getWindow();
        double x = (pos.getLeft() + slot.x + 8) * (double) w.getWidth() / w.getScaledWidth();
        double y = (pos.getTop() + slot.y + 8) * (double) w.getHeight() / w.getScaledHeight();
        GLFW.glfwSetCursorPos(w.getHandle(), x, y);
        MouseAccessor mouse = (MouseAccessor) mc.mouse;
        mouse.setCursorX(x);
        mouse.setCursorY(y);
    }
}
