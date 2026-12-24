/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.fabric.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import vazkii.psi.client.core.handler.KeybindHandler;
import vazkii.psi.mixin.client.AccessorKeyMapping;

@Mixin(KeyMapping.class)
public class MixinKeyMapping {
	@Inject(method = "set", at = @At("TAIL"))
	private static void psi$setConflictingKeybind(InputConstants.Key key, boolean held, CallbackInfo callbackInfo) {
		if(key.equals(((AccessorKeyMapping) KeybindHandler.keybind).psi$getKey())) {
			KeybindHandler.keybind.setDown(held);
		}
	}
}
