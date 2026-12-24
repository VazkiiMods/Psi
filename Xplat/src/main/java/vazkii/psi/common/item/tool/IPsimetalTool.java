/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/Vazkii/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.common.item.tool;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.common.core.handler.PlayerData;
import vazkii.psi.common.core.handler.PsiPlayerData;
import vazkii.psi.common.core.handler.SpellPredictionIds;
import vazkii.psi.common.item.ItemCAD;
import vazkii.psi.common.item.base.ModDataComponents;
import vazkii.psi.common.spell.trick.block.PieceTrickBreakBlock;

public interface IPsimetalTool {
	//TODO TheidenHD add Datafixer

	static BlockHitResult raytraceFromEntity(Level worldIn, Player player, ClipContext.Fluid fluidMode, double range) {
		float f = player.getXRot();
		float f1 = player.getYRot();
		Vec3 vec3d = player.getEyePosition(1.0F);
		float f2 = Mth.cos(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
		float f3 = Mth.sin(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
		float f4 = -Mth.cos(-f * ((float) Math.PI / 180F));
		float f5 = Mth.sin(-f * ((float) Math.PI / 180F));
		float f6 = f3 * f4;
		float f7 = f2 * f4;
		Vec3 vec3d1 = vec3d.add((double) f6 * range, (double) f5 * range, (double) f7 * range);
		return worldIn.clip(new ClipContext(vec3d, vec3d1, ClipContext.Block.OUTLINE, fluidMode, player));
	}

	static void regen(ItemStack stack, Entity entityIn) {
		if(isItemValidForRegen(stack, entityIn)) {
			Player player = (Player) entityIn;
			PlayerData data = PsiPlayerData.get(player);
			int regenTime = stack.getOrDefault(ModDataComponents.REGEN_TIME.get(), 0);

			if(!data.overflowed && regenTime % 16 == 0 && (float) data.getAvailablePsi() / (float) data.getTotalPsi() > 0.5F) {
				data.deductPsi(150, 0, true);
				stack.setDamageValue(stack.getDamageValue() - 1);
			}
			stack.set(ModDataComponents.REGEN_TIME.get(), regenTime + 1);
		}
	}

	static boolean isItemValidForRegen(ItemStack stack, Entity entityIn) {
		if(!(entityIn instanceof Player player)) {
			return false;
		}
		return player.getOffhandItem() != stack && player.getMainHandItem() != stack && stack.getDamageValue() > 0;
	}

	static boolean isEnabled(ItemStack stack) {
		return stack.getDamageValue() < stack.getMaxDamage();
	}

	default void castOnBlockBreak(ItemStack itemstack, Player player) {
		if(!isEnabled(itemstack) || PieceTrickBreakBlock.doingHarvestCheck.get()) { //TODO Harvest Check dirty hack, why does this get triggered during TrickBreakBlock?
			return;
		}

		PlayerData data = PsiPlayerData.get(player);
		ItemStack playerCad = PsiAPI.getPlayerCAD(player);

		if(!playerCad.isEmpty()) {
			ISocketable sockets = ISocketable.socketable(itemstack);
			ItemStack bullet = sockets.getSelectedBullet();
			ItemCAD.cast(player.getCommandSenderWorld(), player, data, bullet, playerCad, 5, 10, 0.05F, (SpellContext context) -> {
				context.tool = itemstack;
				context.predictionId = SpellPredictionIds.forAction(player);
				context.positionBroken = raytraceFromEntity(player.getCommandSenderWorld(), player, ClipContext.Fluid.NONE, player.getAttributes().getValue(Attributes.BLOCK_INTERACTION_RANGE));
			});
		}
	}

	default boolean keepsAttributeWhenBroken(Holder<Attribute> attribute) {
		return !attribute.is(Attributes.ATTACK_DAMAGE);
	}
}
