package com.gitlab.srcmc.rctapi.api.battle;

/**
 * A {@link BattleFormatProvider} is capable of retrieving Cobblemon {@link com.cobblemon.mod.common.battles.BattleFormat}s.
 */
@FunctionalInterface
public interface BattleFormatProvider {
    /**
     * Retrieves a Cobblemon {@link com.cobblemon.mod.common.battles.BattleFormat}.
     * 
     * @return {@link com.cobblemon.mod.common.battles.BattleFormat} instance.
     */
    com.cobblemon.mod.common.battles.BattleFormat getCobblemonBattleFormat();
}
