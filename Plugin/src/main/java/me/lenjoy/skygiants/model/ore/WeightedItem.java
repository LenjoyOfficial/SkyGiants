package me.lenjoy.skygiants.model.ore;

import java.util.Collection;

import javax.annotation.Nullable;

import org.mineacademy.fo.RandomUtil;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

@AllArgsConstructor
@Getter
public final class WeightedItem<T> {
	private T item;
	private int weight;

	public static <T> @Nullable T nextItem(@NonNull Collection<WeightedItem<T>> items) {
		int totalWeight = 0;

		for (final WeightedItem<T> item : items)
			totalWeight += item.weight;

		if (totalWeight <= 0)
			return null;

		int roll = RandomUtil.nextInt(totalWeight);

		for (final WeightedItem<T> item : items) {
			roll -= item.weight;

			if (roll < 0)
				return item.item;
		}

		return items.iterator().next().getItem();
	}
}
