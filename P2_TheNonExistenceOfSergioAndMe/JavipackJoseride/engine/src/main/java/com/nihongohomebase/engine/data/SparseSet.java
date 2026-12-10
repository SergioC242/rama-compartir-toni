package com.nihongohomebase.engine.data;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;

public final class SparseSet<T> implements Iterable<T> {
    public static final long INDEX_INVALID = Long.MAX_VALUE;
    final ArrayList<T> values;
    final ArrayList<Long> keys;
    final ArrayList<Long> indices;

    /** Crea un conjunto disperso vacío. */
    public SparseSet() {
        values = new ArrayList<>();
        keys = new ArrayList<>();
        indices = new ArrayList<>();
    }
    /**
     * Crea un conjunto disperso vacío con capacidad inicial reservada.
     *
     * @param capacity capacidad inicial solicitada
     */
    public SparseSet(long capacity) {
        assert capacity < (long)Integer.MAX_VALUE : "Out of representation range";

        values = new ArrayList<>((int) capacity);
        keys = new ArrayList<>((int) capacity);
        indices = new ArrayList<>((int) capacity);
    }

    /** Devuelve el número de elementos almacenados. */
    public long size() {
        assert values.size() == keys.size() : "Mismatch in values and keys sizes";
        return values.size();
    }
    /** Devuelve el rango de claves cubierto por la tabla de índices. */
    public long keyRange() {
        return indices.size();
    }

    /**
     * Indica si existe un elemento asociado a la clave.
     *
     * @param key clave que se comprueba
     * @return {@code true} si la clave está presente
     */
    public boolean contains(long key) {
        assert key <= (long) Integer.MAX_VALUE : "Out of representation range";
        assert key < keyRange() : "Key out of bounds";
        final long storedIndex = indices.get((int) key);
        return storedIndex != INDEX_INVALID;
    }
    /**
     * Devuelve el índice denso asociado a una clave.
     *
     * @param key clave que se busca
     * @return índice del elemento o {@link #INDEX_INVALID} si no existe
     */
    public long indexOf(long key) {
        assert key <= (long) Integer.MAX_VALUE : "Out of representation range";
        assert key < keyRange() : "Key out of bounds";
        return indices.get((int) key);
    }
    /**
     * Devuelve el índice denso de una clave que debe existir.
     *
     * @param key clave que se busca
     * @return índice del elemento en el almacenamiento denso
     */
    public long indexOfValid(long key) {
        final long storedIndex = indexOf(key);
        assert storedIndex != INDEX_INVALID : "No item is present for the given key";
        assert storedIndex < size() : "Valid key is pointing to non-present value";
        return storedIndex;
    }

    /**
     * Inserta un valor con la clave indicada; requiere que la clave aún no esté presente.
     *
     * @param value valor que se almacena
     * @param key clave asociada al valor
     * @return índice denso asignado al valor
     */
    public long insert(T value, long key) {
        while (keyRange() <= key) {
            indices.add(INDEX_INVALID);
        }
        assert key < keyRange() : "Out of bounds access to indices array in Insert";
        assert !contains(key) : "Item is already present for the given key, use InsertOk";

        final long index = size();

        indices.set((int) key, index);
        final boolean addedKey = keys.add(key);
        final boolean addedValue = values.add(value);

        assert addedKey : "Failed to add corresponding key in Insert";
        assert addedValue : "Failed to add corresponding value in Insert";
        return index;
    }

    /**
     * Inserta el valor solo si la clave está libre, sin fallar si ya existe.
     *
     * @param value valor que se almacena
     * @param key clave asociada al valor
     * @return índice denso asignado o {@link #INDEX_INVALID} si la clave ya estaba ocupada
     */
    public long insertOk(T value, long key) {
        while (keyRange() <= key) {
            indices.add(INDEX_INVALID);
        }
        assert key < keyRange() : "Out of bounds access to indices array in Insert";

        if (indexOf(key) != INDEX_INVALID) {
            return INDEX_INVALID;
        } else {
            final long index = size();

            indices.set((int) key, index);
            final boolean addedKey = keys.add(key);
            final boolean addedValue = values.add(value);

            assert addedKey : "Failed to add corresponding key in Insert";
            assert addedValue : "Failed to add corresponding value in Insert";
            return index;
        }
    }

