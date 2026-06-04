package progettoScacchi;

import java.util.ArrayList;

import progettoScacchi.pezzi.*;

/**
 * Implementa l'intelligenza artificiale per il giocatore avversario.
 * <p>
 * Il Bot utilizza l'algoritmo <em>Minimax con potatura Alpha-Beta</em> per
 * scegliere la mossa migliore fino a una profondità configurabile.
 * La funzione di valutazione tiene conto del valore materiale dei pezzi,
 * del controllo del centro della scacchiera e dell'avanzamento dei pedoni.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Scacchiera
 * @see Utility
 */
public class Bot {

    /**
     * Profondità massima di ricerca dell'algoritmo Minimax.
     * Valori più alti producono un gioco migliore ma aumentano il tempo di calcolo.
     */
    private int profondita;

    /** Istanza della scacchiera usata internamente per le valutazioni. */
    private Scacchiera scacchiera;
    
    /**
     * Crea un nuovo Bot con la profondità di ricerca specificata.
     *
     * @param profondita il numero massimo di mosse in avanti da analizzare
     */
    public Bot(int profondita) {
        this.profondita = profondita;
    }

    /**
     * Assegna un punteggio numerico alla posizione corrente della scacchiera.
     * <p>
     * Il punteggio è positivo quando il bianco è in vantaggio e negativo quando
     * è in vantaggio il nero. La valutazione considera:
     * <ul>
     *   <li>Valore materiale di ogni pezzo.</li>
     *   <li>Bonus di posizione per il controllo del centro (caselle e3–e5, d3–d5
     *       ricevono un bonus maggiore).</li>
     *   <li>Avanzamento dei pedoni: un pedone più avanzato vale leggermente di più.</li>
     *   <li>Malus/bonus per lo scacco attivo.</li>
     *   <li>Condizioni terminali: scacco matto (+/-100000), stallo o patta (0).</li>
     * </ul>
     * </p>
     *
     * @param mappa          la posizione da valutare come matrice 8×8
     * @param toccaAlbianco  {@code true} se è il turno del bianco nella posizione da valutare
     * @return il punteggio numerico della posizione
     */
    private double valutaPosizione(Pezzo[][] mappa , boolean toccaAlbianco){
        scacchiera = new Scacchiera(mappa);

        if (creaTutteLeMosse(mappa, toccaAlbianco).isEmpty()) {
            if (scacchiera.checkForScacco()) return toccaAlbianco ? -100000 : 100000;
            else return 0; 
        }       

        if (scacchiera.checkForPatta()) return 0;
        if (scacchiera.checkForTripliceRipetizione()) return 0;

        double pezziBianchi = 0;
        double pezziNeri = 0;

        for (int i = 0; i < mappa.length; i++) {
            for (int j = 0; j < mappa.length; j++) {
                Pezzo p = mappa[i][j];
                if (mappa[i][j] instanceof Vuoto) continue;

                double val = p.getValore();

                if ((i == 3 || i == 4) && (j == 3 || j == 4)){
                    val += 0.3;
                } else if ((i >= 2 && i <= 5) && (j >= 2 && j <= 5)){
                    val += 0.1;
                }

                if (p instanceof Pedone){
                    if (p.isBianco()){
                        val += (6 - i) * 0.05;
                    }
                    else {
                        val += (i - 1) * 0.05;
                    }
                }

                if (p.isBianco()) pezziBianchi += val;
                else pezziNeri += val;

            }
        }

        double punteggioBase = pezziBianchi - pezziNeri;

        if (scacchiera.checkForScacco()) {
            if (toccaAlbianco) {
                punteggioBase -= 1; 
            } else {
                punteggioBase += 1; 
            }
        }
        
        return punteggioBase;
    }

