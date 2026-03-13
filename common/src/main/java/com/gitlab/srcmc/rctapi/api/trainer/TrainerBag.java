/*
 * This file is part of Radical Cobblemon Trainers API.
 * Copyright (c) 2026, HDainester, All rights reserved.
 * 
 * Radical Cobblemon Trainers API can be redistributed and/or modified under the terms of the
 * Mod Community License (MCOML).
 * 
 * In short, you may share or modify the source code as you wish, as long as the
 * work stays under this license, and if you have modified the code, you must:
 * 
 *   (a) state your changes if you don't use an SVC like Git
 *   (b) list the original authors (as listed in the copyright at the top of
 *       this license)
 * 
 * When sharing binaries, you must adhere to a few more rules. Either:
 * 
 *   (a) your derivative work differs by at least 40% from the original or
 *   (b) you have received written permission from all Project Owners
 * 
 * Radical Cobblemon Trainers API is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the MCOML for more details.
 * 
 * You should have received a copy of the MCOML along with Radical Cobblemon Trainers API.
 * If not, see <https://gitlab.com/srcmc/mcoml/-/blob/main/v1/license.txt>.
 */
package com.gitlab.srcmc.rctapi.api.trainer;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.cobblemon.mod.common.api.item.PokemonSelectingItem;
import com.cobblemon.mod.common.item.battle.BagItem;
import com.cobblemon.mod.common.item.battle.BagItemLike;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * A collection of {@link BagItem}s to be used in battles.
 */
public class TrainerBag {
    private Map<BagItem, Integer> items = new HashMap<>();

    /**
     * Adds a new {@link BagItem} to the trainer bag.
     * 
     * @param itemId Resource location of the item (e.g. "cobblemon:potion").
     * @param quantity Quantity of the item to add.
     * @throws IllegalArgumentException If no such item exists.
     * @throws IllegalArgumentException If the item is neither a {@link BagItemLike} or {@link PokemonSelectingItem}.
     */
    public void add(String itemId, int quantity) {
        if(quantity > 0) {
            var itemLocation = ResourceLocation.parse(itemId);

            if(!BuiltInRegistries.ITEM.containsKey(itemLocation)) {
                throw new IllegalArgumentException("invalid item '" + itemId + "'");
            }

            var item = BuiltInRegistries.ITEM.get(itemLocation);

            if(item instanceof BagItemLike bagItemLike) {
                this.items.put(bagItemLike.getBagItem(item.getDefaultInstance()), quantity);
            } else if(item instanceof PokemonSelectingItem selectingItem) {
                this.items.put(selectingItem.getBagItem(), quantity);
            } else {
                throw new IllegalArgumentException("'" + itemId + "' is neither a BagItemLike or PokemonSelectingItem");
            }
        }
    }

    /**
     * Uses a {@link BagItem} from this bag effectively decrementing its quantity. If
     * the quantity reaches 0 or less the item is removed. Does nothing if the item is
     * not from this bag.
     * 
     * @param item {@link BagItem} to use.
     * @return The given {@link BagItem}.
     */
    public BagItem use(BagItem item) {
        this.items.computeIfPresent(item, (k, v) -> v > 1 ? v - 1 : null);
        return item;
    }

    /**
     * Retrieves a readonly set of all {@link BagItem}s within this bag.
     * 
     * @return Readonly set of {@link BagItem}.
     */
    public Set<BagItem> getItems() {
        return this.items.keySet();
    }

    /**
     * Retrieves the quantity of the given {@link BagItem} within this bag.
     * 
     * @return Quantity of the given {@link BagItem}.
     */
    public int getQuanity(BagItem item) {
        return this.items.getOrDefault(item, 0);
    }

    /**
     * Creates a new trainer bag that contains the same {@link BagItem}s and quantities
     * as this bag.
     * 
     * @return New cloned bag.
     */
    public TrainerBag clone() {
        var bag = new TrainerBag();
        bag.items.putAll(this.items);
        return bag;
    }
}
