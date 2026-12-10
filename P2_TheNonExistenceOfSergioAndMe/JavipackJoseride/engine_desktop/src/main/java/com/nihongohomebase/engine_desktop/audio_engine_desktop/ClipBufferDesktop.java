package com.nihongohomebase.engine_desktop.audio_engine_desktop;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;

public class ClipBufferDesktop {
    byte[] buffer = null;
    AudioFormat format = null;

    long sampleCount = 0;

    /** @return cantidad de bytes por fotograma de audio */
    public long sampleStride() { return format.getFrameSize(); }


    /**
     * Lee el flujo de audio completo y lo conserva en memoria para su reutilización.
     *
     * @param stream flujo de audio que se almacenará
     */
    public ClipBufferDesktop(AudioInputStream stream) {
        format = stream.getFormat();
        sampleCount = stream.getFrameLength();

        // Calculate buffer size and read the full stream into memory
        int bufferSize = (int) (sampleCount * sampleStride());
        this.buffer = new byte[bufferSize];

        int totalBytesRead = 0;
        try {
            while (totalBytesRead < bufferSize) {
                int bytesRead = stream.read(buffer, totalBytesRead, bufferSize - totalBytesRead);
                if (bytesRead == -1) {
                    break;
                }
                totalBytesRead += bytesRead;
            }
        } catch (IOException exception) {
            System.out.println(exception.getMessage());
            System.exit(1);
        }
    }

    /**
     * Asocia el audio almacenado al clip para su reproducción.
     *
     * @param clip clip al que se cargará el audio
     * @throws LineUnavailableException si la línea de audio no está disponible
     * @throws IOException si ocurre un error al abrir el flujo de audio
     */
    public void bindClip(Clip clip) throws LineUnavailableException, IOException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(buffer);
        AudioInputStream reusableStream = new AudioInputStream(inputStream, format, sampleCount);

        // The owning clip pool closes and reopens clips when they are reused.
        // Do not install a STOP listener here: STOP events can be delivered
        // asynchronously after a clip has already been rebound.
        clip.open(reusableStream);
    }
}
