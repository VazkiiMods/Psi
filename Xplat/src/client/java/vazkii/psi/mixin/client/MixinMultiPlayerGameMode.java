/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import vazkii.psi.common.item.tool.IPsimetalTool;
import vazkii.psi.common.item.tool.ItemPsimetalSword;

@Mixin(MultiPlayerGameMode.class)
public abstract class MixinMultiPlayerGameMode {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "destroyBlock", at = @At("RETURN"))
	private void psi$predictBlockBreakCast(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
		Player player = minecraft.player;
		ItemStack stack = player.getMainHandItem();
		if(callback.getReturnValue() && !player.isCreative() && stack.getItem() instanceof DiggerItem && stack.getItem() instanceof IPsimetalTool tool) {
			tool.castOnBlockBreak(stack, player);
		}
	}

	@Inject(method = "attack", at = @At("HEAD"))
	private void psi$predictAttackCast(Player player, Entity target, CallbackInfo callback) {
		ItemStack stack = player.getWeaponItem();
		if(!player.isSpectator() && stack.getItem() instanceof ItemPsimetalSword sword && target instanceof LivingEntity living) {
			sword.predictCastOnHit(stack, living, player);
		}
	}
}
