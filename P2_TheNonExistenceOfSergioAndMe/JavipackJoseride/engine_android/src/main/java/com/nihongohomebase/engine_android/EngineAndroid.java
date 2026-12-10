package com.nihongohomebase.engine_android;
import android.app.Activity;
import android.view.SurfaceView;

import com.nihongohomebase.engine.AudioEngine;
import com.nihongohomebase.engine.FileSystemEngine;
import com.nihongohomebase.engine.MonetizationEngine;
import com.nihongohomebase.engine.data.GameThread;
import com.nihongohomebase.engine.GraphicsEngine;
import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.InputEngine;
import com.nihongohomebase.engine.Sceneride;
import com.nihongohomebase.engine.api.TimeInfo;

import java.time.Duration;

public class EngineAndroid implements Engine, Runnable {
    static final double TARGET_SECONDS_DELTA_TIME = 1.0 / 60.0;
    static final long TARGET_MILLISECONDS_DELTA_TIME = (long)(TARGET_SECONDS_DELTA_TIME * 1_000.0);
    static final TimeInfo initialTime = new TimeInfo(
            0,
            Duration.ofNanos(System.nanoTime()),
            Duration.ofSeconds(0)
    );
    final TimeInfo time = new TimeInfo(
            0,
            Duration.ofNanos(System.nanoTime()),
            Duration.ofSeconds(0)
    );
    final FileSystemEngineAndroid fileSystem;
    final GraphicsEngineAndroid graphics;
    final InputEngineAndroid input;
    final AudioEngineAndroid audio;
    final MonetizationEngineAndroid monetization;
    final Sceneride sceneride;
    final GameThread thread = new GameThread(this);

    /**
     * Crea el motor Android y conecta la vista con sus subsistemas.
     * @param mainScene escena principal que ejecutará el motor
     * @param view vista Android usada para gráficos, audio y entrada
     */
    public EngineAndroid(Sceneride mainScene, SurfaceView view) {
        sceneride = mainScene;
        fileSystem = new FileSystemEngineAndroid(view.getContext());
        graphics = new GraphicsEngineAndroid(view);
        input = new InputEngineAndroid();
        audio = new AudioEngineAndroid(view.getContext().getAssets());
        monetization = new MonetizationEngineAndroid(view.getContext(), (Activity) view.getContext());
        view.setOnTouchListener(input);
    }
    /**
     * Devuelve el motor gráfico asociado.
     * @return motor gráfico
     */
    @Override
    public GraphicsEngine getGraphicsEngine() {return graphics; }
    /**
     * Devuelve el motor de entrada asociado.
     * @return motor de entrada
     */
    @Override
    public InputEngine getInputEngine() {
        return input;
    }
    /**
     * Devuelve el motor de audio asociado.
     * @return motor de audio
     */
    @Override
    public AudioEngine getAudioEngine() { return audio; }

    @Override
    public FileSystemEngine getFileSystemEngine() {
        return fileSystem;
    }

    @Override
    public MonetizationEngine getMonetizationEngine() {
        return monetization;
    }

    /**
     * Indica si el hilo del motor está en ejecución.
     * @return {@code true} si está en ejecución
     */
    public boolean isRunning() {
        return thread.isRunning();
    }
    /** Reanuda el hilo del motor. */
    public void resume() {
        thread.resume();
    }
    /** Pausa el hilo del motor. */
    public void pause() {
        thread.pause();
    }
    /**
     * Indica si la solicitud de reanudación terminó correctamente.
     * @return resultado de la solicitud de reanudación
     */
    public boolean resumeOk() {
        return thread.resumeOk();
    }
    /**
     * Indica si la solicitud de pausa terminó correctamente.
     * @return resultado de la solicitud de pausa
     */
    public boolean pauseOk() {
        return thread.pauseOk();
    }

    /**
     * Devuelve la información temporal actual del motor.
     * @return estado temporal actual
     */
    public TimeInfo getTime() { return time; }
    /** Punto de inicialización del hilo; actualmente no realiza ninguna acción. */
    void threadInit() {
        monetization.initAds();
    }
    /** Punto de cierre del hilo; actualmente no realiza ninguna acción. */
    void threadEnd() {

    }

    /** Ejecuta el ciclo de renderizado, actualización y temporización. */
    void threadLoop() {
        time.reset(
                0,
                Duration.ofNanos(System.nanoTime()),
                Duration.ofSeconds(0)
        );
        while (isRunning()) {
            sceneride.prerender(time, this);

            do {
                graphics.renderBegin(time);
                sceneride.render(time, this);
            } while(graphics.renderEnd(time));
            input.setCoordinatesScaleAndTranslation(graphics.getCanvasScaler());


            long diffMillisecondsDeltaTime =
                    getTime().remainingMillisForTargetDtFromQueryNow(TARGET_MILLISECONDS_DELTA_TIME);
            if (diffMillisecondsDeltaTime > 0) {
                try {
                    Thread.sleep(diffMillisecondsDeltaTime);
                } catch (InterruptedException ignore) {

                }
            }
            sceneride.update(time, this);
            time.update();
        }
    }

    /** Inicializa y ejecuta el ciclo del motor en este hilo. */
    @Override
    public void run() {
        threadInit();
        threadLoop();
        threadEnd();
    }
}
