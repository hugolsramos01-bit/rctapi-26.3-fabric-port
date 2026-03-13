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
package com.gitlab.srcmc.rctapi.api.ai.utils;

import java.util.Random;
import com.cobblemon.mod.common.api.battles.interpreter.BattleContext.Type;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.categories.DamageCategories;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.pokemon.status.Statuses;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;

/**
 * Pokemon math utilities derived from davo899s implementation of a 'Pokemon Gen5
 * Battle AI' originally developed for CobblemonTrainers (see
 * https://github.com/davo899/CobblemonTrainers).
 */
public class PokeMath {
    private static final Random RANDOM = new Random();
    private static final String WEATHER_SUN = "sunny";
    private static final String WEATHER_RAIN = "raining";

    private static double damage(
        int attackerLevel,
        int attackerEffectiveAttack,
        int defenderEffectiveDefence,
        double movePower,
        boolean physical,
        boolean multiTarget,
        boolean rain,
        boolean sun,
        boolean parentalBond,
        boolean glaiveRush,
        boolean burn,
        boolean zmove,
        boolean reflect,
        boolean lightscreen,
        boolean attackerHasStatus,
        ElementalType moveType,
        BattlePokemon attacker,
        BattlePokemon defender)
    {
        var attackerEp = BattleStates.getTransformationOrEffected(attacker);
        var attackerPrimaryType = attackerEp.getPrimaryType();
        var attackerSecondaryType = attackerEp.getSecondaryType();
        var attackerTeraType = attacker.getEffectedPokemon().getTeraType();
        var attackerAbility = attackerEp.getAbility();

        // https://bulbapedia.bulbagarden.net/wiki/Damage#Generation_V_onward
        var baseDamage = (int)(((2 * attackerLevel / 5.0 + 2) * movePower * attackerEffectiveAttack / (double) defenderEffectiveDefence)/50.0) + 2;
        if(multiTarget) baseDamage *= 0.75;
        if(parentalBond) baseDamage *= 0.25;
        if(glaiveRush) baseDamage *= 2;
        if(burn && physical && !attackerAbility.getName().equals("guts")) baseDamage *= 0.5;
        if(attackerHasStatus && attackerAbility.getName().equals("guts")) baseDamage *= 1.5;
        if(sun && moveType.equals(ElementalTypes.FIRE) || rain && moveType.equals(ElementalTypes.WATER)) baseDamage *= 1.5;
        if(sun && moveType.equals(ElementalTypes.WATER) || rain && moveType.equals(ElementalTypes.FIRE)) baseDamage *= 0.5;

        // STAB
        double stab = 1.0;
        var terastal = BattleStates.get(attacker.actor.battle).getPokemonState(attacker).has(BattleEffects.Custom.TERA);
        var adapt = attackerAbility.getName().equals("adaptability");

        if(terastal && attackerTeraType != null) {
            if(moveType.equals(attackerPrimaryType) || moveType.equals(attackerSecondaryType) || moveType.getName().equals(attackerTeraType.showdownId())) {
                var teraSame = attackerTeraType.showdownId().equals(attackerPrimaryType.getName())
                    || (attackerSecondaryType != null && attackerTeraType.showdownId().equals(attackerSecondaryType.getName()));
                    
                stab = (teraSame && !adapt) ? 2.0
                    : (teraSame && adapt) ? 2.25
                    : 1.5; // (!teraSame && !adapt) || (!teraSame && adapt)
            }
        } else if(moveType.equals(attackerPrimaryType) || moveType.equals(attackerSecondaryType)) {
            stab = adapt ? 2.0 : 1.5;
        }

        baseDamage *= stab;

        // TYPE
        baseDamage = (int)(baseDamage * TypeChart.getEffectiveness(moveType, defender));

        return baseDamage > 0
            ? Math.max(1, baseDamage * ((RANDOM.nextDouble() * 0.15) + 0.85))
            : baseDamage;
    }
    
    public static int damage(BattlePokemon attacker, BattlePokemon defender, InBattleMove inBattleMove) {
        return damage(attacker, defender, TypeChart.getMove(inBattleMove));
    }

    public static int damage(BattlePokemon attacker, BattlePokemon defender, Move move) {
        var damageCategory = move.getDamageCategory().getName();

        if(damageCategory.equals(DamageCategories.INSTANCE.getSTATUS().getName())) {
            return 0;
        }

        var isPhysicalMove = damageCategory.equals(DamageCategories.INSTANCE.getPHYSICAL().getName());
        var isAttackerBurned = false;
        var statusContainer = attacker.getEffectedPokemon().getStatus();
        // Note: ContextManager rework is planned
        var weather = attacker.getContextManager().get(Type.WEATHER);
        var status = attacker.getContextManager().get(Type.STATUS);
        var acc = move.getAccuracy()/100;

        if(statusContainer != null && !statusContainer.isExpired()) {
            isAttackerBurned = statusContainer.getStatus().equals(Statuses.BURN);
        }

        // accuracy factor is a custom modification
        return (int)Math.ceil((acc + RANDOM.nextDouble() * (1.0 - acc)) * damage(
            attacker.getEffectedPokemon().getLevel(),
            BattleStates.getTransformationOrEffected(attacker).getStat(isPhysicalMove ? Stats.ATTACK : Stats.SPECIAL_ATTACK),
            BattleStates.getTransformationOrEffected(defender).getStat(isPhysicalMove ? Stats.DEFENCE : Stats.SPECIAL_DEFENCE),
            move.getPower(),
            isPhysicalMove,
            false, // multiTarget
            weather != null && weather.stream().anyMatch(c -> c.getId().equals(WEATHER_RAIN)),
            weather != null && weather.stream().anyMatch(c -> c.getId().equals(WEATHER_SUN)),
            false, // parentalBond
            false, // glaiveRush
            isAttackerBurned,
            false, // zmove
            false, // reflect
            false, // lightscreen
            status != null && !status.isEmpty(),
            move.getName().equals("hiddenpower") ? TypeChart.getHiddenPowerType(attacker) : move.getType(),
            attacker,
            defender));
    }
}
