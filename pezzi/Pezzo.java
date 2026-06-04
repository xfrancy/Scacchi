package progettoScacchi.pezzi;
 
import progettoScacchi.Scacchiera;
import progettoScacchi.Utility;
 
/**
 * Classe astratta che rappresenta un generico pezzo degli scacchi.
 * <p>
 * Ogni pezzo è caratterizzato da una posizione sulla scacchiera (riga e colonna),
 * dal colore (bianco o nero) e da un identificatore alfabetico.
 * Le sottoclassi concrete devono implementare la logica di generazione
 * delle mosse possibili e fornire il valore materiale del pezzo.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 */
public abstract class Pezzo {
 
    /** Carattere identificativo del pezzo (maiuscolo = bianco, minuscolo = nero). */
    protected char nome;
 
    /** Riga corrente del pezzo sulla scacchiera (0–7). */
    protected int riga;
 
    /** Colonna corrente del pezzo sulla scacchiera (0–7). */
    protected int col;
 
    /** {@code true} se il pezzo appartiene al giocatore bianco, {@code false} se nero. */
    protected boolean isBianco;
 
    /**
     * Costruisce un nuovo pezzo con colore e posizione specificati.
     * Il carattere {@code nome} viene impostato automaticamente: maiuscolo per il bianco,
     * minuscolo per il nero.
     *
     * @param isBianco {@code true} se il pezzo è bianco
     * @param riga     riga iniziale sulla scacchiera (0–7)
     * @param col      colonna iniziale sulla scacchiera (0–7)
     */
    public Pezzo(boolean isBianco, int riga, int col) {
        this.riga = riga;
        this.col = col;
        this.isBianco = isBianco;
        this.nome = (isBianco) ? Character.toUpperCase(getid()) : getid();
    }
 
    /**
     * Restituisce il valore materiale del pezzo, usato dalla valutazione del Bot.
     *
     * @return valore numerico del pezzo (es. 1.0 per Pedone, 9.0 per Donna)
     */
    public abstract double getValore();
 
    /**
     * Restituisce il carattere identificativo minuscolo del pezzo
     * (es. {@code 'p'} per Pedone, {@code 'r'} per Re).
     *
     * @return carattere identificativo del tipo di pezzo
     */
    protected abstract char getid();
 
    /**
     * Genera tutte le mosse astrattamente possibili per questo pezzo
     * nella posizione corrente della scacchiera, senza verificare se
     * il re rimane sotto scacco.
     * <p>
     * Le caselle raggiungibili vengono marcate con istanze di {@link CasellaAttaccata}.
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8 di {@link Pezzo}
     * @return una copia della scacchiera con le caselle raggiungibili marcate
     */
    public abstract Pezzo[][] generaMossePossibili(Pezzo[][] posizione);
 
    /**
     * Genera le mosse legali del pezzo filtrando quelle che lascerebbero
     * il proprio re sotto scacco.
     * <p>
     * Per ogni mossa candidata prodotta da {@link #generaMossePossibili(Pezzo[][])},
     * esegue una simulazione e verifica tramite {@link Scacchiera#muoviCheckPerScacco}
     * se il re risulta esposto. Solo le mosse sicure vengono incluse nel risultato.
     * </p>
     *
     * @param posizione la scacchiera corrente come matrice 8×8 di {@link Pezzo}
     * @return una copia della scacchiera con le sole mosse legali marcate come {@link CasellaAttaccata}
     */
    public Pezzo[][] generaMossePossibiliSottoScacco(Pezzo[][] posizione) {
        Scacchiera prove = new Scacchiera(posizione);
        Pezzo[][] mpMie = generaMossePossibili(posizione);
        Pezzo[][] mpControScacco = Utility.copiaScacchiera(posizione);
 
        for (int i = 0; i < mpMie.length; i++) {
            for (int j = 0; j < mpMie[i].length; j++) {
                if (mpMie[i][j] instanceof CasellaAttaccata) {
                    if (!prove.muoviCheckPerScacco(this.riga, this.col, i, j)) {
                        mpControScacco[i][j] = new CasellaAttaccata(i, j);
                    } else if (prove.isScaccoPerBianco() == isBianco) {
                        mpControScacco[i][j] = new CasellaAttaccata(i, j);
                    }
                }
            }
        }
        return mpControScacco;
    }
 
    /**
     * Aggiorna la posizione del pezzo sulla scacchiera e gestisce
     * gli effetti collaterali specifici del tipo di pezzo:
     * <ul>
     *   <li>{@link Pedone}: disabilita la prima mossa e abilita l'en passant se la mossa è doppia.</li>
     *   <li>{@link Torre}: revoca il diritto all'arrocco.</li>
     *   <li>{@link Re}: revoca il diritto all'arrocco.</li>
     * </ul>
     *
     * @param riga nuova riga di destinazione (0–7)
     * @param col  nuova colonna di destinazione (0–7)
     */
    public void muovi(int riga, int col) {
        if (this instanceof Pedone p) {
            p.setPrimaMossa(false);
            if (Math.abs(this.riga - riga) == 2)
                p.setEnPassantabile(true);
        }
        if (this instanceof Torre t) t.setPuoArroccare(false);
        if (this instanceof Re r) r.setPuoArroccare(false);
        this.riga = riga;
        this.col = col;
    }
 
    /**
     * Confronta questo pezzo con un altro in base a nome, riga, colonna e colore.
     *
     * @param obj l'oggetto da confrontare
     * @return {@code true} se i due pezzi sono identici per tipo e posizione
     */
    @Override
    public boolean equals(Object obj) {
        Pezzo other = (Pezzo) obj;
        if (nome != other.nome) return false;
        if (riga != other.riga) return false;
        if (col != other.col) return false;
        if (isBianco != other.isBianco) return false;
        return true;
    }
 
    /**
     * Restituisce la riga corrente del pezzo.
     *
     * @return indice di riga (0–7)
     */
    public int getRiga() { return riga; }
 
    /**
     * Restituisce la colonna corrente del pezzo.
     *
     * @return indice di colonna (0–7)
     */
    public int getCol() { return col; }
 
    /**
     * Indica se il pezzo è bianco.
     *
     * @return {@code true} se il pezzo è bianco
     */
    public boolean isBianco() { return isBianco; }
 
    /**
     * Restituisce il carattere identificativo del pezzo
     * (maiuscolo per il bianco, minuscolo per il nero).
     *
     * @return carattere nome del pezzo
     */
    public char getNome() { return nome; }
}
 