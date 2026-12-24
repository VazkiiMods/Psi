/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.fabric.mixin;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import vazkii.psi.common.attribute.base.ModAttributes;

@Mixin(Player.class)
public abstract class MixinPlayerAttributes {
	@Inject(method = "createAttributes", at = @At("RETURN"))
	private static void psi$addAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> callback) {
		callback.getReturnValue().add(ModAttributes.TOTAL_PSI.holder()).add(ModAttributes.REGEN.holder());
	}
}
