package progettoScacchi.pezzi;

import progettoScacchi.Utility;

/**
 * Rappresenta il Re negli scacchi.
 * <p>
 * Il Re si muove di una casella alla volta in tutte e otto le direzioni.
 * Gestisce il diritto all'arrocco tramite il flag {@link #puoArroccare}:
 * se non si è ancora mosso e la Torre corrispondente è anch'essa nella
 * posizione originale, il Re può eseguire l'arrocco (lato corto o lato lungo).
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 * @see Torre
 */
public class Re extends Pezzo {

    /**
     * {@code true} se il Re non si è ancora mosso e può partecipare all'arrocco.
     */
    private boolean puoArroccare;

    /**
     * Crea un Re con il diritto all'arrocco abilitato.
     *
     * @param isBianco {@code true} se il Re è bianco
     * @param riga     riga iniziale (0–7)
     * @param col      colonna iniziale (0–7)
     */
    public Re(boolean isBianco, int riga, int col) {
        super(isBianco, riga, col);
        this.puoArroccare = true;
    }

    /**
     * Crea un Re specificando esplicitamente il diritto all'arrocco.
     * Usato durante il caricamento di una partita salvata.
     *
     * @param isBianco     {@code true} se il Re è bianco
     * @param riga         riga iniziale (0–7)
     * @param col          colonna iniziale (0–7)
     * @param puoArroccare {@code true} se il Re può ancora eseguire l'arrocco
     */
    public Re(boolean isBianco, int riga, int col , boolean puoArroccare) {
        super(isBianco, riga, col);
        this.puoArroccare = puoArroccare;
    }

    /**
     * Costruttore di copia.
     *
     * @param altro il {@code Re} da copiare
     */
    public Re(Re altro) {
        super(altro.isBianco(),altro.getRiga(), altro.getCol());
        this.puoArroccare = altro.puoArroccare;
    }

    /**
     * Genera tutte le mosse possibili del Re nella posizione corrente.
     * <p>
     * Sono incluse le otto caselle adiacenti (se vuote o occupate da avversari)
     * e, se le condizioni lo permettono, le mosse di arrocco lato corto e lato lungo
     * per entrambi i colori. L'arrocco è disponibile se il Re e la Torre corrispondente
     * non si sono mai mossi e le caselle intermedie sono libere.
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8
     * @return una copia della scacchiera con le caselle raggiungibili marcate come {@link CasellaAttaccata}
     */
    @Override
    public Pezzo[][] generaMossePossibili(Pezzo[][] posizione) {
        Pezzo[][] mossePossibili = Utility.copiaScacchiera(posizione);

        // opzioni attorno a lui
        for (int i = this.riga - 1; i <= this.riga + 1; i++) {
            for (int j = this.col - 1; j <= this.col + 1; j++) {
                try {
                    if (i == this.riga && j == this.col) continue;
                    if (mossePossibili[i][j] instanceof Vuoto)  mossePossibili[i][j] = new CasellaAttaccata(i, j);
                    else if (this.isBianco == mossePossibili[i][j].isBianco) continue;
                    else {
                        mossePossibili[i][j] = new CasellaAttaccata(i, j);
                        continue;
                    }
                } catch (Exception e) {}
            }
        }

        // possibile arrocco lato corto (bianco)
        if (puoArroccare && posizione[7][7] instanceof Torre t && t.isPuoArroccare() && this.isBianco){
            if (posizione[7][6] instanceof Vuoto && posizione[7][5] instanceof Vuoto)
                mossePossibili[7][7] = new CasellaAttaccata(7, 7);
        }

        // possibile arrocco lato lungo (bianco)
        if (puoArroccare && posizione[7][0] instanceof Torre t && t.isPuoArroccare() && this.isBianco){
            if (posizione[7][1] instanceof Vuoto && posizione[7][2] instanceof Vuoto && posizione[7][3] instanceof Vuoto)
                mossePossibili[7][0] = new CasellaAttaccata(7, 0);
        }

        // possibile arrocco lato corto (nero)
        if (puoArroccare && posizione[0][7] instanceof Torre t && t.isPuoArroccare() && !this.isBianco){
            if (posizione[0][6] instanceof Vuoto && posizione[0][5] instanceof Vuoto)
                mossePossibili[0][7] = new CasellaAttaccata(0, 7);
        }

        // possibile arrocco lato lungo (nero)
        if (puoArroccare && posizione[0][0] instanceof Torre t && t.isPuoArroccare() && !this.isBianco){
            if (posizione[0][1] instanceof Vuoto && posizione[0][2] instanceof Vuoto && posizione[0][3] instanceof Vuoto)
                mossePossibili[0][0] = new CasellaAttaccata(0, 0);
        }

        return mossePossibili;
    }

    /**
     * Restituisce il carattere identificativo del Re.
     *
     * @return il carattere {@code 'r'}
     */
    @Override
    protected char getid() {
        return 'r';
    }

    /**
     * Indica se il Re può partecipare all'arrocco.
     *
     * @return {@code true} se il Re non si è mai mosso
     */
    public boolean isPuoArroccare() {
        return puoArroccare;
    }

    /**
     * Imposta il diritto all'arrocco del Re.
     *
     * @param puoArroccare {@code true} per abilitare l'arrocco
     */
    public void setPuoArroccare(boolean puoArroccare) {
        this.puoArroccare = puoArroccare;
    }

    /**
     * Restituisce il valore materiale del Re.
     * Il valore elevato garantisce che la sua cattura sia trattata come
     * condizione terminale dall'algoritmo di valutazione del {@link progettoScacchi.Bot}.
     *
     * @return {@code 1000.0}
     */
    @Override
    public double getValore() {
        return 1000.0;
    }
}
 