    /**
     * Devuelve el valor ubicado en un índice del almacenamiento denso.
     *
     * @param index índice denso del valor
     * @return valor almacenado en el índice
     */
    public T findByIndex(long index) {
        assert index < (long) Integer.MAX_VALUE : "Out of representation range";
        assert index < size() : "Key put og bounds";
        return values.get((int) index);
    }
    /**
     * Busca el valor asociado a una clave que debe existir.
     *
     * @param key clave del valor
     * @return valor asociado a la clave
     */
    public T find(long key) {
        final long storedIndex = indexOfValid(key);
        return findByIndex(storedIndex);
    }
    /**
     * Busca el valor asociado a una clave sin fallar si la clave no existe.
     *
     * @param key clave del valor
     * @return valor asociado o {@code null} si la clave no está presente
     */
    public T findOk(long key) {
        assert key <= (long) Integer.MAX_VALUE : "Out of representation range";
        if (keyRange() <= key) {
            return null;
        }

        final long storedIndex = indexOf(key);
        if (storedIndex == INDEX_INVALID) {
            return null;
        } else {
            return findByIndex(storedIndex);
        }
    }

    /**
     * Elimina y devuelve el valor asociado a una clave que debe existir.
     *
     * <p>Para conservar el almacenamiento denso, mueve el último valor a la posición liberada.</p>
     *
     * @param key clave del valor que se elimina
     * @return valor eliminado
     */
    public T remove(long key) {
        assert size() > 0 : "Attempted to remove a value in an empty Sparse Set";
        final long storedIndex = indexOfValid(key);
        final int lastIndex = (int) size() - 1;
        final T removed;
        if (size() > 1L) {
            final long invalidKey = keys.get(lastIndex);
            keys.set((int) storedIndex, invalidKey);
            indices.set((int) invalidKey, storedIndex);
            removed = values.set((int) storedIndex, values.get(lastIndex));
        } else {
            removed = values.get(0);
        }

        values.remove(lastIndex);
        keys.remove(lastIndex);
        indices.set((int) key, INDEX_INVALID);

        assert size() == lastIndex : "Sparse Set size should have reduced by one";
        assert indexOf(key) == INDEX_INVALID : "Key of removed element should not point to any element";
        return removed;
    }
    /**
     * Elimina el valor asociado a una clave si está presente.
     *
     * <p>Para conservar el almacenamiento denso, mueve el último valor a la posición liberada.</p>
     *
     * @param key clave del valor que se elimina
     * @return valor eliminado o {@code null} si la clave no está presente
     */
    public T removeOk(long key) {
        assert size() > 0 : "Attempted to remove a value in an empty Sparse Set";
        final long storedIndex = indexOf(key);
        if (storedIndex == INDEX_INVALID) {
            return null;
        } else {
            final int lastIndex = (int) size() - 1;
            final T removed;
            if (size() > 1L) {
                final long invalidKey = keys.get(lastIndex);
                keys.set((int) storedIndex, invalidKey);
                indices.set((int) invalidKey, storedIndex);
                removed = values.set((int) storedIndex, values.get(lastIndex));
            } else {
                removed = values.get(0);
            }

            values.remove(lastIndex);
            keys.remove(lastIndex);
            indices.set((int) key, INDEX_INVALID);

            assert size() == lastIndex : "Sparse Set size should have reduced by one";
            assert indexOf(key) == INDEX_INVALID : "Key of removed element should not point to any element";
            return removed;
        }
    }

    /** Elimina todos los elementos y reinicia el rango de claves. */
    public void clear() {
        values.clear();
        keys.clear();
        indices.clear();
    }

    /** Devuelve un iterador sobre los valores almacenados. */
    @Override
    @NotNull
    public Iterator<T> iterator() {
        return values.iterator();
    }
}
