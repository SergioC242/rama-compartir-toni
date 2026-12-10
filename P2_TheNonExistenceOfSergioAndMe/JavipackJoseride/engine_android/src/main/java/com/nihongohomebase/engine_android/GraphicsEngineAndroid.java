package com.nihongohomebase.engine_android;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.FontStyle;
import com.nihongohomebase.engine.GraphicsEngine;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_f32;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.engine.data.IndexPool;
import com.nihongohomebase.engine.data.SparseSet;
import com.nihongohomebase.engine_android.graphics_engine_android.FrameScalerAndroid;
import com.nihongohomebase.engine_android.graphics_engine_android.GraphicsEngineAndroidContext;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlendMode;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;

import java.io.IOException;
import java.io.InputStream;

import android.graphics.Rect;
import android.graphics.fonts.Font;
import android.view.SurfaceView;

import java.io.FileNotFoundException;

public class GraphicsEngineAndroid implements GraphicsEngine {
    Color4_u8 clearColor = Color4_u8.makeBlank();
    final GraphicsEngineAndroidContext context;

    final SparseSet<Typeface> fonts = new SparseSet<>();
    final IndexPool fontIds = new IndexPool();

    final SparseSet<Bitmap> textures = new SparseSet<>();
    final IndexPool textureIds = new IndexPool();

    final FrameScalerAndroid canvasScaler = new FrameScalerAndroid();
    final Path path = new Path();

    /**
     * Crea el motor gráfico asociado a una vista de superficie.
     * @param myView vista donde se dibujará
     */
    public GraphicsEngineAndroid(SurfaceView myView){
        context = new GraphicsEngineAndroidContext(myView);
    }
    /**
     * Limpia el lienzo con el color indicado.
     * @param clearColor color de limpieza
     */
    public void clear(Color4_u8 clearColor) {
        // context.getPaint().setBlendMode(BlendMode.CLEAR);
        context.getCanvas().drawColor(ColorAndroid.from(clearColor).toArgb());
        // context.getPaint().setBlendMode(BlendMode.SRC_ATOP);
    }
    /**
     * Devuelve el escalador usado para transformar el lienzo.
     * @return escalador del lienzo
     */
    public FrameScalerAndroid getCanvasScaler() {
        return canvasScaler;
    }

    /**
     * Establece la resolución lógica de dibujo.
     * @param resolution resolución lógica
     */
    @Override
    public void setLogicalResolution(Vector2_i16 resolution) {
        canvasScaler.setLogicalResolution(resolution);
    }
    /**
     * Establece la escala y el desplazamiento del dibujo.
     * @param scale escala en cada eje
     * @param translation desplazamiento aplicado
     */
    @Override
    public void setScaleAndTranslation(Vector2_f32 scale, Vector2_i16 translation) {
        canvasScaler.setScaleAndTranslation(scale, translation);
    }
    /**
     * Establece el rectángulo de recorte.
     * @param rect rectángulo de recorte
     */
    @Override
    public void setClip(Rect4_i16 rect) {
        canvasScaler.setClipRect(rect);
    }

    /**
     * Establece el color utilizado para limpiar cada fotograma.
     * @param color nuevo color de limpieza
     */
    @Override
    public void setClearColor(Color4_u8 color) {
        clearColor = color;
    }

    /**
     * Rellena un rectángulo con el color indicado.
     * @param color color de relleno
     * @param rect rectángulo que se dibuja
     */
    @Override
    public void fillRect(Color4_u8 color, Rect4_i16 rect){
        var paint = context.getPaint();
        paint.setColor(ColorAndroid.from(color).toArgb());
        context.getCanvas().drawRect(
                rect.pivot.x,
                rect.pivot.y,
                rect.pivot.x + rect.size.x,
                rect.pivot.y + rect.size.y,
                paint
        );
    }
    /**
     * Rellena un rectángulo con esquinas redondeadas.
     * @param color color de relleno
     * @param rect rectángulo que se dibuja
     * @param radius radio de redondeo de las esquinas
     */
    @Override
    public void fillRoundRect(final Color4_u8 color, final Rect4_i16 rect, final short radius) {
        context.getPaint().setColor(ColorAndroid.from(color).toArgb());
        context.getCanvas().drawRoundRect(
                rect.pivot.x,
                rect.pivot.y,
                rect.pivot.x + rect.size.x,
                rect.pivot.y + rect.size.y,
                radius, radius,
                context.getPaint()
        );
    }

