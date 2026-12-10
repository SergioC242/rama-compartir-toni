package com.nihongohomebase.engine;

public interface Engine {
    /** @return interfaz de gráficos del motor */
    GraphicsEngine getGraphicsEngine();
    /** @return interfaz de entrada del motor */
    InputEngine getInputEngine();
    /** @return interfaz de audio del motor */
    AudioEngine getAudioEngine();
    FileSystemEngine getFileSystemEngine();
    MonetizationEngine getMonetizationEngine();
}