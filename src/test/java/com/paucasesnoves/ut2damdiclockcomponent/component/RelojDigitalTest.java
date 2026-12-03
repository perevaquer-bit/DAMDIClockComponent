package com.paucasesnoves.ut2damdiclockcomponent.component;

import java.awt.GraphicsEnvironment;
import java.beans.BeanInfo;
import java.beans.Beans;
import java.beans.EventSetDescriptor;
import java.beans.Introspector;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves unitàries completes per as JavaBean {@link RelojDigital}.
 */
class RelojDigitalTest {

    private static final ZoneId ZONA_PRUEBA = ZoneId.of("Europe/Madrid");

    private static Clock relojFijo(int hora, int minuto, int segundo) {
        Instant instante = LocalDate.of(2026, 12, 3)
                .atTime(hora, minuto, segundo)
                .atZone(ZONA_PRUEBA)
                .toInstant();
        return Clock.fixed(instante, ZONA_PRUEBA);
    }

    // -------------------------------------------------------------------------
    // Especificació JavaBeans, introspecció i serialització
    // -------------------------------------------------------------------------

    @Test
    void constructorSinArgumentosInicializaValoresPorDefectoYMuestraHoraInmediatamente() {
        RelojDigital reloj = new RelojDigital();

        assertTrue(reloj.isFormato24Horas());
        assertFalse(reloj.isAlarmaActiva());
        assertEquals(0, reloj.getHoraAlarma());
        assertEquals(0, reloj.getMinutoAlarma());
        assertEquals(RelojDigital.DEFAULT_MENSAJE_ALARMA, reloj.getMensajeAlarma());
        assertNotNull(reloj.getText());
        assertTrue(reloj.getText().matches("\\d{2}:\\d{2}:\\d{2}"),
                "El texto inicial debe mostrar una hora válida en 24h, pero fue: " + reloj.getText());
        assertFalse(reloj.isTimerRunning(), "El temporizador no debe arrancar hasta addNotify() o iniciar().");
    }

    @Test
    void introspeccionJavaBeansExponeTodasLasPropiedadesYEventoPersonalizado() throws Exception {
        BeanInfo beanInfo = Introspector.getBeanInfo(RelojDigital.class);

        Set<String> nombresPropiedades = Arrays.stream(beanInfo.getPropertyDescriptors())
                .filter(pd -> pd.getReadMethod() != null && pd.getWriteMethod() != null)
                .map(PropertyDescriptor::getName)
                .collect(Collectors.toSet());

        assertTrue(nombresPropiedades.contains("formato24Horas"));
        assertTrue(nombresPropiedades.contains("alarmaActiva"));
        assertTrue(nombresPropiedades.contains("horaAlarma"));
        assertTrue(nombresPropiedades.contains("minutoAlarma"));
        assertTrue(nombresPropiedades.contains("mensajeAlarma"));

        Set<String> eventos = Arrays.stream(beanInfo.getEventSetDescriptors())
                .map(EventSetDescriptor::getName)
                .collect(Collectors.toSet());

        assertTrue(eventos.contains("alarma"),
                "La introspección debe detectar el evento personalizado 'alarma'.");
    }

    @Test
    void componenteEsCompletamenteSerializableConservandoPropiedades() throws Exception {
        RelojDigital original = new RelojDigital();
        original.setFormato24Horas(false);
        original.setAlarmaActiva(true);
        original.setHoraAlarma(19);
        original.setMinutoAlarma(45);
        original.setMensajeAlarma("Prueba serialización");
        // Listener lambda (no Serializable): no ha de rompre sa serialització des JavaBean
        original.addAlarmaListener(e -> { });

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }

