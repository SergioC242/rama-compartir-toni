package com.nihongohomebase.game_javipackjoseride.game_scene.drawable;

import com.nihongohomebase.engine.api.Color4_u8;

public class DrawingParameters {
    public Color4_u8 fillColor;
    public Color4_u8 borderColor;
    public byte stroke;
    /**
     * Guarda el relleno, el borde y el grosor de trazo usados al dibujar una figura.
     *
     * @param fillColor color de relleno
     * @param borderColor color del contorno
     * @param stroke grosor del contorno
     */
    public DrawingParameters(Color4_u8 fillColor, Color4_u8 borderColor, byte stroke) {
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        this.stroke = stroke;
    }

    /**
     * Crea parámetros para dibujar solo con relleno.
     *
     * @param fillColor color de relleno
     * @return parámetros con el relleno indicado y sin contorno
     */
    public static DrawingParameters withFill(Color4_u8 fillColor) {
        return new DrawingParameters(fillColor, Color4_u8.makeBlank(), (byte)0);
    }
    /**
     * Crea parámetros para dibujar solo el contorno.
     *
     * @param borderColor color del contorno
     * @return parámetros con el contorno indicado y sin relleno
     */
    public static DrawingParameters withBorder(Color4_u8 borderColor) {
        return new DrawingParameters(Color4_u8.makeBlank(), borderColor, (byte)0);
    }
    /**
     * Crea parámetros que combinan relleno y contorno.
     *
     * @param fillColor color de relleno
     * @param borderColor color del contorno
     * @return parámetros con ambos colores y grosor de contorno predeterminado
     */
    public static DrawingParameters withFillAndBorder(Color4_u8 fillColor, Color4_u8 borderColor) {
        return new DrawingParameters(fillColor, borderColor, (byte)0);
    }
    /**
     * Crea parámetros de contorno con el grosor indicado.
     *
     * @param borderColor color del contorno
     * @param stroke grosor del contorno
     * @return parámetros con el contorno y grosor indicados, sin relleno
     */
    public static DrawingParameters withBorderAndStroke(Color4_u8 borderColor, byte stroke) {
        return new DrawingParameters(Color4_u8.makeBlank(), borderColor, stroke);
    }
    /** Indica si el color de relleno tiene un canal alfa distinto de cero. */
    public boolean hasFillColorNontransparent() {
        return (fillColor.a & 0xFF) > 0;
    }
    /** Indica si el color del borde tiene un canal alfa distinto de cero. */
    public boolean hasBorderColorNontransparent() {
        return (borderColor.a & 0xFF) > 0;
    }
}
