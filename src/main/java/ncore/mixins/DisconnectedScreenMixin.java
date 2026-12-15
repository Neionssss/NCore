package ncore.mixins;

import ncore.NActionButton;
import ncore.NButton;
import ncore.NCore;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

import static ncore.TextUtils.drawWrappedText;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectedScreenMixin extends Screen {

    @Shadow
    @Final
    private DisconnectionDetails details;

    protected DisconnectedScreenMixin(Component title) {
        super(title);
    }


    @Inject(method = "init", at=@At("HEAD"), cancellable = true)
    private void init(CallbackInfo ci) {
        ci.cancel();
        recreateButtons();
    }

    @Override
    public void resize(final int width, final int height) {
        super.resize(width, height);
        recreateButtons();
    }

    private void recreateButtons() {
        NButton.clearAll();
        NButton.addButton(new NActionButton(width / 2 - 100, height / 2, 200, 50, "Reconnect", Color.orange, NCore::connect));
        NButton.addButton(new NActionButton(width / 2 - 100, height / 2 + 60, 200, 50, "To Menu", Color.red, () -> minecraft.setScreenAndShow(new TitleScreen())));
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor context) {
        drawWrappedText(context, font, details.reason(), width / 2, height / 2 - 30, width - 50);
        NButton.getButtons().forEach(btn -> btn.draw(context));
    }

    @Override
    public boolean mouseClicked(final @NonNull MouseButtonEvent event, final boolean doubleClick) {
        NButton.getButtons().forEach(btn -> btn.mouseClicked(event));
        return false;
    }

}
