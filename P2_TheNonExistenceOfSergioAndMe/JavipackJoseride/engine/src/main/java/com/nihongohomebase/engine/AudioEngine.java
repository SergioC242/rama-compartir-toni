package com.nihongohomebase.engine;

import java.io.FileNotFoundException;

public interface AudioEngine {
    /**
     * Reproduce un sonido con volumen, prioridad, repetición y velocidad configurables.
     *
     * @param soundId identificador del sonido
     * @param volumeLeft volumen del canal izquierdo
     * @param volumeRight volumen del canal derecho
     * @param priority prioridad de reproducción
     * @param loop indica si la reproducción debe repetirse
     * @param playbackRate velocidad de reproducción
     */
    void playSound(final long soundId, final double volumeLeft, double volumeRight, long priority, boolean loop, double playbackRate);

    /**
     * Carga un sonido desde una ruta.
     *
     * @param path ruta del archivo de sonido
     * @param priority prioridad del sonido
     * @return identificador del sonido cargado
     * @throws FileNotFoundException si no se encuentra el archivo
     */
    long createSound(final String path, long priority) throws FileNotFoundException;
    /**
     * Libera el sonido asociado al identificador.
     *
     * @param soundId identificador del sonido que se libera
     */
    void destroySound(final long soundId);
}
