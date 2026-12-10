package com.nihongohomebase.engine_desktop;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.GraphicsEngine;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.Vector2_f32;
import com.nihongohomebase.engine.data.IndexPool;
import com.nihongohomebase.engine.data.SparseSet;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.engine_desktop.graphics_engine_desktop.FrameScalerDesktop;
import com.nihongohomebase.engine_desktop.graphics_engine_desktop.GraphicsEngineDesktopContext;
import com.nihongohomebase.engine_desktop.graphics_engine_desktop.TextureRendererDesktop;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.Stroke;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.Rectangle2D;
import java.io.FileNotFoundException;
import java.io.InputStream;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

//Draw class for desktop
public class GraphicsEngineDesktop implements GraphicsEngine {
    GraphicsEngineDesktopContext context;
    final SparseSet<Font> fonts = new SparseSet<>();
    final IndexPool fontIds = new IndexPool();

    final SparseSet<Image> textures = new SparseSet<>();
    final IndexPool textureIds = new IndexPool();

    Color4_u8 clearColor;
    final FrameScalerDesktop frameScaler = new FrameScalerDesktop();

    // TODO: create more wrappers like this to optimise `new`s
    final TextureRendererDesktop textureRenderer = new TextureRendererDesktop();
    static final int POLYGON_MAX_VERTICES = 64;
    final Polygon polygon = new Polygon(new int[POLYGON_MAX_VERTICES], new int[POLYGON_MAX_VERTICES], POLYGON_MAX_VERTICES);
    final SparseSet<BasicStroke> strokes = new SparseSet<>(Byte.MAX_VALUE + 1);

    /**
     * Crea el subsistema gráfico y obtiene la estrategia de búfer de la ventana.
     *
     * @param frame ventana donde se dibujará
     */
    public GraphicsEngineDesktop(JFrame frame) {
        var swapchain = frame.getBufferStrategy();
        assert swapchain != null : "Error failed to create a non-null swapchain in HomePainterDesktopContext(JFrame frame)";
        var graphics = swapchain.getDrawGraphics();
        context = new GraphicsEngineDesktopContext(frame, swapchain, graphics);
    }


    /**
     * Limpia el área de la ventana con el color indicado.
     *
     * @param color color de limpieza
     */
    public void clear(Color4_u8 color) {
        var size = context.getFrameSize();
        context.getFrame().setBackground(ColorDesktop.from(color));
        context.getGraphics().clearRect(0, 0, size.x, size.y);
    }
    /** @return escalador de fotogramas usado por este subsistema */
    public FrameScalerDesktop getFrameScaler() {
        return frameScaler;
    }

    /**
     * Establece la resolución lógica de dibujo.
     *
     * @param resolution resolución lógica
     */
    @Override
    public void setLogicalResolution(Vector2_i16 resolution) {
        frameScaler.setLogicalResolution(resolution);
    }
    /**
     * Establece la escala y la traslación de usuario.
     *
     * @param scale escala horizontal y vertical
     * @param translation traslación en coordenadas lógicas
     */
    @Override
    public void setScaleAndTranslation(Vector2_f32 scale, Vector2_i16 translation) {
        frameScaler.setScaleAndTranslation(scale, translation);
    }
    /**
     * Establece el rectángulo de recorte.
     *
     * @param rect rectángulo de recorte en coordenadas lógicas
     */
    @Override
    public void setClip(Rect4_i16 rect) {
        frameScaler.setClipRect(rect);
    }
    /**
     * Establece el color utilizado al limpiar cada fotograma.
     *
     * @param color color de limpieza
     */
    @Override
    public void setClearColor(Color4_u8 color) {
        clearColor = color;
    }

    /**
     * Rellena un rectángulo con el color indicado.
     *
     * @param color color de relleno
     * @param rect rectángulo que se dibujará
     */
    @Override
    public void fillRect(Color4_u8 color, Rect4_i16 rect) {
        context.getGraphics().setColor(ColorDesktop.from(color));
        context.getGraphics().fillRect(rect.pivot.x, rect.pivot.y, rect.size.x, rect.size.y);
    }
    /**
     * Rellena un rectángulo con esquinas redondeadas.
     *
     * @param color color de relleno
     * @param rect rectángulo que se dibujará
     * @param radius anchura y altura del arco de las esquinas
     */
    @Override
    public void fillRoundRect(final Color4_u8 color, final Rect4_i16 rect, final short radius) {
        context.getGraphics().setColor(ColorDesktop.from(color));
        context.getGraphics().fillRoundRect(rect.pivot.x, rect.pivot.y, rect.size.x, rect.size.y, radius, radius);
    }
    /**
     * Carga una fuente TrueType desde un recurso del classpath.
     *
     * @param path ruta del recurso de fuente
     * @return identificador asignado a la fuente
     * @throws FileNotFoundException si no existe el recurso indicado
     */
    @Override
    public long createFont(final String path) throws FileNotFoundException {
        // final InputStream stream = new FileInputStream(path);
        final InputStream stream = EngineDesktop.class.getResourceAsStream(path);
        if (stream == null) {
            throw new FileNotFoundException();
        }

        final long id = fontIds.alloc();
        try {
            final Font font = Font.createFont(Font.TRUETYPE_FONT, stream);
            fonts.insert(font, id);
            return id;
        } catch (Exception ignore) {
            System.exit(1);
            return Long.MAX_VALUE;
        }
    }
    /**
     * Elimina la fuente registrada y libera su identificador.
     *
     * @param fontId identificador de la fuente que se eliminará
     */
    @Override
    public void destroyFont(long fontId) {
        fonts.remove(fontId);
        fontIds.free(fontId);
    }

