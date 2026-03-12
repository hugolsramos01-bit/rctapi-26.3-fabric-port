package com.gitlab.srcmc.rctapi.api.models;

import java.io.Serializable;
import java.util.Objects;

import org.jetbrains.annotations.NotNull;

/**
 * A pojo class for parsing trainer {@link BagItem}s.
 */
public class BagItemModel implements Serializable {
    private static final long serialVersionUID = 0L;
    
    private String item;
    private int quantity;

    /**
     * Creates a new BagItemModel.
     */
    public BagItemModel() {
        this("", 1);
    }

    /**
     * Creates a new BagItemModel with the given properties.
     * 
     * @param item Item id (namespace:item).
     * @param quantity Item quantity available per battle.
     */
    public BagItemModel(@NotNull String item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    @NotNull
    public String getItem() {
        return this.item;
    }

    public int getQuantity() {
        return this.quantity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.item, this.quantity);
    }

    @Override
    public boolean equals(Object obj) {
        return (obj instanceof BagItemModel other)
            && this.quantity == other.quantity
            && this.item.equals(other.item);
    }
}
