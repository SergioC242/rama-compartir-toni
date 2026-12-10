package com.nihongohomebase.engine.data;

public class GameThread {
    Runnable gameRoutine = null;
    Thread gameThread = null;
    volatile boolean gameRunning = false;
    /**
     * Crea el controlador de un hilo para ejecutar la rutina del juego.
     *
     * @param routine tarea que se ejecuta en el hilo del juego
     */
    public GameThread(Runnable routine) {
        gameRoutine = routine;
    }
    /** Indica si el hilo del juego está marcado como activo. */
    public boolean isRunning() {
        return gameRunning;
    }
    /** Inicia un hilo nuevo para ejecutar la rutina del juego. */
    public void resume() {
        assert !isRunning() : "Cannot resume an already running thread";
        this.gameRunning = true;
        this.gameThread = new Thread(gameRoutine);
        this.gameThread.start();
    }
    /**
     * Marca el hilo como inactivo y espera a que la rutina termine.
     *
     * <p>La semántica esperada cuando la rutina no termina por sí sola aún está pendiente de revisión.</p>
     */
    public void pause() {
        assert isRunning() : "Cannot pause an already paused game";
        gameRunning = false;
        while (true) {
            try {
                this.gameThread.join();
                this.gameThread = null;
                break;
            } catch (InterruptedException ignore) {
                // Esto no debería ocurrir nunca...
            }
            try {
                Thread.sleep(1);
            } catch (InterruptedException ignore) {

            }
        }
    }

    /** Inicia el hilo solo si no está activo y devuelve si se inició. */
    public boolean resumeOk() {
        if (!isRunning()) {
            resume();
            return true;
        } else {
            return false;
        }
    }
    /** Espera a que termine el hilo solo si está activo y devuelve si se pausó. */
    public boolean pauseOk() {
        if (isRunning()) {
            pause();
            return true;
        } else {
            return false;
        }
    }
}
