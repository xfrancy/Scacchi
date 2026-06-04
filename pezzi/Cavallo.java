package progettoScacchi.pezzi;


import progettoScacchi.Utility;

/**
 * Rappresenta il Cavallo negli scacchi.
 * <p>
 * Il Cavallo si muove a forma di "L": due caselle in una direzione e una
 * casella perpendicolare. È l'unico pezzo in grado di saltare sopra altri pezzi.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 */
public class Cavallo extends Pezzo {

    /**
     * Crea un Cavallo nella posizione specificata.
     *
     * @param isBianco {@code true} se il Cavallo è bianco
     * @param riga     riga iniziale (0–7)
     * @param col      colonna iniziale (0–7)
     */
    public Cavallo(boolean isBianco, int riga, int col) {
        super(isBianco, riga, col);
    }

    /**
     * Costruttore di copia.
     *
     * @param altro il {@code Cavallo} da copiare
     */
    public Cavallo(Cavallo altro) {
        super(altro.isBianco(),altro.getRiga(), altro.getCol());
    }

    /**
     * Genera tutte le mosse possibili del Cavallo nella posizione corrente.
     * <p>
     * Vengono calcolate le otto destinazioni a forma di "L" (±1/±2 in riga e
     * ±2/±1 in colonna). Una destinazione è valida se è vuota o occupata da un
     * pezzo avversario. Le caselle fuori dalla scacchiera vengono silenziosamente ignorate.
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8
     * @return una copia della scacchiera con le caselle raggiungibili marcate come {@link CasellaAttaccata}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        Pezzo[][] mossePossibili = Utility.copiaScacchiera(posizione);

        // opzioni verso l'alto
        try {
            if (mossePossibili[this.riga -2][this.col -1] instanceof Vuoto || this.isBianco != mossePossibili[this.riga -2][this.col -1].isBianco) mossePossibili[this.riga -2][this.col -1] = new CasellaAttaccata(this.riga -2, this.col -1);
        } catch (Exception e) {}

        try {
            if (mossePossibili[this.riga -2][this.col +1] instanceof Vuoto || this.isBianco != mossePossibili[this.riga -2][this.col +1].isBianco) mossePossibili[this.riga -2][this.col +1] = new CasellaAttaccata(this.riga -2, this.col +1);
        } catch (Exception e) {}

        // opzioni verso destra
        try {
            if (mossePossibili[this.riga -1][this.col +2] instanceof Vuoto || this.isBianco != mossePossibili[this.riga -1][this.col +2].isBianco) mossePossibili[this.riga -1][this.col +2] = new CasellaAttaccata(this.riga -1, this.col +2);
        } catch (Exception e) {}

        try {
            if (mossePossibili[this.riga +1][this.col +2] instanceof Vuoto || this.isBianco != mossePossibili[this.riga +1][this.col +2].isBianco) mossePossibili[this.riga +1][this.col +2] = new CasellaAttaccata(this.riga +1, this.col +2);
        } catch (Exception e) {}

        // opzioni verso il basso
        try {
            if (mossePossibili[this.riga +2][this.col -1] instanceof Vuoto || this.isBianco != mossePossibili[this.riga +2][this.col -1].isBianco) mossePossibili[this.riga +2][this.col -1] = new CasellaAttaccata(this.riga +2, this.col -1);
        } catch (Exception e) {}

        try {
            if (mossePossibili[this.riga +2][this.col +1] instanceof Vuoto || this.isBianco != mossePossibili[this.riga +2][this.col +1].isBianco) mossePossibili[this.riga +2][this.col +1] = new CasellaAttaccata(this.riga +2, this.col +1);
        } catch (Exception e) {}

        // opzioni verso sinistra
        try {
            if (mossePossibili[this.riga -1][this.col -2] instanceof Vuoto || this.isBianco != mossePossibili[this.riga -1][this.col -2].isBianco) mossePossibili[this.riga -1][this.col -2] = new CasellaAttaccata(this.riga -1, this.col -2);
        } catch (Exception e) {}

        try {
            if (mossePossibili[this.riga +1][this.col -2] instanceof Vuoto || this.isBianco != mossePossibili[this.riga +1][this.col -2].isBianco) mossePossibili[this.riga +1][this.col -2] = new CasellaAttaccata(this.riga +1, this.col -2);
        } catch (Exception e) {}

        return mossePossibili;
    }

    /**
     * Restituisce il carattere identificativo del Cavallo.
     *
     * @return il carattere {@code 'c'}
     */
    @Override
    protected char getid() {
        return 'c';
    }

    /**
     * Restituisce il valore materiale del Cavallo.
     *
     * @return {@code 3.0}
     */
    @Override
    public double getValore() {
        return 3.0;
    }
}
 