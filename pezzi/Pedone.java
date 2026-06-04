package progettoScacchi.pezzi;
 
import progettoScacchi.Utility;
 
/**
 * Rappresenta il Pedone negli scacchi.
 * <p>
 * Il Pedone avanza di una casella alla volta (o di due alla prima mossa),
 * cattura in diagonale e supporta la regola dell'en passant.
 * Quando raggiunge l'ultima traversa avviene la promozione, gestita dalla
 * classe {@link progettoScacchi.Scacchiera}.
 * </p>
 *
 * <p><b>Regole implementate:</b></p>
 * <ul>
 *   <li>Avanzamento singolo o doppio (solo alla prima mossa).</li>
 *   <li>Cattura diagonale di pezzi avversari.</li>
 *   <li>En passant: il Pedone può catturare un Pedone avversario che ha
 *       appena avanzato di due caselle ({@link #enPassantabile}).</li>
 * </ul>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 */
public class Pedone extends Pezzo {
 
    /**
     * {@code true} se il Pedone non si è ancora mosso e può avanzare di due caselle.
     */
    private boolean primaMossa;
 
    /**
     * {@code true} se questo Pedone ha appena avanzato di due caselle e
     * può essere catturato en passant dall'avversario nel turno successivo.
     */
    private boolean enPassantabile;
 
    /**
     * Crea un Pedone con la prima mossa abilitata.
     *
     * @param isBianco {@code true} se il Pedone è bianco
     * @param riga     riga iniziale (0–7)
     * @param col      colonna iniziale (0–7)
     */
    public Pedone(boolean isBianco, int riga, int col) {
        super(isBianco, riga, col);
        this.primaMossa = true;
        this.enPassantabile = false;
    }
 
    /**
     * Costruttore di copia.
     *
     * @param altro il {@code Pedone} da copiare
     */
    public Pedone(Pedone altro) {
        super(altro.isBianco(), altro.getRiga(), altro.getCol());
        this.primaMossa = altro.primaMossa;
        this.enPassantabile = altro.enPassantabile;
    }
 
    /**
     * Crea un Pedone specificando esplicitamente se la prima mossa è ancora disponibile.
     * Usato durante il caricamento di una partita salvata.
     *
     * @param isBianco   {@code true} se il Pedone è bianco
     * @param riga       riga iniziale (0–7)
     * @param col        colonna iniziale (0–7)
     * @param primaMossa {@code true} se il Pedone non si è ancora mosso
     */
    public Pedone(boolean isBianco, int riga, int col, boolean primaMossa) {
        super(isBianco, riga, col);
        this.primaMossa = primaMossa;
        this.enPassantabile = false;
    }
 
