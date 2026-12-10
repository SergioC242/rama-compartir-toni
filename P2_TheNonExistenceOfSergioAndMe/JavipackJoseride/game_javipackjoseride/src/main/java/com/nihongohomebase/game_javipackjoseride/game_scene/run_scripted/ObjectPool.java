package com.nihongohomebase.game_javipackjoseride.game_scene.run_scripted;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ObjectPool<T> {
    final ArrayList<T> objects;
    int size = 0;
    /** Devuelve el número de objetos actualmente asignados del grupo. */
    public int used() { return size; }
    /** Devuelve la capacidad total del grupo reutilizable. */
    public int capacity() { return objects.size(); }
    /** Devuelve cuántos objetos quedan disponibles para asignar. */
    public int available() { return capacity() - used(); }

    /**
     * Inicializa el grupo reutilizable a partir del arreglo recibido.
     *
     * @param pool arreglo de objetos que formará el grupo
     */
    public ObjectPool(T[] pool) {
        this.objects = new ArrayList<>(Arrays.asList(pool));
    }

    /** Asigna y devuelve el siguiente objeto disponible del grupo. */
    public T alloc() {
        assert available() > 0 : "error: out of capacity";
        T object = objects.get(size);
        ++size;
        return object;
    }
    /**
     * Devuelve al grupo un objeto asignado, manteniendo juntos los objetos libres.
     *
     * @param object objeto previamente asignado desde este grupo
     */
    public void free(T object) {
        int index = objects.indexOf(object);
        assert index != - 1 : "error: freed object is not from the pool";
        assert index < size : "error: freed object was already freed";
        --size;
        var temp = objects.get(size);
        objects.set(size, object);
        objects.set(index, temp);
    }

    /**
     *  Marca todos los objetos como libres. Es una operación "gratis". se consigue setteando el tamaño a cero pero mantiene la memoria.
     */
    public void reset() {
        size = 0;
    }

    /** Devuelve la lista interna usada para inicializar o recorrer el grupo. */
    public ArrayList<T> getObjects() {
        return objects;
    }
    /** Devuelve un iterable sobre todos los objetos del grupo. */
    public @NotNull List<T> usedList() {
        return objects.subList(0, used());
    }
}
