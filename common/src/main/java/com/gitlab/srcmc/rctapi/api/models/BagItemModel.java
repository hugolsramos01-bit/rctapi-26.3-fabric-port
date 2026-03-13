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
package com.gitlab.srcmc.rctapi.api.models;

import java.io.Serializable;
import java.util.Objects;

import org.jetbrains.annotations.NotNull;

/**
 * A pojo class for parsing trainer {@link BagItem}s.
 */
public class BagItemModel implements Serializable {
    private static final long serialVersionUID = 0L;
    
    private String item;
    private int quantity;

    /**
     * Creates a new BagItemModel.
     */
    public BagItemModel() {
        this("", 1);
    }

    /**
     * Creates a new BagItemModel with the given properties.
     * 
     * @param item Item id (namespace:item).
     * @param quantity Item quantity available per battle.
     */
    public BagItemModel(@NotNull String item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    @NotNull
    public String getItem() {
        return this.item;
    }

    public int getQuantity() {
        return this.quantity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.item, this.quantity);
    }

    @Override
    public boolean equals(Object obj) {
        return (obj instanceof BagItemModel other)
            && this.quantity == other.quantity
            && this.item.equals(other.item);
    }
}
