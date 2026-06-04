package progettoScacchi.pezzi;
 
/**
 * Rappresenta una casella raggiungibile da un pezzo sulla scacchiera.
 * <p>
 * {@code CasellaAttaccata} è un marcatore: viene inserito nella matrice
 * restituita da {@link Pezzo#generaMossePossibili(Pezzo[][])} e da
 * {@link Pezzo#generaMossePossibiliSottoScacco(Pezzo[][])} per indicare
 * che quella posizione è una destinazione valida per il pezzo che sta calcolando
 * le proprie mosse.
 * </p>
 * <p>
 * Non rappresenta un pezzo reale, quindi il suo valore materiale è {@code 0.0}
 * e non genera mosse proprie.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 */
public class CasellaAttaccata extends Pezzo {
 
    /**
     * Crea una nuova casella marcata come attaccata/raggiungibile.
     *
     * @param riga riga della casella (0–7)
     * @param col  colonna della casella (0–7)
     */
    public CasellaAttaccata(int riga, int col) {
        super(false, riga, col);
    }
 
    /**
     * Costruttore di copia.
     *
     * @param altro la {@code CasellaAttaccata} da copiare
     */
    public CasellaAttaccata(CasellaAttaccata altro) {
        super(altro.isBianco(), altro.getRiga(), altro.getCol());
    }
 
    /**
     * Non genera mosse: una casella attaccata non è un pezzo reale.
     *
     * @param posizione la scacchiera corrente (non utilizzata)
     * @return sempre {@code null}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        return null;
    }
 
    /**
     * Restituisce l'identificatore interno di questo tipo speciale.
     *
     * @return il carattere {@code 'x'}
     */
    @Override
    protected char getid() {
        return 'x';
    }
 
    /**
     * Restituisce il valore materiale, che è zero poiché non è un pezzo reale.
     *
     * @return {@code 0.0}
     */
    @Override
    public double getValore() {
        return 0.0d;
    }
} 
