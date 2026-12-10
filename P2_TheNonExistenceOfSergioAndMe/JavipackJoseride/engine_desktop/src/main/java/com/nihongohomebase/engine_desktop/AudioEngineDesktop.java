package com.nihongohomebase.engine_desktop;

import com.nihongohomebase.engine.AudioEngine;
import com.nihongohomebase.engine.data.CopyAssignable;
import com.nihongohomebase.engine.data.IndexPool;
import com.nihongohomebase.engine.data.SparseSet;
import com.nihongohomebase.engine.data.SynchronisedCircularBuffer;
import com.nihongohomebase.engine_desktop.audio_engine_desktop.ClipBufferDesktop;

import org.jetbrains.annotations.Nullable;

import java.io.FileNotFoundException;
import java.io.InputStream;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public class AudioEngineDesktop implements AudioEngine {
    final SparseSet<ClipBufferDesktop> streams = new SparseSet<>();
    final IndexPool streamIds = new IndexPool();

    final int CLIP_CAPACITY = 16;
    final int CLIP_CAPACITY_MASK = (CLIP_CAPACITY - 1);

    final Clip[] clips = makeClipPool(16);
    int nextClip = 0;

    /**
     * Abre un conjunto de clips de audio para su reutilización.
     *
     * @param size cantidad de clips que se crearán
     * @return conjunto de clips disponibles
     */
    static Clip[] makeClipPool(long size) {
        assert size <= (long)Integer.MAX_VALUE;
        var clipPool = new Clip[(int) size];
        try {
            for (int i = 0; i < clipPool.length; ++i) {
                clipPool[i] = (AudioSystem.getClip());
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
        return clipPool;
    }


    /**
     * Reproduce un sonido con volumen, prioridad, repetición y velocidad indicados.
     *
     * @param soundId identificador del sonido cargado
     * @param volumeLeft volumen del canal izquierdo
     * @param volumeRight volumen del canal derecho
     * @param priority prioridad recibida; este backend no la utiliza
     * @param loop indica si la reproducción debe repetirse continuamente
     * @param playbackRate multiplicador de la frecuencia de reproducción
     */
    @Override
    public void playSound(long soundId, double volumeLeft, double volumeRight, long priority, boolean loop, double playbackRate) {
        var clipSource = streams.find(soundId);
        Clip clip = clips[nextClip];
        // System.out.printf("[AudioEngineDesktop] nextClip = %d\n", nextClip);
        assert ((CLIP_CAPACITY_MASK + 1) & CLIP_CAPACITY_MASK) == 0 : "error: clip capacity is not a power of two";
        nextClip = (nextClip + 1) & CLIP_CAPACITY_MASK;

        if (clip.isRunning()) {
            clip.stop();
        }
        if (clip.isOpen()) {
            clip.close();
        }
        try {
            clipSource.bindClip(clip);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }

        // adjust looping
        int loopCount = loop ? Clip.LOOP_CONTINUOUSLY : 0;
        clip.loop(loopCount);

        // adjust pan
        double volumeTotal = (volumeLeft + volumeRight);
        float pan = (float)((volumeLeft / volumeTotal) * 2.0 - 1.0);
        if (clip.isControlSupported(FloatControl.Type.PAN)) {
            FloatControl panControl = (FloatControl) clip.getControl(FloatControl.Type.PAN);
            panControl.setValue(pan);
        } else if (clip.isControlSupported(FloatControl.Type.BALANCE)) {
            FloatControl balanceControl = (FloatControl) clip.getControl(FloatControl.Type.BALANCE);
            balanceControl.setValue(pan);
        }

        // adjust volume
        float volume = Math.max(0.0f, Math.min(1.0f, (float)(volumeTotal / 2.0)));
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

            // Convert linear 0.0-1.0 scale to logarithmic decibel scale
            // 1.0 -> 0 dB (Full original volume)
            // 0.0 -> -80 dB (Essentially silent)
            float dB = (volume == 0.0f) ? -80.0f : (float) (Math.log10(volume) * 20.0);
            gainControl.setValue(dB);
        }

        // adjust playback rate
        if (clip.isControlSupported(FloatControl.Type.SAMPLE_RATE)) {
            FloatControl rateControl = (FloatControl) clip.getControl(FloatControl.Type.SAMPLE_RATE);
            // Multiply original frame rate by playbackRate
            float newRate = (float)(clip.getFormat().getSampleRate() * playbackRate);
            rateControl.setValue(newRate);
        }

        clip.setFramePosition(0);
        clip.start();
    }
    /**
     * Carga un sonido desde un recurso del classpath y lo registra.
     *
     * @param path ruta del recurso de audio
     * @param priority prioridad recibida; este backend no la utiliza
     * @return identificador asignado al sonido
     * @throws FileNotFoundException si no existe el recurso indicado
     */
    @Override
    public long createSound(String path, long priority) throws FileNotFoundException {
        InputStream stream = AudioEngineDesktop.class.getResourceAsStream(path);
        if (stream == null) {
            throw new FileNotFoundException();
        }

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(stream)) {
            long streamId = streamIds.alloc();
            streams.insert(new ClipBufferDesktop(audioStream), streamId);
            return streamId;
        } catch (Exception ignore) {
            assert false : "error: could not load audio";
            System.exit(1);
            return Long.MAX_VALUE;
        }
    }
    /**
     * Elimina el sonido registrado y libera su identificador.
     *
     * @param soundId identificador del sonido que se eliminará
     */
    @Override
    public void destroySound(long soundId) {
        streams.remove(soundId);
        streamIds.free(soundId);
    }
}
