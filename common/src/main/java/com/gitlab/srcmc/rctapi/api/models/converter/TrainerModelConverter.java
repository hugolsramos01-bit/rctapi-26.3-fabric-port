package com.gitlab.srcmc.rctapi.api.models.converter;

import org.jetbrains.annotations.NotNull;

import com.cobblemon.mod.common.battles.ai.RandomBattleAI;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.errors.RCTError;
import com.gitlab.srcmc.rctapi.api.errors.RCTErrors;
import com.gitlab.srcmc.rctapi.api.errors.RCTException;
import com.gitlab.srcmc.rctapi.api.models.TrainerModel;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerBag;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.gitlab.srcmc.rctapi.api.util.Locations;

import net.minecraft.server.MinecraftServer;

/**
 * Defines a conversion from {@link TrainerModel} to {@link Trainer}.
 */
public class TrainerModelConverter implements Converter<TrainerModel, TrainerNPC> {
    private final MinecraftServer server;
    private final PokemonModelConverter pmc;

    /**
     * Creates a new trainer model converter.
     * 
     * @param server Minecraft server this converter is associated to.
     * @param pmc Model converter used for pokemon in trainer teams.
     */
    public TrainerModelConverter(@NotNull MinecraftServer server, @NotNull PokemonModelConverter pmc) {
        this.server = server;
        this.pmc = pmc;
    }

    @Override
    public TrainerNPC toTarget(@NotNull TrainerModel model, @NotNull RCTErrors<RCTException> errors) {
        if(model.getTeam().size() > 6) {
            errors.add(RCTError.of("too many pokemon in party " + model.getTeam().size() + "/6"));
        }

        var battleAI = model.getAI().get();
        var gimmicks = new TrainerNPC.GimmicksMap();

        if(battleAI == null) {
            errors.add(RCTError.of("unknown AI type"));
            battleAI = new RandomBattleAI();
        }

        var team = model.getTeam().stream().limit(6)
            .map(pkModel -> gimmicks.to(this.pmc.toTarget(pkModel, errors), pkModel.getGimmicks()))
            .toList().toArray(new Pokemon[0]);

        var bag = new TrainerBag();

        model.getBag().forEach(bim -> {
            try {
                bag.add(Locations.withNamespace("cobblemon", bim.getItem()), bim.getQuantity());
            } catch(IllegalArgumentException e) {
                errors.add(RCTError.of(e));
            }
        });

        return new TrainerNPC(model.getName(), team, gimmicks, bag, model.getBattleThemes(), battleAI, TrainerNPC.getDummyEntity(this.server));
    }
}
