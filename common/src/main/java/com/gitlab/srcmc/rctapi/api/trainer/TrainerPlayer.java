package com.gitlab.srcmc.rctapi.api.trainer;

import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.util.Text;

/**
 * A trainer that is represented by a {@link ServerPlayer}.
 */
public class TrainerPlayer implements Trainer {
    private ServerPlayer player;
    private Text playerName;

    /**
     * Creates a trainer for the given {@link ServerPlayer} instance.
     * 
     * @param player {@link ServerPlayer} instance to associate with the trainer.
     */
    public TrainerPlayer(@NotNull ServerPlayer player) {
        this.player = player;
        this.playerName = Text.literal(player.getDisplayName().getString());
    }

    /**
     * Retrieves the {@link ServerPlayer} associated with this trainer.
     * 
     * @return {@link ServerPlayer} instance.
     */
    @NotNull
    public ServerPlayer getPlayer() {
        return this.player;
    }

    @Override @NotNull
    public Text getName() {
        return this.playerName;
    }

    @Override @NotNull
    public Pokemon[] getTeam() {
        var party = new ArrayList<Pokemon>();
        Cobblemon.INSTANCE.getStorage().getParty(this.player).forEach(party::add);
        return party.toArray(new Pokemon[party.size()]);
    }

    @Override @NotNull
    public LivingEntity getEntity() {
        return this.getPlayer();
    }
}
