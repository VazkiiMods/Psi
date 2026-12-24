/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/Vazkii/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.common.item.armor;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.exosuit.PsiArmorEvent;
import vazkii.psi.api.spell.ISpellAcceptor;
import vazkii.psi.common.client.PsiClientRuntime;
import vazkii.psi.common.network.PsiNetwork;
import vazkii.psi.common.network.message.MessageTriggerLeggingsSpell;

public class ItemPsimetalExosuitLeggings extends ItemPsimetalArmor {

	public ItemPsimetalExosuitLeggings(ArmorItem.Type type, Item.Properties properties) {
		super(type, properties);
	}

	@Override
	public String getEvent(ItemStack stack) {
		return PsiArmorEvent.TICK;
	}

	@Override
	public void onEvent(ItemStack stack, PsiArmorEvent event) {
		Player player = event.getEntity();
		boolean hasSpell = ISpellAcceptor.hasSpell(ISocketable.socketable(stack).getSelectedBullet());
		if(!event.type.equals(getEvent(stack)) || !player.isLocalPlayer() || !hasSpell) {
			return;
		}

		long predictionId = PsiClientRuntime.nextPredictionId();
		cast(stack, new PsiArmorEvent(player, event.type, predictionId));
		PsiNetwork.sendToServer(new MessageTriggerLeggingsSpell(predictionId));
	}

	@Override
	public int getCastCooldown(ItemStack stack) {
		return 0;
	}

	@Override
	public float getCastVolume() {
		return 0F;
	}

}
