package vazkii.psi.common.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import vazkii.psi.api.capability.PsiCapabilities;
import vazkii.psi.api.internal.TooltipHelper;
import vazkii.psi.api.spell.ISpellAcceptor;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.common.client.PsiClientRuntime;
import vazkii.psi.common.core.handler.PlayerData;
import vazkii.psi.common.core.handler.PsiPlayerData;
import vazkii.psi.common.core.handler.SpellPredictionIds;
import vazkii.psi.common.item.base.ModDataComponents;

import java.util.ArrayList;
import java.util.List;

public class ItemFlashRing extends Item implements FlashRingSpellTarget {

	public ItemFlashRing(Item.Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public void verifyComponentsAfterLoad(ItemStack pStack) {
		if(pStack.has(DataComponents.CUSTOM_DATA)) {
			CustomData patch = pStack.get(DataComponents.CUSTOM_DATA);
			if(patch == null) {
				return;
			}

			CompoundTag compound = patch.copyTag();

			if(compound.contains("spell")) {
				pStack.set(DataComponents.RARITY, Rarity.RARE);
				Spell spell = Spell.createFromNBT(compound.getCompound("spell"));
				pStack.set(ModDataComponents.SPELL.get(), spell);
				compound.remove("spell");
			} else {
				pStack.set(DataComponents.RARITY, Rarity.COMMON);
			}
			CustomData.set(DataComponents.CUSTOM_DATA, pStack, compound);
		}
	}

	@NotNull
	@Override
	public Component getName(@NotNull ItemStack stack) {
		if(!ISpellAcceptor.hasSpell(stack)) {
			return super.getName(stack);
		}

		Spell cmp = stack.getOrDefault(ModDataComponents.SPELL.get(), new Spell());
		String name = cmp.name;

		if(name.isEmpty()) {
			return super.getName(stack);
		}

		return Component.literal(name);
	}

	@Override
	public void appendHoverText(@NotNull ItemStack stack, @Nullable TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag advanced) {
		TooltipHelper.tooltipIfShift(tooltip, () -> tooltip.add(Component.translatable("psimisc.bullet_cost", (int) (ISpellAcceptor.acceptor(stack).getCostModifier() * 100))));
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand usedHand) {
		ItemStack held = player.getItemInHand(usedHand);
		boolean isSneaking = player.isShiftKeyDown();

		// Open GUI if sneaking
		if(isSneaking && level.isClientSide) {
			PsiClientRuntime.openFlashRing(held);

			return new InteractionResultHolder<>(InteractionResult.SUCCESS, held);
		}

		// Cast spell if not sneaking
		if(!isSneaking && ISpellAcceptor.hasSpell(held)) {
			PlayerData data = PsiPlayerData.get(player);
			ItemStack cad = data.getCAD();

			if(cad.isEmpty()) {
				return new InteractionResultHolder<>(InteractionResult.PASS, held);
			}

			boolean casted = ItemCAD.cast(level, player, data, held, cad, 100, 25, 0.5f, ctx -> {
				ctx.castFrom = usedHand;
				ctx.predictionId = SpellPredictionIds.forAction(player);
			}).isPresent();

			return new InteractionResultHolder<>(casted ? InteractionResult.SUCCESS : InteractionResult.PASS, held);
		}

		return new InteractionResultHolder<>(InteractionResult.PASS, held);
	}

	@Override
	public void setEditedSpell(Player player, ItemStack stack, Spell spell) {
		ISpellAcceptor acceptor = PsiCapabilities.spellAcceptor(stack);
		if(acceptor != null) {
			acceptor.setSpell(player, spell);
		}
	}

	public static class SpellAcceptor implements ISpellAcceptor {
		protected final ItemStack stack;

		public SpellAcceptor(ItemStack stack) {
			this.stack = stack;
		}

		@Override
		public void setSpell(Player player, Spell spell) {
			ItemSpellDrive.setSpell(stack, spell);
		}

		@Override
		public Spell getSpell() {
			return ItemSpellDrive.getSpell(stack);
		}

		@Override
		public boolean containsSpell() {
			return stack.has(ModDataComponents.SPELL.get());
		}

		@Override
		public ArrayList<Entity> castSpell(SpellContext context) {
			context.cspell.safeExecute(context);
			return new ArrayList<>();
		}

		@Override
		public void predictSpell(SpellContext context) {
			context.cspell.safePredict(context);
		}

		@Override
		public boolean loopcastSpell(SpellContext context) {
			return false;
		}

		@Override
		public double getCostModifier() {
			return 2;
		}

		@Override
		public boolean requiresSneakForSpellSet() {
			return true;
		}
	}

}
