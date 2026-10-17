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
package com.gitlab.srcmc.rctapi.api.battle;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.EntityBackedBattleActor;
import com.cobblemon.mod.common.battles.AlreadyInBattleError;
import com.cobblemon.mod.common.battles.BattleStartError;
import com.cobblemon.mod.common.battles.ErroredBattleStart;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerPlayer;
import com.google.common.collect.Streams;

import net.minecraft.network.chat.Component;

/**
 * A service that is used by {@link BattleManager}s to validate the technical
 * correctness of battle contexts.
 */
public class BattleContextValidator {
    /**
     * Validates the given battle context and collects any errors that may occur. In
     * addition to checking for the correct amount of actors, party size, etc - in
     * accordance to the defined battle format - there is also the constraint that all
     * {@link BattleActor}s must implement {@link EntityBackedBattleActor} and may not
     * return null when retrieving the attached entity with {@link EntityBackedBattleActor#getEntity()}.
     * 
     * Note: The first participant in participants1 must be a player!
     * 
     * @param errors {@link ErroredBattleStart} to collect errors.
     * @param context {@link BattleContext} to check.
     * @return The provided {@link ErroredBattleStart} instance.
     */
    public ErroredBattleStart validate(ErroredBattleStart errors, BattleContext context) {
        var battleType = context.getBattleFormat().getCobblemonBattleFormat().getBattleType();
        var actorsPersSide = battleType.getActorsPerSide();
        var slotsPerActor = battleType.getSlotsPerActor();
        var actorIds = new HashSet<UUID>();

        if(context.getBattleSide1().getActors().length > 0) {
            var primaryActor = context.getBattleSide1().getActors()[0];

            if(!(primaryActor instanceof PlayerBattleActor)) {
                errors.getParticipantErrors().get(primaryActor).add(BattleStartError.Companion.canceledByEvent(Component.literal(String.format("Primary actor '%s' is not a player", primaryActor.getName().getString()))));
            }
        }

        Streams.concat(context.getParticipants1().stream(), context.getParticipants2().stream()).forEach(trainer -> {
            if(trainer instanceof TrainerPlayer) {
                var it = RCTApi.getInstances().map(e -> e.getValue()).iterator();

                while(it.hasNext()) {
                    var bm = it.next().getBattleManager();
                    var bs = bm.getStates().stream().filter(b -> b.isParticipating(trainer)).findFirst().orElse(null);

                    if(bs != null) {
                        var actor = bs.getBattle().getActor(trainer.getEntity().getUUID());

                        if(actor != null) {
                            errors.getParticipantErrors().get(actor).add(AlreadyInBattleError.Companion.alreadyInBattle(actor));
                        } else {
                            // fallback
                            errors.getGeneralErrors().add(BattleStartError.Companion.canceledByEvent(Component.literal(String.format("%s is already in a battle!", trainer.getName().getComponent().getString()))));
                        }

                        break;
                    }
                }
            } else if(trainer instanceof TrainerNPC npc) {
                var e = npc.getEntity();

                if(npc.getBattleInstances().stream().anyMatch(bi -> e.equals(bi.entity()))) {
                    errors.getGeneralErrors().add(BattleStartError.Companion.canceledByEvent(Component.literal(String.format("%s is already in a battle!", trainer.getName().getComponent().getString()))));
                }
            }
        });

        for(var side : List.of(context.getBattleSide1(), context.getBattleSide2())) {
            if(side.getActors().length != actorsPersSide) {
                errors.getGeneralErrors().add(BattleStartError.Companion.incorrectActorCount(actorsPersSide, side.getActors().length));
            }

            for(var actor : side.getActors()) {
                if(actor instanceof EntityBackedBattleActor entityBacked && entityBacked.getEntity() != null && !entityBacked.getEntity().entityTags().contains(TrainerNPC.DUMMY_TAG) && entityBacked.getEntity().isAlive()) {
                    // TODO: Apparently doesn't work (does Cobblemon force tick the chunk?) -> potential workaround: check distance between actors?
                    if(!entityBacked.getEntity().level().isLoaded(entityBacked.getEntity().blockPosition())) {
                        errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.canceledByEvent(Component.literal(String.format("%s is too far away (not loaded)", actor.getName().getString()))));
                    }

                    if(actor.getPokemonList().size() < slotsPerActor) {
                        errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.insufficientPokemon(entityBacked.getEntity(), slotsPerActor, actor.getPokemonList().size()));
                    }

                    if(actorIds.contains(actor.getUuid())) {
                        errors.getParticipantErrors().get(actor).add(AlreadyInBattleError.Companion.alreadyInBattle(actor));
                    } else {
                        actorIds.add(actor.getUuid());
                    }
                } else {
                    errors.getParticipantErrors().get(actor).add(BattleStartError.Companion.canceledByEvent(Component.literal(String.format("%s is not attached to an entity", actor.getName().getString()))));
                }
            }
        }

        return errors;
    }
}
