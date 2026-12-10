package com.nihongohomebase.engine_desktop;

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

import javax.swing.JFrame;

//desktop engine
public class EngineDesktop implements Engine, Runnable {
    static final double TARGET_SECONDS_DELTA_TIME = 1.0 / 60.0;
    // static final long TARGET_NANOSECONDS_DELTA_TIME = (long)(TARGET_SECONDS_DELTA_TIME * 1_000_000_000.0);
    static final long TARGET_MILLISECONDS_DELTA_TIME = (long)(TARGET_SECONDS_DELTA_TIME * 1_000.0);
    static final TimeInfo INITIAL_TIME = new TimeInfo(
            0,
            Duration.ofNanos(System.nanoTime()),
            Duration.ofSeconds(0)
    );
    final TimeInfo time = new TimeInfo(
            0,
            Duration.ofNanos(System.nanoTime()),
            Duration.ofSeconds(0)
    );
    final FileSystemEngineDesktop fileSystem;
    final GraphicsEngineDesktop graphics;
    final InputEngineDesktop input;
    final AudioEngineDesktop audio;
    final Sceneride sceneride;

    // TODO
    final GameThread thread = new GameThread(this);

    /**
     * Crea el motor de escritorio y conecta sus subsistemas con la ventana.
     *
     * @param mainScene escena principal que ejecutará el motor
     * @param frame ventana donde se mostrarán los gráficos y se recibirá la entrada
     */
    public EngineDesktop(Sceneride mainScene, JFrame frame) {
        sceneride = mainScene;
        fileSystem = new FileSystemEngineDesktop();
        graphics = new GraphicsEngineDesktop(frame);
        input = new InputEngineDesktop();
        audio = new AudioEngineDesktop();
        frame.addMouseListener(input);
    }

    /** @return subsistema gráfico de escritorio */
    @Override
    public GraphicsEngine getGraphicsEngine() {
        return graphics;
    }
    /** @return subsistema de entrada de escritorio */
    @Override
    public InputEngine getInputEngine() {
        return input;
    }
    /** @return subsistema de audio de escritorio */
    @Override
    public AudioEngine getAudioEngine() { return audio; }
    @Override
    public FileSystemEngine getFileSystemEngine() { return fileSystem; }

    @Override
    public MonetizationEngine getMonetizationEngine() {
        return null;
    }

    /** @return información del tiempo actual del motor */
    public TimeInfo getTime() { return time; }

    /** Punto de inicialización del hilo; actualmente no realiza ninguna acción. */
    void threadInit() {
        // TODO
    }

    /** Punto de finalización del hilo; actualmente no realiza ninguna acción. */
    void threadEnd() {
        // TODO
    }

    /** Ejecuta el ciclo de renderizado y actualización hasta que se pause el motor. */
    void threadLoop() {
        time.reset(
                0,
                Duration.ofNanos(System.nanoTime()),
                Duration.ofSeconds(0)
        );
        while (isRunning()) {
            sceneride.prerender(getTime(), this);

            do {
                graphics.renderBegin(getTime());
                sceneride.render(getTime(), this);
            } while(graphics.renderEnd(getTime()));
            input.setCoordinatesScaleAndTranslation(graphics.getFrameScaler());

            long diffMillisecondsDeltaTime =
                    getTime().remainingMillisForTargetDtFromQueryNow(TARGET_MILLISECONDS_DELTA_TIME);
            if (diffMillisecondsDeltaTime > 0) {
                try {
                    Thread.sleep(diffMillisecondsDeltaTime);
                } catch (InterruptedException ignore) {

                }
            }
            sceneride.update(getTime(), this);
            getTime().update();
        }
    }

    /** Inicia la secuencia de vida del hilo del motor. */
    @Override
    public void run() {
        threadInit();
        threadLoop();
        threadEnd();
    }

    /** @return {@code true} si el hilo del motor está en ejecución */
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

    /** @return {@code true} si el hilo puede reanudarse */
    public boolean resumeOk() {
        return thread.resumeOk();
    }

    /** @return {@code true} si el hilo puede pausarse */
    public boolean pauseOk() {
        return thread.pauseOk();
    }
}