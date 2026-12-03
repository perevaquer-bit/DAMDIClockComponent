package com.paucasesnoves.ut2damdiclockcomponent.component;

import java.time.LocalTime;
import java.util.EventObject;
import java.util.Objects;

/**
 * Esdeveniment immutable que representa es disparament d'una alarma configurada
 * dins un component {@link RelojDigital}.
 *
 * Conté es missatge associat a s'alarma i s'hora exacta en què s'ha produït
 * es disparament.
 */
public final class AlarmaEvent extends EventObject {

    private static final long serialVersionUID = 1L;

    private final String mensaje;
    private final LocalTime horaDisparo;

    /**
     * Crea una nova instància immutable de {@code AlarmaEvent}.
     *
     * @param source component origen que dispara s'esdeveniment (no pot ser {@code null}).
     * @param mensaje text de s'alarma configurada; si és {@code null}, es normalitza a cadena buida.
     * @param horaDisparo hora exacta en què s'ha disparat s'alarma (no pot ser {@code null}).
     * @throws IllegalArgumentException si {@code source} és {@code null}.
     * @throws NullPointerException si {@code horaDisparo} és {@code null}.
     */
    public AlarmaEvent(Object source, String mensaje, LocalTime horaDisparo) {
        super(source);
        this.mensaje = (mensaje != null) ? mensaje : "";
        this.horaDisparo = Objects.requireNonNull(horaDisparo, "La hora de disparo no puede ser null.");
    }

    /**
     * Torna es missatge configurat per a s'alarma.
     *
     * @return missatge de s'alarma (mai {@code null}).
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Torna s'hora exacta en què s'ha disparat s'alarma.
     *
     * @return instant horari des disparament (mai {@code null}).
     */
    public LocalTime getHoraDisparo() {
        return horaDisparo;
    }

    @Override
    public String toString() {
        return "AlarmaEvent{"
                + "source=" + getSource().getClass().getSimpleName()
                + ", horaDisparo=" + horaDisparo
                + ", mensaje='" + mensaje + '\''
                + '}';
    }
}
