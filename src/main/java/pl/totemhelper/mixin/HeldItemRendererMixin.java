package pl.totemhelper.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.totemhelper.TotemHelper;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;push()V", ordinal = 0, shift = At.Shift.AFTER))
    private void totemhelper$move(CallbackInfo ci, @Local(argsOnly = true) Hand hand,
                                  @Local(argsOnly = true) MatrixStack matrices) {
        var c = TotemHelper.CFG;
        if (c.viewModel) matrices.translate(hand == Hand.MAIN_HAND ? c.x : -c.x, c.y, c.z);
    }

    @Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at = @At("HEAD"))
    private void totemhelper$scale(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices) {
        var c = TotemHelper.CFG;
        if (c.viewModel) matrices.scale(c.scale, c.scale, c.scale);
    }
}
