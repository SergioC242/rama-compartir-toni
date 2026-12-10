package com.nihongohomebase.engine.data;

import java.util.ArrayList;

public final class IndexPool {
    final ArrayList<Long> indices;
    long freeCount = 0;
    long freeNext = Long.MAX_VALUE;

    /** Crea un grupo vacío que amplía su capacidad conforme se solicitan índices. */
    public IndexPool() {
        indices = new ArrayList<>();
    }
    /**
     * Crea un grupo con capacidad inicial reservada.
     *
     * @param capacity capacidad inicial solicitada
     */
    public IndexPool(long capacity) {
        assert capacity < (long)Integer.MAX_VALUE : "Out of representation range";
        indices = new ArrayList<>((int) capacity);
    }

    /**
     * Asigna y devuelve un índice nuevo o reutiliza el índice al inicio de la lista de índices libres.
     *
     * <p>La reutilización depende de que {@link #freeCount} refleje correctamente los índices liberados.</p>
     *
     * @return índice asignado
     */
    public long alloc() {
        if (freeCount == 0) {
            long index = (long) indices.size();
            indices.add(index);
            return index;
        } else {
            assert freeNext < indices.size();
            long index = freeNext;

            freeNext = indices.get((int) index);
            assert freeNext != index : "fatal error: freeNext was not previously freed";
            indices.set((int) index, index);

            --freeCount;
            return index;
        }
    }
    /**
     * Registra un índice como libre para que pueda asignarse de nuevo.
     *
     * <p>El método actual no incrementa {@link #freeCount}, por lo que la reutilización puede no activarse.</p>
     *
     * @param index índice asignado previamente por este grupo
     */
    public void free(long index) {
        assert index < indices.size();
        assert indices.get((int) index) == index : "error: index was already freed";

        indices.set((int) index, freeNext);
        freeNext = index;
    }
}
