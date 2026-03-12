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
    private List<String> battleThemes;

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
        this(name, ai, bag, team, List.of());
    }

    /**
     * Creates a new TrainerModel with the given properties.
     * 
     * @param name Name of the trainer.
     * @param battleThemes Name of the trainer.
     * @param ai Battle AI type used by the trainer.
     * @param bag Bag of items the trainer may use in a battle.
     * @param team Pokemon party of the trainer.
     */
    public TrainerModel(@NotNull Text name, @NotNull JTO<BattleAI> ai, @NotNull List<BagItemModel> bag, @NotNull List<PokemonModel> team, @NotNull List<String> battleThemes) {
        this.name = name;
        this.ai = ai;
        this.bag = bag;
        this.team = team;
        this.battleThemes = battleThemes;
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
    public List<String> getBattleThemes() {
        return this.battleThemes;
    }

    @NotNull
    public JTO<BattleAI> getAI() {
        return this.ai;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.team, this.bag, this.battleThemes);
    }

    @Override
    public boolean equals(Object obj) {
        return (obj instanceof TrainerModel other)
            && this.name.equals(other.name)
            && this.bag.equals(other.bag)
            && this.battleThemes.equals(other.battleThemes)
            && this.team.equals(other.team);
    }
}
