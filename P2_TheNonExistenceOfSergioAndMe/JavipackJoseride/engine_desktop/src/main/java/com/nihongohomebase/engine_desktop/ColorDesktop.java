package com.nihongohomebase.engine_desktop;

import com.nihongohomebase.engine.api.Color4_u8;

import java.awt.Color;

//Parses generic color class to desktop color
public final class ColorDesktop {
    /**
     * Convierte un color RGBA de 8 bits al formato de color de AWT.
     *
     * @param color color de origen
     * @return color equivalente de AWT
     */
    public static Color from(Color4_u8 color) {
        return new Color(color.r & 0xFF, color.g & 0xFF, color.b & 0xFF, color.a & 0xFF);
    }
}
