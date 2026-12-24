/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.common.core.handler;

import net.minecraft.world.entity.player.Player;

import vazkii.psi.common.client.PsiClientRuntime;
import vazkii.psi.common.network.PsiNetwork;
import vazkii.psi.common.network.message.MessageActionPrediction;

public final class SpellPredictionIds {
	public static final long NONE = 0;

	private SpellPredictionIds() {}

	public static long forAction(Player player) {
		if(!player.level().isClientSide) {
			return PsiPlayerData.get(player).actionPredictionId;
		}
		if(!player.isLocalPlayer()) {
			return NONE;
		}

		long id = PsiClientRuntime.nextPredictionId();
		PsiNetwork.sendToServer(new MessageActionPrediction(id));
		return id;
	}

	public static boolean isProvisional(long id) {
		return id < NONE;
	}

	public static long forLoopcast(long castId, int loopcastIndex) {
		return castId == NONE ? NONE : castId + loopcastIndex;
	}

	public static boolean isLoopcast(long id) {
		return (int) id != 0;
	}
}
