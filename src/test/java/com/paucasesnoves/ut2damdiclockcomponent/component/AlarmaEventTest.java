package com.paucasesnoves.ut2damdiclockcomponent.component;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves unitàries per a s'esdeveniment immutable {@link AlarmaEvent}.
 */
class AlarmaEventTest {

    @Test
    void constructorAlmacenaOrigenMensajeYHoraDisparo() {
        Object origen = new Object();
        LocalTime hora = LocalTime.of(8, 30, 15);

        AlarmaEvent event = new AlarmaEvent(origen, "Reunión diaria", hora);

        assertSame(origen, event.getSource());
        assertEquals("Reunión diaria", event.getMensaje());
        assertEquals(hora, event.getHoraDisparo());
        assertTrue(event.toString().contains("Reunión diaria"));
        assertTrue(event.toString().contains("08:30:15"));
    }

    @Test
    void constructorNormalizaMensajeNuloACadenaVacia() {
        AlarmaEvent event = new AlarmaEvent(new Object(), null, LocalTime.of(12, 0, 0));

        assertEquals("", event.getMensaje());
    }

    @Test
    void constructorRechazaOrigenOHoraNulos() {
        LocalTime hora = LocalTime.of(10, 0);

        assertThrows(IllegalArgumentException.class, () -> new AlarmaEvent(null, "Aviso", hora));
        assertThrows(NullPointerException.class, () -> new AlarmaEvent(new Object(), "Aviso", null));
    }
}
