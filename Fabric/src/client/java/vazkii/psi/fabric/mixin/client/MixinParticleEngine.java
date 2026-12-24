/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.fabric.mixin.client;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import vazkii.psi.client.fx.FXSparkle;
import vazkii.psi.client.fx.FXWisp;
import vazkii.psi.client.fx.PsiParticleRenderType;

import java.util.List;

@Mixin(ParticleEngine.class)
public class MixinParticleEngine {
	@Shadow
	@Final
	@Mutable
	private static List<ParticleRenderType> RENDER_ORDER;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void psi$addRenderTypes(CallbackInfo callbackInfo) {
		RENDER_ORDER = ImmutableList.<ParticleRenderType>builder()
				.addAll(RENDER_ORDER)
				.add(FXWisp.NORMAL_RENDER, FXSparkle.NORMAL_RENDER)
				.build();
	}

	@Inject(
		method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V",
		at = @At(value = "JUMP", opcode = 167),
		slice = @Slice(
			from = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"),
			to = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;depthMask(Z)V")
		)
	)
	private void psi$afterRenderedType(LightTexture lightTexture, Camera camera, float partialTick, CallbackInfo callbackInfo,
			@Local ParticleRenderType particleRenderType) {
		if(particleRenderType instanceof PsiParticleRenderType psiParticleRenderType) {
			psiParticleRenderType.end();
		}
	}
}
