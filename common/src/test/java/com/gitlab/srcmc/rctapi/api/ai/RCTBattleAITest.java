/*
 * This file is part of Radical Cobblemon Trainers API.
 * Copyright (c) 2026, HDainester, All rights reserved.
 *
 * Radical Cobblemon Trainers API can be redistributed and/or modified under the terms of the
 * Mod Community License (MCOML).
 */
package com.gitlab.srcmc.rctapi.api.ai;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RCTBattleAITest {
    @Test
    void damageFractionIsZeroForFaintedTargets() {
        Assertions.assertEquals(0.0, RCTBattleAI.damageFraction(0, 50.0));
    }

    @Test
    void damageFractionIsCappedAtRemainingHealth() {
        Assertions.assertEquals(1.0, RCTBattleAI.damageFraction(25, 50.0));
        Assertions.assertEquals(0.5, RCTBattleAI.damageFraction(50, 25.0));
    }
}
