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
 *   (a) your derivative work differs sufficiently from the original or
 *   (b) you have received written permission from all Project Owners
 * 
 * Radical Cobblemon Trainers API is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the MCOML for more details.
 * 
 * You should have received a copy of the MCOML along with Radical Cobblemon Trainers API.
 * If not, see <https://gitlab.com/srcmc/mcoml/-/blob/main/v1/license.txt>.
 */
package com.gitlab.srcmc.rctapi.api.ai.utils;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Function;
import java.util.stream.Stream;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

public class BattleScript extends ArrayList<BattleScript.Action> {
    private int index;

    public BattleScript() {
    }

    protected BattleScript(Collection<BattleScript.Action> source) {
        super(source);
    }

    public Action getAction() {
        return this.get(this.index);
    }

    public boolean hasAction() {
        return this.index < this.size();
    }

    public BattleScript start() {
        return new BattleScript(this);
    }

    public void proceed() {
        this.index++;
    }

    public void abort() {
        this.index = Integer.MAX_VALUE;
    }

    public static interface Action {
        ActionType type();
    }

    public static record MoveAction(String moveId) implements Action {
        @Override
        public ActionType type() {
            return ActionType.MOVE;
        }

        @Override
        public String toString() {
            return String.format("%s:%s", this.type().key(), this.moveId());
        }
    }

    public static class SwitchAction implements Action {
        private final int position;

        public SwitchAction(String position) throws JsonParseException {
            try {
                this.position = Integer.parseInt(position);
            } catch(NumberFormatException e) {
                throw new JsonParseException(e);
            }
        }

        public int position() {
            return this.position;
        }

        @Override
        public ActionType type() {
            return ActionType.SWITCH;
        }

        @Override
        public String toString() {
            return String.format("%s:%d", this.type().key(), this.position());
        }
    }

    public static class ItemAction implements Action {
        private static final String ID_PREFIX = "item.";
        private static final String ID_PREFIX_DEFAULT = ID_PREFIX + "cobblemon.";
        private final String itemId;

        public ItemAction(String itemId) {
            this.itemId = !itemId.startsWith(ID_PREFIX)
                ? ID_PREFIX_DEFAULT + itemId
                : itemId;
        }

        public String itemId() {
            return this.itemId;
        }

        @Override
        public ActionType type() {
            return ActionType.ITEM;
        }

        @Override
        public String toString() {
            return String.format("%s:%s", this.type().key(), this.itemId());
        }
    }

    private static Action parseAction(String s) throws JsonParseException {
        var sep = s.indexOf(":");

        if(sep >= 0) {
            var key = s.substring(0, sep);
            var input = s.substring(sep + 1);

            for(var actionType : ActionType.values()) {
                if(actionType.key().equals(key)) {
                    return actionType.create(input);
                }
            }

            throw new JsonParseException(String.format("No such action type '%s'. Use one of: %s", key, Stream.of(ActionType.values()).map(ActionType::key).reduce((a, b) -> a + ", " + b).orElse("<no types defined>")));
        } else {
            return new MoveAction(s);
        }
    }

    public static enum ActionType {
        MOVE("move", MoveAction::new),
        SWITCH("switch", SwitchAction::new),
        ITEM("item", ItemAction::new);

        private Function<String, Action> ctor;
        private String key;

        private ActionType(String key, Function<String, Action> ctor) {
            this.key = key;
            this.ctor = ctor;
        }

        public String key() {
            return this.key;
        }

        public Action create(String s) {
            return this.ctor.apply(s);
        }
    }

    public static class ActionDeserializer implements JsonDeserializer<BattleScript.Action> {
        @Override
        public BattleScript.Action deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return parseAction(json.getAsString());
        }
    }
}
