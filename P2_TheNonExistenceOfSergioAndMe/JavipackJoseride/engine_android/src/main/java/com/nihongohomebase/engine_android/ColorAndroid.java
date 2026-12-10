package com.nihongohomebase.engine_android;

import com.nihongohomebase.engine.api.Color4_u8;

import android.graphics.Color;

//Parse generic color to Android color
public class ColorAndroid {
    /**
     * Convierte un color RGBA de 8 bits en un color de Android.
     * @param color color de origen
     * @return color Android equivalente
     */
    public static Color from(Color4_u8 color) {
        return Color.valueOf(
                Byte.toUnsignedInt(color.r) / 255.0f,
                Byte.toUnsignedInt(color.g) / 255.0f,
                Byte.toUnsignedInt(color.b) / 255.0f,
                Byte.toUnsignedInt(color.a) / 255.0f
        );
    }
    /**
     * Empaqueta un color RGBA de 8 bits en el formato entero ARGB.
     * @param color color de origen
     * @return color empaquetado como entero ARGB
     */
    public static int argbFrom(Color4_u8 color) {
        return (color.a & 0xff) << 24 | (color.r & 0xff) << 16 | (color.g & 0xff) << 8 | (color.b & 0xff);
    }
}
