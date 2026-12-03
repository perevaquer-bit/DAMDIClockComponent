package com.paucasesnoves.ut2damdiclockcomponent.component;

import java.awt.Color;
import java.awt.Font;
import java.beans.Beans;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.EventListenerList;

/**
 * Component visual Swing reutilitzable amb especificació JavaBeans que mostra
 * un rellotge digital actualitzat automàticament dins s'Event Dispatch Thread (EDT)
 * i suporta una alarma configurable amb un únic disparament per activació.
 *
 * Exposa aquestes propietats lligades (bound properties)
 * detectables automàticament per sa paleta i s'inspector de NetBeans:
 * 
 *   {@code formato24Horas} ({@code boolean}): format 24h ({@code HH:mm:ss}) o 12h ({@code hh:mm:ss a}).
 *   {@code alarmaActiva} ({@code boolean}): activa o desactiva sa comprovació de s'alarma.
 *   {@code horaAlarma} ({@code int}): hora de disparament vàlida dins es rang {@code 0..23}.
 *   {@code minutoAlarma} ({@code int}): minut de disparament vàlid dins es rang {@code 0..59}.
 *   {@code mensajeAlarma} ({@code String}): text notificat quan es dispara s'alarma.
 * 
 */
public class RelojDigital extends JLabel implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nom de sa propietat lligada {@code formato24Horas}. */
    public static final String PROP_FORMATO_24_HORAS = "formato24Horas";

    /** Nom de sa propietat lligada {@code alarmaActiva}. */
    public static final String PROP_ALARMA_ACTIVA = "alarmaActiva";

    /** Nom de sa propietat lligada {@code horaAlarma}. */
    public static final String PROP_HORA_ALARMA = "horaAlarma";

    /** Nom de sa propietat lligada {@code minutoAlarma}. */
    public static final String PROP_MINUTO_ALARMA = "minutoAlarma";

    /** Nom de sa propietat lligada {@code mensajeAlarma}. */
    public static final String PROP_MENSAJE_ALARMA = "mensajeAlarma";

    /** Missatge predeterminat per a s'alarma. */
    public static final String DEFAULT_MENSAJE_ALARMA = "¡Alarma activada!";

    /**
     * Interval de consulta des {@link javax.swing.Timer} en mil·lisegons.
     * Emprar 500 ms evita bots visuals de segons per deriva de s'EDT mantenint
     * un refresc net (es text només s'actualitza quan canvia es segon).
     */
    private static final int INTERVALO_ACTUALIZACION_MS = 500;

    private static final DateTimeFormatter FORMATO_24H = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter FORMATO_12H = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.US);

    private static final Color COLOR_FONDO_DEFECTO = new Color(24, 28, 36);
    private static final Color COLOR_TEXTO_DEFECTO = new Color(98, 224, 255);
    private static final Color COLOR_BORDE_DEFECTO = new Color(56, 68, 86);

    private boolean formato24Horas = true;
    private boolean alarmaActiva = false;
    private int horaAlarma = 0;
    private int minutoAlarma = 0;
    private String mensajeAlarma = DEFAULT_MENSAJE_ALARMA;

    private final EventListenerList alarmaListeners = new EventListenerList();

    private transient Clock clock;
    private transient Timer timer;
    private transient LocalTime ultimoMinutoDisparado;

    /**
     * Crea un nou component {@code RelojDigital} amb sos valors per defecte:
     * format 24 hores, alarma desactivada a ses {@code 00:00} i visualització
     * tot d'una de s'hora actual des sistema.
     *
     * <p>En temps de disseny ({@link Beans#isDesignTime()}), es rellotge mostra
     * s'hora actual formatada però no engega cap temporitzador.</p>
     */
    public RelojDigital() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Constructor d'àmbit de paquet que permet injectar un {@link Clock}
     * personalitzat per fer proves unitàries deterministes.
     *
     * @param clock rellotge font des temps (no pot ser {@code null}).
     */
    RelojDigital(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "El reloj (Clock) no puede ser null.");
        inicializarEstiloPorDefecto();
        if (!Beans.isDesignTime()) {
            initTimer();
        }
        actualizarVisualizacion(LocalTime.now(this.clock));
    }

    private void inicializarEstiloPorDefecto() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setVerticalAlignment(SwingConstants.CENTER);
        setFont(new Font(Font.MONOSPACED, Font.BOLD, 38));
        setOpaque(true);
        setBackground(COLOR_FONDO_DEFECTO);
        setForeground(COLOR_TEXTO_DEFECTO);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_DEFECTO, 2),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));
    }

    private void initTimer() {
        timer = new Timer(INTERVALO_ACTUALIZACION_MS, e -> actualizarTick());
        timer.setCoalesce(true);
    }

    /**
     * Engega s'actualització periòdica des rellotge dins s'EDT.
     * No fa res si es component es troba en temps de disseny.
     */
    public void iniciar() {
        if (Beans.isDesignTime()) {
            return;
        }
        if (timer == null) {
            initTimer();
        }
        actualizarVisualizacion(LocalTime.now(clock));
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    /**
     * Atura s'actualització periòdica des rellotge per alliberar es recursos des temporitzador.
     */
    public void detener() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }

    /**
     * Engega automàticament es rellotge quan es component s'afegeix a una
     * jerarquia visual activa, llevat que estigui en temps de disseny.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        iniciar();
    }

    /**
     * Atura automàticament es temporitzador quan es component es lleva de sa
     * jerarquia visual o es tanca sa finestra contenidora, evitant fuites de recursos.
     */
    @Override
    public void removeNotify() {
        detener();
        super.removeNotify();
    }

    // -------------------------------------------------------------------------
    // Propietats JavaBeans (Bound Properties)
    // -------------------------------------------------------------------------

    /**
     * Indica si es rellotge mostra s'hora amb so format de 24 hores.
     *
     * @return {@code true} per a format 24h ({@code HH:mm:ss});
     *         {@code false} per a format 12h ({@code hh:mm:ss a}).
     */
    public boolean isFormato24Horas() {
        return formato24Horas;
    }

    /**
     * Estableix es format de visualització des rellotge i refresca tot d'una es text mostrat.
     *
     * @param formato24Horas {@code true} per a format 24h; {@code false} per a format 12h.
     */
    public void setFormato24Horas(boolean formato24Horas) {
        boolean oldValue = this.formato24Horas;
        this.formato24Horas = formato24Horas;
        actualizarVisualizacion(LocalTime.now(clock));
        firePropertyChange(PROP_FORMATO_24_HORAS, oldValue, this.formato24Horas);
    }

    /**
     * Indica si sa comprovació de s'alarma està activada.
     *
     * @return {@code true} si s'alarma està activa; {@code false} en cas contrari.
     */
    public boolean isAlarmaActiva() {
        return alarmaActiva;
    }

    /**
     * Activa o desactiva sa comprovació de s'alarma.
     * En canviar s'estat, es reinicia es control de disparament per permetre que
     * una reactivació explícita es torni a disparar una sola vegada.
     *
     * @param alarmaActiva nou estat de s'alarma.
     */
    public void setAlarmaActiva(boolean alarmaActiva) {
        boolean oldValue = this.alarmaActiva;
        this.alarmaActiva = alarmaActiva;
        if (oldValue != alarmaActiva) {
            ultimoMinutoDisparado = null;
        }
        firePropertyChange(PROP_ALARMA_ACTIVA, oldValue, this.alarmaActiva);
    }

    /**
     * Torna s'hora configurada pes disparament de s'alarma (de 0 a 23).
     *
     * @return hora de s'alarma en format 24 hores.
     */
    public int getHoraAlarma() {
        return horaAlarma;
    }

    /**
     * Estableix s'hora de disparament de s'alarma.
     *
     * @param horaAlarma hora entre {@code 0} i {@code 23}, tots dos inclosos.
     * @throws IllegalArgumentException si {@code horaAlarma} queda fora des rang {@code 0..23}.
     */
    public void setHoraAlarma(int horaAlarma) {
        if (horaAlarma < 0 || horaAlarma > 23) {
            throw new IllegalArgumentException(
                    "La hora de la alarma debe estar entre 0 y 23 (valor recibido: " + horaAlarma + ").");
        }
        int oldValue = this.horaAlarma;
        this.horaAlarma = horaAlarma;
        if (oldValue != horaAlarma) {
            ultimoMinutoDisparado = null;
        }
        firePropertyChange(PROP_HORA_ALARMA, oldValue, this.horaAlarma);
    }

    /**
     * Torna es minut configurat pes disparament de s'alarma (de 0 a 59).
     *
     * @return minut de s'alarma.
     */
    public int getMinutoAlarma() {
        return minutoAlarma;
    }

    /**
     * Estableix es minut de disparament de s'alarma.
     *
     * @param minutoAlarma minut entre {@code 0} i {@code 59}, tots dos inclosos.
     * @throws IllegalArgumentException si {@code minutoAlarma} queda fora des rang {@code 0..59}.
     */
    public void setMinutoAlarma(int minutoAlarma) {
        if (minutoAlarma < 0 || minutoAlarma > 59) {
            throw new IllegalArgumentException(
                    "El minuto de la alarma debe estar entre 0 y 59 (valor recibido: " + minutoAlarma + ").");
        }
        int oldValue = this.minutoAlarma;
        this.minutoAlarma = minutoAlarma;
        if (oldValue != minutoAlarma) {
            ultimoMinutoDisparado = null;
        }
        firePropertyChange(PROP_MINUTO_ALARMA, oldValue, this.minutoAlarma);
    }

    /**
     * Torna es missatge configurat que s'enviarà dins s'{@link AlarmaEvent}.
     *
     * @return missatge de s'alarma (mai {@code null}).
     */
    public String getMensajeAlarma() {
        return mensajeAlarma;
    }

    /**
     * Estableix es missatge que es mostrarà quan es dispari s'alarma.
     * Si es paràmetre és {@code null}, es normalitza automàticament a cadena buida.
     *
     * @param mensajeAlarma text descriptiu de s'alarma.
     */
    public void setMensajeAlarma(String mensajeAlarma) {
        String oldValue = this.mensajeAlarma;
        String normalizado = (mensajeAlarma != null) ? mensajeAlarma : "";
        this.mensajeAlarma = normalizado;
        firePropertyChange(PROP_MENSAJE_ALARMA, oldValue, this.mensajeAlarma);
    }

    // -------------------------------------------------------------------------
    // Gestió de listeners personalitzats (AlarmaListener)
    // -------------------------------------------------------------------------

    /**
     * Registra un listener per rebre notificacions quan es dispara s'alarma.
     *
     * @param listener oient a registrar; s'ignora si és {@code null}.
     */
    public void addAlarmaListener(AlarmaListener listener) {
        if (listener != null) {
            alarmaListeners.add(AlarmaListener.class, listener);
        }
    }

    /**
     * Lleva un listener registrat anteriorment.
     *
     * @param listener oient a llevar; s'ignora si és {@code null}.
     */
    public void removeAlarmaListener(AlarmaListener listener) {
        if (listener != null) {
            alarmaListeners.remove(AlarmaListener.class, listener);
        }
    }

    /**
     * Torna una còpia des listeners d'alarma registrats actualment.
     *
     * @return array amb sos listeners registrats.
     */
    public AlarmaListener[] getAlarmaListeners() {
        return alarmaListeners.getListeners(AlarmaListener.class);
    }

    /**
     * Notifica de manera segura davant modificacions concurrents a tots es
     * {@link AlarmaListener} registrats.
     *
     * @param event esdeveniment immutable d'alarma a difondre.
     */
    protected void fireAlarmaActivada(AlarmaEvent event) {
        AlarmaListener[] listeners = alarmaListeners.getListeners(AlarmaListener.class);
        for (AlarmaListener listener : listeners) {
            listener.onAlarmaActivada(event);
        }
    }

    // -------------------------------------------------------------------------
    // Lògica interna d'actualització i avaluació d'alarma (testeable)
    // -------------------------------------------------------------------------

    /**
     * Executa un cicle d'actualització des rellotge: refresca es text visible i
     * comprova si s'ha de disparar s'alarma.
     */
    void actualizarTick() {
        LocalTime ahora = LocalTime.now(clock);
        actualizarVisualizacion(ahora);
        evaluarAlarma(ahora);
    }

    /**
     * Formata una hora donada segons sa propietat {@link #formato24Horas}.
     *
     * @param hora hora que s'ha de formatar.
     * @return representació textual en format 24h o 12h.
     */
    String formatearHora(LocalTime hora) {
        Objects.requireNonNull(hora, "La hora no puede ser null.");
        DateTimeFormatter formatter = formato24Horas ? FORMATO_24H : FORMATO_12H;
        return hora.format(formatter);
    }

    /**
     * Comprova si s'hora indicada ha de disparar s'alarma, garantint un únic
     * disparament per minut/activació encara que es mètode s'invoqui diverses
     * vegades dins es mateix minut o un listener obri un diàleg modal.
     *
     * @param horaActual hora a comprovar.
     */
    void evaluarAlarma(LocalTime horaActual) {
        Objects.requireNonNull(horaActual, "La hora actual no puede ser null.");
        LocalTime minutoActual = LocalTime.of(horaActual.getHour(), horaActual.getMinute());

        if (ultimoMinutoDisparado != null && !ultimoMinutoDisparado.equals(minutoActual)) {
            ultimoMinutoDisparado = null;
        }

        if (!alarmaActiva) {
            return;
        }

        if (horaActual.getHour() == horaAlarma && horaActual.getMinute() == minutoAlarma) {
            if (!minutoActual.equals(ultimoMinutoDisparado)) {
                // Marcar ABANS de notificar evita reentrades si un listener obre un JOptionPane modal.
                ultimoMinutoDisparado = minutoActual;
                AlarmaEvent event = new AlarmaEvent(this, mensajeAlarma, horaActual);
                fireAlarmaActivada(event);
            }
        }
    }

    private void actualizarVisualizacion(LocalTime hora) {
        String nuevoTexto = formatearHora(hora);
        if (!nuevoTexto.equals(getText())) {
            setText(nuevoTexto);
        }
    }

    /**
     * Permet a ses proves unitàries consultar s'estat des temporitzador intern.
     *
     * @return {@code true} si es {@link javax.swing.Timer} està en marxa.
     */
    boolean isTimerRunning() {
        return timer != null && timer.isRunning();
    }

    /**
     * Permet a ses proves unitàries actualitzar es {@link Clock} simulat.
     *
     * @param clock nou rellotge font des temps.
     */
    void setClock(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "El reloj (Clock) no puede ser null.");
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.clock = Clock.systemDefaultZone();
        this.ultimoMinutoDisparado = null;
        if (!Beans.isDesignTime()) {
            initTimer();
        }
        actualizarVisualizacion(LocalTime.now(clock));
    }
}
