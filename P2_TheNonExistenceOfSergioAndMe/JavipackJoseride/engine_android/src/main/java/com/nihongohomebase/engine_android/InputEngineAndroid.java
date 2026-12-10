package com.nihongohomebase.engine_android;

import android.view.View;
import android.view.MotionEvent;

import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.InputEngine;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.data.SynchronisedCircularBuffer;
import com.nihongohomebase.engine.api.touchevent.InputEventType;
import com.nihongohomebase.engine_android.graphics_engine_android.FrameScalerAndroid;


//Input manager de Android
public class InputEngineAndroid implements InputEngine, View.OnTouchListener {
    final InputEvent lastInputEvent = InputEvent.makeNone();
    final SynchronisedCircularBuffer<InputEvent> events =
            new SynchronisedCircularBuffer<>(makeEventPool(16));
    final Vector2_i16 canvasResolution = new Vector2_i16(0, 0);
    final Vector2_i16 canvasOffset = new Vector2_i16(0, 0);
    float canvasScaleRcp = 1.0f;

    /**
     * Crea un conjunto de eventos vacíos para reutilizarlos como búfer.
     * @param size número de eventos que tendrá el conjunto
     * @return conjunto inicializado con eventos vacíos
     */
    static InputEvent[] makeEventPool(long size) {
        assert size <= (long)Integer.MAX_VALUE;
        var eventPool = new InputEvent[(int) size];
        for (int i = 0; i < eventPool.length; ++i) {
            eventPool[i] = InputEvent.makeNone();
        }
        return eventPool;
    }

    /**
     * Actualiza la escala, el desplazamiento y la resolución lógica del lienzo.
     * @param canvasScaler escalador que contiene la transformación del lienzo
     */
    public void setCoordinatesScaleAndTranslation(FrameScalerAndroid canvasScaler) {
        canvasScaleRcp = 1.0f / canvasScaler.getFrameScale();
        canvasOffset.copyFrom(canvasScaler.getFrameOffset());
        canvasResolution.copyFrom(canvasScaler.getFrameResolution());
    }
    /**
     * Comprueba si la posición del evento está dentro del área del lienzo.
     * @param e evento táctil que se comprueba
     * @return {@code true} si la posición pertenece al lienzo
     */
    boolean withinCanvas(MotionEvent e) {
        int right = canvasOffset.x + canvasResolution.x;
        int bottom = canvasOffset.y + canvasResolution.y;
        return e.getX() >= canvasOffset.x && e.getY() >= canvasOffset.y && e.getX() < right && e.getY() < bottom;
    }

    //BUFFER DE INPUTS (Count, Peek, Pop)
    //num de inputs
    /**
     * Devuelve la cantidad de eventos pendientes.
     * @return número de eventos en el búfer
     */
    @Override
    public long count() {
        return events.count();
    }
    //Mirar Input actual
    /**
     * Copia el siguiente evento pendiente sin retirarlo del búfer.
     * @param out objeto donde se copia el evento
     */
    @Override
    public void peek(InputEvent out) { events.peek(out);}
    //Quitar input actual
    /**
     * Retira el siguiente evento pendiente y lo copia al objeto indicado.
     * @param out objeto donde se copia el evento
     */
    @Override
    public void pop(InputEvent out) { events.pop(out);}

    /**
     * Procesa los eventos táctiles y encola las pulsaciones dentro del lienzo.
     * @param v vista que recibió el evento
     * @param e evento táctil recibido
     * @return {@code true} si el evento fue manejado
     */
    @Override
    public boolean onTouch(View v, MotionEvent e) {
        if (withinCanvas(e)) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastInputEvent.setPointerCount((byte) e.getPointerCount());
                    lastInputEvent.getPosition().reset(
                            (short)((e.getX() - canvasOffset.x) * canvasScaleRcp),
                            (short)((e.getY() - canvasOffset.y) * canvasScaleRcp)
                    );
                    lastInputEvent.setType(InputEventType.InputEventTypeTouchDown);
                    events.push(lastInputEvent);
                    break;
                case MotionEvent.ACTION_UP:
                    lastInputEvent.setPointerCount((byte) e.getPointerCount());
                    lastInputEvent.getPosition().reset(
                            (short)((e.getX() - canvasOffset.x) * canvasScaleRcp),
                            (short)((e.getY() - canvasOffset.y) * canvasScaleRcp)
                    );
                    lastInputEvent.setType(InputEventType.InputEventTypeTouchUp);
                    events.push(lastInputEvent);
                    break;
                default:
                    break;
            }
            return true;
        } else {
            return v.performClick();
        }
    }
}
