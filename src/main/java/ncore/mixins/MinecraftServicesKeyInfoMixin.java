package ncore.mixins;

import com.mojang.authlib.services.MinecraftServicesKeyInfo;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MinecraftServicesKeyInfo.class)
public class MinecraftServicesKeyInfoMixin {

    @Redirect(method = "validateProperty", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", ordinal = 1))
    private void logSpam(Logger instance, String s, Object o1, Object o) {}
}
