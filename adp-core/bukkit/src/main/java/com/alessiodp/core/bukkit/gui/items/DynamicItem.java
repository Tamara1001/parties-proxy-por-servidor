package com.alessiodp.core.bukkit.gui.items;

import lombok.RequiredArgsConstructor;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class DynamicItem extends MenuItem {
	@NotNull private Supplier<ItemStack> item;
	@NotNull private Consumer<InventoryClickEvent> click;
	
	@Override
	public @NotNull ItemStack getItem() {
		return item.get();
	}
	
	@Override
	public void performClick(InventoryClickEvent event) {
		click.accept(event);
	}
}
