/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.common.network.message;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.NotNull;

import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.exosuit.PsiArmorEvent;
import vazkii.psi.common.core.handler.AdditiveMotionHandler;
import vazkii.psi.common.item.armor.ItemPsimetalExosuitLeggings;

public record MessageTriggerLeggingsSpell(long predictionId) implements CustomPacketPayload {

	public static final ResourceLocation ID = PsiAPI.location("message_trigger_leggings_spell");
	public static final CustomPacketPayload.Type<MessageTriggerLeggingsSpell> TYPE = new Type<>(ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, MessageTriggerLeggingsSpell> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_LONG, MessageTriggerLeggingsSpell::predictionId,
			MessageTriggerLeggingsSpell::new);

	@Override
	public @NotNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public void handle(Player player) {
		ItemStack stack = player.getItemBySlot(EquipmentSlot.LEGS);
		if(!player.isSpectator() && stack.getItem() instanceof ItemPsimetalExosuitLeggings leggings) {
			leggings.cast(stack, new PsiArmorEvent(player, PsiArmorEvent.TICK, predictionId));
		}
		AdditiveMotionHandler.acknowledgePrediction(player, predictionId);
	}
}
