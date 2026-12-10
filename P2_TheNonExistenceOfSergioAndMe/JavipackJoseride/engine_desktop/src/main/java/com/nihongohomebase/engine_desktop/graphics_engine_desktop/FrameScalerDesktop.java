package com.nihongohomebase.engine_desktop.graphics_engine_desktop;

import com.nihongohomebase.engine.api.Vector2_f32;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;

public class FrameScalerDesktop {
    final Vector2_i16 logicalResolution = new Vector2_i16(0, 0);
    final Vector2_i16 frameResolution = new Vector2_i16(0, 0);

    float frameScale = 1.0f;
    final Vector2_i16 frameOffset = new Vector2_i16(0, 0);

    final Vector2_i16 userTranslation = new Vector2_i16(0, 0);
    final Vector2_f32 userScale = new Vector2_f32(1, 1);

    final Rect4_i16 clipRect = new Rect4_i16(new Vector2_i16(0, 0), new Vector2_i16(0, 0));

    /** @return resolución lógica configurada */
    public Vector2_i16 getLogicalResolution() {
        return logicalResolution;
    }
    /** @return resolución del fotograma escalado */
    public Vector2_i16 getFrameResolution() { return frameResolution; }
    /** @return escala aplicada al fotograma */
    public float GetFrameScale() { return frameScale; }
    /** @return desplazamiento del fotograma dentro de la ventana */
    public Vector2_i16 getFrameOffset() { return frameOffset; }

    /**
     * Establece la resolución lógica de dibujo.
     *
     * @param resolution nueva resolución lógica
     */
    public void setLogicalResolution(Vector2_i16 resolution) {
        logicalResolution.copyFrom(resolution);
    }
    /**
     * Establece la transformación adicional solicitada por el usuario.
     *
     * @param scale escala horizontal y vertical
     * @param translation traslación en coordenadas lógicas
     */
    public void setScaleAndTranslation(Vector2_f32 scale, Vector2_i16 translation) {
        userScale.copyFrom(scale);
        userTranslation.copyFrom(translation);
    }
    /**
     * Establece el rectángulo de recorte en coordenadas lógicas.
     *
     * @param rect rectángulo de recorte
     */
    public void setClipRect(Rect4_i16 rect) {
        clipRect.copyFrom(rect);
    }

    /**
     * Calcula el área de dibujo centrada que conserva la proporción de la resolución lógica.
     *
     * @param context contexto de la ventana
     * @param logicalResolution resolución lógica que se ajustará
     */
    void computeFrameResolutionOffsetAndScale(GraphicsEngineDesktopContext context, Vector2_i16 logicalResolution) {
        var frameRect = context.getFrameRect();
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
     * Aplica al contexto gráfico la escala y la traslación configuradas.
     *
     * @param context contexto gráfico que se transformará
     */
    public void ensureScaleAndTranslation(GraphicsEngineDesktopContext context) {
        context.getGraphics().translate(userTranslation.x + frameOffset.x, userTranslation.y + frameOffset.y);
        context.getGraphics().scale(userScale.x * frameScale, userScale.y * frameScale);
    }
    /**
     * Calcula y aplica el ajuste de la resolución lógica al tamaño de la ventana.
     *
     * @param context contexto gráfico de la ventana
     */
    public void ensureLogicalResolution(GraphicsEngineDesktopContext context) {
        computeFrameResolutionOffsetAndScale(context, logicalResolution);
        ensureScaleAndTranslation(context);
    }
    /**
     * Aplica al contexto gráfico el rectángulo de recorte configurado.
     *
     * @param context contexto gráfico que se recortará
     */
    public void ensureClip(GraphicsEngineDesktopContext context) {
        context.getGraphics().setClip(
                clipRect.pivot.x,
                clipRect.pivot.y,
                clipRect.size.x,
                clipRect.size.y
        );
    }
}
