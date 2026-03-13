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
package com.gitlab.srcmc.rctapi.api.util.collection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

/**
 * Wrapper for a list of numeric values that associates a weight to each element.
 * By default values are added with a weight of 1.
 * 
 * Removal operations other than {@link Collection#clear()} are not supported.
 */
public class WeightedCollection<T extends Number> implements Collection<T> {
    /**
     * Wrapper for a weighted value.
     */
    record Weighted<V extends Number>(V value, int weight) {
    }

    private ArrayList<Weighted<T>> list;
    private int minWeight;
    private int maxWeight;
    private int totalWeight;

    private void reset() {
        this.minWeight = Integer.MAX_VALUE;
        this.maxWeight = Integer.MIN_VALUE;
        this.totalWeight = 0;
    }

    public WeightedCollection() {
        this.list = new ArrayList<>();
        this.reset();
    }

    public WeightedCollection(int capacity) {
        this.list = new ArrayList<>(capacity);
        this.reset();
    }

    public WeightedCollection(Collection<T> c) {
        this(c.size());
        this.addAll(c);
    }

    /**
     * Retrieves the min weight of all values in this collection
     * or Integer.MAX_VALUE if the collection is empty.
     * 
     * @return Min weight of all values.
     */
    public int getMinWeight() {
        return this.minWeight;
    }

    /**
     * Retrieves the max weight of all values in this collection
     * or Integer.MIN_VALUE if the collection is empty.
     * 
     * @return Max weight of all values.
     */
    public int getMaxWeight() {
        return this.maxWeight;
    }

    /**
     * Retrieves the sum of weights from all values in this collection.
     * 
     * @return Sum of all weights.
     */
    public int getTotalWeight() {
        return this.totalWeight;
    }

    /**
     * Calculates the sum of all values each multiplied with its respective weight.
     * 
     * @return Sum of all weighted values.
     */
    public double getWeightedSum() {
        return this.list.stream().map(w -> w.value.doubleValue() * w.weight).reduce(0.0, (w1, w2) -> w1 + w2);
    }

    /**
     * Adds a value with the given weight to the list.
     * 
     * @param value Value to add.
     * @param weight Weight of the value.
     * @return True if value was added.
     */
    public boolean add(T value, int weight) {
        this.totalWeight += weight;

        if(weight > this.maxWeight) {
            this.maxWeight = weight;
        }

        if(weight < this.minWeight) {
            this.minWeight = weight;
        }

        return this.list.add(new Weighted<>(value, weight));
    }

    @Override
    public boolean add(T value) {
        return this.add(value, 1);
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        var added = false;

        for(var e : c) {
            added = this.add(e) || added;
        }

        return added;
    }

    @Override
    public void clear() {
        this.list.clear();
        this.reset();
    }

    @Override
    public boolean contains(Object o) {
        return this.list.contains(o);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return this.list.containsAll(c);
    }

    @Override
    public boolean isEmpty() {
        return this.list.isEmpty();
    }

    @Override
    public Iterator<T> iterator() {
        return this.list.stream().map(Weighted::value).iterator();
    }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException("This collection does not support removal ('remove')");
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException("This collection does not support removal ('removeAll')");
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException("This collection does not support removal ('retainAll')");
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public Object[] toArray() {
        return this.list.toArray();
    }

    @Override
    public <V> V[] toArray(V[] arg0) {
        return this.list.toArray(arg0);
    }
}
