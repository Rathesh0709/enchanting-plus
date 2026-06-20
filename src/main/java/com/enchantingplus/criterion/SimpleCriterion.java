package com.enchantingplus.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Optional;

/**
 * A minimal advancement criterion that simply fires when triggered from code. It carries only the
 * standard optional {@code player} predicate, so the same class powers all four of the mod's
 * advancements — each registered as its own instance with its own id.
 */
public class SimpleCriterion extends AbstractCriterion<SimpleCriterion.Conditions> {

	@Override
	public Codec<Conditions> getConditionsCodec() {
		return Conditions.CODEC;
	}

	/** Triggers the advancement for the given player (granting it if not already earned). */
	public void trigger(ServerPlayerEntity player) {
		this.trigger(player, conditions -> true);
	}

	public record Conditions(Optional<LootContextPredicate> player) implements AbstractCriterion.Conditions {
		public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player").forGetter(Conditions::player)
		).apply(instance, Conditions::new));
	}
}
