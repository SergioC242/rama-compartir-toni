package com.nihongohomebase.engine_android;

import com.nihongohomebase.engine.AudioEngine;
import java.io.FileNotFoundException;
import java.io.IOException;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.SoundPool;
import android.view.SurfaceView;
import android.view.View;

public class AudioEngineAndroid implements AudioEngine {
    final static int MAX_SOUND_STREAMS = 16;
    final SoundPool soundPool = new SoundPool.Builder().setMaxStreams(MAX_SOUND_STREAMS).build();
    final AssetManager assets;
    /**
     * Crea el motor de audio usando los recursos de la aplicación.
     * @param assets administrador de recursos Android
     */
    AudioEngineAndroid(AssetManager assets) {
        this.assets = assets;
    }

    /**
     * Reproduce un sonido cargado en el grupo de sonidos.
     * @param soundId identificador del sonido cargado
     * @param volumeLeft volumen del canal izquierdo
     * @param volumeRight volumen del canal derecho
     * @param priority prioridad de reproducción
     * @param loop indica si la reproducción debe repetirse
     * @param playbackRate velocidad de reproducción
     */
    @Override
    public void playSound(long soundId, double volumeLeft, double volumeRight, long priority, boolean loop, double playbackRate) {
        assert soundId < (long)Integer.MAX_VALUE;
        assert priority < (long)Integer.MAX_VALUE;
        int sound = (int)soundId;
        int isLoop = loop ? -1 : 0;
        soundPool.play(sound, (float)volumeLeft, (float)volumeRight, (int)priority, isLoop, (float)playbackRate);
    }
    /**
     * Carga un sonido desde los recursos de la aplicación.
     * @param path ruta del recurso de audio
     * @param priority prioridad asignada al sonido
     * @return identificador del sonido cargado
     * @throws FileNotFoundException si no se puede abrir el recurso
     */
    @Override
    public long createSound(String path, long priority) throws FileNotFoundException {
        assert priority < (long)Integer.MAX_VALUE;
        try {
            AssetFileDescriptor fd = assets.openFd(path.substring(1));
            int sound = soundPool.load(fd, (int)priority);
            return (long)sound;
        } catch (IOException e) {
            throw new FileNotFoundException(e.getMessage());
        }
    }
    /**
     * Descarga un sonido y libera su identificador.
     * @param soundId identificador del sonido que se descarga
     */
    @Override
    public void destroySound(long soundId) {
        assert soundId < (long)Integer.MAX_VALUE;
        soundPool.unload((int) soundId);
    }
}
