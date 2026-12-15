package ncore;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.awt.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static ncore.NCore.mc;

public abstract class NButton {
    protected int x, y, width, height;
    protected String label;
    public static Color green = new Color(0,150,0);
    public static Color red = new Color(200, 0, 0);

    private static final Set<NButton> buttons = ConcurrentHashMap.newKeySet();
    private long lClicked = 0L;

    public NButton(int x, int y, int width, int height, String label) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.label = label;
    }

    public static Set<NButton> getButtons() {
        return buttons;
    }

    public static void clearAll() {
        buttons.clear();
    }

    public static void addButton(NButton btn) {
        buttons.add(btn);
    }

    public abstract void draw(GuiGraphicsExtractor ctx);

    protected abstract void onClick(final MouseButtonEvent event);

    public void mouseDragged(final MouseButtonEvent event) {}

    public void mouseReleased(final MouseButtonEvent event) {}

    public boolean mouseClicked(final MouseButtonEvent event) {
        if (event.isLeftMouse() && isHovered(event.x(), event.y()) && System.currentTimeMillis() - lClicked > 1000) {
            lClicked = System.currentTimeMillis();
            onClick(event);
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
            return true;
        }
        return false;
    }

    public boolean isHovered(double mX, double mY) {
        return mX >= x && mX <= x + width && mY >= y && mY <= y + height;
    }
}
