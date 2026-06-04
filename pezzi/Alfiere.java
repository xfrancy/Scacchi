package progettoScacchi.pezzi;

import progettoScacchi.Utility;

/**
 * Rappresenta l'Alfiere negli scacchi.
 * <p>
 * L'Alfiere si muove in diagonale per un numero illimitato di caselle,
 * finché non incontra un ostacolo. Mantiene sempre il colore della casella
 * di partenza per tutta la partita.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 */
public class Alfiere extends Pezzo {

    /**
     * Crea un Alfiere nella posizione specificata.
     *
     * @param isBianco {@code true} se l'Alfiere è bianco
     * @param riga     riga iniziale (0–7)
     * @param col      colonna iniziale (0–7)
     */
    public Alfiere(boolean isBianco, int riga, int col) {
        super(isBianco, riga, col);
    }

    /**
     * Costruttore di copia.
     *
     * @param altro l'{@code Alfiere} da copiare
     */
    public Alfiere(Alfiere altro) {
        super(altro.isBianco(),altro.getRiga(), altro.getCol());
    }

    /**
     * Genera tutte le mosse possibili dell'Alfiere nella posizione corrente.
     * <p>
     * L'Alfiere si propaga nelle quattro diagonali (alto-sinistra, alto-destra,
     * basso-destra, basso-sinistra) finché non incontra il bordo, un pezzo alleato
     * (escluso) o un pezzo avversario (incluso come casella attaccabile).
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8
     * @return una copia della scacchiera con le caselle raggiungibili marcate come {@link CasellaAttaccata}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        boolean flagAltoSin = true , flagAltoDes = true , flagBassoDes = true , flagBassoSin = true;
        Pezzo[][] mossePossibili = Utility.copiaScacchiera(posizione);

        for (int i = 1; i < mossePossibili.length; i++) {

        // opzioni verso alto - sinistra
            if (flagAltoSin){
                try {
                    if (mossePossibili[this.riga -i][this.col -i] instanceof Vuoto) mossePossibili[this.riga -i][this.col -i] = new CasellaAttaccata(this.riga -i, this.col -i);
                    else if (this.isBianco == mossePossibili[this.riga -i][this.col -i].isBianco) flagAltoSin = false;
                    else {
                        mossePossibili[this.riga -i][this.col -i] = new CasellaAttaccata(this.riga -i, this.col -i);
                        flagAltoSin = false;
                    }
                } catch (Exception e) {}
            }

        // opzioni verso alto - destra
            if (flagAltoDes){
                try {
                    if (mossePossibili[this.riga -i][this.col +i] instanceof Vuoto) mossePossibili[this.riga -i][this.col +i] = new CasellaAttaccata(this.riga -i, this.col +i);
                    else if (this.isBianco == mossePossibili[this.riga -i][this.col +i].isBianco) flagAltoDes = false;
                    else {
                        mossePossibili[this.riga -i][this.col +i] = new CasellaAttaccata(this.riga -i, this.col +i);
                        flagAltoDes = false;
                    }
                } catch (Exception e) {}
            }

        // opzioni verso basso - destra
            if (flagBassoDes){
                 try {
                    if (mossePossibili[this.riga +i][this.col +i] instanceof Vuoto) mossePossibili[this.riga +i][this.col +i] = new CasellaAttaccata(this.riga +i, this.col +i);
                    else if (this.isBianco == mossePossibili[this.riga +i][this.col +i].isBianco) flagBassoDes = false;
                    else {
                        mossePossibili[this.riga +i][this.col +i] = new CasellaAttaccata(this.riga +i, this.col +i);
                        flagBassoDes = false;
                    }
                } catch (Exception e) {}
            }

        // opzioni verso basso - sinistra
            if (flagBassoSin){
                try {
                    if (mossePossibili[this.riga +i][this.col -i] instanceof Vuoto) mossePossibili[this.riga +i][this.col -i] = new CasellaAttaccata(this.riga +i, this.col -i);
                    else if (this.isBianco == mossePossibili[this.riga +i][this.col -i].isBianco) flagBassoSin = false;
                    else {
                        mossePossibili[this.riga +i][this.col -i] = new CasellaAttaccata(this.riga +i, this.col -i);
                        flagBassoSin = false;
                    }
                } catch (Exception e) {}
            }
        }
        return mossePossibili;
        }

    /**
     * Restituisce il carattere identificativo dell'Alfiere.
     *
     * @return il carattere {@code 'a'}
     */
    @Override
    protected char getid() {
        return 'a';
    }

    /**
     * Restituisce il valore materiale dell'Alfiere.
     *
     * @return {@code 3.0}
     */
    @Override
    public double getValore() {
        return 3.0;
    }
}
 