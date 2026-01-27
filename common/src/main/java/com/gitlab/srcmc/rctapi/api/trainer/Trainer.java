package com.gitlab.srcmc.rctapi.api.trainer;

import org.jetbrains.annotations.NotNull;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.util.Text;

import net.minecraft.world.entity.LivingEntity;

/**
 * Defines the required functionality of a trainer.
 */
public interface Trainer {
    /**
     * Retrieves the name of this trainer.
     * 
     * @return Trainer name.
     */
    @NotNull Text getName();

    /**
     * Retrieves the {@link Pokemon} team of this trainer.
     * 
     * @return Array of {@link Pokemon}.
     */
    @NotNull Pokemon[] getTeam();

    /**
     * Retrieves the {@link LivingEntity} associated with this trainer.
     * 
     * @return {@link LivingEntity} associated with this trainer.
     */
    @NotNull LivingEntity getEntity();
}
