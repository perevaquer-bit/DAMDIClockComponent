package com.paucasesnoves.ut2damdiclockcomponent;

import com.paucasesnoves.ut2damdiclockcomponent.demo.RelojPruebaFrame;

/**
 * Classe principal des projecte que engega es formulari de proves des
 * component {@link com.paucasesnoves.ut2damdiclockcomponent.component.RelojDigital}.
 */
public final class UT2DAMDIClockComponent {

    private UT2DAMDIClockComponent() {
        // Classe llançadora no instanciable.
    }

    /**
     * Engega s'aplicació de demostració dins s'Event Dispatch Thread (EDT).
     *
     * @param args arguments de línia d'ordres (no s'empren).
     */
    public static void main(String[] args) {
        RelojPruebaFrame.mostrarVentana();
    }
}
