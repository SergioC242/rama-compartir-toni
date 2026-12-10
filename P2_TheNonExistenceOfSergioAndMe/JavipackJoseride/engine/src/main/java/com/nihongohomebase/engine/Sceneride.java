package com.nihongohomebase.engine;

import com.nihongohomebase.engine.api.TimeInfo;

public interface Sceneride {
    /**
     * Actualiza el estado de la escena y procesa su lógica.
     *
     * @param time información temporal del fotograma
     * @param engine interfaces del motor disponibles para la escena
     */
    void update(TimeInfo time, Engine engine);
    /**
     * Prepara la escena antes de dibujar el fotograma.
     *
     * @param time información temporal del fotograma
     * @param engine interfaces del motor disponibles para la escena
     */
    void prerender(TimeInfo time, Engine engine);
    /**
     * Dibuja el fotograma actual de la escena.
     *
     * @param time información temporal del fotograma
     * @param engine interfaces del motor disponibles para la escena
     */
    void render(TimeInfo time, Engine engine);
}
