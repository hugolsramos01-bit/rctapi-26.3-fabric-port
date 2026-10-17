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
package com.gitlab.srcmc.rctapi.api.trainer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.cobblemon.mod.common.CobblemonSounds;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import com.cobblemon.mod.common.battles.ShowdownMoveset.Gimmick;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.properties.UncatchableProperty;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.models.Gimmicks;
import com.gitlab.srcmc.rctapi.api.util.Text;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * An ai trainer that is represented by an arbitrary {@link LivingEntity}.
 */
public class TrainerNPC implements Trainer {
    /**
     * A tag which is added to dummy entities of all {@link TrainerNPC}s registererd to
     * a {@link TrainerRegistry}.
     */
    public static final String DUMMY_TAG = ModCommon.MOD_ID + ":dummy";

    private Text name, entityName;
    private Pokemon[] team;
    private GimmicksMap gimmicks;
    private TrainerBag bag;
    private Identifier battleTheme;
    private BattleAI battleAI;
    private LivingEntity entity;
    private HashMap<UUID, BattleInstance> battleInstances = new HashMap<>();

    /**
     * Constructs a new {@link TrainerNPC}.
     * 
     * @param team The {@link Pokemon} party of the trainer.
     * @param bag {@link TrainerBag} containing the items a trainer can use per battle.
     * @param battleAI {@link BattleAI} used by this trainer.
     * @param entity {@link LivingEntity} this trainer is (initially) attached to (ideally an entity that never dies).
     */
    public TrainerNPC(@NotNull Pokemon[] team, @NotNull TrainerBag bag, @NotNull BattleAI battleAI, @NotNull LivingEntity entity) {
        this(Text.empty(), team, bag, battleAI, entity);
    }

    /**
     * Constructs a new {@link TrainerNPC}.
     * 
     * @param name The name of the trainer.
     * @param team The {@link Pokemon} party of the trainer.
     * @param bag {@link TrainerBag} containing the items a trainer can use per battle.
     * @param battleAI {@link BattleAI} used by this trainer.
     * @param entity {@link LivingEntity} this trainer is (initially) attached to (ideally an entity that never dies).
     */
    public TrainerNPC(@NotNull String name, @NotNull Pokemon[] team, @NotNull TrainerBag bag, @NotNull BattleAI battleAI, @NotNull LivingEntity entity) {
        this(Text.literal(name), team, bag, battleAI, entity);
    }

    /**
     * Constructs a new {@link TrainerNPC}.
     * 
     * @param name The name of the trainer.
     * @param team The {@link Pokemon} party of the trainer.
     * @param bag {@link TrainerBag} containing the items a trainer can use per battle.
     * @param battleTheme Resource location of a {@link SoundEvent} for audios to play in battles against this trainer.
     * @param battleAI {@link BattleAI} used by this trainer.
     * @param entity {@link LivingEntity} this trainer is (initially) attached to (ideally an entity that never dies).
     */
    public TrainerNPC(@NotNull String name, @NotNull Pokemon[] team, @NotNull TrainerBag bag, @NotNull Identifier battleTheme, @NotNull BattleAI battleAI, @NotNull LivingEntity entity) {
        this(Text.literal(name), team, new GimmicksMap(), bag, battleTheme, battleAI, entity);
    }

    /**
     * Constructs a new {@link TrainerNPC}.
     * 
     * @param name The name of the trainer.
     * @param team The {@link Pokemon} party of the trainer.
     * @param bag {@link TrainerBag} containing the items a trainer can use per battle.
     * @param battleAI {@link BattleAI} used by this trainer.
     * @param entity {@link LivingEntity} this trainer is (initially) attached to (ideally an entity that never dies).
     */
    public TrainerNPC(@NotNull Text name, @NotNull Pokemon[] team, @NotNull TrainerBag bag, @NotNull BattleAI battleAI, @NotNull LivingEntity entity) {
        this(name, team, new GimmicksMap(), bag, battleAI, entity);
    }

    /**
     * Constructs a new {@link TrainerNPC}.
     * 
     * @param name The name of the trainer.
     * @param team The {@link Pokemon} party of the trainer.
     * @param gimmicks The {@link Pokemon} party of the trainer.
     * @param bag {@link TrainerBag} containing the items a trainer can use per battle.
     * @param battleAI {@link BattleAI} used by this trainer.
     * @param entity {@link LivingEntity} this trainer is (initially) attached to (ideally an entity that never dies).
     */
    public TrainerNPC(@NotNull Text name, @NotNull Pokemon[] team, @NotNull GimmicksMap gimmicks, @NotNull TrainerBag bag, @NotNull BattleAI battleAI, @NotNull LivingEntity entity) {
        this(name, team, gimmicks, bag, CobblemonSounds.PVN_BATTLE.location(), battleAI, entity);
    }

