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
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import com.gitlab.srcmc.rctapi.api.ai.RCTBattleAI;
import com.gitlab.srcmc.rctapi.api.util.JTO;
import com.gitlab.srcmc.rctapi.api.util.Text;

/**
 * A pojo class for parsing {@link Trainer}.
 */
public class TrainerModel implements Serializable {
    private static final long serialVersionUID = 0L;
    
    private Text name;
    private JTO<BattleAI> ai;
    private List<BagItemModel> bag;
    private List<PokemonModel> team;
    private String battleTheme;

    /**
     * Creates a new TrainerModel.
     */
    public TrainerModel() {
        this(Text.empty(), JTO.of(RCTBattleAI::new), List.of(), List.of());
    }

    /**
     * Creates a new TrainerModel with the given properties.
     * 
     * @param name Name of the trainer.
     * @param ai Battle AI type used by the trainer.
     * @param bag Bag of items the trainer may use in a battle.
     * @param team Pokemon party of the trainer.
     */
    public TrainerModel(@NotNull String name, @NotNull JTO<BattleAI> ai, @NotNull List<BagItemModel> bag, @NotNull List<PokemonModel> team) {
        this(Text.literal(name), ai, bag, team);
    }

    /**
     * Creates a new TrainerModel with the given properties.
     * 
     * @param name Name of the trainer.
     * @param ai Battle AI type used by the trainer.
     * @param bag Bag of items the trainer may use in a battle.
     * @param team Pokemon party of the trainer.
     */
    public TrainerModel(@NotNull Text name, @NotNull JTO<BattleAI> ai, @NotNull List<BagItemModel> bag, @NotNull List<PokemonModel> team) {
        this(name, ai, bag, team, "");
    }

    /**
     * Creates a new TrainerModel with the given properties.
     * 
     * @param name Name of the trainer.
     * @param battleTheme Resource location of a {@link SoundEvent}.
     * @param ai Battle AI type used by the trainer.
     * @param bag Bag of items the trainer may use in a battle.
     * @param team Pokemon party of the trainer.
     */
    public TrainerModel(@NotNull Text name, @NotNull JTO<BattleAI> ai, @NotNull List<BagItemModel> bag, @NotNull List<PokemonModel> team, @NotNull String battleTheme) {
        this.name = name;
        this.ai = ai;
        this.bag = bag;
        this.team = team;
        this.battleTheme = battleTheme;
    }

    @NotNull
    public Text getName() {
        return this.name;
    }

    @NotNull
    public List<BagItemModel> getBag() {
        return this.bag;
    }

    @NotNull
    public List<PokemonModel> getTeam() {
        return this.team;
    }

    @NotNull
    public String getBattleTheme() {
        return this.battleTheme;
    }

    @NotNull
    public JTO<BattleAI> getAI() {
        return this.ai;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.team, this.bag, this.battleTheme);
    }

    @Override
    public boolean equals(Object obj) {
        return (obj instanceof TrainerModel other)
            && this.name.equals(other.name)
            && this.bag.equals(other.bag)
            && this.battleTheme.equals(other.battleTheme)
            && this.team.equals(other.team);
    }
}
