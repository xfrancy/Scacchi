package progettoScacchi.pezzi;

import progettoScacchi.Utility;

/**
 * Rappresenta la Donna (Regina) negli scacchi.
 * <p>
 * La Donna combina i movimenti della {@link Torre} e dell'
 * {@link Alfiere}: può muoversi in tutte e otto le direzioni
 * (orizzontale, verticale e diagonale) per un numero illimitato
 * di caselle, fino a incontrare un ostacolo.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 * @see Torre
 * @see Alfiere
 */
public class Donna extends Pezzo{

    /**
     * Crea una Donna nella posizione specificata.
     *
     * @param isBianco {@code true} se la Donna è bianca
     * @param riga     riga iniziale (0–7)
     * @param col      colonna iniziale (0–7)
     */
    public Donna(boolean isBianco, int riga, int col) {
        super(isBianco, riga, col);
    }

    /**
     * Costruttore di copia.
     *
     * @param altro la {@code Donna} da copiare
     */
    public Donna(Donna altro) {
        super(altro.isBianco(),altro.getRiga(), altro.getCol());
    }

    /**
     * Genera tutte le mosse possibili della Donna nella posizione corrente.
     * <p>
     * La Donna si propaga nelle otto direzioni (alto, basso, destra, sinistra
     * e le quattro diagonali) finché non incontra il bordo, un pezzo alleato
     * (escluso) o un pezzo avversario (incluso come casella attaccabile).
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8
     * @return una copia della scacchiera con le caselle raggiungibili marcate come {@link CasellaAttaccata}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        boolean flagAltoSin = true , flagAltoDes = true , flagBassoDes = true , flagBassoSin = true, 
        flagAlto = true , flagDes = true , flagBasso = true , flagSin = true;
        Pezzo[][] mossePossibili = Utility.copiaScacchiera(posizione);

        for (int i = 1; i < mossePossibili.length; i++) {

        // opzioni verso l'alto
            if (flagAlto){
                try {
                    if (mossePossibili[this.riga -i][this.col] instanceof Vuoto)  mossePossibili[this.riga -i][this.col] = new CasellaAttaccata(this.riga -i, this.col);
                    else if (this.isBianco == mossePossibili[this.riga -i][this.col].isBianco) flagAlto = false;
                    else {
                        mossePossibili[this.riga -i][this.col] = new CasellaAttaccata(this.riga -i, this.col);
                        flagAlto = false;
                    }
                } catch (Exception e) {}
            }
            
        // opzioni verso destra
            if (flagDes){
                try {
                    if (mossePossibili[this.riga][this.col +i] instanceof Vuoto)  mossePossibili[this.riga][this.col +i] = new CasellaAttaccata(this.riga, this.col +i);
                    else if (this.isBianco == mossePossibili[this.riga][this.col +i].isBianco) flagDes = false;
                    else {
                        mossePossibili[this.riga][this.col +i] = new CasellaAttaccata(this.riga, this.col +i);
                        flagDes = false;
                    }
                } catch (Exception e) {}
            }

        // opzioni verso basso
            if (flagBasso){
                try {
                    if (mossePossibili[this.riga +i][this.col] instanceof Vuoto)  mossePossibili[this.riga +i][this.col] = new CasellaAttaccata(this.riga +i, this.col);
                    else if (this.isBianco == mossePossibili[this.riga +i][this.col].isBianco) flagBasso = false;
                    else {
                        mossePossibili[this.riga +i][this.col] = new CasellaAttaccata(this.riga +i, this.col);
                        flagBasso = false;
                    }
                } catch (Exception e) {}
            }

        // opzioni verso sinistra
            if (flagSin){
                try {
                    if (mossePossibili[this.riga][this.col -i] instanceof Vuoto)  mossePossibili[this.riga][this.col -i] = new CasellaAttaccata(this.riga, this.col -i);
                    else if (this.isBianco == mossePossibili[this.riga][this.col -i].isBianco) flagSin = false;
                    else {
                        mossePossibili[this.riga][this.col -i] = new CasellaAttaccata(this.riga, this.col -i);
                        flagSin = false;
                    } 
                } catch (Exception e) {}
            }
        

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
     * Restituisce il carattere identificativo della Donna.
     *
     * @return il carattere {@code 'd'}
     */
    @Override
    protected char getid() {
        return 'd';
    }

    /**
     * Restituisce il valore materiale della Donna.
     *
     * @return {@code 9.0}
     */
    @Override
    public double getValore() {
        return 9.0;
    }
}
 