package progettoScacchi;

import progettoScacchi.pezzi.*;

/**
 * Classe di utilità con metodi statici di supporto al gioco degli scacchi.
 * <p>
 * Fornisce operazioni comuni riutilizzate da più componenti del sistema,
 * come la copia profonda della scacchiera.
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 */
public class Utility {

    /**
     * Crea una copia profonda della scacchiera fornita.
     * <p>
     * Ogni pezzo viene istanziato tramite il proprio costruttore di copia,
     * garantendo che la matrice restituita sia completamente indipendente
     * dall'originale. Questo è fondamentale per le simulazioni del {@link Bot}
     * e per il controllo dello scacco in {@link progettoScacchi.pezzi.Pezzo#generaMossePossibiliSottoScacco}.
     * </p>
     *
     * @param scacc la scacchiera da copiare (matrice 8×8 di {@link Pezzo})
     * @return una nuova matrice 8×8 con copie indipendenti di tutti i pezzi
     */
    public static Pezzo[][] copiaScacchiera(Pezzo[][] scacc){
        Pezzo[][] copia = new Pezzo[8][8];
        for (int i = 0; i < copia.length; i++) {
            for (int j = 0; j < copia.length; j++) {
                Pezzo pez = scacc[i][j];
                if (pez instanceof Pedone p) copia[i][j] = new Pedone(p);
                else if (pez instanceof Cavallo p) copia[i][j] = new Cavallo(p);
                else if (pez instanceof Alfiere p) copia[i][j] = new Alfiere(p);
                else if (pez instanceof Donna p) copia[i][j] = new Donna(p);
                else if (pez instanceof Re p) copia[i][j] = new Re(p);
                else if (pez instanceof Torre p) copia[i][j] = new Torre(p);
                else if (pez instanceof CasellaAttaccata p) copia[i][j] = new CasellaAttaccata(p);
                else copia[i][j] = new Vuoto((Vuoto) pez);
            }
        }
        return copia;
    }
}


 