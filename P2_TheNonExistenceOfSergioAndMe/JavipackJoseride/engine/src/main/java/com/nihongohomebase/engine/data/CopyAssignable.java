package com.nihongohomebase.engine.data;

public interface CopyAssignable<T> {
    /**
     * Copia en esta instancia el estado del objeto recibido.
     *
     * @param other objeto del que se copian los valores
     */
    void copyFrom(final T other);
}
