package ncore.mixins;

import ncore.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.*;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackRepository;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static ncore.RenderUtils.drawLine;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {

    private final int btnHeight = 20;
    private NActionButton acButton;

    protected PauseScreenMixin() {
        super(Component.empty());
    }

    private Screen sodiumScreen() {
        try {
            var clazz = Class.forName("net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen");
            var m = clazz.getDeclaredMethod("createScreen", Screen.class);
            return (Screen) m.invoke(null, this);
        } catch (Throwable t) {
            return new VideoSettingsScreen(this, minecraft, minecraft.options);
        }
    }

    private boolean modMenuLoaded() {
        try {
            Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private Screen modMenuScreen(Screen parent) {
        try {
            var clazz = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            var ctor = clazz.getConstructor(Screen.class);
            return (Screen) ctor.newInstance(parent);
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void init(CallbackInfo ci) {
        ci.cancel();
        NButton.clearAll();
        int startXLeft = width / 2 - 155;
        int startXRight = width / 2 + 5;
        int y = height / 6;
        var settings = minecraft.options;

        List<ButtonOption> options = new ArrayList<>();
        options.add(new ButtonOption("options.skinCustomisation", () -> minecraft.setScreenAndShow(new SkinCustomizationScreen(this, settings))));
        options.add(new ButtonOption("options.sounds", () -> minecraft.setScreenAndShow(new SoundOptionsScreen(this, settings))));
        options.add(new ButtonOption("options.video", () -> minecraft.setScreenAndShow(sodiumScreen())));
        options.add(new ButtonOption("options.controls", () -> minecraft.setScreenAndShow(new ControlsScreen(this, settings))));
        options.add(new ButtonOption("options.language", () -> minecraft.setScreenAndShow(new LanguageSelectScreen(this, settings, minecraft.getLanguageManager()))));
        options.add(new ButtonOption("options.chat.title", () -> minecraft.setScreenAndShow(new ChatOptionsScreen(this, settings))));
        options.add(new ButtonOption("options.resourcepack", () -> minecraft.setScreenAndShow(new PackSelectionScreen(minecraft.getResourcePackRepository(), this::resourcePackMenu, minecraft.getResourcePackDirectory(), Component.translatable("resourcePack.title")))));
        options.add(new ButtonOption("options.accessibility.title", () -> minecraft.setScreenAndShow(new AccessibilityOptionsScreen(this, settings))));

        if (modMenuLoaded()) options.add(new ButtonOption("Mods", () -> minecraft.gui.setScreen(modMenuScreen(this))));

        for (int i = 0; i < options.size(); i++) {
            ButtonOption opt = options.get(i);
            int x = (i % 2 == 0) ? startXLeft : startXRight;
            int btnY = y + (i / 2) * 24;
            var label = Component.translatable(opt.translationKey()).getString();
            NButton.addButton(new NActionButton(x, btnY, 150, btnHeight, label, Color.cyan.darker(), opt.action()));
        }

        var fovSet = settings.fov();

        int sliderWidth = 170;
        int fovX = width / 2 - sliderWidth / 2;
        boolean spaceAbove = (height / 6 - 40) >= btnHeight;
        int fovY = spaceAbove ? 60 : (int) (height / 1.5);
        NButton.addButton(new NSliderButton(fovX, fovY, sliderWidth, btnHeight, "FOV", 30, 110, fovSet.get(), fovSet::set));
        int acY = spaceAbove ? 35 : fovY - 25;
        acButton = new NActionButton(fovX, acY, sliderWidth, btnHeight, "Auto Connect Hypixel", NCore.autoConnect ? NButton.green : NButton.red, () -> {
            NCore.acToggle();
            acButton.color = NCore.autoConnect ? NButton.green : NButton.red;
        });
        NButton.addButton(acButton);
    }

    private void resourcePackMenu(PackRepository resourcePackManager) {
        minecraft.options.updateResourcePacks(resourcePackManager);
        minecraft.gui.setScreen(this);
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void var051(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ci.cancel();

        float s = Math.max(Math.min(width, height) / 1080f, 0.5f);
        graphics.fill(0,0, width / 31, height, Color.cyan.darker().getRGB());
        // play
        int x1 = (int) (width * 0.003);
        int y1 = (int) (height * 0.9);
        int size = Math.min(width, height) / 19;
        int colorExit = 0xFFFF4444;

        for (int i = 0; i < size; i++) {
            int left = x1 + i / 3;
            int top = x1 + i / 2;
            int bottom = size - i / 2;
            graphics.fill(left, top, x1 + i, bottom, 0xFF44FF44);
        }

        // rejoin
        int segments = 16;
        float cx = x1 + size / 2f;
        float cy = y1 + size / 2f;
        float radius = size * 0.45f;
        float thickness = 4 * s;
        double startAngle = Math.toRadians(45);
        double endAngle = Math.toRadians(315);

        for (int i = 0; i < segments; i++) {
            double angle1 = startAngle + (endAngle - startAngle) * i / segments;
            double angle2 = startAngle + (endAngle - startAngle) * (i + 1) / segments;
            float xStart = cx + (float) Math.cos(angle1) * radius;
            float yStart = cy + (float) Math.sin(angle1) * radius;
            float xEnd = cx + (float) Math.cos(angle2) * radius;
            float yEnd = cy + (float) Math.sin(angle2) * radius;

            drawLine(graphics, xStart, yStart, xEnd, yEnd, thickness, 0xFFFFFFFF);
        }

        float arrowSize = size * 0.2f;
        float arrowX = cx + (float) Math.cos(endAngle) * radius;
        float arrowY = cy + (float) Math.sin(endAngle) * radius;
        float tangentX = -(float) Math.sin(endAngle);
        float tangentY = (float) Math.cos(endAngle);
        float normalX = -tangentY;
        float baseX = arrowX - tangentX * arrowSize;
        float baseY = arrowY - tangentY * arrowSize;
        float leftX = baseX + normalX * arrowSize;
        float leftY = baseY + tangentX * arrowSize;
        float rightX = baseX - normalX * arrowSize;
        float rightY = baseY - tangentX * arrowSize;

        drawLine(graphics, arrowX, arrowY, leftX, leftY, thickness, Color.green.getRGB());
        drawLine(graphics, arrowX, arrowY, rightX, rightY, thickness, Color.green.getRGB());

        // exit
        int yExit = (int) (height * 0.95);
        for (int i = 0; i < size; i++) {
            graphics.fill(i, yExit + i, x1 + i + 1, yExit + i + 1, colorExit); // \ диагональ \
            graphics.fill(size - i, yExit + i, x1 + (size - i) + 1, yExit + i + 1, colorExit); //  / диагональ /
        }

        NButton.getButtons().forEach(btn -> btn.draw(graphics));
    }
    
    @Override
    public boolean mouseClicked(final @NonNull MouseButtonEvent event, final boolean doubleClick) {
        for (NButton btn : NButton.getButtons()) btn.mouseClicked(event);

        int minDimension = Math.min(width, height);
        int buttonSize = minDimension / 20;
        double buttonX = width * 0.003;

        if (isHovered(event, buttonX, height * 0.01, buttonSize)) minecraft.gui.setScreen(null);

        var conn = minecraft.getConnection().getConnection();
        if (isHovered(event, buttonX, height * 0.95, buttonSize)) {
            conn.disconnect(Component.empty());
            minecraft.disconnect(new TitleScreen(), false);
        }

        if (isHovered(event, buttonX, height * 0.9, buttonSize)) {
            conn.disconnect(Component.literal("Reconnecting..."));
            NCore.connect();
        }

        return false;
    }

    private boolean isHovered(final @NonNull MouseButtonEvent event, double x, double y, int size) {
        double clickX = event.x();
        double clickY = event.y();

        return clickX >= x && clickX <= x + size && clickY >= y && clickY <= y + size;
    }

    @Override
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        NButton.getButtons().forEach(btn -> btn.mouseDragged(event));
        return false;
    }

}
