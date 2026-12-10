package com.nihongohomebase.game_javipackjoseride.game_scene.drawable;

import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;


public class Text {
    public long fontId = Long.MAX_VALUE;
    public final Rect4_i16 rect;
    public final FontStyle style;
    public String text = null;

    /**
     * Construye un texto con fuente, área de dibujo, estilo y contenido dados.
     *
     * @param fontId identificador de la fuente
     * @param rect área o punto de anclaje del texto
     * @param style estilo tipográfico del texto
     * @param text contenido que se dibujará
     */
    public Text(long fontId, Rect4_i16 rect, FontStyle style, String text) {
        this.fontId = fontId;
        this.rect = rect;
        this.style = style;
        this.text = text;
    }
    /**
     * Crea texto anclado a un punto, sin limitarlo a un rectángulo.
     *
     * @param fontId identificador de la fuente
     * @param pivot punto desde el que se dibuja el texto
     * @param style estilo tipográfico del texto
     * @param text contenido que se dibujará
     * @return texto anclado al punto indicado
     */
    public static Text createFromPivot(long fontId, Vector2_i16 pivot, FontStyle style, String text) {
        return new Text(fontId,
                new Rect4_i16(
                        pivot,
                        Vector2_i16.makeZero()
                ),
                style, text);
    }
    /**
     * Crea texto centrado dentro del rectángulo indicado.
     *
     * @param fontId identificador de la fuente
     * @param rect área en la que se centra el texto
     * @param style estilo tipográfico del texto
     * @param text contenido que se dibujará
     * @return texto centrado en el área indicada
     */
    public static Text createFromRect(long fontId, Rect4_i16 rect, FontStyle style, String text) {
        return new Text(fontId, rect, style, text);
    }
    /** Indica si el texto se dibuja desde un punto en lugar de dentro de un área. */
    public boolean drawsFromPivot() {
        return (rect.size.x == 0) && (rect.size.y == 0);
    }
    /** Indica si el texto se dibuja centrado en un rectángulo. */
    public boolean drawsCentred() {
        return !drawsFromPivot();
    }
    /**
     * Copia el parámetro sobre sí mismo; en su estado actual, no modifica el área del texto.
     *
     * @param rect rectángulo recibido
     */
    public void setDrawCentred(Rect4_i16 rect) {
        rect.copyFrom(rect);
    }
    /**
     * Configura el punto de anclaje y elimina el tamaño del área de dibujo.
     *
     * @param pivot punto desde el que se dibuja el texto
     */
    public void setDrawFromPivot(Vector2_i16 pivot) {
        rect.pivot.copyFrom(pivot);
        rect.size.reset((short)0, (short)0);
    }
    /** Devuelve el punto desde el que se dibuja el texto. */
    public Vector2_i16 getPivot() {
        return rect.pivot;
    }
    /** Devuelve el área de dibujo centrado; requiere que el texto no use solo un pivote. */
    public Rect4_i16 getDrawingRect() {
        assert drawsCentred();
        return rect;
    }
}
