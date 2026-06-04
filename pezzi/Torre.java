package progettoScacchi.pezzi;
 
import progettoScacchi.Utility;
 
/**
 * Rappresenta la Torre negli scacchi.
 * <p>
 * La Torre si muove orizzontalmente e verticalmente per un numero illimitato
 * di caselle, fino a incontrare un ostacolo. Tiene traccia del diritto
 * all'arrocco tramite il flag {@link #puoArroccare}.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 * @see Re
 */
public class Torre extends Pezzo {
 
    /**
     * {@code true} se la Torre non si è ancora mossa e può partecipare all'arrocco.
     */
    private boolean puoArroccare;
 
    /**
     * Crea una Torre con il diritto all'arrocco abilitato.
     *
     * @param isBianco {@code true} se la Torre è bianca
     * @param riga     riga iniziale (0–7)
     * @param col      colonna iniziale (0–7)
     */
    public Torre(boolean isBianco, int riga, int col) {
        super(isBianco, riga, col);
        this.puoArroccare = true;
    }
 
    /**
     * Crea una Torre specificando esplicitamente il diritto all'arrocco.
     * Usato durante il caricamento di una partita salvata.
     *
     * @param isBianco      {@code true} se la Torre è bianca
     * @param riga          riga iniziale (0–7)
     * @param col           colonna iniziale (0–7)
     * @param puoArroccare  {@code true} se la Torre può partecipare all'arrocco
     */
    public Torre(boolean isBianco, int riga, int col, boolean puoArroccare) {
        super(isBianco, riga, col);
        this.puoArroccare = puoArroccare;
    }
 
    /**
     * Costruttore di copia.
     *
     * @param altro la {@code Torre} da copiare
     */
    public Torre(Torre altro) {
        super(altro.isBianco(), altro.getRiga(), altro.getCol());
        this.puoArroccare = altro.puoArroccare;
    }
 
    /**
     * Genera tutte le mosse possibili della Torre nella posizione corrente.
     * <p>
     * La Torre si propaga nelle quattro direzioni (alto, destra, basso, sinistra)
     * finché non incontra il bordo, un pezzo alleato (escluso) o un pezzo avversario
     * (incluso come casella attaccabile).
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8
     * @return una copia della scacchiera con le caselle raggiungibili marcate come {@link CasellaAttaccata}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        boolean flagAlto = true, flagDes = true, flagBasso = true, flagSin = true;
        Pezzo[][] mossePossibili = Utility.copiaScacchiera(posizione);
 
        for (int i = 1; i < mossePossibili.length; i++) {
            if (flagAlto) { try { if (mossePossibili[this.riga-i][this.col] instanceof Vuoto) mossePossibili[this.riga-i][this.col] = new CasellaAttaccata(this.riga-i, this.col); else if (this.isBianco == mossePossibili[this.riga-i][this.col].isBianco) flagAlto = false; else { mossePossibili[this.riga-i][this.col] = new CasellaAttaccata(this.riga-i, this.col); flagAlto = false; } } catch (Exception e) {} }
            if (flagDes)  { try { if (mossePossibili[this.riga][this.col+i] instanceof Vuoto) mossePossibili[this.riga][this.col+i] = new CasellaAttaccata(this.riga, this.col+i); else if (this.isBianco == mossePossibili[this.riga][this.col+i].isBianco) flagDes = false; else { mossePossibili[this.riga][this.col+i] = new CasellaAttaccata(this.riga, this.col+i); flagDes = false; } } catch (Exception e) {} }
            if (flagBasso){ try { if (mossePossibili[this.riga+i][this.col] instanceof Vuoto) mossePossibili[this.riga+i][this.col] = new CasellaAttaccata(this.riga+i, this.col); else if (this.isBianco == mossePossibili[this.riga+i][this.col].isBianco) flagBasso = false; else { mossePossibili[this.riga+i][this.col] = new CasellaAttaccata(this.riga+i, this.col); flagBasso = false; } } catch (Exception e) {} }
            if (flagSin)  { try { if (mossePossibili[this.riga][this.col-i] instanceof Vuoto) mossePossibili[this.riga][this.col-i] = new CasellaAttaccata(this.riga, this.col-i); else if (this.isBianco == mossePossibili[this.riga][this.col-i].isBianco) flagSin = false; else { mossePossibili[this.riga][this.col-i] = new CasellaAttaccata(this.riga, this.col-i); flagSin = false; } } catch (Exception e) {} }
        }
        return mossePossibili;
    }
 
    /** @return il carattere {@code 't'} */
    @Override
    protected char getid() { return 't'; }
 
    /**
     * Indica se la Torre può partecipare all'arrocco.
     *
     * @return {@code true} se la Torre non si è mai mossa
     */
    public boolean isPuoArroccare() { return puoArroccare; }
 
    /**
     * Imposta il diritto all'arrocco della Torre.
     *
     * @param puoArroccare {@code true} per abilitare l'arrocco
     */
    public void setPuoArroccare(boolean puoArroccare) { this.puoArroccare = puoArroccare; }
 
    /**
     * Restituisce il valore materiale della Torre.
     *
     * @return {@code 5.0}
     */
    @Override
    public double getValore() { return 5.0; }
}
 