    /**
     * Rellena un círculo con el color indicado.
     * @param color color de relleno
     * @param circle círculo que se dibuja
     */
    @Override
    public void fillCircle(Color4_u8 color, Circle3_i16 circle) {
        var paint = context.getPaint();
        paint.setColor(ColorAndroid.from(color).toArgb());
        context.getCanvas().drawCircle(
                circle.centre.x,
                circle.centre.y,
                circle.radius,
                paint
        );
    }

    /**
     * Carga una fuente desde los recursos de la aplicación.
     * @param path ruta del recurso de fuente
     * @return identificador asignado a la fuente
     */
    @Override
    public long createFont(String path) throws FileNotFoundException {
        final long id = fontIds.alloc();
        try {
            // TODO: verify exists
            final Typeface font = Typeface.createFromAsset(context.getSurface().getContext().getAssets(), path.substring(1));
            fonts.insert(font, id);
            return id;
        } catch (Exception ignore) {
            System.exit(1);
            return Long.MAX_VALUE;
        }
    }
    /**
     * Elimina una fuente y libera su identificador.
     * @param fontId identificador de la fuente
     */
    @Override
    public void destroyFont(long fontId) {
        fonts.remove(fontId);
        fontIds.free(fontId);
    }

    /**
     * Carga una textura desde los recursos de la aplicación.
     * @param path ruta del recurso de imagen
     * @return identificador asignado a la textura
     * @throws FileNotFoundException si no se puede abrir el recurso
     */
    @Override
    public long createTexture(String path) throws FileNotFoundException {
        InputStream stream;
        try {
            stream = context.getSurface().getContext().getAssets().open(path.substring(1));
        } catch (IOException exception) {
            throw new FileNotFoundException(exception.getMessage());
        }

        final long id = textureIds.alloc();
        final Bitmap font = BitmapFactory.decodeStream(stream);
        textures.insert(font, id);
        return id;
    }
    /**
     * Elimina una textura y libera su identificador.
     * @param textureId identificador de la textura
     */
    @Override
    public void destroyTexture(long textureId) {
        textures.remove(textureId);
        textureIds.free(textureId);
    }
    /**
     * Devuelve las dimensiones de una textura cargada.
     * @param textureId identificador de la textura
     * @return ancho y alto de la textura
     */
    @Override
    public Vector2_i16 getTextureSize(long textureId) {
        var texture = textures.find(textureId);
        return new Vector2_i16(texture.getWidth(), texture.getHeight());
    }


