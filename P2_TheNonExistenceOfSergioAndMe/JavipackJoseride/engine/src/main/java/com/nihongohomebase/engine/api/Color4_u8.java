package com.nihongohomebase.engine.api;

import com.nihongohomebase.engine.data.CopyAssignable;

public class Color4_u8 implements CopyAssignable<Color4_u8> {
    public byte r;
    public byte g;
    public byte b;
    public byte a;

    /**
     * Crea un color con componentes rojo, verde, azul y alfa.
     *
     * @param r componente roja
     * @param g componente verde
     * @param b componente azul
     * @param a componente alfa
     */
    public Color4_u8(byte r, byte g, byte b, byte a) {
        reset(r, g, b, a);
    }
    /**
     * Crea un color a partir de componentes enteras.
     *
     * @param r componente roja
     * @param g componente verde
     * @param b componente azul
     * @param a componente alfa
     * @return color con las componentes indicadas
     */
    public static Color4_u8 fromComponents(int r, int g, int b, int a) {
        return new Color4_u8((byte) r, (byte) g, (byte) b, (byte) a);
    }
    /**
     * Reemplaza las cuatro componentes del color.
     *
     * @param r nueva componente roja
     * @param g nueva componente verde
     * @param b nueva componente azul
     * @param a nueva componente alfa
     */
    public void reset(byte r, byte g, byte b, byte a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
    }

    /**
     * Crea un color desde un entero empaquetado en orden RGBA, con rojo en el byte más significativo.
     *
     * @param color componentes RGBA empaquetadas en un entero
     * @return nueva instancia con las componentes indicadas
     */
    public static Color4_u8 fromU32(int color) {
        return new Color4_u8(
                (byte) (color >> 24),
                (byte) (color >> 16),
                (byte) (color >> 8),
                (byte) (color /*& 0xFF*/)
        );
    }
    /** Crea el color negro opaco. */
    public static Color4_u8 makeBlack() { return fromU32(0x000000FF); }
    /** Crea el color rojo opaco. */
    public static Color4_u8 makeRed() { return fromU32(0xFF0000FF); }
    /** Crea el color verde opaco. */
    public static Color4_u8 makeGreen() { return fromU32(0x00FF00FF); }
    /** Crea el color azul opaco. */
    public static Color4_u8 makeBlue() { return fromU32(0x0000FFFF); }
    /** Crea el color amarillo opaco. */
    public static Color4_u8 makeYellow() { return fromU32(0xFFFF00FF); }
    /** Crea el color magenta opaco. */
    public static Color4_u8 makeMagenta() { return fromU32(0xFF00FFFF); }
    /** Crea el color cian opaco. */
    public static Color4_u8 makeCyan() { return fromU32(0x00FFFFFF); }
    /** Crea el color blanco opaco. */
    public static Color4_u8 makeWhite() { return fromU32(0xFFFFFFFF); }
    /** Crea un color gris opaco. */
    public static Color4_u8 makeGrey() { return fromU32(0x7F_7F_7F_FF); }
    /** Crea el color transparente. */
    public static Color4_u8 makeBlank() { return fromU32(0x00000000); }

    /**
     * Copia en este objeto las componentes del color recibido.
     *
     * @param other color cuyas componentes se copian
     */
    @Override
    public void copyFrom(Color4_u8 other) {
        reset(other.r, other.g, other.b, other.a);
    }
    /**
     * Crea una copia independiente del color recibido.
     *
     * @param other color cuyas componentes se copian
     * @return nueva instancia con las mismas componentes
     */
    public static Color4_u8 createFrom(Color4_u8 other) {
        return new Color4_u8(other.r, other.g, other.b, other.a);
    }

    /** Calcula la luminancia relativa aproximada usando las componentes RGB. */
    public double luminance() {
        return (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
    }
}