    /**
     * Genera tutte le mosse possibili del Pedone nella posizione corrente.
     * <p>
     * Le mosse calcolate includono:
     * <ul>
     *   <li>Avanzamento di una casella (se libera).</li>
     *   <li>Avanzamento di due caselle (se prima mossa e casella libera).</li>
     *   <li>Cattura diagonale di un pezzo avversario.</li>
     *   <li>En passant verso sinistra o destra, se applicabile.</li>
     * </ul>
     * La direzione di avanzamento è verso l'alto (righe decrescenti) per il bianco
     * e verso il basso (righe crescenti) per il nero.
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8
     * @return una copia della scacchiera con le caselle raggiungibili marcate come {@link CasellaAttaccata}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        Pezzo[][] mossePossibili = Utility.copiaScacchiera(posizione);
 
        if (this.isBianco) {
            try {
                if (mossePossibili[this.riga - 1][this.col] instanceof Vuoto) {
                    mossePossibili[this.riga - 1][this.col] = new CasellaAttaccata(this.riga - 1, this.col);
                    if (this.primaMossa && mossePossibili[this.riga - 2][this.col] instanceof Vuoto)
                        mossePossibili[this.riga - 2][this.col] = new CasellaAttaccata(this.riga - 2, this.col);
                }
            } catch (Exception e) {}
        } else {
            try {
                if (mossePossibili[this.riga + 1][this.col] instanceof Vuoto) {
                    mossePossibili[this.riga + 1][this.col] = new CasellaAttaccata(this.riga + 1, this.col);
                    if (this.primaMossa && mossePossibili[this.riga + 2][this.col] instanceof Vuoto)
                        mossePossibili[this.riga + 2][this.col] = new CasellaAttaccata(this.riga + 2, this.col);
                }
            } catch (Exception e) {}
        }
 
        // cattura diagonale
        if (this.isBianco) {
            try { if (!(mossePossibili[this.riga-1][this.col+1] instanceof Vuoto) && !mossePossibili[this.riga-1][this.col+1].isBianco) mossePossibili[this.riga-1][this.col+1] = new CasellaAttaccata(this.riga-1, this.col+1); } catch (Exception e) {}
            try { if (!(mossePossibili[this.riga-1][this.col-1] instanceof Vuoto) && !mossePossibili[this.riga-1][this.col-1].isBianco) mossePossibili[this.riga-1][this.col-1] = new CasellaAttaccata(this.riga-1, this.col-1); } catch (Exception e) {}
        } else {
            try { if (!(mossePossibili[this.riga+1][this.col+1] instanceof Vuoto) &&  mossePossibili[this.riga+1][this.col+1].isBianco) mossePossibili[this.riga+1][this.col+1] = new CasellaAttaccata(this.riga+1, this.col+1); } catch (Exception e) {}
            try { if (!(mossePossibili[this.riga+1][this.col-1] instanceof Vuoto) &&  mossePossibili[this.riga+1][this.col-1].isBianco) mossePossibili[this.riga+1][this.col-1] = new CasellaAttaccata(this.riga+1, this.col-1); } catch (Exception e) {}
        }
 
        // en passant
        if (this.isBianco) {
            try { if (mossePossibili[this.riga][this.col+1] instanceof Pedone p && p.enPassantabile) mossePossibili[this.riga-1][this.col+1] = new CasellaAttaccata(this.riga-1, this.col+1); } catch (Exception e) {}
            try { if (mossePossibili[this.riga][this.col-1] instanceof Pedone p && p.enPassantabile) mossePossibili[this.riga-1][this.col-1] = new CasellaAttaccata(this.riga-1, this.col-1); } catch (Exception e) {}
        } else {
            try { if (mossePossibili[this.riga][this.col+1] instanceof Pedone p && p.enPassantabile) mossePossibili[this.riga+1][this.col+1] = new CasellaAttaccata(this.riga+1, this.col+1); } catch (Exception e) {}
            try { if (mossePossibili[this.riga][this.col-1] instanceof Pedone p && p.enPassantabile) mossePossibili[this.riga+1][this.col-1] = new CasellaAttaccata(this.riga+1, this.col-1); } catch (Exception e) {}
        }
 
        return mossePossibili;
    }
 
    /** @return il carattere {@code 'p'} */
    @Override
    protected char getid() { return 'p'; }
 
    /**
     * Restituisce il valore materiale del Pedone.
     *
     * @return {@code 1.0}
     */
    @Override
    public double getValore() { return 1.0; }
 
    /**
     * Imposta lo stato della prima mossa.
     *
     * @param primaMossa {@code true} se il Pedone non si è ancora mosso
     */
    public void setPrimaMossa(boolean primaMossa) { this.primaMossa = primaMossa; }
 
    /**
     * Indica se questo Pedone è catturabile en passant.
     *
     * @return {@code true} se il Pedone ha appena avanzato di due caselle
     */
    public boolean isEnPassantabile() { return enPassantabile; }
 
    /**
     * Imposta se questo Pedone è catturabile en passant.
     *
     * @param enPassantabile {@code true} per abilitare la cattura en passant
     */
    public void setEnPassantabile(boolean enPassantabile) { this.enPassantabile = enPassantabile; }
}
 