    /**
     * Dibuja texto colocando su origen visual en el punto indicado.
     * @param color color del texto
     * @param pivot punto de referencia del texto
     * @param font identificador de la fuente
     * @param text contenido que se dibuja
     * @param style estilo, tamaño y formato de la fuente
     */
    @Override
    public void fillText(Color4_u8 color, Vector2_i16 pivot, long font, String text, FontStyle style) {
        @SuppressLint("WrongConstant")
        final Typeface typeface = Typeface.create(fonts.find(font), style.Style());

        var paint = context.getPaint();
        paint.setTypeface(typeface);
        paint.setColor(ColorAndroid.from(color).toArgb());
        paint.setTextSize(style.Size());

        Rect bounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), bounds);
        float x = pivot.x - bounds.left;
        float y = pivot.y - bounds.top;
        context.getCanvas().drawText(text, x, y, paint);
    }

    /**
     * Dibuja texto centrado dentro del rectángulo indicado.
     * @param color color del texto
     * @param rect rectángulo donde se centra
     * @param font identificador de la fuente
     * @param text contenido que se dibuja
     * @param style estilo, tamaño y formato de la fuente
     */
    @Override
    public void fillTextCentred(Color4_u8 color, Rect4_i16 rect, long font, String text, FontStyle style) {
        @SuppressLint("WrongConstant")
        final Typeface typeface = Typeface.create(fonts.find(font), style.Style());

        var paint = context.getPaint();
        paint.setTypeface(typeface);
        paint.setColor(ColorAndroid.from(color).toArgb());
        paint.setTextSize(style.Size());

        Rect bounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), bounds);

        double rectCentreX = rect.pivot.x + (rect.size.x / 2.0);
        double rectCentreY = rect.pivot.y + (rect.size.y / 2.0);

        double textCentreX = bounds.left + (bounds.width() / 2.0);
        double textCentreY = bounds.top + (bounds.height() / 2.0);

        float x = (float)(rectCentreX - textCentreX);
        float y = (float)(rectCentreY - textCentreY);
        context.getCanvas().drawText(text, x, y, paint);
    }

    /**
     * Dibuja una región de una textura dentro de un rectángulo destino.
     * @param color tinte aplicado a la textura
     * @param destination rectángulo destino en el lienzo
     * @param source región de la textura que se dibuja
     * @param texture identificador de la textura
     */
    @Override
    public void fillTexture(Color4_u8 color, Rect4_i16 destination, Rect4_i16 source, long texture) {
        final Bitmap bitmap = textures.find(texture);
        final Rect sourceRect = new Rect(
            source.pivot.x, source.pivot.y,
                source.pivot.x + source.size.x, source.pivot.y + source.size.y
        );
        final Rect destinationRect = new Rect(
                destination.pivot.x, destination.pivot.y,
                destination.pivot.x + destination.size.x, destination.pivot.y + destination.size.y
        );

        var colorFilter = new PorterDuffColorFilter(ColorAndroid.from(color).toArgb(), PorterDuff.Mode.MULTIPLY);
        context.getPaint().setColorFilter(colorFilter);
        context.getCanvas().drawBitmap(bitmap, sourceRect, destinationRect, context.getPaint());
        context.getPaint().setColorFilter(null);
    }

    /**
     * Rellena un polígono definido por sus vértices.
     * @param color color de relleno
     * @param vertices vértices del polígono, en orden
     */
    @Override
    public void fillPolygon(Color4_u8 color, Vector2_i16[] vertices) {
        if (vertices.length == 0) {
            return;
        }
        path.rewind();
        path.moveTo(vertices[0].x, vertices[0].y);
        for (int i = 1; i < vertices.length; ++i) {
            path.lineTo(vertices[i].x, vertices[i].y);
        }
        path.close();

        context.getPaint().setColor(ColorAndroid.from(color).toArgb());
        context.getCanvas().drawPath(path, context.getPaint());
    }
    /**
     * Dibuja un segmento entre dos puntos.
     * @param color color del trazo
     * @param p0 punto inicial
     * @param p1 punto final
     * @param stroke grosor del trazo
     */
    @Override
    public void drawLine(Color4_u8 color, Vector2_i16 p0, Vector2_i16 p1, byte stroke) {
        context.getPaint().setStrokeWidth(stroke);
        context.getPaint().setColor(ColorAndroid.from(color).toArgb());
        context.getCanvas().drawLine(p0.x, p0.y, p1.x, p1.y, context.getPaint());
    }
    /**
     * Dibuja una línea abierta que conecta los vértices en orden.
     * @param color color del trazo
     * @param vertices puntos que componen la línea
     * @param stroke grosor del trazo
     */
    @Override
    public void drawPolyLine(Color4_u8 color, Vector2_i16[] vertices, byte stroke) {
        if (vertices.length == 0) {
            return;
        }
        path.reset();
        path.moveTo(vertices[0].x, vertices[0].y);
        for (int i = 1; i < vertices.length; ++i) {
            path.lineTo(vertices[i].x, vertices[i].y);
        }

        context.getPaint().setStyle(Paint.Style.STROKE);
        context.getPaint().setStrokeWidth(stroke);
        context.getPaint().setColor(ColorAndroid.from(color).toArgb());
        context.getCanvas().drawPath(path, context.getPaint());

        context.getPaint().setStyle(Paint.Style.FILL);
    }

    /**
     * Inicia un fotograma bloqueando el lienzo, limpiándolo y configurando su transformación.
     * @param time información temporal del fotograma (no se consulta aquí)
     */
    public void renderBegin(TimeInfo time) {
        context.borrowCanvas();
        clear(clearColor);

        canvasScaler.ensureLogicalResolution(context);
        canvasScaler.ensureClip(context);
    }
    /**
     * Finaliza el fotograma y libera el lienzo.
     * @param time información temporal del fotograma (no se consulta aquí)
     * @return siempre {@code false}; no solicita un nuevo renderizado
     */
    public boolean renderEnd(TimeInfo time) {
        context.releaseCanvas();
        return false;
    }
    /**
     * Devuelve el tamaño de texto configurado actualmente en el objeto de pintura.
     * @param id identificador recibido, que esta implementación no consulta
     * @return tamaño de texto actual
     */
    public long getFontSize(long id){
        return (long) context.getPaint().getTextSize();
    }
}
