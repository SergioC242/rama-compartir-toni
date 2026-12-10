package com.nihongohomebase.engine.data;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Iterator;

public class SynchronisedCircularBuffer<T extends CopyAssignable<?>> {
    final T[] values;
    long nextRead = 0;
    long nextWrite = 0;

    /**
     * Crea un búfer circular sincronizado sobre el arreglo recibido.
     *
     * <p>La capacidad debe ser una potencia de dos para poder calcular los índices mediante una máscara.</p>
     *
     * @param values almacenamiento de objetos reutilizables del búfer
     */
    public SynchronisedCircularBuffer(T[] values) {
        this.values = values;
        nextRead = 0;
        nextWrite = 0;
        assert capacity() <= (long) Integer.MAX_VALUE;
        assert (capacity() & (capacity() - 1L)) == 0L : "capacity is not a power of two";
    }

    /** Devuelve el número de posiciones del búfer. */
    public synchronized long capacity() {
        return values.length;
    }

    /**
     * Devuelve la máscara usada para envolver índices en el búfer.
     *
     * @return capacidad menos uno; requiere que la capacidad sea potencia de dos
     */
    public synchronized long capacityMask() {
        final long capacity = capacity();
        assert (capacity & (capacity - 1L)) == 0L : "capacity is not a power of two";
        return capacity - 1L;
    }

    /** Devuelve el número de elementos pendientes de lectura. */
    public synchronized long count() {
        assert nextRead <= nextWrite;
        return nextWrite - nextRead;
    }

    /**
     * Calcula el índice físico de lectura aplicando la máscara indicada.
     *
     * @param mask máscara para envolver el índice lógico
     * @return índice dentro del arreglo del búfer
     */
    synchronized int readIndexFromMask(final long mask) {
        final long map = nextRead & mask;
        assert map <= (long) Integer.MAX_VALUE;
        return (int) map;
    }

    /** Devuelve el índice físico del siguiente elemento que se leerá. */
    public synchronized int readIndex() {
        return readIndexFromMask(capacityMask());
    }

    /**
     * Calcula el índice físico de escritura aplicando la máscara indicada.
     *
     * @param mask máscara para envolver el índice lógico
     * @return índice dentro del arreglo del búfer
     */
    public synchronized int writeIndexFromMask(final long mask) {
        final long map = nextWrite & mask;
        assert map <= (long) Integer.MAX_VALUE;
        return (int) map;
    }

    /** Devuelve el índice físico de la siguiente posición de escritura. */
    public synchronized int writeIndex() {
        return writeIndexFromMask(capacityMask());
    }

    /**
     * Copia el siguiente elemento pendiente sin retirarlo del búfer.
     *
     * @param out objeto que recibirá una copia del elemento
     * @param <U> tipo del objeto de destino
     */
    public synchronized <U extends CopyAssignable<T>> void peek(U out) {
        assert count() > 0 : "Attempted to peek first event in an empty event list";
        out.copyFrom(values[readIndex()]);
    }

    /**
     * Copia y retira el siguiente elemento pendiente.
     *
     * @param out objeto que recibirá una copia del elemento
     * @param <U> tipo del objeto de destino
     */
    public synchronized <U extends CopyAssignable<T>> void pop(U out) {
        peek(out);
        ++nextRead;

        final long mask = capacityMask();
        if (readIndexFromMask(mask) <= writeIndexFromMask(mask)) {
            nextRead &= mask;
            nextWrite &= mask;
        }
    }

    /**
     * Inserta una copia del elemento y descarta el más antiguo si el búfer está lleno.
     *
     * @param in elemento que se copia en el búfer
     * @param <U> tipo del elemento insertado
     */
    public synchronized <U> void push(final U in) {
        final long mask = capacityMask();
        final int write = writeIndexFromMask(mask);
        final int read = readIndexFromMask(mask);
        if (((write + 1) & mask) == read) {
            ++nextRead;
        }

        ((CopyAssignable<U>) values[write]).copyFrom(in);
        ++nextWrite;
        if (readIndexFromMask(mask) <= writeIndexFromMask(mask)) {
            nextRead &= mask;
            nextWrite &= mask;
        }
    }

    /**
     * Copia el valor de la posición de escritura a {@code out}, la reemplaza por {@code in} y avanza el búfer.
     *
     * <p>Si el búfer está lleno, también descarta el elemento más antiguo.</p>
     *
     * @param in nuevo elemento que se inserta
     * @param out objeto que recibe una copia del contenido previo de la posición de escritura
     * @param <U> tipo del elemento insertado
     * @param <V> tipo del objeto de salida
     */
    public synchronized <U, V extends CopyAssignable<T>> void pushInOut(final U in, final V out) {
        final long mask = capacityMask();
        final int write = writeIndexFromMask(mask);
        final int read = readIndexFromMask(mask);
        if (((write + 1) & mask) == read) {
            ++nextRead;
        }

        out.copyFrom(values[write]);
        ((CopyAssignable<U>) values[write]).copyFrom(in);
        ++nextWrite;
        if (readIndexFromMask(mask) <= writeIndexFromMask(mask)) {
            nextRead &= mask;
            nextWrite &= mask;
        }
    }
}