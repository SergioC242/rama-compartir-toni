package com.nihongohomebase.engine.api;

import java.awt.Font;

public class FontStyle {
    public final static int PLAIN = Font.PLAIN;
    public final static int BOLD = Font.BOLD;
    public final static int ITALIC = Font.ITALIC;
    public final static int BOLD_ITALIC = BOLD | ITALIC;

    int style = Integer.MAX_VALUE;
    float size = Float.MAX_VALUE;
    /**
     * Crea un estilo tipográfico con los atributos indicados.
     *
     * @param style combinación de atributos de {@link Font}
     * @param size tamaño de la fuente
     */
    FontStyle(int style, float size) {
        this.style = style;
        this.size = size;
    }

    /** Devuelve los atributos tipográficos del estilo. */
    public int Style() {
        return style;
    }
    /** Devuelve el tamaño de la fuente. */
    public float Size() {
        return size;
    }

    /**
     * Crea un estilo sin negrita ni cursiva.
     *
     * @param size tamaño de la fuente
     * @return estilo normal del tamaño indicado
     */
    public static FontStyle CreatePlain(float size) {
        return new FontStyle(PLAIN, size);
    }
    /**
     * Crea un estilo en negrita.
     *
     * @param size tamaño de la fuente
     * @return estilo en negrita del tamaño indicado
     */
    public static FontStyle CreateBold(float size) {
        return new FontStyle(BOLD, size);
    }
    /**
     * Crea un estilo en cursiva.
     *
     * @param size tamaño de la fuente
     * @return estilo en cursiva del tamaño indicado
     */
    public static FontStyle CreateItalic(float size) {
        return new FontStyle(ITALIC, size);
    }
    /**
     * Crea un estilo en negrita y cursiva.
     *
     * @param size tamaño de la fuente
     * @return estilo en negrita y cursiva del tamaño indicado
     */
    public static FontStyle CreateBoldItalic(float size) {
        return new FontStyle(BOLD_ITALIC, size);
    }
}
