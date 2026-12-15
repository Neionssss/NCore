package ncore.mixins;

import io.netty.channel.ChannelFuture;
import ncore.NActionButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.awt.*;

import static ncore.TextUtils.drawWrappedText;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin extends Screen {

    @Shadow
    private Component status;
    @Shadow
    private @Nullable ChannelFuture channelFuture;
    @Shadow
    private volatile @Nullable Connection connection;
    private NActionButton cancel;

    protected ConnectScreenMixin(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        cancel = new NActionButton(width / 2 - 85, height / 2, 170, 20, "Cancel", Color.blue, this::disconnect);
    }

    private void disconnect() {
        if (channelFuture != null) {
            channelFuture.cancel(true);
            channelFuture = null;
        }

        if (connection != null) connection.disconnect(Component.empty());
        minecraft.setScreenAndShow(new TitleScreen());
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor context) {
        drawWrappedText(context, font, status, width / 2, height / 2 - 30, width - 50);
        cancel.draw(context);
    }

    @Override
    public boolean mouseClicked(final @NonNull MouseButtonEvent event, final boolean doubleClick) {
        cancel.mouseClicked(event);
        return false;
    }

}
