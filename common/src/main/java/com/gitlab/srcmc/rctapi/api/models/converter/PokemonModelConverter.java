package com.gitlab.srcmc.rctapi.api.models.converter;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.errors.RCTErrors;
import com.gitlab.srcmc.rctapi.api.errors.RCTException;
import com.gitlab.srcmc.rctapi.api.models.PokemonModel;

/**
 * Defines a conversion from {@link PokemonModel} to {@link Pokemon}.
 */
public class PokemonModelConverter implements Converter<PokemonModel, Pokemon> {
    private PokemonPropertiesModelConverter propertiesConverter = new PokemonPropertiesModelConverter();

    @Override
    public Pokemon toTarget(PokemonModel model, RCTErrors<RCTException> errors) {
        var pokemon = new Pokemon();
        this.propertiesConverter.toTarget(model, errors).apply(pokemon);
        return pokemon;
    }
}
