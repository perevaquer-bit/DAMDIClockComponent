package com.paucasesnoves.ut2damdiclockcomponent.component;

import java.util.EventListener;

/**
 * Interfície d'escolta per rebre notificacions quan es dispara s'alarma
 * d'un component {@link RelojDigital}.
 */
@FunctionalInterface
public interface AlarmaListener extends EventListener {

    /**
     * S'invoca quan s'hora actual des rellotge coincideix amb s'hora i es
     * minut configurats per a una alarma activa.
     *
     * @param event dades de s'esdeveniment d'alarma disparat.
     */
    void onAlarmaActivada(AlarmaEvent event);
}
