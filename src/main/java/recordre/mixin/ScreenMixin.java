package recordre.mixin;

import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import recordre.Recorder;

@Mixin(Screen.class)
public class ScreenMixin {
    @Inject(method = "added", at = @At("HEAD"))
    private void recordre$open(CallbackInfo ci) {
        Recorder.screen("open", ((Screen) (Object) this).getTitle().getString());
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void recordre$close(CallbackInfo ci) {
        Recorder.screen("close", ((Screen) (Object) this).getTitle().getString());
    }
}
