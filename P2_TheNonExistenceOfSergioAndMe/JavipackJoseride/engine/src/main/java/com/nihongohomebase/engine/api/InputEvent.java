package com.nihongohomebase.engine.api;

import com.nihongohomebase.engine.data.CopyAssignable;
import com.nihongohomebase.engine.api.touchevent.InputEventType;
public class InputEvent implements CopyAssignable<InputEvent> {
    byte pointerCount = 0;
    final Vector2_i16 position = Vector2_i16.makeZero();
    InputEventType type = InputEventType.InputEventTypeNone;
    // InputEvent() { }
    /**
     * Crea un evento con el número de punteros, posición y tipo indicados.
     *
     * @param pointerCount número de punteros asociados al evento
     * @param position posición del evento
     * @param type tipo de evento de entrada
     */
    public InputEvent(byte pointerCount, Vector2_i16 position, InputEventType type) {
        reset(pointerCount, position, type);
    }
    /** Crea un evento vacío con tipo {@code InputEventTypeNone}. */
    public static InputEvent makeNone() {
        return new InputEvent((byte)0, Vector2_i16.makeZero(), InputEventType.InputEventTypeNone);
    }

    /** Devuelve el número de punteros asociados al evento. */
    public byte getPointerCount() { return pointerCount; }
    /**
     * Establece el número de punteros asociados al evento.
     *
     * @param count nuevo número de punteros
     */
    public void setPointerCount(byte count) { pointerCount = count; }
    /** Devuelve la posición asociada al evento. */
    public Vector2_i16 getPosition() { return position; }
    /** Devuelve el tipo del evento. */
    public InputEventType getType() { return type; }
    /**
     * Establece el tipo del evento.
     *
     * @param type nuevo tipo de evento
     */
    public void setType(InputEventType type) { this.type = type; }

    /**
     * Reemplaza el contenido del evento.
     *
     * @param fingerCount número de punteros asociados al evento
     * @param position nueva posición del evento
     * @param type nuevo tipo de evento
     */
    public void reset(byte fingerCount, Vector2_i16 position, InputEventType type) {
        this.pointerCount = fingerCount;
        this.position.copyFrom(position);
        this.type = type;
    }

    /**
     * Copia en este objeto el contenido de otro evento.
     *
     * @param other evento cuyas propiedades se copian
     */
    @Override
    public void copyFrom(InputEvent other) {
        reset(other.pointerCount, other.position, other.type);
    }
}