    /**
     * Implementa l'algoritmo Minimax con potatura Alpha-Beta.
     * <p>
     * Esplora ricorsivamente l'albero delle mosse fino alla profondità indicata.
     * Il bianco massimizza il punteggio, il nero lo minimizza. La potatura
     * alpha-beta elimina i rami che non possono influenzare il risultato finale,
     * riducendo il numero di nodi esplorati.
     * </p>
     *
     * @param posizione      la posizione corrente come matrice 8×8
     * @param alpha          il valore alpha per la potatura (massimo garantito al bianco)
     * @param beta           il valore beta per la potatura (minimo garantito al nero)
     * @param profondita     la profondità di ricerca rimanente
     * @param toccaAlbianco  {@code true} se è il turno del bianco
     * @return il punteggio Minimax della posizione
     */
    private double miniMax(Pezzo[][] posizione ,double alpha , double beta, int profondita , boolean toccaAlbianco){   
        if (profondita == 0) return valutaPosizione(posizione,toccaAlbianco);
        
        ArrayList<Pezzo[][]> tutteLeMosse = creaTutteLeMosse(posizione, toccaAlbianco);
    
        if (tutteLeMosse.isEmpty()) {
            return valutaPosizione(posizione, toccaAlbianco); 
        }

        if (toccaAlbianco){
            double maxVal = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < tutteLeMosse.size(); i++) {
                Pezzo[][] mossaAttuale = Utility.copiaScacchiera(tutteLeMosse.get(i));

                double val = miniMax(mossaAttuale, alpha , beta , profondita -1, false);

                maxVal = Math.max(val , maxVal);
                alpha = Math.max(val, alpha);
                if (beta <= alpha) break;
            }
            return maxVal;
        }
        else {
            double minVal = Double.POSITIVE_INFINITY;

            for (int i = 0; i < tutteLeMosse.size(); i++) {
                Pezzo[][] mossaAttuale = Utility.copiaScacchiera(tutteLeMosse.get(i));

                double val = miniMax(mossaAttuale, alpha , beta , profondita -1, true);

                minVal = Math.min(val , minVal);
                beta = Math.min(val, beta);
                if (beta <= alpha) break;
            }

            return minVal;
        }

    }

    /**
     * Trova la mossa migliore disponibile per il colore specificato.
     * <p>
     * Genera tutte le mosse legali, le valuta tramite {@link #miniMax} e
     * restituisce la posizione risultante dalla mossa con il punteggio migliore.
     * Il bianco cerca il massimo, il nero cerca il minimo.
     * </p>
     *
     * @param posizione     la posizione corrente come matrice 8×8
     * @param toccaAlbianco {@code true} se deve muovere il bianco
     * @return la matrice 8×8 risultante dalla mossa migliore,
     *         o {@code posizione} invariata se non ci sono mosse disponibili
     */
    public Pezzo[][] trovaPosMigliore(Pezzo[][] posizione ,boolean toccaAlbianco){

        ArrayList<Pezzo[][]> tutte = creaTutteLeMosse(posizione, toccaAlbianco);
        Pezzo[][] migliore = null;

        if (tutte.isEmpty()) return posizione;

        if (toccaAlbianco){
            double valMigliore = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < tutte.size(); i++) {
                Pezzo[][] mossaAttuale = Utility.copiaScacchiera(tutte.get(i));
                double val = miniMax(mossaAttuale, Double.NEGATIVE_INFINITY , Double.POSITIVE_INFINITY , profondita -1, false);
                if (val > valMigliore){
                    valMigliore = val;
                    migliore = Utility.copiaScacchiera(mossaAttuale);
                }
            }
            
        }
        else {
            double valMigliore = Double.POSITIVE_INFINITY;
            for (int i = 0; i < tutte.size(); i++) {
                Pezzo[][] mossaAttuale = Utility.copiaScacchiera(tutte.get(i));
                double val = miniMax(mossaAttuale, Double.NEGATIVE_INFINITY , Double.POSITIVE_INFINITY , profondita -1, true);
                if (val < valMigliore){
                    valMigliore = val;
                    migliore = Utility.copiaScacchiera(mossaAttuale);
                }
            }
            
        }
        return migliore;
    }

    /**
     * Genera tutte le posizioni legali raggiungibili in una mossa dal colore specificato.
     * <p>
     * Per ogni pezzo del colore attivo, vengono calcolate le mosse legali
     * (filtrando quelle che lascerebbero il re sotto scacco). In caso di promozione
     * di un pedone vengono aggiunte quattro varianti (Donna, Torre, Alfiere, Cavallo).
     * </p>
     *
     * @param posizione     la posizione corrente come matrice 8×8
     * @param toccaAlbianco {@code true} se è il turno del bianco
     * @return una lista di scacchiere, ciascuna risultante da una mossa legale
     */
    private ArrayList<Pezzo[][]> creaTutteLeMosse(Pezzo[][] posizione ,boolean toccaAlbianco){

        ArrayList<Pezzo[][]> tutteLeMosse = new ArrayList<>();

        for (int i = 0; i < posizione.length; i++) {
            for (int j = 0; j < posizione.length; j++) {
               
                Pezzo p = posizione[i][j];
                if (p instanceof Vuoto) continue;
                if (p.isBianco() == toccaAlbianco){
                    Pezzo[][] mp = p.generaMossePossibiliSottoScacco(posizione);

                    for (int k = 0; k < mp.length; k++) {
                        for (int l = 0; l < mp.length; l++) {
                            Scacchiera s = new Scacchiera(posizione);

                            if (mp[k][l] instanceof CasellaAttaccata){
                                int vecchiaRiga = p.getRiga();
                                int vecchiaCol = p.getCol();

                                s.muovi(vecchiaRiga, vecchiaCol, k, l , true);

                                if (p instanceof Pedone && (k == 0 || k == 7)){
                                    s.promozione(k, l, new Donna(toccaAlbianco, k, l));
                                    tutteLeMosse.add(Utility.copiaScacchiera(s.getScacchiera()));

                                    s.promozione(k, l, new Torre(toccaAlbianco, k, l));
                                    tutteLeMosse.add(Utility.copiaScacchiera(s.getScacchiera()));

                                    s.promozione(k, l, new Alfiere(toccaAlbianco, k, l));
                                    tutteLeMosse.add(Utility.copiaScacchiera(s.getScacchiera()));

                                    s.promozione(k, l, new Cavallo(toccaAlbianco, k, l));
                                    tutteLeMosse.add(Utility.copiaScacchiera(s.getScacchiera()));

                                    continue;
                                }
                                tutteLeMosse.add(Utility.copiaScacchiera(s.getScacchiera()));
                                
                            }
                        }
                    }
                }
            }
        }
        return tutteLeMosse;
    }

    /**
     * Restituisce la profondità di ricerca configurata per questo Bot.
     *
     * @return la profondità Minimax
     */
    public int getProfondita() {
        return profondita;
    }

}

 