package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.GraphicsEngine;

import java.util.Collection;

public class GraphicsStrategy {
    /**
     * Dibuja una figura usando su tipo y los colores y trazos configurados.
     *
     * @param graphics motor gráfico que dibuja el elemento
     * @param drawable elemento que se va a dibujar
     */
    public static void render(GraphicsEngine graphics, Drawable drawable) {
        switch (drawable.type()) {
            case None:
                break;
            case Circle: {
                if (drawable.drawing.hasFillColorNontransparent()) {
                    graphics.fillCircle(drawable.drawing.fillColor, drawable.getCircle());
                }
                break;
            }
            case Rect: {
                short radius = drawable.getRoundRectRadius();
                if (drawable.drawing.hasFillColorNontransparent()) {
                    if (radius > 0) {
                        graphics.fillRoundRect(drawable.drawing.fillColor, drawable.getRect(), radius);
                    } else {
                        graphics.fillRect(drawable.drawing.fillColor, drawable.getRect());
                    }
                }
                break;
            }
            case Text: {
                final var text = drawable.getText();
                if (drawable.drawing.hasFillColorNontransparent()) {
                    if (text.drawsCentred()) {
                        graphics.fillTextCentred(drawable.drawing.fillColor, text.getDrawingRect(), text.fontId, text.text, text.style);
                    } else {
                        graphics.fillText(drawable.drawing.fillColor, text.getPivot(), text.fontId, text.text, text.style);
                    }
                }
                break;
            }
            case Texture: {
                final var texture = drawable.getTexture();
                if (drawable.drawing.hasFillColorNontransparent()) {
                    graphics.fillTexture(drawable.drawing.fillColor, texture.destination, texture.source, texture.texture);
                }
                break;
            }
            case Line: {
                final var v0 = drawable.getLineVertices()[0];
                final var v1 = drawable.getLineVertices()[1];
                if (drawable.drawing.hasBorderColorNontransparent()) {
                    graphics.drawLine(drawable.drawing.borderColor, v0, v1, drawable.drawing.stroke);
                }
                break;
            }
            case Polyline: {
                final var vertices = drawable.getPolylineVertices();
                if (drawable.drawing.hasBorderColorNontransparent()) {
                    graphics.drawPolyLine(drawable.drawing.borderColor, vertices, drawable.drawing.stroke);
                }
                break;
            }
            case Polygon: {
                final var vertices = drawable.getPolygonVertices();
                if (drawable.drawing.hasFillColorNontransparent()) {
                    graphics.fillPolygon(drawable.drawing.fillColor, vertices);
                }
                break;
            }
        }
    }
    /**
     * Recorre los elementos de la escena y dibuja cada uno en orden.
     *
     * @param graphics motor gráfico que dibuja la escena
     * @param drawables elementos que se dibujan en orden
     * @param <C> tipo iterable que contiene los elementos dibujables
     */
    public static <C extends Iterable<Drawable>> void renderScene(GraphicsEngine graphics, C drawables) {
        // TODO: query all drawable objects of the scene and draw them
        for (Drawable drawable : drawables) {
            render(graphics, drawable);
        }
    }
}