    /**
     * Carga una textura desde un recurso del classpath.
     *
     * @param path ruta del recurso de imagen
     * @return identificador asignado a la textura
     * @throws FileNotFoundException si no existe el recurso indicado
     */
    @Override
    public long createTexture(String path) throws FileNotFoundException {
        // final InputStream stream = new FileInputStream(path);
        final InputStream stream = EngineDesktop.class.getResourceAsStream(path);
        if (stream == null) {
            throw new FileNotFoundException();
        }

        final long id = textureIds.alloc();
        try {
            final Image image = ImageIO.read(stream);
            textures.insert(image, id);
            return id;
        } catch (Exception ignore) {
            System.exit(1);
            return Long.MAX_VALUE;
        }
    }
    /**
     * Elimina la textura registrada y libera su identificador.
     *
     * @param textureId identificador de la textura que se eliminará
     */
    @Override
    public void destroyTexture(long textureId) {
        textures.remove(textureId);
        textureIds.free(textureId);
    }
    /**
     * Obtiene el tamaño de una textura cargada.
     *
     * @param textureId identificador de la textura
     * @return tamaño de la textura en píxeles
     */
    @Override
    public Vector2_i16 getTextureSize(long textureId) {
        var texture = textures.find(textureId);
        return new Vector2_i16(texture.getWidth(null), texture.getHeight(null));
    }

    /**
     * Dibuja texto tomando el punto indicado como referencia de su contorno.
     *
     * @param color color del texto
     * @param pivot punto de referencia del texto
     * @param font identificador de la fuente
     * @param text texto que se dibujará
     * @param style estilo y tamaño de la fuente
     */
    @Override
    public void fillText(
            final Color4_u8 color,
            final Vector2_i16 pivot,
            final long font,
            final String text,
            final FontStyle style
    ) {
        @SuppressWarnings("MagicConstant")
        final Font derived = fonts.find(font).deriveFont(style.Style(), style.Size());
        context.getGraphics().setFont(derived);
        context.getGraphics().setColor(ColorDesktop.from(color));

        FontRenderContext frc = context.getGraphics().getFontRenderContext();
        TextLayout layout = new TextLayout(text, derived, frc);

        Rectangle2D bounds = layout.getBounds();
        float x = pivot.x - (float) bounds.getX();
        float y = pivot.y - (float) bounds.getY();
        context.getGraphics().drawString(text, x, y);
    }
    /**
     * Dibuja texto centrado en el rectángulo indicado.
     *
     * @param color color del texto
     * @param rect rectángulo en cuyo centro se dibujará
     * @param font identificador de la fuente
     * @param text texto que se dibujará
     * @param style estilo y tamaño de la fuente
     */
    @Override
    public void fillTextCentred(
            final Color4_u8 color,
            final Rect4_i16 rect,
            final long font,
            final String text,
            final FontStyle style
    ) {
        @SuppressWarnings("MagicConstant")
        final Font derived = fonts.find(font).deriveFont(style.Style(), style.Size());
        context.getGraphics().setFont(derived);
        context.getGraphics().setColor(ColorDesktop.from(color));

        FontRenderContext frc = context.getGraphics().getFontRenderContext();
        TextLayout layout = new TextLayout(text, derived, frc);
        Rectangle2D textBounds = layout.getBounds();

        double rectCenterX = rect.pivot.x + (rect.size.x / 2.0);
        double rectCenterY = rect.pivot.y + (rect.size.y / 2.0);

        double textCenterX = textBounds.getX() + (textBounds.getWidth() / 2.0);
        double textCenterY = textBounds.getY() + (textBounds.getHeight() / 2.0);

        float drawX = (float) (rectCenterX - textCenterX);
        float drawY = (float) (rectCenterY - textCenterY);
        context.getGraphics().drawString(text, drawX, drawY);
    }
    /**
     * Dibuja una región de una textura tintada en el destino indicado.
     *
     * @param color color aplicado a la textura
     * @param destination rectángulo de destino
     * @param source región de origen de la textura
     * @param texture identificador de la textura
     */
    @Override
    public void fillTexture(Color4_u8 color, Rect4_i16 destination, Rect4_i16 source, long texture) {
        final Image image = textures.find(texture);
        textureRenderer.fillTexture(context, color, image, destination, source);
    }

