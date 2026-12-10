package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Circle3_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawableType;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Text;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;

import org.jetbrains.annotations.NotNull;

public class Drawable {
    DrawableType type = DrawableType.None;
    public DrawingParameters drawing = null;
    Rect4_i16 rect = null;
    Circle3_i16 circle = null;
    Text text = null;
    Texture texture = null;
    Vector2_i16[] vertices = null;
    short radius = 0;

    /**
     * Crea un elemento dibujable a partir de un rectángulo y sus parámetros gráficos.
     *
     * @param rect área que ocupará el rectángulo
     * @param drawing colores y trazo del elemento
     * @return elemento dibujable de tipo rectángulo
     */
    public static Drawable fromRect(Rect4_i16 rect, DrawingParameters drawing) {
        Drawable result = new Drawable();
        result.type = DrawableType.Rect;
        result.rect = rect;
        result.drawing = drawing;
        return result;
    }
    /**
     * Crea un elemento dibujable a partir de un rectángulo con esquinas redondeadas.
     *
     * @param rect área que ocupará el rectángulo
     * @param drawing colores y trazo del elemento
     * @param radius radio de las esquinas redondeadas
     * @return elemento dibujable de tipo rectángulo redondeado
     */
    public static Drawable fromRoundRect(Rect4_i16 rect, DrawingParameters drawing, short radius) {
        Drawable result = new Drawable();
        result.type = DrawableType.Rect;
        result.rect = rect;
        result.radius = radius;
        result.drawing = drawing;
        return result;
    }
    /**
     * Crea un elemento dibujable que representa un círculo.
     *
     * @param circle geometría y posición del círculo
     * @param drawing colores y trazo del elemento
     * @return elemento dibujable de tipo círculo
     */
    public static Drawable fromCircle(Circle3_i16 circle, DrawingParameters drawing) {
        Drawable result = new Drawable();
        result.type = DrawableType.Circle;
        result.circle = circle;
        result.drawing = drawing;
        return result;
    }
    /**
     * Crea un elemento dibujable que contiene texto.
     *
     * @param text contenido, estilo y posición del texto
     * @param drawing colores y trazo del elemento
     * @return elemento dibujable de tipo texto
     */
    public static Drawable fromText(Text text, DrawingParameters drawing) {
        Drawable result = new Drawable();
        result.type = DrawableType.Text;
        result.text = text;
        result.drawing = drawing;
        return result;
    }
    /**
     * Crea un elemento dibujable que muestra una textura.
     *
     * @param texture recurso gráfico y rectángulos de origen y destino
     * @param drawing colores y trazo del elemento
     * @return elemento dibujable de tipo textura
     */
    public static Drawable fromTexture(Texture texture, DrawingParameters drawing) {
        Drawable result = new Drawable();
        result.type = DrawableType.Texture;
        result.texture = texture;
        result.drawing = drawing;
        return result;
    }
    /**
     * Crea una línea a partir de sus dos extremos.
     *
     * @param v0 primer extremo de la línea
     * @param v1 segundo extremo de la línea
     * @param drawing colores y trazo del elemento
     * @return elemento dibujable de tipo línea
     */
    public static Drawable fromLine(Vector2_i16 v0, Vector2_i16 v1, DrawingParameters drawing) {
        Drawable result = new Drawable();
        result.type = DrawableType.Line;
        result.vertices = new Vector2_i16[] { v0, v1 };
        result.drawing = drawing;
        return result;
    }
    /**
     * Crea una polilínea abierta que conecta los vértices en el orden recibido.
     *
     * @param vertices puntos que forman la polilínea
     * @param drawing colores y trazo del elemento
     * @return elemento dibujable de tipo polilínea
     */
    public static Drawable fromPolyline(@NotNull Vector2_i16[] vertices, DrawingParameters drawing) {
        Drawable result = new Drawable();
        result.type = DrawableType.Polyline;
        result.vertices = vertices;
        result.drawing = drawing;
        return result;
    }
    /**
     * Crea un polígono cuyos vértices se conectan para delimitar un área.
     *
     * @param vertices puntos que delimitan el polígono
     * @param drawing colores y trazo del elemento
     * @return elemento dibujable de tipo polígono
     */
    public static Drawable fromPolygon(@NotNull Vector2_i16[] vertices, DrawingParameters drawing) {
        Drawable result = new Drawable();
        result.type = DrawableType.Polygon;
        result.vertices = vertices;
        result.drawing = drawing;
        return result;
    }

    /** Devuelve el tipo de figura que contiene este elemento dibujable. */
    public DrawableType type() {
        return type;
    }

    /** Devuelve el círculo asociado; requiere que el tipo sea {@code Circle}. */
    public Circle3_i16 getCircle() {
        assert type() == DrawableType.Circle : "Invalid access, shape is not a .Circle, consult with 'Type()'";
        return circle;
    }
    /** Devuelve el rectángulo asociado; requiere que el tipo sea {@code Rect}. */
    public Rect4_i16 getRect() {
        assert type() == DrawableType.Rect : "Invalid access, shape is not a .Rect, consult with 'Type()'";
        return rect;
    }
    /** Devuelve el radio de las esquinas del rectángulo, si se configuró. */
    public short getRoundRectRadius() {
        assert type() == DrawableType.Rect : "Invalid access, shape is not a .Rect, consult with 'Type()'";
        return radius;
    }
    /** Devuelve el texto asociado; requiere que el tipo sea {@code Text}. */
    public Text getText() {
        assert type() == DrawableType.Text : "Invalid access, shape is not a .Text, consult with 'Type()'";
        return text;
    }
    /** Devuelve la textura asociada; requiere que el tipo sea {@code Texture}. */
    public Texture getTexture() {
        assert type == DrawableType.Texture : "Invalid access, shape is not a .Texture, consult with 'Type()'";
        return texture;
    }
    /** Devuelve los dos extremos de la línea; requiere que el tipo sea {@code Line}. */
    public @NotNull Vector2_i16[] getLineVertices() {
        assert type == DrawableType.Line : "Invalid access, shape is not a .Texture, consult with 'Type()'";
        assert vertices.length == 2 : "Invalid state. A line should only have two endpoints";
        return vertices;
    }
    /** Devuelve los vértices de la polilínea; requiere que el tipo sea {@code Polyline}. */
    public @NotNull Vector2_i16[] getPolylineVertices() {
        assert type == DrawableType.Polyline : "Invalid access, shape is not a .Texture, consult with 'Type()'";
        return vertices;
    }
    /** Devuelve los vértices del polígono; requiere que el tipo sea {@code Polygon}. */
    public @NotNull Vector2_i16[] getPolygonVertices() {
        assert type == DrawableType.Polygon : "Invalid access, shape is not a .Texture, consult with 'Type()'";
        return vertices;
    }
}
