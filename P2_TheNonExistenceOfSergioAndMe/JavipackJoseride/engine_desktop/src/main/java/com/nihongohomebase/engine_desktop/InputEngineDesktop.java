package com.nihongohomebase.engine_desktop;

import com.nihongohomebase.engine.api.InputEvent;
import com.nihongohomebase.engine.InputEngine;
import com.nihongohomebase.engine.api.Vector2_i16;
import com.nihongohomebase.engine.data.SynchronisedCircularBuffer;
import com.nihongohomebase.engine.api.touchevent.InputEventType;
import com.nihongohomebase.engine_desktop.graphics_engine_desktop.FrameScalerDesktop;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

//Input manager for desktop
public class InputEngineDesktop implements InputEngine, MouseListener {
    final InputEvent lastInputEvent = InputEvent.makeNone();
    final SynchronisedCircularBuffer<InputEvent> events =
            new SynchronisedCircularBuffer<>(makeEventPool(16));

    final Vector2_i16 frameResolution = new Vector2_i16(0, 0);
    final Vector2_i16 frameOffset = new Vector2_i16(0, 0);
    float frameScaleRcp = 1.0f;

    /**
     * Crea un conjunto de eventos de entrada inicializados como eventos vacíos.
     *
     * @param size cantidad de eventos que tendrá el conjunto
     * @return conjunto de eventos reutilizables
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
     * Actualiza la escala, el desplazamiento y la resolución usados para traducir coordenadas del ratón.
     *
     * @param frameScaler escalador del fotograma con los valores actuales
     */
    public void setCoordinatesScaleAndTranslation(FrameScalerDesktop frameScaler) {
        frameScaleRcp = 1.0f / frameScaler.GetFrameScale();
        frameOffset.copyFrom(frameScaler.getFrameOffset());
        frameResolution.copyFrom(frameScaler.getFrameResolution());
    }

    /**
     * Evalúa si las coordenadas del evento satisfacen las comprobaciones de límites del fotograma.
     *
     * @param e evento del ratón que se comprobará
     * @return {@code true} si la posición satisface las comprobaciones de límites
     */
    boolean withinFrame(MouseEvent e) {
        int right = frameOffset.x + frameResolution.x;
        int bottom = frameOffset.y + frameResolution.y;
        return e.getX() >= frameOffset.x && e.getY() < right && e.getY() >= frameOffset.y && e.getY() < bottom;
    }

    /**
     * Recibe un clic del ratón; no genera un evento de entrada.
     *
     * @param e evento de clic del ratón
     */
    @Override
    public void mouseClicked(MouseEvent e) {

    }

    /**
     * Encola un evento de pulsación si el puntero está dentro del fotograma.
     *
     * @param e evento de pulsación del ratón
     */
    @Override
    public synchronized void mousePressed(MouseEvent e) {
        if (withinFrame(e)) {
            lastInputEvent.setPointerCount((byte) 1);
            lastInputEvent.getPosition().reset(
                    (short)((e.getX() - frameOffset.x) * frameScaleRcp),
                    (short)((e.getY() - frameOffset.y) * frameScaleRcp)
            );
            lastInputEvent.setType(InputEventType.InputEventTypeTouchDown);
            events.push(lastInputEvent);
        }
    }

    /**
     * Encola un evento de liberación si el puntero está dentro del fotograma.
     *
     * @param e evento de liberación del ratón
     */
    @Override
    public synchronized void mouseReleased(MouseEvent e) {
        if (withinFrame(e)) {
            lastInputEvent.setPointerCount((byte) 1);
            lastInputEvent.getPosition().reset(
                    (short)((e.getX() - frameOffset.x) * frameScaleRcp),
                    (short)((e.getY() - frameOffset.y) * frameScaleRcp)
            );
            lastInputEvent.setType(InputEventType.InputEventTypeTouchUp);
            events.push(lastInputEvent);
        }
    }

    /**
     * Recibe el evento de entrada del puntero en la ventana; no altera el estado.
     *
     * @param e evento de entrada del ratón
     */
    @Override
    public void mouseEntered(MouseEvent e) {

    }

    /**
     * Recibe el evento de salida del puntero de la ventana; no altera el estado.
     *
     * @param e evento de salida del ratón
     */
    @Override
    public void mouseExited(MouseEvent e) {

    }

    //BUFFER DE INPUTS (Count, Peek, Pop)
    //num de inputs
    /** @return cantidad de eventos pendientes en el búfer */
    @Override
    public long count() {
        return events.count();
    }
    //Mirar Input actual
    /**
     * Copia el evento más antiguo del búfer sin retirarlo.
     *
     * @param out objeto donde se copiará el evento
     */
    @Override
    public void peek(InputEvent out) {
        events.peek(out);
    }
    //Quitar input actual
    /**
     * Retira el evento más antiguo del búfer y lo copia en el destino.
     *
     * @param out objeto donde se copiará el evento retirado
     */
    @Override
    public void pop(InputEvent out) {
        events.pop(out);
    }
}
