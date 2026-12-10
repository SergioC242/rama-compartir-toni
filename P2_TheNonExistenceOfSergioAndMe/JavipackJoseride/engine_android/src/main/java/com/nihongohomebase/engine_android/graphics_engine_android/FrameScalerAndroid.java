package com.nihongohomebase.engine_android.graphics_engine_android;

import com.nihongohomebase.engine.api.Vector2_f32;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;

public class FrameScalerAndroid {
    final Vector2_i16 logicalResolution = new Vector2_i16(0, 0);
    final Vector2_i16 frameResolution = new Vector2_i16(0, 0);

    float frameScale = 1.0f;
    final Vector2_i16 frameOffset = new Vector2_i16(0, 0);

    final Vector2_i16 userTranslation = new Vector2_i16(0, 0);
    final Vector2_f32 userScale = new Vector2_f32(1, 1);

    final Rect4_i16 clipRect = new Rect4_i16(new Vector2_i16(0, 0), new Vector2_i16(0, 0));

    /**
     * Devuelve la resolución lógica del lienzo.
     * @return resolución lógica
     */
    public Vector2_i16 getLogicalResolution() {
        return logicalResolution;
    }
    /**
     * Devuelve la resolución del área de dibujo en pantalla.
     * @return resolución de dibujo en pantalla
     */
    public Vector2_i16 getFrameResolution() { return frameResolution; }
    /**
     * Devuelve el desplazamiento del área de dibujo en pantalla.
     * @return desplazamiento del área de dibujo
     */
    public Vector2_i16 getFrameOffset() { return frameOffset; }
    /**
     * Devuelve la escala aplicada al lienzo lógico.
     * @return escala calculada
     */
    public float getFrameScale() { return frameScale; }
    /**
     * Establece la resolución lógica del lienzo.
     * @param resolution nueva resolución lógica
     */
    public void setLogicalResolution(Vector2_i16 resolution) {
        logicalResolution.copyFrom(resolution);
    }
    /**
     * Establece la escala y el desplazamiento definidos por el usuario.
     * @param scale escala adicional en cada eje
     * @param translation desplazamiento adicional
     */
    public void setScaleAndTranslation(Vector2_f32 scale, Vector2_i16 translation) {
        userScale.copyFrom(scale);
        userTranslation.copyFrom(translation);
    }
    /**
     * Establece el rectángulo de recorte en coordenadas lógicas.
     * @param rect rectángulo de recorte
     */
    public void setClipRect(Rect4_i16 rect) {
        clipRect.copyFrom(rect);
    }

    /**
     * Calcula el tamaño, el desplazamiento y la escala para ajustar el lienzo.
     * @param context contexto gráfico que proporciona el área disponible
     * @param logicalResolution resolución lógica que se ajustará
     */
    void computeFrameResolutionOffsetAndScale(GraphicsEngineAndroidContext context, Vector2_i16 logicalResolution) {
        var frameRect = context.getSurfaceRect();
        double ratioX = (double)frameRect.size.x / (double)logicalResolution.x;
        double ratioY = (double)frameRect.size.y / (double)logicalResolution.y;
        frameScale = (float)Math.min(ratioX, ratioY);
        frameResolution.reset(
                (short)((double)logicalResolution.x * frameScale),
                (short)((double)logicalResolution.y * frameScale)
        );
        frameOffset.reset(
                (short)(frameRect.pivot.x + (frameRect.size.x - frameResolution.x) / 2),
                (short)(frameRect.pivot.y + (frameRect.size.y - frameResolution.y) / 2)
        );
    }
    /**
     * Aplica al lienzo la escala y el desplazamiento calculados y configurados.
     * @param context contexto gráfico cuyo lienzo se transforma
     */
    public void ensureScaleAndTranslation(GraphicsEngineAndroidContext context) {
        context.getCanvas().translate(userTranslation.x + frameOffset.x, userTranslation.y + frameOffset.y);
        context.getCanvas().scale(userScale.x * frameScale, userScale.y * frameScale);
    }
    /**
     * Calcula y aplica el ajuste de la resolución lógica al lienzo.
     * @param context contexto gráfico cuyo lienzo se transforma
     */
    public void ensureLogicalResolution(GraphicsEngineAndroidContext context) {
        computeFrameResolutionOffsetAndScale(context, logicalResolution);
        ensureScaleAndTranslation(context);
    }
    /**
     * Aplica al lienzo el rectángulo de recorte configurado.
     * @param context contexto gráfico cuyo lienzo se recorta
     */
    public void ensureClip(GraphicsEngineAndroidContext context) {
        context.getCanvas().clipRect(
                clipRect.pivot.x,
                clipRect.pivot.y,
                clipRect.pivot.x + clipRect.size.x,
                clipRect.pivot.y + clipRect.size.y
        );
    }
}
