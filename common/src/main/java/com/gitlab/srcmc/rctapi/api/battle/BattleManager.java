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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;

import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.pokemon.properties.BattleCloneProperty;
import com.cobblemon.mod.common.pokemon.properties.UncatchableProperty;
import org.jetbrains.annotations.NotNull;
import com.cobblemon.mod.common.CobblemonSounds;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.AIBattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.EntityBackedBattleActor;
import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.ErroredBattleStart;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.events.EventContext;
import com.gitlab.srcmc.rctapi.api.events.Events;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerBag;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerPlayer;
import com.gitlab.srcmc.rctapi.api.util.Text;
import com.google.common.collect.Streams;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import static com.cobblemon.mod.common.util.LocalizationUtilsKt.battleLang;

/**
 * A service to manage {@link PokemonBattle}s.
 */
public class BattleManager {
    private BattleContextValidator validator = new BattleContextValidator();
    private Map<UUID, BattleState> battleStates = new HashMap<>();
    private BattleRules defaultRules = new BattleRules.Builder().build();
    private EventContext eventContext;
    private Random rng = new Random();

    /**
     * Constructs a new {@link BattleManager} with its own {@link EventContext}.
     */
    public BattleManager() {
        this(new EventContext());
    }

    /**
     * Constructs a new {@link BattleManager} for the given {@link EventContext}.
     * 
     * @param eventContext {@link EventContext} used by the {@link BattleManager}.
     */
    public BattleManager(EventContext eventContext) {
        this.eventContext = eventContext;
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Singles' format with default
     * {@link BattleRules} (see {@link BattleManager#setDefaultRules(BattleRules)}).
     * 
     * @param participant1 First participating {@link Trainer}.
     * @param participant2 Second participating {@link Trainer}.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startSingle(
        @NotNull Trainer participant1,
        @NotNull Trainer participant2)
    {
        return this.startSingle(participant1, participant2, this.getDefaultRules());
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Singles' format with the given
     * {@link BattleRules}.
     * 
     * @param participant1 First participating {@link Trainer}.
     * @param participant2 Second participating {@link Trainer}.
     * @param battleRules {@link BattleRules} applied to the battle.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startSingle(
        @NotNull Trainer participant1,
        @NotNull Trainer participant2,
        @NotNull BattleRules battleRules)
    {
        return this.start(List.of(participant1), List.of(participant2), BattleFormat.GEN_9_SINGLES, battleRules);
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Doubles' format with default
     * {@link BattleRules} (see {@link BattleManager#setDefaultRules(BattleRules)}).
     * 
     * @param participant1 First participating {@link Trainer}.
     * @param participant2 Second participating {@link Trainer}.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startDouble(@NotNull Trainer participant1, @NotNull Trainer participant2) {
        return this.startDouble(participant1, participant2, this.getDefaultRules());
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Doubles' format with the given
     * {@link BattleRules}.
     * 
     * @param participant1 First participating {@link Trainer}.
     * @param participant2 Second participating {@link Trainer}.
     * @param battleRules {@link BattleRules} applied to the battle.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startDouble(
        @NotNull Trainer participant1,
        @NotNull Trainer participant2,
        @NotNull BattleRules battleRules)
    {
        return this.start(List.of(participant1), List.of(participant2), BattleFormat.GEN_9_DOUBLES, battleRules);
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Triples' format with default
     * {@link BattleRules} (see {@link BattleManager#setDefaultRules(BattleRules)}).
     * 
     * @param participant1 First participating {@link Trainer}.
     * @param participant2 Second participating {@link Trainer}.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startTriple(@NotNull Trainer participant1, @NotNull Trainer participant2) {
        return this.startTriple(participant1, participant2, this.getDefaultRules());
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Triples' format with the given
     * {@link BattleRules}.
     * 
     * @param participant1 First participating {@link Trainer}.
     * @param participant2 Second participating {@link Trainer}.
     * @param battleRules {@link BattleRules} applied to the battle.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startTriple(
        @NotNull Trainer participant1,
        @NotNull Trainer participant2,
        @NotNull BattleRules battleRules)
    {
        return this.start(List.of(participant1), List.of(participant2), BattleFormat.GEN_9_TRIPLES, battleRules);
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Multi' format with default
     * {@link BattleRules} (see {@link BattleManager#setDefaultRules(BattleRules)}).
     * 
     * @param participant1_l Participating {@link Trainer} for the first team on the left side.
     * @param participant2_r Participating {@link Trainer} for the first team on the right side.
     * @param participant1_l Participating {@link Trainer} for the second team on the left side.
     * @param participant2_r Participating {@link Trainer} for the second team on the right side.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startMulti(
        @NotNull Trainer participant1_l,
        @NotNull Trainer participant1_r,
        @NotNull Trainer participant2_l,
        @NotNull Trainer participant2_r)
    {
        return this.startMulti(participant1_l, participant1_r, participant2_l, participant2_r, this.getDefaultRules());
    }

    /**
     * Starts a new {@link PokemonBattle} in the 'GEN 9 Multi' format with the given
     * {@link BattleRules}.
     * 
     * @param participant1_l Participating {@link Trainer} for the first team on the left side.
     * @param participant2_r Participating {@link Trainer} for the first team on the right side.
     * @param participant1_l Participating {@link Trainer} for the second team on the left side.
     * @param participant2_r Participating {@link Trainer} for the second team on the right side.
     * @param battleRules {@link BattleRules} applied to the battle.
     * @return True if a battle was started.
     * @see also {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}
     * @deprecated The return type is possibly going to be changed to {@link UUID}.
     */
    @Deprecated(since = "0.11.0")
    public boolean startMulti(
        @NotNull Trainer participant1_l,
        @NotNull Trainer participant1_r,
        @NotNull Trainer participant2_l,
        @NotNull Trainer participant2_r,
        @NotNull BattleRules battleRules)
    {
        return this.start(List.of(participant1_l, participant1_r), List.of(participant2_l, participant2_r), BattleFormat.GEN_9_MULTI, battleRules);
    }

    /**
     * Starts a new {@link PokemonBattle}. Potential errors that may occur at the start
     * or during a battle are sent to all participating players.
     * 
     * Note: The first participant in participants1 must be a player!
     * 
     * @param participants1 List of {@link Trainer} participants for one side.
     * @param participants2 List of {@link Trainer} participants for the other side.
     * @param battleFormat {@link BattleFormatProvider} to use.
     * @param battleRules {@link BattleRules} enforced on the battle.
     * @return {@link UUID} of the started battle or null on failure.
     * @deprecated Use {@link BattleManager#startBattle(List, List, BattleFormat, BattleRules)} instead.
     */
    @Deprecated(since = "0.11.0")
    public boolean start(
        @NotNull List<Trainer> participants1,
        @NotNull List<Trainer> participants2,
        @NotNull BattleFormatProvider battleFormat,
        @NotNull BattleRules battleRules)
    {
        return this.startBattle(participants1, participants2, battleFormat, battleRules) != null;
    }

    /**
     * For backwards compat.
     * 
     * @deprecated Use {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)} instead.
     */
    @Deprecated(since = "0.14.6")
    public boolean start(
        @NotNull List<Trainer> participants1,
        @NotNull List<Trainer> participants2,
        @NotNull BattleFormat battleFormat,
        @NotNull BattleRules battleRules)
    {
        return this.start(participants1, participants2, (BattleFormatProvider)battleFormat, battleRules);
    }

    /**
     * Starts a new {@link PokemonBattle}. Potential errors that may occur at the start
     * or during a battle are sent to all participating players.
     * 
     * Note: The first participant in participants1 must be a player!
     * 
     * @param participants1 List of {@link Trainer} participants for one side.
     * @param participants2 List of {@link Trainer} participants for the other side.
     * @param battleFormat {@link BattleFormatProvider} to use.
     * @param battleRules {@link BattleRules} enforced on the battle.
     * @return {@link UUID} of the started battle or null on failure.
     */
    public UUID startBattle(
        @NotNull List<Trainer> participants1,
        @NotNull List<Trainer> participants2,
        @NotNull BattleFormatProvider battleFormat,
        @NotNull BattleRules battleRules)
    {
        var side1 = toBattleSide(participants1, battleFormat, battleRules);
        var side2 = toBattleSide(participants2, battleFormat, battleRules);
        var errors = this.validator.validate(new ErroredBattleStart(), new BattleContext(participants1, participants2, side1, side2, battleFormat));
        var uuid = new UUID[]{null};

        if(errors.isEmpty()) {
            var battleThemes = new HashSet<Identifier>();

            // find a random battle theme from npc battle actors
            Streams.concat(participants1.stream(), participants2.stream())
                .filter(t -> t instanceof TrainerNPC).map(t -> (TrainerNPC)t)
                .forEach(t -> battleThemes.add(t.getBattleTheme()));

            // select a random battle theme (or fall back to PVN_BATTLE)
            var battleTheme = battleThemes.size() > 0
                ? battleThemes.stream().toList().get(this.rng.nextInt(battleThemes.size()))
                : CobblemonSounds.PVN_BATTLE.location();

            // set battle theme for all participating players
            Streams.concat(Stream.of(side1.getActors()), Stream.of(side2.getActors()))
                .filter(a -> a instanceof PlayerBattleActor).map(a -> (PlayerBattleActor)a)
                .forEach(a -> a.setBattleTheme(battleTheme));

            // start the battle
            BattleRegistry.startBattle(
                battleFormat.getCobblemonBattleFormat(),
                side1, side2, true
            ).ifErrored(error -> {
                ModCommon.LOG.warn("Failed to start battle: " + toBattleArgsString(participants1, participants2));
                sendErrors(error, participants1, participants2);
                return Unit.INSTANCE;
            }).ifSuccessful(battle -> {
                battleToManager.put(battle.getBattleId(), BattleManager.this);
                uuid[0] = battle.getBattleId();

                battle.getOnEndHandlers().add(b -> {
                    BattleManager.queryToEnd(b, MAX_BATTLE_QUERY_WAIT_TICKS);
                    return Unit.INSTANCE;
                });

                var state = new BattleState(battle, battleFormat, battleRules, participants1, participants2);
                this.battleStates.put(battle.getBattleId(), state);
                this.eventContext.fire(Events.BATTLE_STARTED.create(state));
                return Unit.INSTANCE;
            });
        } else {
            ModCommon.LOG.warn("Failed to validate battle: " + toBattleArgsString(participants1, participants2));
            sendErrors(errors, participants1, participants2);
        }

        return uuid[0];
    }

    /**
     * For backwards compat.
     * 
     * @deprecated Use {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)} instead.
     */
    @Deprecated(since = "0.14.6")
    public UUID startBattle(
        @NotNull List<Trainer> participants1,
        @NotNull List<Trainer> participants2,
        @NotNull BattleFormat battleFormat,
        @NotNull BattleRules battleRules)
    {
        return this.startBattle(participants1, participants2, (BattleFormatProvider)battleFormat, battleRules);
    }

    /**
     * Finishes and unregisters a previously started {@link PokemonBattle} that has
     * ended and fires a {@link Events#BATTLE_ENDED} event on success. Does nothing if
     * the {@link PokemonBattle} has not ended or was not registered by this {@link
     * BattleManager}.
     * 
     * @param battleId Id of the {@link PokemonBattle} to finish and unregister.
     * @return True if the {@link PokemonBattle} was finished and unregistered.
     */
    public boolean end(UUID battleId) {
        return this.end(battleId, false);
    }

    /**
     * Finishes and unregisters a previously started {@link PokemonBattle} that has
     * ended. Does nothing if the {@link PokemonBattle} has not ended or was not
     * registered by this {@link BattleManager}.
     * 
     * @param battleId Id of the {@link PokemonBattle} to finish and unregister.
     * @param forced If true the {@link PokemonBattle} will be forcefully stopped if it has not ended.
     * @see {@link BattleState#isEndForced()}
     * @return True if the {@link PokemonBattle} was finished and unregistered.
     */
    public boolean end(UUID battleId, boolean forced) {
        var state = this.battleStates.get(battleId);

        if(state != null) {
            var battle = state.getBattle();

            if(forced || battle == null || battle.getEnded()) {
                state.endForced = battle != null && !battle.getEnded();

                if(state.endForced) {
                    battle.stop();
                }

                // attach trainers to the DUMMY_ENTITY if they npcs have died
                state.getParticipants1().stream()
                    .filter(t -> (t instanceof TrainerNPC n) && !n.getEntity().isAlive()).map(t -> (TrainerNPC)t)
                    .forEach(t -> t.setEntity(TrainerNPC.getDummyEntity(t.getEntity().level().getServer())));

                state.getParticipants2().stream()
                    .filter(t -> (t instanceof TrainerNPC n) && !n.getEntity().isAlive()).map(t -> (TrainerNPC)t)
                    .forEach(t -> t.setEntity(TrainerNPC.getDummyEntity(t.getEntity().level().getServer())));

                // try recall again in case it failed for npcs that have died
                var it = state.getBattle().getActors().iterator();

                while(it.hasNext()) {
                    var actor = it.next();

                    if((actor instanceof TrainerEntityBattleActor eb) && !eb.getEntity().isAlive()) {
                        actor.getActivePokemon().stream()
                            .filter(ActiveBattlePokemon::hasPokemon)
                            .map(ap -> ap.getBattlePokemon().getEffectedPokemon())
                            .forEach(Pokemon::tryRecallWithAnimation);
                    }
                }

                this.battleStates.remove(battleId);
                battleToManager.remove(battleId);
                this.eventContext.fire(Events.BATTLE_ENDED.create(state));
                BattleStates.notifyBattleEnded(battle);
                return true;
            }
        }

        return false;
    }

    /**
     * Retrieves the configured default {@link BattleRules}.
     * 
     * @return Default {@link BattleRules}.
     */
    @NotNull
    public BattleRules getDefaultRules() {
        return this.defaultRules;
    }

    /**
     * Sets the default {@link BattleRules}.
     * 
     * @param defaultRules {@link BattleRules} to be used as new default.
     */
    public void setDefaultRules(@NotNull BattleRules defaultRules) {
        this.defaultRules = defaultRules;
    }

    /**
     * Retrieves the {@link BattleState} for an ongoing {@link PokemonBattle} that was
     * previously started with {@link BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}.
     * 
     * @param battleId UUID of the {@link PokemonBattle}.
     * @return The {@link BattleState} or null of no such battle is active.
     */
    public BattleState getState(UUID battleId) {
        return this.battleStates.get(battleId);
    }

    /**
     * Retrieves a unmodifiable collection of all {@link BattleState}s for all
     * ongoing {@link PokemonBattle}s that were previously started with {@link
     * BattleManager#startBattle(List, List, BattleFormatProvider, BattleRules)}.
     * 
     * @return Collection of active {@link BattleState}s.
     */
    public Collection<BattleState> getStates() {
        return this.battleStates.values();
    }

    //////////////////////////////////////////
    //                STATIC                //
    //////////////////////////////////////////

    // Maps active battle ids to the battle manager that started them.
    private static Map<UUID, BattleManager> battleToManager = new HashMap<>();

    // Max ticks to wait before a battle is ended an unregistered.
    private final static int MAX_BATTLE_QUERY_WAIT_TICKS = 60;

    // Stores all battles that are queried to be forcefully canceled.
    private final static Map<PokemonBattle, int[]> BATTLE_QUERY_TO_CANCEL = new HashMap<>();

    /**
     * Updates the {@link BattleManager} service.
     */
    public static void tick() {
        var it = BATTLE_QUERY_TO_CANCEL.entrySet().iterator();

        while(it.hasNext()) {
            var e = it.next();

            if(--e.getValue()[0] < 0) {
                BattleManager.forceEnd(e.getKey());
                it.remove();
            }
        }
    }

    /**
     * Adds a {@link PokemonBattle} to the query of being ended and unregistered
     * immediately.
     * 
     * @param battle The {@link PokemonBattle} to end.
     */
    public static void queryToEnd(PokemonBattle battle) {
        BATTLE_QUERY_TO_CANCEL.put(battle, new int[]{0});
    }

    /**
     * Adds a {@link PokemonBattle} to the query of being ended and unregistered.
     * 
     * @param battle The {@link PokemonBattle} to end.
     * @param ticks The amount of ticks to wait before any action is taken.
     */
    public static void queryToEnd(PokemonBattle battle, int ticks) {
        BATTLE_QUERY_TO_CANCEL.put(battle, new int[]{ticks});
    }

    /**
     * Retrieves the {@link BattleManager} that started the provided ongoing {@link
     * PokemonBattle}.
     * 
     * @param battle {@link PokemonBattle} to retrieve the {@link BattleManager} for.
     * @return {@link BattleManager} that started the {@link PokemonBattle} or null if the battle is unknown.
     */
    public static BattleManager of(@NotNull PokemonBattle battle) {
        return battleToManager.get(battle.getBattleId());
    }

    // forcefully ends a battle if it is known
    private static void forceEnd(PokemonBattle battle) {
        var bm = BattleManager.of(battle);

        if(bm != null) {
            bm.end(battle.getBattleId(), true);
            BattleStates.notifyBattleEnded(battle);
        }
    }

    private static void sendErrors(ErroredBattleStart errors, List<Trainer> participants1, List<Trainer> participants2) {
        for(var participants : List.of(participants1, participants2)) {
            for(var participant : participants) {
                if(participant instanceof TrainerPlayer trainerPlayer) {
                    errors.sendTo(trainerPlayer.getPlayer(), t -> t);
                }
            }
        }
    }

    private static BattleSide toBattleSide(List<Trainer> participants, BattleFormatProvider format, BattleRules rules) {
        var battleActors = new ArrayList<BattleActor>();
        var adjustLevel = format.getCobblemonBattleFormat().getAdjustLevel();

        for(var participant : participants) {
            if(participant instanceof TrainerPlayer trainerPlayer) {
                var actor = toBattleActor(trainerPlayer, adjustLevel > 0);
                initParty(actor, rules.getHealPlayers(), rules.getAdjustPlayerLevels() ? adjustLevel : 0);
                battleActors.add(actor);
            } else if(participant instanceof TrainerNPC trainerNPC) {
                var actor = toBattleActor(trainerNPC);
                initParty(actor, true, rules.getAdjustNPCLevels() ? adjustLevel : 0);
                battleActors.add(actor);
            } else {
                // note: registering trainers with the TrainerRegistry will already check if battle
                // participants extend from TrainerPlayer or TrainerNPC and throw an exception if
                // not. This check is just and additional safety measure.
                ModCommon.LOG.warn(String.format(
                    "invalid participant '%s', must extend from %s or %s",
                    participant.getName(), TrainerPlayer.class.getName(), TrainerNPC.class.getName()));
            }
        }

        return new BattleSide(battleActors.toArray(new BattleActor[battleActors.size()]));
    }

    private static List<BattlePokemon> toBattlePokemons(Trainer trainer, boolean clone) {
        var battlePokemons = new ArrayList<BattlePokemon>();
        var isPlayer = (trainer instanceof TrainerPlayer);
        PlayerPartyStore tempPlayerStore = null;

        // The player owner UUID is obtained from the player storage.
        // Hence, we need a temporary player storage to mark the pokemon
        // as player owned if we clone the pokemon, this is to avoid
        // cloned player pokemon dropping their own items upon death,
        // thus allowing item duplication.
        if(isPlayer && clone) {
            var playerUUID = trainer.getTeam()[0].getOwnerUUID();

            if(playerUUID == null) {
                throw new NullPointerException("Player UUID doesn't exist");
            }

            tempPlayerStore = new PlayerPartyStore(playerUUID);
        }

        for(var pokemon : trainer.getTeam()) {
            if(!pokemon.isFainted()) {
                Pokemon effected;
                Function1<? super PokemonEntity, Unit> post;

                if(clone) {
                    effected = pokemon.clone(true, null);
                    BattleCloneProperty.INSTANCE.isBattleClone().apply(effected);
                    UncatchableProperty.INSTANCE.uncatchable().apply(effected);

                    if(isPlayer) {
                        tempPlayerStore.add(effected);
                    }

                    post = entity -> {
                        entity.recallWithAnimation();
                        return Unit.INSTANCE;
                    };
                } else {
                    effected = pokemon;
                    post = entity -> Unit.INSTANCE;
                }

                battlePokemons.add(new BattlePokemon(pokemon, effected, post));
            }
        }

        return battlePokemons;
    }

    private static void initParty(BattleActor actor, boolean heal, int adjustLevel) {
        if(adjustLevel > 0 || heal) {
            for(var pokemon : actor.getPokemonList()) {
                var effected = pokemon.getEffectedPokemon();

                if(adjustLevel > 0) {
                    effected.setLevel(adjustLevel); // keep hp ratio
                }

                if(heal) {
                    effected.heal();
                }
            }
        }
    }

    private static BattleActor toBattleActor(TrainerPlayer participant, boolean clone) {
        var actor = new PlayerBattleActor(participant.getPlayer().getUUID(), toBattlePokemons(participant, clone));
        return actor;
    }

    private static BattleActor toBattleActor(TrainerNPC participant) {
        return new TrainerEntityBattleActor(
            participant.getName(), participant.getEntity(),
            participant.getEntity().getUUID(),
            toBattlePokemons(participant, true),
            participant.getBag().clone(),
            participant.getBattleAI());
    }

    private static String toBattleArgsString(List<Trainer> participants1, List<Trainer> participants2) {
        var sb = new StringBuilder();

        if(participants1.size() > 0) {
            sb.append(participants1.getFirst().getName());
        }

        participants1.stream().skip(1).forEach(p -> sb.append(", ").append(p.getName()));
        sb.append(" vs ");

        if(participants2.size() > 0) {
            sb.append(participants2.getFirst().getName());
        }

        participants2.stream().skip(1).forEach(p -> sb.append(", ").append(p.getName()));
        return sb.toString();
    }

    // TODO: move to different package
    public static class TrainerEntityBattleActor extends AIBattleActor implements EntityBackedBattleActor<LivingEntity> {
        private final Text name;
        private final LivingEntity entity;
        private final TrainerBag bag;

        public TrainerEntityBattleActor(
            String name,
            LivingEntity entity,
            UUID uuid,
            List<BattlePokemon> pokemonList,
            TrainerBag bag,
            BattleAI artificialDecider)
        {
            this(Text.literal(name), entity, uuid, pokemonList, bag, artificialDecider);
        }

        public TrainerEntityBattleActor(
            Text name,
            LivingEntity entity,
            UUID uuid,
            List<BattlePokemon> pokemonList,
            TrainerBag bag,
            BattleAI artificialDecider)
        {
            super(uuid, pokemonList, artificialDecider);
            this.name = name;
            this.bag = bag;
            this.entity = entity;
        }

        @NotNull
        public TrainerBag getBag() {
            return this.bag;
        }

        @Override
        public LivingEntity getEntity() {
            return this.entity;
        }

        @Override @NotNull
        public ActorType getType() {
            return ActorType.NPC;
        }

        @Override @NotNull
        public MutableComponent getName() {
            return this.name.getComponent();
        }

        @Override @NotNull
        public MutableComponent nameOwned(@NotNull String s) {
            return battleLang("owned_pokemon", getName(), this.name);
        }

        @Override
        public Vec3 getInitialPos() {
            return this.entity.position();
        }
    }
}