    /**
     * Constructs a new {@link TrainerNPC}.
     * 
     * @param name The name of the trainer.
     * @param team The {@link Pokemon} party of the trainer.
     * @param gimmicks The {@link Pokemon} party of the trainer.
     * @param bag {@link TrainerBag} containing the items a trainer can use per battle.
     * @param battleTheme Resource location of a {@link SoundEvent} for audios to play in battles against this trainer.
     * @param battleAI {@link BattleAI} used by this trainer.
     * @param entity {@link LivingEntity} this trainer is (initially) attached to (ideally an entity that never dies).
     */
    public TrainerNPC(@NotNull Text name, @NotNull Pokemon[] team, @NotNull GimmicksMap gimmicks, @NotNull TrainerBag bag, @NotNull Identifier battleTheme, @NotNull BattleAI battleAI, @NotNull LivingEntity entity) {
        this.name = name;
        this.team = team;
        this.gimmicks = gimmicks;
        this.bag = bag;
        this.battleTheme = battleTheme;
        this.battleAI = battleAI;
        this.setEntity(entity);
    }

    /**
     * Constructs a new {@link TrainerNPC} with a deep copy of the {@link Pokemon} team
     * from other and a shallow copy of the remaining properties.
     * 
     * @param other {@link TrainerNPC} to copy.
     */
    public TrainerNPC(@NotNull TrainerNPC other) {
        this.name = other.name;
        this.team = copyTeam(other.team);
        this.bag = other.bag;
        this.battleTheme = other.battleTheme;
        this.battleAI = other.battleAI;
        this.gimmicks = new GimmicksMap(other.gimmicks);
        this.setEntity(other.entity);
    }

    /**
     * Sets the {@link LivingEntity} associated with this trainer.
     * 
     * @param entity {@link LivingEntity} to associate with this trainer.
     */
    public void setEntity(@NotNull LivingEntity entity) {
        this.entity = entity;
        this.entityName = Text.literal(entity.getDisplayName().getString());
    }

    /**
     * Retrieves the {@link BattleAI} of this trainer.
     * 
     * @return Current {@link BattleAI}.
     */
    @NotNull
    public BattleAI getBattleAI() {
        return this.battleAI;
    }

    /**
     * Retrieves the {@link TrainerBag} of this trainer.
     * 
     * @return {@link TrainerBag} of the trainer.
     */
    @NotNull
    public TrainerBag getBag() {
        return this.bag;
    }

    /**
     * Retrieves the resource location of a {@link SoundEvent} for audios to play in
     * battles against this trainer. The default value is {@link CobblemonSounds#PVN_BATTLE}.getLocation().
     * 
     * @return Resource location of a {@link SoundEvent} for audios to play in battles.
     */
    @NotNull
    public Identifier getBattleTheme() {
        return this.battleTheme;
    }

    /**
     * Retrieves {@link Gimmick}s that are mapped to {@link Pokemon} of this trainers
     * team.
     * 
     * @return {@link Gimmicks} map.
     */
    @NotNull
    public GimmicksMap getGimmicks() {
        return this.gimmicks;
    }

    @Override @NotNull
    public Text getName() {
        return this.name.getComponent().getString().isEmpty() && this.getEntity().getDisplayName() != null
            ? this.entityName
            : this.name;
    }

    @Override @NotNull
    public Pokemon[] getTeam() {
        return this.team;
    }

    /**
     * Retrieves the most recent {@link LivingEntity} this trainer was attached to.
     * 
     * @return {@link LivingEntity} this trainer was attached to.
     */
    @Override @NotNull
    public LivingEntity getEntity() {
        return this.entity;
    }

    /**
     * Retrieves the {@link LivingEntity} this trainer was attached to when the
     * provided {@link PokemonBattle} was started.
     * 
     * @param battle An ongoing {@link PokemonBattle} the trainer might be attending to.
     * @return {@link LivingEntity} the trainer was attached. Falls back to {@link TrainerNPC#getEntity()} if the trainer is not a participant of the provided battle.
     */
    @NotNull
    public LivingEntity getEntity(@Nullable PokemonBattle battle) {
        if(battle != null) {
            var bi = this.battleInstances.get(battle.getBattleId());

            if(bi != null) {
                return bi.entity();
            }
        }

        return this.getEntity();
    }

