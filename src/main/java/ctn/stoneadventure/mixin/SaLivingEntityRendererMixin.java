package ctn.stoneadventure.mixin;

import ctn.stoneadventure.client.renderer.SaPetrificationRenderLayer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 给所有活体渲染器追加石化覆盖层。 */
@Mixin(LivingEntityRenderer.class)
public abstract class SaLivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> {
	protected SaLivingEntityRendererMixin(EntityRendererProvider.Context context) {
		super(context);
	}

	@SuppressWarnings("unchecked")
	@Inject(method = "<init>", at = @At("RETURN"))
	private void stoneadventure$addPetrificationLayer(EntityRendererProvider.Context context, M model, float shadowRadius, CallbackInfo ci) {
		((LivingEntityRenderer<T, M>) (Object) this).addLayer(new SaPetrificationRenderLayer<>((LivingEntityRenderer<T, M>) (Object) this));
	}
}