    /**
     * Rellena un polígono cuyos vértices se indican en orden.
     *
     * @param color color del polígono
     * @param vertices vértices del polígono
     */
    @Override
    public void fillPolygon(Color4_u8 color, Vector2_i16[] vertices) {
        if (vertices.length > POLYGON_MAX_VERTICES) {
            assert false : "error: vertices.length should be less than POLYGON_MAX_VERTICES";
            System.exit(1);
        }

        for (int i = 0; i < vertices.length; ++i) {
            polygon.xpoints[i] = vertices[i].x;
            polygon.ypoints[i] = vertices[i].y;
        }
        polygon.npoints = vertices.length;
        polygon.invalidate();

        context.getGraphics().setColor(ColorDesktop.from(color));
        context.getGraphics().fillPolygon(polygon);
    }

    /**
     * Dibuja un segmento con el grosor especificado.
     *
     * @param color color de la línea
     * @param p0 primer extremo
     * @param p1 segundo extremo
     * @param stroke grosor de trazo
     */
    @Override
    public void drawLine(Color4_u8 color, Vector2_i16 p0, Vector2_i16 p1, byte stroke) {
        BasicStroke lineStroke = strokes.findOk(stroke);
        if (lineStroke == null) {
            lineStroke = new BasicStroke(stroke);
            strokes.insert(lineStroke, stroke);
        }

        context.getGraphics().setStroke(lineStroke);
        context.getGraphics().setColor(ColorDesktop.from(color));
        context.getGraphics().drawLine(p0.x, p0.y, p1.x, p1.y);
    }
    /**
     * Dibuja una polilínea que conecta los vértices en orden.
     *
     * @param color color de la línea
     * @param vertices vértices de la polilínea
     * @param stroke grosor de trazo
     */
    @Override
    public void drawPolyLine(Color4_u8 color, Vector2_i16[] vertices, byte stroke) {
        if (vertices.length > POLYGON_MAX_VERTICES) {
            assert false : "error: vertices.length should be less than POLYGON_MAX_VERTICES";
            System.exit(1);
        }

        for (int i = 0; i < vertices.length; ++i) {
            polygon.xpoints[i] = vertices[i].x;
            polygon.ypoints[i] = vertices[i].y;
        }
        polygon.npoints = vertices.length;


        BasicStroke lineStroke = strokes.findOk(stroke);
        if (lineStroke == null) {
            lineStroke = new BasicStroke(stroke);
            strokes.insert(lineStroke, stroke);
        }
        context.getGraphics().setStroke(lineStroke);
        context.getGraphics().setColor(ColorDesktop.from(color));
        context.getGraphics().drawPolyline(polygon.xpoints, polygon.ypoints, polygon.npoints);
    }

    /**
     * Rellena el óvalo delimitador del círculo indicado.
     *
     * @param color color del círculo
     * @param circle centro y radio del círculo
     */
    @Override
    public void fillCircle(Color4_u8 color, Circle3_i16 circle) {
        context.getGraphics().setColor(ColorDesktop.from(color));
        // BUG: a circle with radius 1.0 should cover all of a dimension of the screen but falls short
        context.getGraphics().fillOval(
                circle.centre.x - circle.radius,
                circle.centre.y - circle.radius,
                circle.radius * 2,
                circle.radius * 2
        );
    }


    /**
     * Prepara el contexto gráfico y aplica resolución lógica y recorte para el fotograma.
     *
     * @param time información temporal recibida, no utilizada por este método
     */
    public void renderBegin(TimeInfo time) {
        context.initGraphics();
        clear(clearColor);

        frameScaler.ensureLogicalResolution(context);
        frameScaler.ensureClip(context);
    }

    /**
     * Libera el contexto y presenta el búfer cuando su contenido está disponible.
     *
     * @param time información temporal recibida, no utilizada por este método
     * @return {@code true} si el búfer perdió contenido y debe repetirse el renderizado
     */
    public boolean renderEnd(TimeInfo time) {
        context.disposeGraphics();

        if (context.getSwapchain().contentsRestored()) {
            return false;
        }
        context.getSwapchain().show();
        return context.getSwapchain().contentsLost();
    }
}
