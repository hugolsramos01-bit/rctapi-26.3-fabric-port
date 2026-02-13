package com.gitlab.srcmc.rctapi.api.models.converter;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.errors.RCTErrors;
import com.gitlab.srcmc.rctapi.api.errors.RCTException;
import com.gitlab.srcmc.rctapi.api.models.PokemonModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Defines a conversion from {@link PokemonModel} to {@link Pokemon}.
 */
public class PokemonModelConverter implements Converter<PokemonModel, Pokemon> {
    private PokemonPropertiesModelConverter propertiesConverter = new PokemonPropertiesModelConverter();

    @Override
    public Pokemon toTarget(PokemonModel model, RCTErrors<RCTException> errors) {
        var pokemon = new Pokemon();
        var props = this.propertiesConverter.toTarget(model, errors); // TODO: remove after msd update
        var itemRl = props.getHeldItem(); // TODO: remove after msd update
        props.setHeldItem(null); // TODO: remove after msd update

        /* this.propertiesConverter.toTarget(model, errors) */props.apply(pokemon);

        // TODO: remove after msd update
        if(itemRl != null) {
            pokemon.setHeldItem$common(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemRl)).getDefaultInstance());
        }

        return pokemon;
    }
}
