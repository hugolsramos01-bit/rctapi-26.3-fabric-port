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
package com.gitlab.srcmc.rctapi.api.ai.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.moves.categories.DamageCategories;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BagItemActionResponse;
import com.cobblemon.mod.common.battles.DefaultActionResponse;
import com.cobblemon.mod.common.battles.ForcePassActionResponse;
import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.battles.MoveActionResponse;
import com.cobblemon.mod.common.battles.PassActionResponse;
import com.cobblemon.mod.common.battles.ShowdownActionResponse;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import com.cobblemon.mod.common.battles.SwitchActionResponse;
import com.cobblemon.mod.common.battles.Targetable;
import com.cobblemon.mod.common.battles.ShowdownMoveset.Gimmick;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.item.battle.BagItem;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleEffects.Custom;
import com.gitlab.srcmc.rctapi.api.battle.BattleManager.TrainerEntityBattleActor;

import io.netty.util.internal.shaded.org.jctools.queues.MessagePassingQueue.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public class ResponseBuilder {
    private Supplier<Stream<BattlePokemon>> switchCandidates = Stream::empty;
    private Supplier<Stream<Pair<BagItem, BattlePokemon>>> itemCandidates = Stream::empty;
    private Supplier<Stream<Pair<InBattleMove, Targetable>>> moveCandidates = Stream::empty;
    private List<Choice<ShowdownActionResponse>> choices = new ArrayList<>();
    private Random rng = new Random(0);

    private ActiveBattlePokemon pkmn;
    private ShowdownMoveset moveset;
    private boolean forceSwitch, forceMove, mustChoose;
    private double margin;
    private ShowdownActionResponse response;

    private BattleScript battleScript = new BattleScript();
    private List<Choice<ShowdownActionResponse>> scriptedChoices = new ArrayList<>();

    public static ResponseBuilder create(ActiveBattlePokemon pkmn, ShowdownMoveset moveset, boolean forceSwitch) {
        var builder = new ResponseBuilder();
        var request = pkmn.getActor().getRequest();
        builder.mustChoose = pkmn.getActor().getMustChoose();
        builder.forceSwitch = forceSwitch;
        builder.forceMove = false;
        builder.moveset = moveset;
        builder.pkmn = pkmn;

        if(!request.getWait() && (forceSwitch || !request.getForceSwitch().contains(true))) {
            if(!builder.forceSwitch) {
                if(pkmn.hasPokemon()) {
                    selectMoves(pkmn, builder); // might set builder.forceMove to true

                    if(!builder.forceMove) {
                        selectItemUsages(pkmn, builder);
                    }
                }
            }

            if(!builder.forceMove) {
                selectSwitches(pkmn, builder);
            }
        }

        return builder;
    }

    public static ResponseBuilder pass(ActiveBattlePokemon pkmn) {
        var builder = new ResponseBuilder();
        builder.pkmn = pkmn;
        builder.response = PassActionResponse.INSTANCE;
        return builder;
    }

    private static void selectMoves(ActiveBattlePokemon pkmn, ResponseBuilder builder) {
        // all possible move usages
        if(builder.moveset != null) {
            if(builder.moveset.moves.stream().findFirst().isPresent()) {
                Stream<InBattleMove> stream;

                if(builder.moveset.moves.stream().anyMatch(InBattleMove::mustBeUsed)) {
                    stream = builder.moveset.moves.stream().filter(InBattleMove::mustBeUsed);
                    builder.forceMove = true;
                } else {
                    stream = builder.moveset.moves.stream().filter(InBattleMove::canBeUsed);
                }

                builder.moveCandidates = () -> stream
                    // .flatMap(mv -> {
                    //     return Stream.of(mv); // TODO: replace here with gimmick moves for evaluation?
                    // })
                    .flatMap(mv -> mv.getTargets(pkmn) == null || mv.getTargets(pkmn).isEmpty()
                        ? Stream.of(new Pair<>(mv, (Targetable)null))
                        : mv.getTargets(pkmn).stream().map(t -> new Pair<>(mv, t)));
            }
        }
    }

    private static void selectSwitches(ActiveBattlePokemon pkmn, ResponseBuilder builder) {
        // var actorSt = BattleStates.get(pkmn.getBattle()).getActorState(pkmn.getActor());

        // all possible switches
        builder.switchCandidates = () -> pkmn.getActor()
            .getPokemonList().stream()
            .filter(p -> p.canBeSentOut());
            // .filter(p -> p.canBeSentOut() && !actorSt.willBeSwitchedIn(p));
    }

    private static void selectItemUsages(ActiveBattlePokemon pkmn, ResponseBuilder builder) {
        // all possible item usages
        if(pkmn.getActor().canFitForcedAction() && pkmn.getActor() instanceof TrainerEntityBattleActor actor) {
            builder.itemCandidates = () -> actor.getBag().getItems().stream()
                .flatMap(bi -> pkmn.getActor().getPokemonList().stream()
                    .filter(p -> bi.canUse(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(bi.getItemName())).orElse(Items.AIR).getDefaultInstance(), pkmn.getBattle(), p))
                    .map(p -> new Pair<>(bi, p)));
        }
    }

    public ResponseBuilder suggestSwitches(Function<Stream<BattlePokemon>, Stream<Choice<BattlePokemon>>> consumer) {
        // var actorSt = BattleStates.get(this.pkmn.getBattle()).getActorState(this.pkmn.getActor());

        consumer.apply(this.switchCandidates.get()).forEach(choice -> {
            var response = new SwitchActionResponse(choice.value.getUuid());
            var candidate = new Choice<ShowdownActionResponse>(choice.name, response, choice.weight, () -> {
                // actorSt.setWillBeSwitchedIn(choice.value);
                choice.value.setWillBeSwitchedIn(true);

                if(this.pkmn.hasPokemon()) {
                    // actorSt.setWillBeSwitchedIn(this.pkmn.getBattlePokemon(), false);
                    this.pkmn.getBattlePokemon().setWillBeSwitchedIn(false);
                }
            });

            if(this.battleScript.hasAction()) {
                var action = this.battleScript.getAction();
                
                if(action.type() == BattleScript.ActionType.SWITCH) {
                    var scriptedSwitch = (BattleScript.SwitchAction)action;

                    if(choice.value.actor.getPokemonList().indexOf(choice.value) == scriptedSwitch.position()) {
                        this.scriptedChoices.add(candidate);
                    }
                }
            }

            this.choices.add(candidate);
        });
        
        return this;
    }

    public ResponseBuilder suggestItems(Function<Stream<Pair<BagItem, BattlePokemon>>, Stream<Choice<Pair<BagItem, BattlePokemon>>>> consumer) {
        if(this.pkmn.getActor() instanceof TrainerEntityBattleActor actor) {
            consumer.apply(this.itemCandidates.get()).forEach(choice -> {
                var response = new ForcePassActionResponse();
                var candidate = new Choice<ShowdownActionResponse>(choice.name, response, choice.weight, () -> {
                    var item = choice.value.first;
                    var pkmn = choice.value.second;
                    this.pkmn.getActor().forceChoose(new BagItemActionResponse(actor.getBag().use(item), pkmn, pkmn.getUuid().toString()));
                }, true);

                if(this.battleScript.hasAction()) {
                    var action = this.battleScript.getAction();
                    
                    if(action.type() == BattleScript.ActionType.ITEM) {
                        var scriptedItem = (BattleScript.ItemAction)action;

                        if(choice.value.first.getItemName().equals(scriptedItem.itemId())) {
                            this.scriptedChoices.add(candidate);
                        }
                    }
                }

                this.choices.add(candidate);
            });
        }

        return this;
    }

    public ResponseBuilder suggestMoves(Function<Stream<Pair<InBattleMove, Targetable>>, Stream<Choice<Pair<InBattleMove, Targetable>>>> consumer) {
        var gimmick = (this.moveset != null && this.moveset.getGimmicks().size() > 0)
            ? this.moveset.getGimmicks().get(this.rng.nextInt(this.moveset.getGimmicks().size()))
            : null;
            
        Debug.log(Debug.AI_CHOICES, () -> {
            ModCommon.LOG.info("[GIMMICKS of " + ((this.pkmn.hasPokemon() ? this.pkmn.getBattlePokemon().getName().getString() : "<dead>") + "]:"));

            if(this.moveset != null) {
                this.moveset.getGimmicks().forEach(g -> ModCommon.LOG.info(" - " + g.getId() + ", " + g.name()));
            }

            if(gimmick != null) {
                ModCommon.LOG.info("ACTIVATED: " + gimmick.getId());
            }
        });

        var battleState = BattleStates.get(this.pkmn.getBattle());
        var actorSt = battleState.getActorState(this.pkmn.getActor());

        consumer.apply(this.moveCandidates.get()).forEach(choice -> {
            var move = choice.value.first;
            var moveInstance = Moves.getByName(move.id); // null for 'recharge' and similar
            var target = choice.value.second;
            var dynamaxed = this.pkmn.hasPokemon() && BattleStates.get(this.pkmn.getBattle()).getPokemonState(this.pkmn.getBattlePokemon()).has(Custom.DYNAMAX);
            var gimmickId = dynamaxed ? Gimmick.DYNAMAX.getId() : ((moveInstance != null && gimmick != null && (!Gimmick.Z_POWER.equals(gimmick) || move.getGimmickMove() != null)) ? gimmick.getId() : null);
            var max = Gimmick.DYNAMAX.getId().equals(gimmickId);
            var status = moveInstance == null ? false : Moves.getByName(move.id).getDamageCategory().equals(DamageCategories.INSTANCE.getSTATUS());
            var response = new MoveActionResponse(move.id, ((!max || !status) && target != null) ? target.getPNX() : null, gimmickId);
            var candidate = new Choice<ShowdownActionResponse>(choice.name, response, choice.weight, () -> {
                if(this.pkmn.hasPokemon() && gimmickId != null) {
                    if(Gimmick.DYNAMAX.getId().equals(gimmickId)) {
                        if(!dynamaxed) {
                            battleState.getPokemonState(this.pkmn.getBattlePokemon()).add(Custom.DYNAMAX);
                        }
                    } else if(Gimmick.MEGA_EVOLUTION.getId().equals(gimmickId)) {
                        battleState.getPokemonState(this.pkmn.getBattlePokemon()).add(Custom.MEGA);
                    } else if(Gimmick.TERASTALLIZATION.getId().equals(gimmickId)) {
                        battleState.getPokemonState(this.pkmn.getBattlePokemon()).add(Custom.TERA);
                    } else if(Gimmick.Z_POWER.getId().equals(gimmickId) || Gimmick.ULTRA_BURST.getId().equals(gimmickId)) {
                        battleState.getPokemonState(this.pkmn.getBattlePokemon()).add(Custom.ZMOVE);
                    }
                    
                    actorSt.addGimmick(gimmickId);
                }
            });

            if(this.battleScript.hasAction()) {
                var action = this.battleScript.getAction();
                
                if(action.type() == BattleScript.ActionType.MOVE) {
                    var scriptedMove = (BattleScript.MoveAction)action;

                    if(move.id.equals(scriptedMove.moveId())) {
                        this.scriptedChoices.add(candidate);
                    }
                }
            }

            this.choices.add(candidate); // TODO: getSideState()?
        });

        return this;
    }

    public ShowdownActionResponse response(Consumer<ShowdownActionResponse> consumer) {
        Debug.log(Debug.AI_CHOICES, "[CHOICES OF %s]: forceMove: %b, forceSwitch: %b, mustChoose: %b",
            this.pkmn.isAlive() ? this.pkmn.getBattlePokemon().getName().getString() : "<dead>",
            this.forceMove, this.forceSwitch, this.mustChoose);

        if(this.scriptedChoices.size() > 0) {
            Debug.log(Debug.AI_CHOICES, " -> Limited to scripted actions (total: %d)", this.scriptedChoices.size());
            this.choices = this.scriptedChoices;
            this.scriptedChoices = new ArrayList<>();
            this.battleScript.proceed();
        } else if(this.battleScript.hasAction()) {
            Debug.log(Debug.AI_CHOICES, " -> %s has failed to perform scripted action (%s), aborting battle script", this.pkmn.getActor().getName().getString(), this.battleScript.getAction().type().key());
            this.battleScript.abort();
        }

        Debug.log(Debug.AI_CHOICES, () -> this.choices
            .stream().sorted()
            .forEach(c -> ModCommon.LOG.info(String.format(" - %s: %.4f, forced: %b, valid: %b", c.name, c.weight, c.forced, c.value.isValid(this.pkmn, this.moveset, this.forceSwitch)))));

        var choices = this.choices.stream()
            .filter(c -> c.forced || c.value.isValid(this.pkmn, this.moveset, this.forceSwitch))
            .toList();

        var response = this.response != null // && this.pkmn.hasPokemon() // shouldn't be necessary
            ? this.response
            : choices.isEmpty()
                ? this.forceMove && this.mustChoose && this.pkmn.hasPokemon()
                    ? new DefaultActionResponse()
                    : PassActionResponse.INSTANCE
                : getRandom(takeWithMargin(choices.stream().sorted(), this.margin), this.rng, this.margin)
                    .orElse(new Choice<>("DEFAULT", new DefaultActionResponse(), 0)).pick().value;

        consumer.accept(response);
        return response;
    }

    public ShowdownActionResponse response() {
        return this.response(r -> Debug.log(Debug.AI_CHOICES, "=> RESPONSE: " + r.toString() + ", " + r.toShowdownString(this.pkmn, this.moveset)));
    }

    public ResponseBuilder battleScript(BattleScript battleScript) {
        this.battleScript = battleScript;
        return this;
    }
    
    public ResponseBuilder margin(double margin) {
        this.margin = margin;
        return this;
    }

    public ResponseBuilder random(Random rng) {
        this.rng = rng;
        return this;
    }

    // Utility types

    public static class Pair<T, U> {
        public final T first;
        public final U second;

        public Pair(T first, U second) {
            this.first = first;
            this.second = second;
        }
    }

    public static class Choice<T> implements Comparable<Choice<?>> {
        public final T value;
        public final double weight;
        public final String name;
        public final boolean forced;
        private final Action onpick;

        public Choice(String name, T value, double weight) {
            this(name, value, weight, () -> {}, false);
        }

        public Choice(String name, T value, double weight, boolean forced) {
            this(name, value, weight, () -> {}, forced);
        }

        public Choice(String name, T value, double weight, Action onpick) {
            this(name, value, weight, onpick, false);
        }

        public Choice(String name, T value, double weight, Action onpick, boolean forced) {
            this.value = value;
            this.weight = weight;
            this.name = name;
            this.onpick = onpick;
            this.forced = forced;
        }

        public Choice<T> pick() {
            this.onpick.perform();
            return this;
        }

        @Override
        public int compareTo(Choice<?> other) {
            return Double.compare(this.weight, other.weight);
        }

        public static interface Action {
            void perform();            
        }
    }

    // Stream utils

    private static final int MAX_CHOICE_RNG = 16;

    private static <T> Stream<Choice<T>> takeWithMargin(Stream<Choice<T>> in, double margin) {
        double[] w = {Double.NEGATIVE_INFINITY};

        return in.takeWhile(choice -> {
            if(w[0] == Double.NEGATIVE_INFINITY) {
                w[0] = choice.weight;
            } else if(choice.weight - w[0] > margin) {
                return false;
            }
            
            return true;
        });
    }

    private static <T> Optional<Choice<T>> getRandom(Stream<Choice<T>> stream, Random rng, double margin) {
        var it = stream.iterator();
        Choice<T> c;
        
        if(it.hasNext()) {
            var next= it.next();
            var start = next.weight;
            var w = 0.0;
            var i = 1;
            c = next;

            while(it.hasNext()) {
                next = it.next();
                w = margin > 0 ? (next.weight - start)/margin : 1;

                if(rng.nextInt((++i) + (int)(w * MAX_CHOICE_RNG)) == 0) {
                    c = next;
                }
            }
        } else {
            c = null;
        }

        return Optional.ofNullable(c);
    }
}
