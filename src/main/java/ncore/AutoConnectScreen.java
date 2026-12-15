package ncore;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.awt.*;

public class AutoConnectScreen extends Screen {

    protected AutoConnectScreen() {
        super(Component.nullToEmpty("AC Screen"));
    }

    NActionButton bYes;
    NActionButton bNo;

    @Override
    public void init() {
        int x = width / 2;
        int y = height / 2;
        int gap = 5;
        int bw = 120;

        bYes = new NActionButton(x + gap, y, bw, 50, "Yes", NButton.green, () -> exit(true));
        bNo  = new NActionButton(x - gap - bw, y, bw, 50, "No", NButton.red, () -> exit(false));
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics) {
        graphics.centeredText(minecraft.font, "Would you like to automatically join Hypixel on game start?", width / 2, height / 2 - 40, Color.cyan.getRGB());
        bYes.draw(graphics);
        bNo.draw(graphics);
    }

    @Override
    public boolean mouseClicked(final @NonNull MouseButtonEvent event, final boolean doubleClick) {
        bYes.mouseClicked(event);
        bNo.mouseClicked(event);
        return false;
    }

    private void exit(boolean ac) {
        NCore.autoConnect = ac;
        NCore.saveConfig();
        if (!ac) minecraft.setScreenAndShow(new TitleScreen()); else NCore.connect();
    }
}
