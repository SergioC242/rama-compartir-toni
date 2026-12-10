package com.nihongohomebase.game_javipackjoseride.game_scene;

import com.nihongohomebase.engine.Engine;
import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.TimeInfo;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.api.shape.Rect4_i16;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.DrawingParameters;
import com.nihongohomebase.game_javipackjoseride.game_scene.drawable.Texture;

import java.util.Arrays;
import java.util.List;

public class Parallax {
    public static class Layer {
        Texture activeTexture;
        Texture nextTexture;
        final Vector2_i16 cycleDisplacement = Vector2_i16.makeZero();
        final Vector2_i16 activeOrigin = Vector2_i16.makeZero();
        double cycleTimestamp;
        double cycleSecondsDuration;

        /** Inicializa la pareja de texturas y el movimiento cíclico de esta capa. */
        Layer(
            Texture activeTexture,
            Texture nextTexture,
            Vector2_i16 cycleDisplacement,
            Vector2_i16 activeOrigin,
            double cycleTimestamp,
            double cycleSecondsDuration
        ) {
            this.activeTexture = activeTexture;
            this.nextTexture = nextTexture;
            this.cycleDisplacement.copyFrom(cycleDisplacement);
            this.activeOrigin.copyFrom(activeOrigin);
            this.cycleTimestamp = cycleTimestamp;
            this.cycleSecondsDuration = cycleSecondsDuration;
        }

        /** Desplaza las texturas según el tiempo manteniéndolas separadas por un ciclo. */
        void update(TimeInfo time) {
            double now = time.secondsSinceStartF64();
            double elapsed = (now - cycleTimestamp);
            double phase = elapsed % cycleSecondsDuration;
            if (phase < 0.0) {
                phase += cycleSecondsDuration;
            }
            double phaseNormalised = phase / cycleSecondsDuration;
            short displacementX = (short)(phaseNormalised * cycleDisplacement.x);
            short displacementY = (short)(phaseNormalised * cycleDisplacement.y);

            activeTexture.destination.pivot.x = (short)(activeOrigin.x + displacementX);
            activeTexture.destination.pivot.y = (short)(activeOrigin.y + displacementY);
            nextTexture.destination.pivot.x = (short)(activeTexture.destination.pivot.x - cycleDisplacement.x);
            nextTexture.destination.pivot.y = (short)(activeTexture.destination.pivot.y - cycleDisplacement.y);
        }
    }

    final Layer[] layers;
    final Drawable[] textures;

    /**
     * Crea dos texturas por capa para desplazarlas en bucle a distintas velocidades.
     *
     * @param engine motor que proporciona las texturas y sus dimensiones
     * @param textureIds identificadores de las texturas de cada capa
     * @param displacement desplazamiento total de cada ciclo
     * @param origin posición inicial de las capas
     * @param textureSize tamaño de destino de las texturas en pantalla
     * @param timestamp instante de inicio del ciclo
     * @param baseCycleDuration duración inicial del ciclo de desplazamiento
     * @param layerFactor factor que ajusta la duración de cada capa sucesiva
     */
    public Parallax(
            Engine engine,
            long[] textureIds,
            Vector2_i16 displacement,
            Vector2_i16 origin,
            Vector2_i16 textureSize,
            double timestamp,
            double baseCycleDuration,
            double layerFactor
    ) {
        layers = new Layer[textureIds.length];
        textures = new Drawable[textureIds.length * 2];

        double cycleDuration = baseCycleDuration;
        var graphics = engine.getGraphicsEngine();
        for (int i = 0; i < textures.length; i += 2) {
            int j = i / 2;
            var size = graphics.getTextureSize(textureIds[j]);
            Drawable active = Drawable.fromTexture(new Texture(textureIds[j], new Rect4_i16(Vector2_i16.makeZero(), textureSize), new Rect4_i16(
                    Vector2_i16.makeZero(), size
            )), DrawingParameters.withFill(Color4_u8.makeWhite()));
            Drawable next = Drawable.fromTexture(new Texture(textureIds[j], new Rect4_i16(Vector2_i16.makeZero(), textureSize), new Rect4_i16(
                    Vector2_i16.makeZero(), size
            )), DrawingParameters.withFill(Color4_u8.makeWhite()));

            textures[i] = active;
            textures[i + 1] = next;
            layers[j] = new Layer(
                    active.texture,
                    next.texture,
                    displacement,
                    origin,
                    timestamp,
                    cycleDuration
            );

            cycleDuration *= layerFactor;
        }
    }

    /** Actualiza el desplazamiento temporal de todas las capas del fondo. */
    void update(TimeInfo time) {
        for (Layer layer : layers) {
            layer.update(time);
        }
    }

    /**
     * Añade a la lista de dibujo las texturas de todas las capas.
     *
     * @param list lista a la que se añaden las texturas
     * @param <T> tipo de lista que contiene elementos dibujables
     */
    public <T extends List<Drawable>> void appendToDrawList(T list) {
        list.addAll(Arrays.asList(textures));
    }
}