        RelojDigital restaurado;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            restaurado = (RelojDigital) ois.readObject();
        }

        assertFalse(restaurado.isFormato24Horas());
        assertTrue(restaurado.isAlarmaActiva());
        assertEquals(19, restaurado.getHoraAlarma());
        assertEquals(45, restaurado.getMinutoAlarma());
        assertEquals("Prueba serialización", restaurado.getMensajeAlarma());
        assertNotNull(restaurado.getText());
        assertFalse(restaurado.getText().isBlank());
    }

    // -------------------------------------------------------------------------
    // Validació de rangs i propietats lligades (PropertyChangeEvent)
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(ints = {-10, -1, 24, 25, 100})
    void setHoraAlarmaFueraDeRangoLanzaIllegalArgumentException(int horaInvalida) {
        RelojDigital reloj = new RelojDigital(relojFijo(10, 0, 0));

        assertThrows(IllegalArgumentException.class, () -> reloj.setHoraAlarma(horaInvalida));
        assertEquals(0, reloj.getHoraAlarma());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 12, 23})
    void setHoraAlarmaDentroDeRangoSeAcepta(int horaValida) {
        RelojDigital reloj = new RelojDigital(relojFijo(10, 0, 0));

        assertDoesNotThrow(() -> reloj.setHoraAlarma(horaValida));
        assertEquals(horaValida, reloj.getHoraAlarma());
    }

    @ParameterizedTest
    @ValueSource(ints = {-5, -1, 60, 61, 120})
    void setMinutoAlarmaFueraDeRangoLanzaIllegalArgumentException(int minutoInvalido) {
        RelojDigital reloj = new RelojDigital(relojFijo(10, 0, 0));

        assertThrows(IllegalArgumentException.class, () -> reloj.setMinutoAlarma(minutoInvalido));
        assertEquals(0, reloj.getMinutoAlarma());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 30, 59})
    void setMinutoAlarmaDentroDeRangoSeAcepta(int minutoValido) {
        RelojDigital reloj = new RelojDigital(relojFijo(10, 0, 0));

        assertDoesNotThrow(() -> reloj.setMinutoAlarma(minutoValido));
        assertEquals(minutoValido, reloj.getMinutoAlarma());
    }

    @Test
    void setMensajeAlarmaNormalizaNullACadenaVacia() {
        RelojDigital reloj = new RelojDigital(relojFijo(10, 0, 0));

        reloj.setMensajeAlarma(null);

        assertEquals("", reloj.getMensajeAlarma());
    }

    @Test
    void settersNotificanCambiosMedianteFirePropertyChange() {
        RelojDigital reloj = new RelojDigital(relojFijo(10, 0, 0));
        List<PropertyChangeEvent> eventos = new ArrayList<>();
        reloj.addPropertyChangeListener(eventos::add);

        reloj.setFormato24Horas(false);
        reloj.setAlarmaActiva(true);
        reloj.setHoraAlarma(15);
        reloj.setMinutoAlarma(30);
        reloj.setMensajeAlarma("Descanso");

        List<String> nombres = eventos.stream()
                .map(PropertyChangeEvent::getPropertyName)
                .toList();

        assertTrue(nombres.contains(RelojDigital.PROP_FORMATO_24_HORAS));
        assertTrue(nombres.contains(RelojDigital.PROP_ALARMA_ACTIVA));
        assertTrue(nombres.contains(RelojDigital.PROP_HORA_ALARMA));
        assertTrue(nombres.contains(RelojDigital.PROP_MINUTO_ALARMA));
        assertTrue(nombres.contains(RelojDigital.PROP_MENSAJE_ALARMA));
    }

    // -------------------------------------------------------------------------
    // Format 12h / 24h i refresc visual tot d'una
    // -------------------------------------------------------------------------

    @Test
    void formateoEnModo24HorasY12HorasEsCorrecto() {
        RelojDigital reloj = new RelojDigital(relojFijo(14, 5, 9));

        assertEquals("14:05:09", reloj.getText());
        assertEquals("00:05:09", reloj.formatearHora(LocalTime.of(0, 5, 9)));
        assertEquals("23:59:59", reloj.formatearHora(LocalTime.of(23, 59, 59)));

        // Canviar a 12h ha de refrescar es text des JLabel tot d'una
        reloj.setFormato24Horas(false);
        assertEquals("02:05:09 PM", reloj.getText());
        assertEquals("12:05:09 AM", reloj.formatearHora(LocalTime.of(0, 5, 9)));
        assertEquals("12:00:00 PM", reloj.formatearHora(LocalTime.of(12, 0, 0)));
        assertEquals("09:15:30 AM", reloj.formatearHora(LocalTime.of(9, 15, 30)));
        assertEquals("11:59:59 PM", reloj.formatearHora(LocalTime.of(23, 59, 59)));

        // Tornar a 24h torna a refrescar tot d'una
        reloj.setFormato24Horas(true);
        assertEquals("14:05:09", reloj.getText());
    }

    // -------------------------------------------------------------------------
    // Lògica de s'alarma i control estricte de duplicats
    // -------------------------------------------------------------------------

    @Test
    void noDisparaAlarmaSiEstaDesactivada() {
        RelojDigital reloj = new RelojDigital(relojFijo(9, 30, 0));
        reloj.setHoraAlarma(9);
        reloj.setMinutoAlarma(30);
        reloj.setAlarmaActiva(false);

        AtomicInteger disparos = new AtomicInteger();
        reloj.addAlarmaListener(e -> disparos.incrementAndGet());

        reloj.evaluarAlarma(LocalTime.of(9, 30, 0));
        reloj.evaluarAlarma(LocalTime.of(9, 30, 30));

        assertEquals(0, disparos.get());
    }

    @Test
    void disparaExactamenteUnaVezDuranteTodoElMinutoCoincidente() {
        RelojDigital reloj = new RelojDigital(relojFijo(18, 45, 0));
        reloj.setHoraAlarma(18);
        reloj.setMinutoAlarma(45);
        reloj.setMensajeAlarma("Fin de jornada");
        reloj.setAlarmaActiva(true);

        List<AlarmaEvent> recibidos = new ArrayList<>();
        reloj.addAlarmaListener(recibidos::add);

        // Minut anterior: no s'ha de disparar
        reloj.evaluarAlarma(LocalTime.of(18, 44, 59));
        assertEquals(0, recibidos.size());

        // Simulam 120 comprovacions (cada 500 ms) durant es 60 segons des minut 18:45
        for (int segundo = 0; segundo < 60; segundo++) {
            reloj.evaluarAlarma(LocalTime.of(18, 45, segundo, 0));
            reloj.evaluarAlarma(LocalTime.of(18, 45, segundo, 500_000_000));
        }

        assertEquals(1, recibidos.size(), "La alarma debe dispararse exactamente una vez en el mismo minuto.");
        AlarmaEvent evento = recibidos.get(0);
        assertSame(reloj, evento.getSource());
        assertEquals("Fin de jornada", evento.getMensaje());
        assertEquals(LocalTime.of(18, 45, 0, 0), evento.getHoraDisparo());
    }

    @Test
    void permiteVolverADispararTrasCambiarDeMinutoOReactivarLaAlarma() {
        RelojDigital reloj = new RelojDigital(relojFijo(7, 15, 0));
        reloj.setHoraAlarma(7);
        reloj.setMinutoAlarma(15);
        reloj.setAlarmaActiva(true);

        AtomicInteger disparos = new AtomicInteger();
        reloj.addAlarmaListener(e -> disparos.incrementAndGet());

        // Primer disparament a ses 07:15
        reloj.evaluarAlarma(LocalTime.of(7, 15, 0));
        reloj.evaluarAlarma(LocalTime.of(7, 15, 10));
        assertEquals(1, disparos.get());

        // Cridar setAlarmaActiva(true) sense canvi real NO ha de duplicar es disparament
        reloj.setAlarmaActiva(true);
        reloj.evaluarAlarma(LocalTime.of(7, 15, 20));
        assertEquals(1, disparos.get());

        // Desactivar i reactivar explícitament permet un nou disparament únic
        reloj.setAlarmaActiva(false);
        reloj.setAlarmaActiva(true);
        reloj.evaluarAlarma(LocalTime.of(7, 15, 30));
        reloj.evaluarAlarma(LocalTime.of(7, 15, 45));
        assertEquals(2, disparos.get());

        // En passar as minut següent (07:16) es reinicia es bloqueig de minut
        reloj.evaluarAlarma(LocalTime.of(7, 16, 0));
        assertEquals(2, disparos.get());

        // S'endemà (07:15 un altre pic) es torna a disparar exactament una vegada
        reloj.evaluarAlarma(LocalTime.of(7, 15, 0));
        reloj.evaluarAlarma(LocalTime.of(7, 15, 59));
        assertEquals(3, disparos.get());
    }

    @Test
    void gestionDeListenersEsSeguraAnteModificacionDuranteNotificacion() {
        RelojDigital reloj = new RelojDigital(relojFijo(12, 0, 0));
        reloj.setHoraAlarma(12);
        reloj.setMinutoAlarma(0);
        reloj.setAlarmaActiva(true);

        AtomicInteger contadorA = new AtomicInteger();
        AtomicInteger contadorB = new AtomicInteger();

        AlarmaListener[] refA = new AlarmaListener[1];
        refA[0] = event -> {
            contadorA.incrementAndGet();
            reloj.removeAlarmaListener(refA[0]);
        };
        AlarmaListener listenerB = event -> contadorB.incrementAndGet();

        reloj.addAlarmaListener(refA[0]);
        reloj.addAlarmaListener(listenerB);
        assertEquals(2, reloj.getAlarmaListeners().length);

        assertDoesNotThrow(() -> reloj.evaluarAlarma(LocalTime.of(12, 0, 0)));
        assertEquals(1, contadorA.get());
        assertEquals(1, contadorB.get());
        assertEquals(1, reloj.getAlarmaListeners().length);

        // Després de canviar de minut i tornar a coincidir, es listener A ja no rep esdeveniments
        reloj.evaluarAlarma(LocalTime.of(12, 1, 0));
        reloj.evaluarAlarma(LocalTime.of(12, 0, 0));
        assertEquals(1, contadorA.get());
        assertEquals(2, contadorB.get());
    }

    // -------------------------------------------------------------------------
    // Cicle de vida des Timer i compatibilitat en temps de disseny
    // -------------------------------------------------------------------------

    @Test
    void iniciarYDetenerControlanElTemporizadorSwing() {
        RelojDigital reloj = new RelojDigital(relojFijo(16, 20, 0));

        try {
            assertFalse(reloj.isTimerRunning());
            reloj.iniciar();
            assertTrue(reloj.isTimerRunning());
            reloj.detener();
            assertFalse(reloj.isTimerRunning());
        } finally {
            reloj.detener();
        }
    }

    @Test
    void enTiempoDeDisenoMuestraHoraLegibleYNoArrancaTemporizador() {
        boolean estadoPrevio = Beans.isDesignTime();
        try {
            Beans.setDesignTime(true);
            RelojDigital reloj = new RelojDigital(relojFijo(11, 22, 33));

            assertEquals("11:22:33", reloj.getText());
            reloj.iniciar();
            assertFalse(reloj.isTimerRunning(),
                    "En modo diseño (NetBeans GUI Builder) no debe arrancarse ningún temporizador.");

            reloj.setFormato24Horas(false);
            assertEquals("11:22:33 AM", reloj.getText());
        } finally {
            Beans.setDesignTime(estadoPrevio);
        }
    }

    @Test
    void addNotifyYRemoveNotifyGestionanElCicloDeVidaDelTimerSinFugas() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
                "Se requiere entorno gráfico para probar el ciclo addNotify/removeNotify de JFrame.");

        SwingUtilities.invokeAndWait(() -> {
            RelojDigital reloj = new RelojDigital(relojFijo(10, 15, 0));
            JFrame frame = new JFrame();
            try {
                assertFalse(reloj.isTimerRunning());
                frame.add(reloj);
                frame.pack(); // Dispara addNotify()
                assertTrue(reloj.isTimerRunning(),
                        "El Timer debe iniciarse automáticamente al adjuntarse a una ventana (addNotify).");
            } finally {
                frame.dispose(); // Dispara removeNotify()
            }
            assertFalse(reloj.isTimerRunning(),
                    "El Timer debe detenerse automáticamente al cerrarse la ventana (removeNotify).");
        });
    }
}
