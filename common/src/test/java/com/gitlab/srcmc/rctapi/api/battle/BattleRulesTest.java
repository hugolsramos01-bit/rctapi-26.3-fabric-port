/*
 * This file is part of Radical Cobblemon Trainers API.
 * Copyright (c) 2026, HDainester, All rights reserved.
 *
 * Radical Cobblemon Trainers API can be redistributed and/or modified under the terms of the
 * Mod Community License (MCOML).
 */
package com.gitlab.srcmc.rctapi.api.battle;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class BattleRulesTest {
    @Test
    void healingRuleIsIndependentFromLevelAdjustment() {
        var healOnly = new BattleRules.Builder()
            .withHealPlayers(true)
            .withAdjustPlayerLevels(false)
            .build();
        Assertions.assertTrue(healOnly.getHealPlayers());
        Assertions.assertFalse(healOnly.getAdjustPlayerLevels());

        var levelsOnly = new BattleRules.Builder()
            .withHealPlayers(false)
            .withAdjustPlayerLevels(true)
            .build();
        Assertions.assertFalse(levelsOnly.getHealPlayers());
        Assertions.assertTrue(levelsOnly.getAdjustPlayerLevels());
    }
}
