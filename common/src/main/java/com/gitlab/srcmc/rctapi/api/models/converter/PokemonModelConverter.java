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
package com.gitlab.srcmc.rctapi.api.models.converter;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.abilities.Abilities;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.errors.RCTError;
import com.gitlab.srcmc.rctapi.api.errors.RCTErrors;
import com.gitlab.srcmc.rctapi.api.errors.RCTException;
import com.gitlab.srcmc.rctapi.api.models.PokemonModel;
import com.gitlab.srcmc.rctapi.api.util.Locations;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Defines a conversion from {@link PokemonModel} to {@link Pokemon}.
 */
public class PokemonModelConverter implements Converter<PokemonModel, Pokemon> {
    @Override
    public Pokemon toTarget(PokemonModel model, RCTErrors<RCTException> errors) {
        var pokemon = new Pokemon();

        if(!model.getSpecies().isBlank()) {
            var species = Locations.withNamespace("cobblemon", model.getSpecies());

            errors.doif(
                PokemonSpecies.getByIdentifier(ResourceLocation.parse(species)),
                v -> v != null, v -> pokemon.setSpecies(v),
                "invalid species '" + species + "'");
        }

        if(model.getNickname().getLiteral() != null) {
            pokemon.setNickname(model.getNickname().getComponent());
        }

        var g = Gender.FEMALE.name().equals(model.getGender()) ? Gender.FEMALE
            : Gender.MALE.name().equals(model.getGender()) ? Gender.MALE
            : Gender.GENDERLESS;

        pokemon.setGender(errors.expect(g, v -> {
            try {
                Gender.valueOf(model.getGender());
            } catch(IllegalArgumentException e) {
                return false;
            }
            
            return true;
        }, "invalid gender '" + model.getGender() + "'"));

        pokemon.setLevel(errors.expect(model.getLevel(), v -> v > 0, "invalid level '%s'"));

        if(!model.getNature().isBlank()) {
            var nature = Locations.withoutNamespace(model.getNature());

            errors.doif(
                Natures.getNature(nature),
                v -> v != null, v -> pokemon.setNature(v),
                "invalid nature '" + nature + "'");
        }

        if(!model.getAbility().isBlank()) {
            var ability = Locations.withoutNamespace(model.getAbility());

            errors.doif(
                Abilities.get(ability),
                v -> v != null, v -> pokemon.updateAbility(v.create(true, Priority.NORMAL)),
                "invalid ability '" + ability + "'");
        }

        if(model.getMoveset().size() > 4) {
            errors.add(RCTError.of("too many moves " + model.getMoveset().size() + "/4"));
        }

        model.getMoveset().stream().limit(4).forEach(m -> {
            var move = Locations.withoutNamespace(m);

            errors.doif(
                Moves.getByName(move),
                v -> v != null, v -> pokemon.getMoveSet().add(v.create()),
                "invalid move '" + move + "'");
        });

        pokemon.setIV(Stats.HP, errors.expect(model.getIVs().getHP(), v -> v >= 0 && v <= 31, "invalid hp iv '%s'"));
        pokemon.setIV(Stats.ATTACK, errors.expect(model.getIVs().getAtk(), v -> v >= 0 && v <= 31, "invalid atk iv '%s'"));
        pokemon.setIV(Stats.DEFENCE, errors.expect(model.getIVs().getDef(), v -> v >= 0 && v <= 31, "invalid def iv '%s'"));
        pokemon.setIV(Stats.SPECIAL_ATTACK, errors.expect(model.getIVs().getSpA(), v -> v >= 0 && v <= 31, "invalid spa iv '%s'"));
        pokemon.setIV(Stats.SPECIAL_DEFENCE, errors.expect(model.getIVs().getSpD(), v -> v >= 0 && v <= 31, "invalid spd iv '%s'"));
        pokemon.setIV(Stats.SPEED, errors.expect(model.getIVs().getSpe(), v -> v >= 0 && v <= 31, "invalid spe iv '%s'"));
        pokemon.setEV(Stats.HP, errors.expect(model.getEVs().getHP(), v -> v >= 0 && v <= 255, "invalid hp ev '%s'"));
        pokemon.setEV(Stats.ATTACK, errors.expect(model.getEVs().getAtk(), v -> v >= 0 && v <= 255, "invalid atk ev '%s'"));
        pokemon.setEV(Stats.DEFENCE, errors.expect(model.getEVs().getDef(), v -> v >= 0 && v <= 255, "invalid def ev '%s'"));
        pokemon.setEV(Stats.SPECIAL_ATTACK, errors.expect(model.getEVs().getSpA(), v -> v >= 0 && v <= 255, "invalid spa ev '%s'"));
        pokemon.setEV(Stats.SPECIAL_DEFENCE, errors.expect(model.getEVs().getSpD(), v -> v >= 0 && v <= 255, "invalid spd ev '%s'"));
        pokemon.setEV(Stats.SPEED, errors.expect(model.getEVs().getSpe(), v -> v >= 0 && v <= 255, "invalid spe ev '%s'"));
        pokemon.setShiny(model.isShiny());
        pokemon.setForcedAspects(model.getAspects());
        pokemon.setGmaxFactor(model.getGimmicks().gmax());

        if(model.getGimmicks().tera() != null) {
            var tt = TeraTypes.get(model.getGimmicks().tera());

            if(tt != null) {
                pokemon.setTeraType(tt);
            } else {
                errors.add(RCTError.of(String.format("invalid tera type '%s'", model.getGimmicks().tera())));
            }
        }

        String item = null;
        var itemValid = false;

        for(var itemId : model.getHeldItems()) {
            item = Locations.withNamespace("cobblemon", itemId);
            var rl = ResourceLocation.parse(item);

            if(BuiltInRegistries.ITEM.containsKey(rl)) {
                var stack = BuiltInRegistries.ITEM.get(rl).getDefaultInstance();

                if(!stack.isEmpty()) {
                    pokemon.setHeldItem$common(stack);
                    itemValid = true;
                } else {
                    item = null;
                }

                break;
            }
        }

        if(item != null && !itemValid) {
            errors.add(RCTError.of("invalid held item '" + item + "'"));
        }

        return pokemon;
    }
}
