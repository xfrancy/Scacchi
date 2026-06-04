package progettoScacchi.pezzi;
 
/**
 * Rappresenta una casella vuota della scacchiera.
 * <p>
 * {@code Vuoto} viene usato per popolare le celle della matrice di gioco
 * che non contengono alcun pezzo reale. Permette di semplificare i controlli
 * sulle mosse (basta verificare {@code instanceof Vuoto}) senza dover
 * gestire valori {@code null}.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 */
public class Vuoto extends Pezzo {
 
    /**
     * Crea una casella vuota alla posizione specificata.
     *
     * @param riga riga della casella (0–7)
     * @param col  colonna della casella (0–7)
     */
    public Vuoto(int riga, int col) {
        super(false, riga, col);
    }
 
    /**
     * Costruttore di copia.
     *
     * @param altro il {@code Vuoto} da copiare
     */
    public Vuoto(Vuoto altro) {
        super(altro.isBianco(), altro.getRiga(), altro.getCol());
    }
 
    /**
     * Una casella vuota non genera mosse.
     *
     * @param posizione la scacchiera corrente (non utilizzata)
     * @return sempre {@code null}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        return null;
    }
 
    /**
     * Restituisce il carattere identificativo per la casella vuota.
     *
     * @return il carattere {@code ' '} (spazio)
     */
    @Override
    protected char getid() {
        return ' ';
    }
 
    /**
     * Una casella vuota non ha valore materiale.
     *
     * @return {@code 0.0}
     */
    @Override
    public double getValore() {
        return 0.0d;
    }
}
 