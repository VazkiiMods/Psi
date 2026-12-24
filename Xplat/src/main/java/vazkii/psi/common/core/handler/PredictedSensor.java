/*
 * This class is distributed as part of the Psi Mod.
 * Get the Source Code in GitHub:
 * https://github.com/VazkiiMods/Psi
 *
 * Psi is Open Source and distributed under the
 * Psi License: https://psi.vazkii.net/license.php
 */
package vazkii.psi.common.core.handler;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import vazkii.psi.api.exosuit.PsiArmorEvent;
import vazkii.psi.common.client.PsiClientRuntime;
import vazkii.psi.common.network.PsiNetwork;
import vazkii.psi.common.network.message.MessageSensorPrediction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongFunction;

public final class PredictedSensor {
	private static final int MAX_WAIT_TICKS = 20;
	private static long lastProvisionalId;

	private final String eventType;
	private final List<LongFunction<CustomPacketPayload>> heldAnswers = new ArrayList<>();
	private boolean active;
	private long provisionalId = SpellPredictionIds.NONE;
	private long predictionId = SpellPredictionIds.NONE;
	private int waitTicks;

	public PredictedSensor(String eventType) {
		this.eventType = eventType;
	}

	public void tick(Player player, boolean nowActive) {
		boolean started = nowActive && !active;
		active = nowActive;

		if(player instanceof ServerPlayer serverPlayer) {
			tickServer(serverPlayer, started);
		} else if(started) {
			predict(player);
		}
	}

	public void receivePrediction(Player player, long id) {
		AdditiveMotionHandler.acknowledgePrediction(player, predictionId);
		predictionId = id;
		waitTicks = MAX_WAIT_TICKS;
	}

	public boolean holdAnswer(long id, LongFunction<CustomPacketPayload> answer) {
		return id == provisionalId && heldAnswers.add(answer);
	}

	private void predict(Player player) {
		if(!player.isLocalPlayer()) {
			PsiArmorEvent.post(new PsiArmorEvent(player, eventType));
			return;
		}

		long id = PsiClientRuntime.nextPredictionId();
		PsiArmorEvent.post(new PsiArmorEvent(player, eventType, id));
		PsiNetwork.sendToServer(new MessageSensorPrediction(eventType, id));
	}

	private void tickServer(ServerPlayer player, boolean started) {
		boolean hasCast = provisionalId != SpellPredictionIds.NONE;
		boolean hasPrediction = predictionId != SpellPredictionIds.NONE;
		boolean timedOut = (hasCast || hasPrediction) && --waitTicks <= 0;
		if(hasCast && hasPrediction || timedOut) {
			sendAnswers(player);
		}

		if(started) {
			startCast(player);
		}
	}

	private void startCast(ServerPlayer player) {
		if(predictionId != SpellPredictionIds.NONE) {
			PsiArmorEvent.post(new PsiArmorEvent(player, eventType, predictionId));
			sendAnswers(player);
			return;
		}

		sendAnswers(player);
		provisionalId = --lastProvisionalId;
		waitTicks = MAX_WAIT_TICKS;
		PsiArmorEvent.post(new PsiArmorEvent(player, eventType, provisionalId));
	}

	private void sendAnswers(ServerPlayer player) {
		heldAnswers.forEach(answer -> PsiNetwork.sendToPlayer(player, answer.apply(predictionId)));
		heldAnswers.clear();
		AdditiveMotionHandler.acknowledgePrediction(player, predictionId);
		provisionalId = SpellPredictionIds.NONE;
		predictionId = SpellPredictionIds.NONE;
	}
}
