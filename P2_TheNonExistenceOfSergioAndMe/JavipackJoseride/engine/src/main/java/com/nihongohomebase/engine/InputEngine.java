package com.nihongohomebase.engine;

import com.nihongohomebase.engine.api.InputEvent;

public interface InputEngine {
    /** Devuelve el número de eventos de entrada pendientes. */
    long count();
    /**
     * Copia el evento más antiguo sin retirarlo de la cola.
     *
     * @param out objeto que recibirá los datos del evento
     */
    void peek(InputEvent out);
    /**
     * Copia y retira el evento más antiguo de la cola.
     *
     * @param out objeto que recibirá los datos del evento
     */
    void pop(InputEvent out);
}