    /**
     * Retrieves all ongoing {@link BattleInstance}s for this trainer (in no particular order).
     * 
     * @return List of active {@link BattleInstance}s.
     */
    @NotNull
    public List<BattleInstance> getBattleInstances() {
        return List.copyOf(this.battleInstances.values());
    }

    void initTeam(String otId) {
        for(var pkmn : this.team) {
            pkmn.setOriginalTrainer(otId);
            pkmn.setOriginalTrainerName(this.getName().getComponent().getString());
            pkmn.setOriginalTrainer(otId);
            pkmn.getCustomProperties().add(UncatchableProperty.INSTANCE.uncatchable());
        }
    }

    void onBattleStarted(PokemonBattle battle) {
        if(this.battleInstances.put(battle.getBattleId(), new BattleInstance(battle)) != null) {
            ModCommon.LOG.warn(String.format("The same trainer '%s' may not occur multiple times in one battle (%s).", this.getName(), battle.getBattleId()));
        }
    }

    void onBattleEnded(PokemonBattle battle) {
        this.battleInstances.remove(battle.getBattleId());
    }

    //////////////////////////////////////////////
    //                  STATIC                  //
    //////////////////////////////////////////////

    private static LivingEntity dummyEntity;
    private static MinecraftServer dummyServer;

    public static boolean isDummyEntity(LivingEntity entity) {
        return entity == dummyEntity;
    }

    private static Pokemon[] copyTeam(Pokemon[] team) {
        var copy = new Pokemon[team.length];

        for(int i = 0; i < team.length; i++) {
            copy[i] = new Pokemon();
            copy[i].copyFrom(team[i]);
        }

        return copy;
    }

    public static LivingEntity getDummyEntity(MinecraftServer server) {
        if(dummyEntity == null || dummyServer != server || !dummyEntity.isAlive()) {
            if(dummyEntity != null) {
                dummyEntity.discard();
            }

            var dummy = (Mob) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:villager"))
                .create(server.overworld(), EntitySpawnReason.COMMAND);
            if(dummy == null) {
                throw new IllegalStateException("Could not create dummy trainer entity");
            }
            dummy.addTag(TrainerNPC.DUMMY_TAG);
            dummy.setNoGravity(true);
            dummy.setPermanentlyInvulnerable(true);
            dummy.setInvisible(true);
            dummy.setNoAi(true);
            dummy.noPhysics = true;
            dummy.setPos(0, Integer.MAX_VALUE/2, 0);
            dummyEntity = dummy;
            dummyServer = server;
        }

        return dummyEntity;
    };

    /**
     * Small utility to map available {@link Gimmicks} to pokemon from a {@link TrainerNPC}.
     */
    public static class GimmicksMap {
        private Map<UUID, Gimmicks> map;

        public GimmicksMap() {
            this.map = new HashMap<>();
        }

        public GimmicksMap(GimmicksMap other) {
            this.map = new HashMap<>(other.map);
        }

        public Pokemon to(Pokemon p, Gimmicks g) {
            this.map.put(p.getUuid(), g);
            return p;
        }

        public Gimmicks of(Pokemon p) {
            return this.map.computeIfAbsent(p.getUuid(), k -> new Gimmicks());
        }

        @Override
        public int hashCode() {
            return this.map.hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return (obj instanceof GimmicksMap other) && this.map.equals(other.map);
        }
    }

    /**
     * A new battle instance will be instantiated for a {@link TrainerNPC} whenever
     * they are attending a new {@link PokemonBattle}.
     */
    public class BattleInstance {
        private final PokemonBattle battle;
        private final LivingEntity entity;

        private BattleInstance(PokemonBattle battle) {
            this.battle = battle;
            this.entity = TrainerNPC.this.getEntity();
        }

        /**
         * @return {@link PokemonBattle} the {@link TrainerNPC} is attending to.
         */
        public PokemonBattle battle() {
            return this.battle;
        }

        /**
         * @return {@link LivingEntity} the {@link TrainerNPC} was attached to at the start of this {@link BattleInstance#battle()}.
         */
        public LivingEntity entity() {
            return this.entity;
        }
    }
}
