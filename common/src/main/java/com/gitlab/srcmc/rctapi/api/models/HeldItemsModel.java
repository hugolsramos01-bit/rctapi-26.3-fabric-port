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
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

/**
 * A pojo class for parsing lists of held items to allow fallback values. Supports
 * assignment from string literals for lists with 1 element.
 */
public class HeldItemsModel implements Serializable {
    private static final long serialVersionUID = 0L;

    private String[] itemIds;

    public HeldItemsModel() {
        this.itemIds = new String[0];
    }

    public HeldItemsModel(String itemId) {
        if(itemId.isBlank()) {
            this.itemIds = new String[0];
        } else {
            this.itemIds = new String[]{itemId};
        }
    }

    public HeldItemsModel(Collection<String> itemIds) {
        this.itemIds = itemIds.stream().filter(id -> !id.isBlank()).toArray(n -> new String[n]);
    }

    public String[] getItemIds() {
        return this.itemIds;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.itemIds);
    }

    @Override
    public boolean equals(Object obj) {
        return (obj instanceof HeldItemsModel other) && (this == other || Arrays.equals(this.itemIds, other.itemIds));
    }

    public static class Deserializer implements JsonDeserializer<HeldItemsModel> {
        @Override
        public HeldItemsModel deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            try {
                var id = json.getAsString();
                return new HeldItemsModel(id);
            } catch(UnsupportedOperationException | IllegalStateException e) {
                var list = new ArrayList<String>();
                json.getAsJsonArray().forEach(je -> list.add(je.getAsString()));
                return new HeldItemsModel(list);
            }
        }
    }
}
