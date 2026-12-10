package com.nihongohomebase.engine.api;

import java.time.Duration;


public class TimeInfo {
    public long frame_since_start;
    public Duration seconds_since_start;
    public Duration seconds_delta_time;

    /**
     * Inicializa la información temporal del fotograma.
     *
     * @param frame_since_start número de fotogramas transcurridos
     * @param seconds_since_start duración desde el inicio
     * @param seconds_delta_time duración desde la actualización anterior
     */
    public TimeInfo(
            long frame_since_start,
            Duration seconds_since_start,
            Duration seconds_delta_time
    ) {
        reset(frame_since_start, seconds_since_start, seconds_delta_time);
    }
    /**
     * Reemplaza el número de fotograma y las duraciones registradas.
     *
     * @param frame_since_start número de fotogramas transcurridos
     * @param seconds_since_start duración desde el inicio
     * @param seconds_delta_time duración desde la actualización anterior
     */
    public void reset(
            long frame_since_start,
            Duration seconds_since_start,
            Duration seconds_delta_time
    ) {
        this.frame_since_start = frame_since_start;
        this.seconds_since_start = seconds_since_start;
        this.seconds_delta_time = seconds_delta_time;
    }

    /**
     * Convierte una duración a segundos de precisión {@code float}.
     *
     * @param duration duración que se convierte
     * @return duración expresada en segundos
     */
    public static float secondsF32(Duration duration) {
        return (float) duration.getSeconds() + ((float) duration.getNano()) / 1_000_000_000.0f;
    }
    /**
     * Convierte una duración a segundos de precisión {@code double}.
     *
     * @param duration duración que se convierte
     * @return duración expresada en segundos
     */
    public static double secondsF64(Duration duration) {
        return (double) duration.getSeconds() + ((double) duration.getNano()) / 1_000_000_000.0;
    }

    /** Devuelve el tiempo entre fotogramas, en segundos y como {@code float}. */
    public float secondsDeltaTimeF32() {
        return secondsF32(seconds_delta_time);
    }
    /** Devuelve el tiempo entre fotogramas, en segundos y como {@code double}. */
    public double secondsDeltaTimeF64() {
        return secondsF64(seconds_delta_time);
    }
    /** Devuelve el tiempo desde el inicio, en segundos y como {@code float}. */
    public float secondsSinceStartF32() {
        return secondsF32(seconds_since_start);
    }
    /** Devuelve el tiempo desde el inicio, en segundos y como {@code double}. */
    public double secondsSinceStartF64() {
        return secondsF64(seconds_since_start);
    }

    /** Actualiza el número de fotograma y calcula el tiempo transcurrido desde la actualización anterior. */
    public void update() {
        var currentTime = Duration.ofNanos(System.nanoTime());
        var elapsedTime = currentTime.minus(seconds_since_start);
        reset(
                frame_since_start + 1,
                currentTime,
                elapsedTime
        );
    }
    /**
     * Calcula cuántos milisegundos faltan para alcanzar el intervalo objetivo desde la última marca temporal.
     *
     * @param targetMillisecondDeltaTime intervalo objetivo entre fotogramas, en milisegundos
     * @return milisegundos restantes; puede ser negativo si el intervalo ya se superó
     */
    public long remainingMillisForTargetDtFromQueryNow(long targetMillisecondDeltaTime) {
        long nowMilli = (System.nanoTime() / 1_000_000);
        long previousMilli = seconds_since_start.toMillis();
        long dt = nowMilli - previousMilli;
        return targetMillisecondDeltaTime - dt;
    }
}
