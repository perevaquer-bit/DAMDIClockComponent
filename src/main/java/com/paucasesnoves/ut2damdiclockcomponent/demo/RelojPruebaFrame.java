package com.paucasesnoves.ut2damdiclockcomponent.demo;

import com.paucasesnoves.ut2damdiclockcomponent.component.AlarmaEvent;
import com.paucasesnoves.ut2damdiclockcomponent.component.RelojDigital;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Formulari de demostració i proves des component JavaBean {@link RelojDigital}.
 *
 * Permet canviar en temps real es format (12h/24h), programar s'hora,
 * es minut i es missatge de s'alarma, activar o desactivar s'alarma, emprar
 * un botó ràpid de prova (+1 minut) i veure ses notificacions rebudes
 * mitjançant {@link com.paucasesnoves.ut2damdiclockcomponent.component.AlarmaListener}.
 */
public class RelojPruebaFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_LOG = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final Color COLOR_ESTADO_INACTIVO_BG = new Color(240, 242, 245);
    private static final Color COLOR_ESTADO_INACTIVO_FG = new Color(75, 85, 99);
    private static final Color COLOR_ESTADO_ACTIVO_BG = new Color(224, 242, 254);
    private static final Color COLOR_ESTADO_ACTIVO_FG = new Color(7, 89, 133);
    private static final Color COLOR_ESTADO_DISPARADA_BG = new Color(254, 243, 199);
    private static final Color COLOR_ESTADO_DISPARADA_FG = new Color(146, 64, 14);

    private final RelojDigital relojDigital;
    private final JLabel lblEstadoAlarma;
    private final JCheckBox chkFormato24Horas;
    private final JCheckBox chkAlarmaActiva;
    private final JSpinner spnHoraAlarma;
    private final JSpinner spnMinutoAlarma;
    private final JTextField txtMensajeAlarma;
    private final JButton btnProgramarMasUnMinuto;
    private final JTextArea txtHistorialEventos;

    /**
     * Construeix i inicialitza sa finestra de proves des rellotge digital amb alarma.
     */
    public RelojPruebaFrame() {
        super("Prueba de Componente Reloj Digital con Alarma");

        relojDigital = new RelojDigital();
        lblEstadoAlarma = new JLabel("", SwingConstants.CENTER);
        chkFormato24Horas = new JCheckBox("Formato 24 horas (HH:mm:ss)", relojDigital.isFormato24Horas());
        chkAlarmaActiva = new JCheckBox("Alarma activa", relojDigital.isAlarmaActiva());
        spnHoraAlarma = new JSpinner(new SpinnerNumberModel(relojDigital.getHoraAlarma(), 0, 23, 1));
        spnMinutoAlarma = new JSpinner(new SpinnerNumberModel(relojDigital.getMinutoAlarma(), 0, 59, 1));
        txtMensajeAlarma = new JTextField(relojDigital.getMensajeAlarma(), 24);
        btnProgramarMasUnMinuto = new JButton("Programar en +1 min");
        txtHistorialEventos = new JTextArea(6, 38);

        configurarInterfaz();
        registrarEventos();
        actualizarEstadoVisual(false, null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void configurarInterfaz() {
        JPanel panelRaiz = new JPanel(new BorderLayout(0, 14));
        panelRaiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // 1. Panell superior: rellotge digital + indicador visual d'estat
        JPanel panelReloj = new JPanel(new BorderLayout(0, 8));
        panelReloj.add(relojDigital, BorderLayout.CENTER);

        lblEstadoAlarma.setOpaque(true);
        lblEstadoAlarma.setFont(lblEstadoAlarma.getFont().deriveFont(Font.BOLD, 13f));
        lblEstadoAlarma.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        panelReloj.add(lblEstadoAlarma, BorderLayout.SOUTH);

        panelRaiz.add(panelReloj, BorderLayout.NORTH);

        // 2. Panell central: controls de configuració
        JPanel panelConfig = new JPanel(new GridBagLayout());
        panelConfig.setBorder(BorderFactory.createTitledBorder("Configuración del Reloj y Alarma"));

        spnHoraAlarma.setEditor(new JSpinner.NumberEditor(spnHoraAlarma, "00"));
        spnMinutoAlarma.setEditor(new JSpinner.NumberEditor(spnMinutoAlarma, "00"));
        btnProgramarMasUnMinuto.setToolTipText("Configura la alarma para el minuto siguiente y la activa automáticamente");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 0: format 24h / 12h
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelConfig.add(new JLabel("Visualización:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelConfig.add(chkFormato24Horas, gbc);

        // Fila 1: hora i minut de s'alarma + botó ràpid +1 min
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelConfig.add(new JLabel("Hora de alarma:"), gbc);

        JPanel panelHora = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelHora.add(new JLabel("Hora (0-23):"));
        panelHora.add(spnHoraAlarma);
        panelHora.add(new JLabel(":"));
        panelHora.add(new JLabel("Min (0-59):"));
        panelHora.add(spnMinutoAlarma);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelConfig.add(panelHora, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        panelConfig.add(btnProgramarMasUnMinuto, gbc);

        // Fila 2: missatge de s'alarma
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        panelConfig.add(new JLabel("Mensaje:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelConfig.add(txtMensajeAlarma, gbc);

        // Fila 3: activar / desactivar s'alarma
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 3;
        panelConfig.add(new JLabel("Estado:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panelConfig.add(chkAlarmaActiva, gbc);

        panelRaiz.add(panelConfig, BorderLayout.CENTER);

        // 3. Panell inferior: historial d'esdeveniments d'alarma
        JPanel panelHistorial = new JPanel(new BorderLayout(0, 6));
        panelHistorial.setBorder(BorderFactory.createTitledBorder("Historial de alarmas disparadas"));

        txtHistorialEventos.setEditable(false);
        txtHistorialEventos.setLineWrap(true);
        txtHistorialEventos.setWrapStyleWord(true);
        txtHistorialEventos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        panelHistorial.add(new JScrollPane(txtHistorialEventos), BorderLayout.CENTER);

        JPanel panelAccionesHistorial = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton btnLimpiarHistorial = new JButton("Limpiar historial");
        btnLimpiarHistorial.addActionListener(e -> txtHistorialEventos.setText(""));
        panelAccionesHistorial.add(btnLimpiarHistorial);
        panelHistorial.add(panelAccionesHistorial, BorderLayout.SOUTH);

        panelRaiz.add(panelHistorial, BorderLayout.SOUTH);

        setContentPane(panelRaiz);
    }

    private void registrarEventos() {
        chkFormato24Horas.addActionListener(e ->
                relojDigital.setFormato24Horas(chkFormato24Horas.isSelected()));

        spnHoraAlarma.addChangeListener(e ->
                relojDigital.setHoraAlarma((Integer) spnHoraAlarma.getValue()));

        spnMinutoAlarma.addChangeListener(e ->
                relojDigital.setMinutoAlarma((Integer) spnMinutoAlarma.getValue()));

        chkAlarmaActiva.addActionListener(e ->
                relojDigital.setAlarmaActiva(chkAlarmaActiva.isSelected()));

        txtMensajeAlarma.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                sincronizarMensaje();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                sincronizarMensaje();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                sincronizarMensaje();
            }

            private void sincronizarMensaje() {
                relojDigital.setMensajeAlarma(txtMensajeAlarma.getText());
            }
        });

        btnProgramarMasUnMinuto.addActionListener(e -> programarEnUnMinuto());

        // Escolta de ses propietats lligades des component per refrescar sa barra d'estat
        relojDigital.addPropertyChangeListener(evt -> {
            String prop = evt.getPropertyName();
            if (RelojDigital.PROP_ALARMA_ACTIVA.equals(prop)
                    || RelojDigital.PROP_HORA_ALARMA.equals(prop)
                    || RelojDigital.PROP_MINUTO_ALARMA.equals(prop)
                    || RelojDigital.PROP_MENSAJE_ALARMA.equals(prop)) {
                actualizarEstadoVisual(false, null);
            }
        });

        // Registre des listener personalitzat d'alarma des component
        relojDigital.addAlarmaListener(this::manejarAlarmaActivada);
    }

    private void programarEnUnMinuto() {
        LocalTime objetivo = LocalTime.now().plusMinutes(1);
        spnHoraAlarma.setValue(objetivo.getHour());
        spnMinutoAlarma.setValue(objetivo.getMinute());
        relojDigital.setHoraAlarma(objetivo.getHour());
        relojDigital.setMinutoAlarma(objetivo.getMinute());
        relojDigital.setMensajeAlarma(txtMensajeAlarma.getText());
        chkAlarmaActiva.setSelected(true);
        relojDigital.setAlarmaActiva(true);
        actualizarEstadoVisual(false, null);
    }

    private void manejarAlarmaActivada(AlarmaEvent event) {
        Toolkit.getDefaultToolkit().beep();

        String horaTexto = event.getHoraDisparo().format(FORMATO_LOG);
        String mensaje = event.getMensaje().isBlank() ? "(Sin mensaje)" : event.getMensaje();

        actualizarEstadoVisual(true, event);
        txtHistorialEventos.append(String.format("[%s] ALARMA DISPARADA: %s%n", horaTexto, mensaje));
        txtHistorialEventos.setCaretPosition(txtHistorialEventos.getDocument().getLength());

        // Es mostra de manera diferida dins s'EDT perquè s'interfície refresqui indicador i historial abans des diàleg modal
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                this,
                String.format("Hora de disparo: %s%nMensaje: %s", horaTexto, mensaje),
                "Alarma del Reloj Digital",
                JOptionPane.INFORMATION_MESSAGE
        ));
    }

    private void actualizarEstadoVisual(boolean disparada, AlarmaEvent eventoDisparado) {
        if (disparada && eventoDisparado != null) {
            String horaTexto = eventoDisparado.getHoraDisparo().format(FORMATO_LOG);
            String mensaje = eventoDisparado.getMensaje().isBlank() ? "(Sin mensaje)" : eventoDisparado.getMensaje();
            lblEstadoAlarma.setBackground(COLOR_ESTADO_DISPARADA_BG);
            lblEstadoAlarma.setForeground(COLOR_ESTADO_DISPARADA_FG);
            lblEstadoAlarma.setText(String.format("ALARMA DISPARADA (%s): %s", horaTexto, mensaje));
            return;
        }

        if (relojDigital.isAlarmaActiva()) {
            lblEstadoAlarma.setBackground(COLOR_ESTADO_ACTIVO_BG);
            lblEstadoAlarma.setForeground(COLOR_ESTADO_ACTIVO_FG);
            lblEstadoAlarma.setText(String.format(
                    "Alarma armada para las %02d:%02d",
                    relojDigital.getHoraAlarma(),
                    relojDigital.getMinutoAlarma()
            ));
        } else {
            lblEstadoAlarma.setBackground(COLOR_ESTADO_INACTIVO_BG);
            lblEstadoAlarma.setForeground(COLOR_ESTADO_INACTIVO_FG);
            lblEstadoAlarma.setText("Alarma desactivada");
        }
    }

    /**
     * Llança de manera segura es formulari de proves dins s'Event Dispatch Thread (EDT).
     */
    public static void mostrarVentana() {
        SwingUtilities.invokeLater(() -> {
            configurarLookAndFeel();
            RelojPruebaFrame frame = new RelojPruebaFrame();
            frame.setVisible(true);
        });
    }

    private static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                | IllegalAccessException | UnsupportedLookAndFeelException ignored) {
            // Si falla es Look & Feel des sistema, es manté s'aspecte Swing per defecte.
        }
    }

    /**
     * Punt d'entrada directe per executar es formulari de proves.
     *
     * @param args arguments de línia d'ordres (no s'empren).
     */
    public static void main(String[] args) {
        mostrarVentana();
    }
}
