package com.nihongohomebase.engine_desktop.graphics_engine_desktop;

import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;

import org.jetbrains.annotations.Nullable;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferStrategy;

import javax.swing.JFrame;

// Graphic container for Jframe and display buffer
public class GraphicsEngineDesktopContext {
    final JFrame jFrame;
    final BufferStrategy swapchain;
    @Nullable
    Graphics2D graphics2D;

    /**
     * Crea el contexto gráfico para una ventana y su estrategia de búfer.
     *
     * @param frame ventana asociada al contexto
     * @param swapchain estrategia de intercambio de búferes
     * @param graphics contexto gráfico inicial
     */
    public GraphicsEngineDesktopContext(JFrame frame, BufferStrategy swapchain, Graphics graphics) {
        this.jFrame = frame;
        this.swapchain = swapchain;
        // FIXME: maybe ensure they are 2d?
        graphics2D = (Graphics2D)graphics;
    }

    /** @return dimensiones exteriores actuales de la ventana */
    public Vector2_i16 getFrameSize() {
        return new Vector2_i16(jFrame.getWidth(), jFrame.getHeight());
    }
    /** @return rectángulo interior disponible para dibujar */
    public Rect4_i16 getFrameRect() {
        Vector2_i16 size = getFrameSize();
        var insets = jFrame.getInsets();
        return new Rect4_i16(
                new Vector2_i16(insets.left, insets.top),
                new Vector2_i16(size.x - insets.right - insets.left, size.y - insets.bottom - insets.top)
        );
    }

    /** @return contexto 2D obtenido del búfer para el siguiente dibujo */
    public Graphics2D initGraphics() {
        assert graphics2D == null
                : "renderBegin was called when the graphics context was already initialised";
        graphics2D = (Graphics2D) swapchain.getDrawGraphics();
        return graphics2D;
    }
    /** Libera el contexto gráfico activo y lo deja sin inicializar. */
    public void disposeGraphics() {
        assert graphics2D != null
                : "renderBegin was called without a properly initialised graphics context";
        getGraphics().dispose();
        graphics2D = null;
    }
    /** @return contexto gráfico activo, o {@code null} si no está inicializado */
    public Graphics2D getGraphicsMaybeNull() {
        return graphics2D;
    }
    /** @return contexto gráfico activo */
    public Graphics2D getGraphics() {
        assert graphics2D != null;
        return getGraphicsMaybeNull();
    }
    /** @return ventana asociada al contexto */
    public JFrame getFrame() {
        return jFrame;
    }
    /** @return estrategia de intercambio de búferes */
    public BufferStrategy getSwapchain() {
        return swapchain;
    }
}
