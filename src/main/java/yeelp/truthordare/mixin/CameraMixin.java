package yeelp.truthordare.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import yeelp.truthordare.util.FluidBehaviourSwapper;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @ModifyReturnValue(method = "getSubmersionType", at = @At("RETURN"))
    private CameraSubmersionType alterSubmersionType(CameraSubmersionType type) {
        if(FluidBehaviourSwapper.isBehaviourSwappable(MinecraftClient.getInstance().player)) {
            for(FluidBehaviourSwapper behaviour : FluidBehaviourSwapper.values()) {
                if(behaviour.getCameraSubmersionType() == type) {
                    return behaviour.opposite().getCameraSubmersionType();
                }
            }
        }
        return type;
    }
}
