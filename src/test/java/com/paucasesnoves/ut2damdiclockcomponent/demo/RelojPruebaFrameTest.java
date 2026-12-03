package com.paucasesnoves.ut2damdiclockcomponent.demo;

import java.awt.GraphicsEnvironment;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prova ràpida per comprovar sa construcció i es tancament net des formulari
 * {@link RelojPruebaFrame} dins s'EDT.
 */
class RelojPruebaFrameTest {

    @Test
    void formularioSeConstruyeYLiberaCorrectamenteEnElEdt() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
                "Se requiere entorno gráfico para instanciar JFrame.");

        SwingUtilities.invokeAndWait(() -> {
            RelojPruebaFrame frame = new RelojPruebaFrame();
            try {
                assertEquals(JFrame.DISPOSE_ON_CLOSE, frame.getDefaultCloseOperation());
                assertTrue(frame.getWidth() > 0 && frame.getHeight() > 0);
            } finally {
                frame.dispose();
            }
        });
    }
}
