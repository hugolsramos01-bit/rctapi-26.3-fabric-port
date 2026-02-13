package com.gitlab.srcmc.rctapi.api.models.converter;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.abilities.Abilities;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.pokemon.EVs;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.IVs;
import com.gitlab.srcmc.rctapi.api.errors.RCTError;
import com.gitlab.srcmc.rctapi.api.errors.RCTErrors;
import com.gitlab.srcmc.rctapi.api.errors.RCTException;
import com.gitlab.srcmc.rctapi.api.models.PokemonModel;
import com.gitlab.srcmc.rctapi.api.util.Locations;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines a conversion from {@link PokemonModel} to {@link PokemonProperties}.
 */
public class PokemonPropertiesModelConverter implements Converter<PokemonModel, PokemonProperties> {
    @Override
    public PokemonProperties toTarget(PokemonModel model, RCTErrors<RCTException> errors) {
        var properties = new PokemonProperties();

        if (!model.getSpecies().isBlank()) {
            var species = Locations.withNamespace("cobblemon", model.getSpecies());

            errors.doif(
                    PokemonSpecies.getByIdentifier(ResourceLocation.parse(species)),
                    v -> v != null, v -> properties.setSpecies(v.resourceIdentifier.getPath()),
                    "invalid species '" + species + "'");
        }

        if (model.getNickname().getLiteral() != null) {
            properties.setNickname(model.getNickname().getComponent());
        }

        var g = Gender.FEMALE.name().equals(model.getGender()) ? Gender.FEMALE
                : Gender.MALE.name().equals(model.getGender()) ? Gender.MALE
                : Gender.GENDERLESS;

        properties.setGender(errors.expect(g, v -> {
            try {
                Gender.valueOf(model.getGender());
            } catch (IllegalArgumentException e) {
                return false;
            }

            return true;
        }, "invalid gender '" + model.getGender() + "'"));

        properties.setLevel(errors.expect(model.getLevel(), v -> v > 0, "invalid level '%s'"));

        if (!model.getNature().isBlank()) {
            var nature = Locations.withoutNamespace(model.getNature());

            errors.doif(
                    Natures.getNature(nature),
                    v -> v != null, v -> properties.setNature(v.getName().getPath()),
                    "invalid nature '" + nature + "'");
        }

        if (!model.getAbility().isBlank()) {
            var ability = Locations.withoutNamespace(model.getAbility());

            errors.doif(
                    Abilities.get(ability),
                    v -> v != null, v -> properties.setAbility(v.getName()),
                    "invalid ability '" + ability + "'");
        }

        if (model.getMoveset().size() > 4) {
            errors.add(RCTError.of("too many moves " + model.getMoveset().size() + "/4"));
        }

        List<String> moves = new ArrayList<>();
        model.getMoveset().stream().limit(4).forEach(m -> {
            var move = Locations.withoutNamespace(m);

            errors.doif(
                    Moves.getByName(move),
                    v -> v != null, v -> moves.add(v.getName()),
                    "invalid move '" + move + "'");
        });


        IVs ivs = Cobblemon.INSTANCE.getStatProvider().createEmptyIVs(0);
        ivs.set(Stats.HP, errors.expect(model.getIVs().getHP(), v -> v >= 0 && v <= 31, "invalid hp iv '%s'"));
        ivs.set(Stats.ATTACK, errors.expect(model.getIVs().getAtk(), v -> v >= 0 && v <= 31, "invalid atk iv '%s'"));
        ivs.set(Stats.DEFENCE, errors.expect(model.getIVs().getDef(), v -> v >= 0 && v <= 31, "invalid def iv '%s'"));
        ivs.set(Stats.SPECIAL_ATTACK, errors.expect(model.getIVs().getSpA(), v -> v >= 0 && v <= 31, "invalid spa iv '%s'"));
        ivs.set(Stats.SPECIAL_DEFENCE, errors.expect(model.getIVs().getSpD(), v -> v >= 0 && v <= 31, "invalid spd iv '%s'"));
        ivs.set(Stats.SPEED, errors.expect(model.getIVs().getSpe(), v -> v >= 0 && v <= 31, "invalid spe iv '%s'"));
        properties.setIvs(ivs);

        EVs evs = Cobblemon.INSTANCE.getStatProvider().createEmptyEVs();
        evs.set(Stats.HP, errors.expect(model.getEVs().getHP(), v -> v >= 0 && v <= 255, "invalid hp ev '%s'"));
        evs.set(Stats.ATTACK, errors.expect(model.getEVs().getAtk(), v -> v >= 0 && v <= 255, "invalid atk ev '%s'"));
        evs.set(Stats.DEFENCE, errors.expect(model.getEVs().getDef(), v -> v >= 0 && v <= 255, "invalid def ev '%s'"));
        evs.set(Stats.SPECIAL_ATTACK, errors.expect(model.getEVs().getSpA(), v -> v >= 0 && v <= 255, "invalid spa ev '%s'"));
        evs.set(Stats.SPECIAL_DEFENCE, errors.expect(model.getEVs().getSpD(), v -> v >= 0 && v <= 255, "invalid spd ev '%s'"));
        evs.set(Stats.SPEED, errors.expect(model.getEVs().getSpe(), v -> v >= 0 && v <= 255, "invalid spe ev '%s'"));
        properties.setEvs(evs);

        properties.setShiny(model.isShiny());
        properties.setAspects(model.getAspects());
        properties.setGmaxFactor(model.getGimmicks().gmax());

        if (model.getGimmicks().tera() != null) {
            var tt = TeraTypes.get(model.getGimmicks().tera());

            if (tt != null) {
                properties.setTeraType(tt.getName());
            } else {
                errors.add(RCTError.of(String.format("invalid tera type '%s'", model.getGimmicks().tera())));
            }
        }

        String item = null;
        var itemValid = false;

        for (var itemId : model.getHeldItems()) {
            item = Locations.withNamespace("cobblemon", itemId);
            var rl = ResourceLocation.parse(item);

            if (BuiltInRegistries.ITEM.containsKey(rl)) {
                var stack = BuiltInRegistries.ITEM.get(rl).getDefaultInstance();

                if (!stack.isEmpty()) {
                    properties.setHeldItem(rl.toString());
                    itemValid = true;
                } else {
                    item = null;
                }

                break;
            }
        }

        if (item != null && !itemValid) {
            errors.add(RCTError.of("invalid held item '" + item + "'"));
        }

        return properties;
    }
}
