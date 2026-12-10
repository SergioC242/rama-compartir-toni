package com.nihongohomebase.engine;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.Vector2_f32;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;

import java.io.FileNotFoundException;

/** Define las operaciones gráficas que implementan los motores de cada plataforma. */
public interface GraphicsEngine {
    /**
     * Establece el color con el que se limpia el lienzo.
     *
     * @param color color de limpieza
     */
    void setClearColor(final Color4_u8 color);
    /**
     * Rellena un rectángulo.
     *
     * @param color color de relleno
     * @param rect área que se dibuja
     */
    void fillRect(final Color4_u8 color, final Rect4_i16 rect);
    /**
     * Rellena un rectángulo con esquinas redondeadas.
     *
     * @param color color de relleno
     * @param rect área que se dibuja
     * @param radius radio de las esquinas
     */
    void fillRoundRect(final Color4_u8 color, final Rect4_i16 rect, final short radius);
    /**
     * Rellena un círculo.
     *
     * @param color color de relleno
     * @param circle geometría y posición del círculo
     */
    void fillCircle(final Color4_u8 color, final Circle3_i16 circle);
    /**
     * Dibuja texto desde el punto de anclaje indicado.
     *
     * @param color color del texto
     * @param pivot punto de anclaje
     * @param font identificador de la fuente
     * @param text contenido que se dibuja
     * @param style estilo y tamaño tipográfico
     */
    void fillText(final Color4_u8 color, final Vector2_i16 pivot, final long font, final String text, final FontStyle style);
    /**
     * Dibuja texto centrado dentro de un rectángulo.
     *
     * @param color color del texto
     * @param rect área en la que se centra
     * @param font identificador de la fuente
     * @param text contenido que se dibuja
     * @param style estilo y tamaño tipográfico
     */
    void fillTextCentred(final Color4_u8 color, final Rect4_i16 rect, final long font, final String text, final FontStyle style);
    /**
     * Dibuja una parte de una textura dentro de un área de destino.
     *
     * @param color tinte aplicado a la textura
     * @param destination área de destino en pantalla
     * @param source región de origen dentro de la textura
     * @param texture identificador de la textura
     */
    void fillTexture(final Color4_u8 color, final Rect4_i16 destination, final Rect4_i16 source, final long texture);
    /**
     * Rellena un polígono definido por sus vértices.
     *
     * @param color color de relleno
     * @param vertices puntos que delimitan el polígono
     */
    void fillPolygon(final Color4_u8 color, final Vector2_i16[] vertices);
    /**
     * Dibuja una línea entre dos puntos.
     *
     * @param color color de la línea
     * @param p0 primer extremo
     * @param p1 segundo extremo
     * @param stroke grosor del trazo
     */
    void drawLine(final Color4_u8 color, final Vector2_i16 p0, final Vector2_i16 p1, byte stroke);
    /**
     * Dibuja segmentos consecutivos entre los vértices recibidos.
     *
     * @param color color de los segmentos
     * @param vertices puntos que forman la polilínea
     * @param stroke grosor del trazo
     */
    void drawPolyLine(final Color4_u8 color, final Vector2_i16[] vertices, byte stroke);


    /**
     * Carga una fuente desde una ruta.
     *
     * @param path ruta del archivo de fuente
     * @return identificador de la fuente cargada
     * @throws FileNotFoundException si no se encuentra el archivo
     */
    long createFont(final String path) throws FileNotFoundException;
    /**
     * Libera la fuente asociada al identificador.
     *
     * @param fontId identificador de la fuente que se libera
     */
    void destroyFont(final long fontId);

    /**
     * Devuelve las dimensiones de una textura cargada.
     *
     * @param textureId identificador de la textura
     * @return ancho y alto de la textura
     */
    Vector2_i16 getTextureSize(long textureId);
    /**
     * Carga una textura desde una ruta.
     *
     * @param path ruta del archivo de imagen
     * @return identificador de la textura cargada
     * @throws FileNotFoundException si no se encuentra el archivo
     */
    long createTexture(final String path) throws FileNotFoundException;
    /**
     * Libera la textura asociada al identificador.
     *
     * @param textureId identificador de la textura que se libera
     */
    void destroyTexture(final long textureId);


    /**
     * Establece la resolución lógica usada para dibujar.
     *
     * @param resolution ancho y alto del espacio lógico de dibujo
     */
    void setLogicalResolution(final Vector2_i16 resolution);
    /**
     * Establece la escala y el desplazamiento aplicados a las coordenadas lógicas.
     *
     * @param scale escala horizontal y vertical
     * @param translation desplazamiento horizontal y vertical
     */
    void setScaleAndTranslation(final Vector2_f32 scale, final Vector2_i16 translation);
    /**
     * Limita el dibujo al rectángulo indicado.
     *
     * @param rect región de recorte
     */
    void setClip(final Rect4_i16 rect);
}
