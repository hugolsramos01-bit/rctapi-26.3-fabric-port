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
 *   (a) your derivative work differs sufficiently from the original or
 *   (b) you have received written permission from all Project Owners
 * 
 * Radical Cobblemon Trainers API is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the MCOML for more details.
 * 
 * You should have received a copy of the MCOML along with Radical Cobblemon Trainers API.
 * If not, see <https://gitlab.com/srcmc/mcoml/-/blob/main/v1/license.txt>.
 */
package com.gitlab.srcmc.rctapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleFledEvent;
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent;
import com.cobblemon.mod.common.api.events.battles.instruction.TerastallizationEvent;
import com.cobblemon.mod.common.api.events.entity.PokemonEntitySaveToWorldEvent;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.ai.config.RCTBattleAIConfig;
import com.gitlab.srcmc.rctapi.api.ai.config.SelfdotGen5AIConfig;
import com.gitlab.srcmc.rctapi.api.ai.config.StrongBattleAIConfig;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleEffects;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.battle.BattleManager;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.gitlab.srcmc.rctapi.api.util.Tasks;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.server.MinecraftServer;

/**
 * Mod initialization logic.
 */
public class ModCommon {
    public static final String MOD_ID = "rctapi";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);
    public static final Tasks SERVER_TASKS = new Tasks();
    private static IModLoader modLoader = modId -> false;

    public static void init(IModLoader modLoader) {
        ModCommon.modLoader = modLoader;
        RCTBattleAIConfig.register();
        StrongBattleAIConfig.register();
        SelfdotGen5AIConfig.register();

        TickEvent.SERVER_POST.register(ModCommon::handleServerTick);
        CobblemonEvents.POKEMON_ENTITY_SAVE_TO_WORLD.subscribe(Priority.HIGH, ModCommon::handlePokemonEntitySaveToWorld);
        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, ModCommon::handleBattleVictory);
        CobblemonEvents.BATTLE_FLED.subscribe(Priority.NORMAL, ModCommon::handleBattleFled);
        CobblemonEvents.TERASTALLIZATION.subscribe(Priority.NORMAL, ModCommon::handleTerastallization);
    }

    public static IModLoader modLoader() {
        return ModCommon.modLoader;
    }

    static void handleServerTick(MinecraftServer server) {
        BattleManager.tick();
        SERVER_TASKS.execute();
    }

    static void handleTerastallization(TerastallizationEvent e) {
        // required to keep track of tera state for non-rctai battle actors for damage calculation purposes
        BattleStates.get(e.getBattle()).getPokemonState(e.getPokemon()).add(BattleEffects.Custom.TERA);
    }

    static void handlePokemonEntitySaveToWorld(PokemonEntitySaveToWorldEvent event) {
        var pkmn = event.getPokemonEntity().getPokemon();

        if(pkmn.getOriginalTrainer() != null && RCTApi.getInstances().map(e -> e.getValue()).anyMatch(api -> api.getTrainerRegistry().getByOT(pkmn) instanceof TrainerNPC)) {
            event.cancel();
        }
    }
    
    static void handleBattleVictory(BattleVictoryEvent event) {
        // TODO: why does Cobblemon not do this?
        var battle = event.getBattle();
        battle.setWinners(event.getWinners());
        battle.setLosers(event.getLosers());
        BattleManager.queryToEnd(event.getBattle());
    }

    static void handleBattleFled(BattleFledEvent event) {
        var battle = event.getBattle();
        BattleStates.notifyBattleEnded(battle);

        // Cobblemon posts BATTLE_FLED before running the battle's end handlers. Those
        // handlers enqueue the normal delayed cleanup, so reset it after stop() has
        // completed to avoid retaining the battle for the full timeout.
        SERVER_TASKS.register(() -> BattleManager.queryToEnd(battle));
    }
}
