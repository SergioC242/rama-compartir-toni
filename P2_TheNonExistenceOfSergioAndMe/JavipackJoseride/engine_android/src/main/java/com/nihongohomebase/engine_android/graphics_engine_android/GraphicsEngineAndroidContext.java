package com.nihongohomebase.engine_android.graphics_engine_android;

import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.Paint;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.ViewGroup;
import android.view.WindowInsets;

import androidx.core.view.WindowInsetsCompat;

import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;

import org.jetbrains.annotations.Nullable;


// Graphic container for Canvas and display buffer
public class GraphicsEngineAndroidContext {
    final SurfaceView surface;
    final SurfaceHolder holder;
    @Nullable
    Canvas canvas = null;
    final Paint paint;

    /**
     * Crea el contexto gráfico para una vista de superficie.
     * @param surface vista que proporciona la superficie de dibujo
     */
    public GraphicsEngineAndroidContext(SurfaceView surface) {
        this.surface = surface;
        this.holder = this.surface.getHolder();
        this.paint = new Paint();
    }

    /**
     * Devuelve la vista de superficie asociada.
     * @return vista de superficie
     */
    public SurfaceView getSurface() {
        return surface;
    }
    /**
     * Devuelve el administrador de la superficie de dibujo.
     * @return administrador de la superficie
     */
    public  SurfaceHolder getSurfaceHolder() {
        return holder;
    }
    /**
     * Devuelve el lienzo prestado, o {@code null} si no hay uno activo.
     * @return lienzo activo, o {@code null}
     */
    public Canvas getCanvasMaybeNull() {
        return canvas;
    }
    /**
     * Devuelve el lienzo activo; requiere que se haya prestado previamente.
     * @return lienzo activo
     */
    public Canvas getCanvas() {
        assert canvas != null;
        return getCanvasMaybeNull();
    }
    /**
     * Devuelve el objeto de pintura reutilizado por las operaciones gráficas.
     * @return objeto de pintura
     */
    public Paint getPaint() {
        return paint;
    }

    /**
     * Devuelve el tamaño actual de la vista.
     * @return ancho y alto actuales
     */
    public Vector2_i16 getSurfaceSize() {
        return new Vector2_i16(surface.getWidth(), surface.getHeight());
    }
    /**
     * Devuelve el rectángulo visible de la vista, descontando las barras del sistema.
     * @return rectángulo visible
     */
    public Rect4_i16 getSurfaceRect() {
        var insets = surface.getRootWindowInsets().getInsets(WindowInsets.Type.systemBars());
        Vector2_i16 size = getSurfaceSize();
        return new Rect4_i16(
                new Vector2_i16(insets.left, insets.top),
                new Vector2_i16(size.x - insets.right - insets.left, size.y - insets.bottom - insets.top)
        );
    }

    /** Espera brevemente para permitir que la superficie esté disponible. */
    void waitForSurface() {
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            assert false : "Interrupted while waiting for the Android surface";
            System.exit(1);
        }
    }
    /**
     * Bloquea la superficie y presta su lienzo, esperando hasta que esté disponible.
     * @return lienzo bloqueado para dibujar
     */
    public Canvas borrowCanvas() {
        assert canvas == null : "Canvas already borrowed";

        while (true) {
            if (!this.holder.getSurface().isValid()) {
                waitForSurface();
                continue;
            }

            Canvas lockedCanvas = holder.lockCanvas();
            if (lockedCanvas != null) {
                this.canvas = lockedCanvas;
                return lockedCanvas;
            }
            waitForSurface();
        }
    }
    /** Publica los cambios del lienzo activo y lo devuelve a la superficie. */
    public void releaseCanvas() {
        assert canvas != null : "Canvas not previously borrowed";
        holder.unlockCanvasAndPost(canvas);
        canvas = null;
    }
}
