package progettoScacchi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import javax.swing.JOptionPane;

import progettoScacchi.pezzi.*;

/**
 * Rappresenta la scacchiera e gestisce le regole di gioco.
 * <p>
 * Mantiene la matrice 8×8 dei pezzi, il contatore dei turni e lo stato
 * della partita. Implementa:
 * <ul>
 *   <li>Movimento dei pezzi con gestione dell'en passant e della promozione.</li>
 *   <li>Arrocco lato corto e lato lungo.</li>
 *   <li>Rilevamento dello scacco.</li>
 *   <li>Condizioni di fine partita: scacco matto, stallo, patta per 50 mosse,
 *       patta per triplice ripetizione.</li>
 * </ul>
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Pezzo
 * @see Bot
 */
public class Scacchiera {

    /** Numero del turno corrente (parte da 1, incrementato a ogni mossa). */
    private int turno = 1;

    /** Matrice 8×8 che rappresenta la posizione corrente dei pezzi. */
    private Pezzo[][] scacchiera;

    /**
     * {@code true} se l'ultimo scacco rilevato è a carico del giocatore bianco.
     * Aggiornato da {@link #checkForScacco()}.
     */
    private boolean scaccoPerBianco;

    /** Riga del pedone che può essere catturato en passant, o {@code -1} se non applicabile. */
    private int rigaEnpassant = -1;

    /** Colonna del pedone che può essere catturato en passant, o {@code -1} se non applicabile. */
    private int colEnpassant = -1;

    /**
     * Numero del turno dell'ultima mossa "interessante" (cattura o avanzamento di pedone).
     * Usato per il controllo della regola delle 50 mosse.
     */
    private int ultimoTurnoInteressante;

    /**
     * Crea una scacchiera con la posizione iniziale standard degli scacchi.
     */
    public Scacchiera() {
        this.scacchiera = generaMappa();
    }

    /**
     * Crea una scacchiera a partire da una posizione già definita.
     * La matrice fornita viene copiata in profondità.
     *
     * @param scacchiera la posizione di partenza come matrice 8×8 di {@link Pezzo}
     */
    public Scacchiera(Pezzo[][] scacchiera) {
        this.scacchiera = Utility.copiaScacchiera(scacchiera);
    }

    /**
     * Sostituisce la posizione corrente con quella fornita (copia profonda).
     *
     * @param nuova la nuova matrice 8×8 da impostare
     */
    public void impostaScacchiera(Pezzo[][] nuova){
        this.scacchiera = Utility.copiaScacchiera(nuova);
    }

    /**
     * Genera la mappa con la disposizione iniziale standard dei pezzi.
     *
     * @return una matrice 8×8 con i pezzi nelle posizioni di partenza
     */
    private Pezzo[][] generaMappa(){
        Pezzo[][] mappaGenerata = new Pezzo[8][8];
        mappaGenerata[0][0] = new Torre(false, 0, 0);
        mappaGenerata[0][1] = new Cavallo(false, 0, 1); 
        mappaGenerata[0][2] = new Alfiere(false, 0, 2); 
        mappaGenerata[0][3] = new Donna(false, 0, 3); 
        mappaGenerata[0][4] = new Re(false, 0, 4); 
        mappaGenerata[0][5] = new Alfiere(false, 0, 5); 
        mappaGenerata[0][6] = new Cavallo(false, 0, 6); 
        mappaGenerata[0][7] = new Torre(false, 0, 7); 

        mappaGenerata[7][0] = new Torre(true, 7, 0);
        mappaGenerata[7][1] = new Cavallo(true, 7, 1); 
        mappaGenerata[7][2] = new Alfiere(true, 7, 2); 
        mappaGenerata[7][3] = new Donna(true, 7, 3); 
        mappaGenerata[7][4] = new Re(true, 7, 4); 
        mappaGenerata[7][5] = new Alfiere(true, 7, 5); 
        mappaGenerata[7][6] = new Cavallo(true, 7, 6); 
        mappaGenerata[7][7] = new Torre(true, 7, 7); 

        for (int i = 0; i < mappaGenerata.length; i++) {
            mappaGenerata[1][i] = new Pedone(false, 1, i);
            mappaGenerata[6][i] = new Pedone(true, 6, i);
            for (int j = 2; j < 6; j++) {
                mappaGenerata[j][i] = new Vuoto(j, i);
            }
        }
        return mappaGenerata;
    }

    /**
     * Verifica se la posizione corrente è già apparsa almeno tre volte nella partita
     * (patta per triplice ripetizione).
     * <p>
     * Il confronto avviene leggendo i file di salvataggio della partita corrente
     * e contando quanti turni sono byte-identici a quello corrente.
     * </p>
     *
     * @return {@code true} se la posizione si è ripetuta tre o più volte
     */
    public boolean checkForTripliceRipetizione(){
        long count = 0;
        Path turnoCorrente = Paths.get("progettoScacchi/salvataggi/partita" + (Main.getNumeroPartita() -1) + "/turno" + (turno));
        Path cartella = Paths.get("progettoScacchi/salvataggi/partita" + (Main.getNumeroPartita() -1));

        try {
            count = contaFileUgualiA(cartella, turnoCorrente);
        } catch (IOException e) {}

        if (count == 3) return true;
        return false;
    }

    /**
     * Conta quanti file nella cartella sono identici (byte per byte) al file di riferimento.
     *
     * @param cartella       la cartella in cui cercare
     * @param fileRiferimento il file da confrontare
     * @return il numero di file identici al riferimento
     * @throws IOException in caso di errori di I/O
     */
    private static long contaFileUgualiA(Path cartella, Path fileRiferimento) throws IOException {
        // Apre lo stream dei file contenuti nella cartella
        try (Stream<Path> stream = Files.list(cartella)) {
            return stream
                // 4. CONFRONTO: Esegue il controllo byte a byte veloce
                .filter(path -> {
                    try {
                        return Files.mismatch(path, fileRiferimento) == -1;
                    } catch (IOException e) {
                        return false; // Salta il file in caso di errori di lettura
                    }
                })
                // 5. Conta quanti file hanno superato tutti i filtri
                .count();
        }
    }

    /**
     * Verifica se la partita è patta per la regola delle 50 mosse.
     * <p>
     * La patta scatta quando sono trascorsi almeno 50 turni dall'ultima
     * cattura o avanzamento di pedone.
     * </p>
     *
     * @return {@code true} se sono trascorse 50 o più mosse senza eventi rilevanti
     */
    public boolean checkForPatta(){
        return turno - ultimoTurnoInteressante >= 50;
    }

    /**
     * Verifica se nella posizione corrente è presente uno scacco.
     * <p>
     * Controlla se uno qualsiasi dei pezzi bianchi minaccia il Re nero,
     * o se uno dei pezzi neri minaccia il Re bianco. Aggiorna il campo
     * {@link #scaccoPerBianco} di conseguenza.
     * </p>
     *
     * @return {@code true} se c'è uno scacco (a qualunque colore)
     */
    public boolean checkForScacco(){
    
        scaccoPerBianco = false;
        int rigaReBianco = -1 ,colonnaReBianco = -1;
        int rigaReNero = -1 , colonnaReNero = -1;


        for (int i = 0; i < scacchiera.length; i++) {
            for (int j = 0; j < scacchiera[i].length; j++) {
                if (scacchiera[i][j] instanceof Re r && r.isBianco()){
                    rigaReBianco = i;
                    colonnaReBianco = j;
                }
                else if (scacchiera[i][j] instanceof Re r && !r.isBianco()){
                    rigaReNero= i;
                    colonnaReNero = j;
                }
            }
        }

        try {
        for (int i = 0; i < scacchiera.length; i++) {
            for (int j = 0; j < scacchiera[i].length; j++) {
                if (scacchiera[i][j].isBianco()  && !(scacchiera[i][j] instanceof Vuoto)){
                    if (scacchiera[i][j].generaMossePossibili(scacchiera)[rigaReNero][colonnaReNero] instanceof CasellaAttaccata){
                        scaccoPerBianco = true;
                        return true;
                    }
                }
                else if (!(scacchiera[i][j] instanceof Vuoto)){
                    if (scacchiera[i][j].generaMossePossibili(scacchiera)[rigaReBianco][colonnaReBianco] instanceof CasellaAttaccata){
                        return true;
                    }
                }
            }
        }
        } catch (Exception e) {
            return true;
        }
        return false;
    }

    /**
     * Conta le caselle marcate come {@link CasellaAttaccata} in una mappa.
     * Usato per verificare se un pezzo ha almeno una mossa legale disponibile.
     *
     * @param mappa la matrice da analizzare
     * @return il numero di caselle attaccate presenti
     */
    private int contaMossePossibili(Pezzo[][] mappa){
        int count = 0;
        for (int i = 0; i < mappa.length; i++) {
            for (int j = 0; j < mappa[i].length; j++) {
                if (mappa[i][j] instanceof CasellaAttaccata){
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Verifica se il giocatore avversario rispetto a {@code scaccoPerBianco}
     * non ha nessuna mossa legale disponibile.
     * <p>
     * Usato per rilevare lo scacco matto (se c'è scacco) o lo stallo
     * (se non c'è scacco).
     * </p>
     *
     * @param scaccoPerBianco {@code true} se l'ultimo scacco era al bianco;
     *                        il metodo controlla le mosse del colore opposto
     * @return {@code true} se il giocatore non ha mosse legali
     */
    public boolean senzaMossePossibili(boolean scaccoPerBianco){
        for (int i = 0; i < scacchiera.length; i++) {
            for (int j = 0; j < scacchiera.length; j++) {
                if (scacchiera[i][j].isBianco() == !scaccoPerBianco && !(scacchiera[i][j] instanceof Vuoto)){
                   if (contaMossePossibili(scacchiera[i][j].generaMossePossibiliSottoScacco(scacchiera)) > 0){
                        return false;
                   }
                }
            }
        }
        return true;
    }

    /**
     * Sostituisce il pezzo alla posizione indicata con quello scelto dal giocatore.
     * Usato per la promozione del Pedone.
     *
     * @param nuovaRiga riga della casella di promozione (0 o 7)
     * @param nuovaCol  colonna della casella di promozione (0–7)
     * @param scelta    il nuovo pezzo con cui sostituire il Pedone
     */
    public void promozione(int nuovaRiga , int nuovaCol , Pezzo scelta){
        scacchiera[nuovaRiga][nuovaCol] = scelta;
    }

    /**
     * Esegue una mossa in modo temporaneo e verifica se il re del giocatore
     * che ha mosso risulta sotto scacco, poi ripristina la posizione originale.
     * <p>
     * Usato da {@link progettoScacchi.pezzi.Pezzo#generaMossePossibiliSottoScacco} per
     * filtrare le mosse che esporrebbero il proprio re.
     * </p>
     *
     * @param riga     riga di partenza del pezzo
     * @param col      colonna di partenza del pezzo
     * @param nuovaRiga riga di destinazione
     * @param nuovaCol  colonna di destinazione
     * @return {@code true} se dopo la mossa il re è sotto scacco
     */
    public boolean muoviCheckPerScacco(int riga , int col , int nuovaRiga , int nuovaCol){
        Pezzo p = scacchiera[riga][col];
        Pezzo p2 = scacchiera[nuovaRiga][nuovaCol];
        boolean isScacco = false;
        scacchiera[riga][col] = new Vuoto(riga, col);
        scacchiera[nuovaRiga][nuovaCol] = p;

        isScacco = checkForScacco();

        scacchiera[nuovaRiga][nuovaCol] = p2;
        scacchiera[riga][col] = p;

        return isScacco;
    }

    /**
     * Esegue l'arrocco per il colore specificato.
     * <p>
     * Sposta sia il Re sia la Torre nelle posizioni corrette:
     * <ul>
     *   <li>Lato corto: Re in colonna 6, Torre in colonna 5.</li>
     *   <li>Lato lungo: Re in colonna 2, Torre in colonna 3.</li>
     * </ul>
     * Incrementa il contatore dei turni.
     * </p>
     *
     * @param latoCorto {@code true} per l'arrocco lato corto, {@code false} per quello lato lungo
     * @param bianco    {@code true} se l'arrocco riguarda il giocatore bianco
     */
    public void arrocco(boolean latoCorto , boolean bianco){
        turno++;
        int riga = (bianco) ? 7 : 0;
        if (latoCorto){
            Pezzo temp = scacchiera[riga][4];

            scacchiera[riga][7].muovi(riga, 5);
            scacchiera[riga][5] = scacchiera[riga][7];
            
            temp.muovi(riga, 6);
            scacchiera[riga][6] = temp;

            scacchiera[riga][7] = new Vuoto(riga, 7); 
        }
        else {
            Pezzo temp = scacchiera[riga][4];

            scacchiera[riga][0].muovi(riga, 3);
            scacchiera[riga][3] = scacchiera[riga][0];

            temp.muovi(riga, 2);
            scacchiera[riga][2] = temp;
            
            scacchiera[riga][0] = new Vuoto(riga, 0); 
        }
        scacchiera[riga][4] = new Vuoto(riga, 4);
    }

    /**
     * Esegue il movimento di un pezzo dalla posizione di partenza a quella di destinazione.
     * <p>
     * Gestisce automaticamente:
     * <ul>
     *   <li>Aggiornamento del turno e di {@link #ultimoTurnoInteressante} in caso di cattura.</li>
     *   <li>Promozione del Pedone all'ultima traversa (solo in modalità giocatore, non bot).</li>
     *   <li>Cattura en passant: rimuove il pedone catturato dalla scacchiera.</li>
     *   <li>Reset del flag en passant del turno precedente.</li>
     *   <li>Impostazione del flag en passant per il pedone appena mosso di due caselle.</li>
     * </ul>
     * </p>
     *
     * @param riga      riga di partenza (0–7)
     * @param col       colonna di partenza (0–7)
     * @param nuovaRiga riga di destinazione (0–7)
     * @param nuovaCol  colonna di destinazione (0–7)
     * @param bot       {@code true} se la mossa è del bot (salta il dialogo di promozione)
     */
    public void muovi(int riga , int col , int nuovaRiga , int nuovaCol , boolean bot){
            if (!(scacchiera[nuovaRiga][nuovaCol] instanceof Vuoto) && scacchiera[riga][col] != scacchiera[nuovaRiga][nuovaCol]){
                ultimoTurnoInteressante = turno;
            }
            turno++;
            scacchiera[riga][col].muovi(nuovaRiga, nuovaCol);
            scacchiera[nuovaRiga][nuovaCol] = scacchiera[riga][col];
            scacchiera[riga][col] = new Vuoto(riga, col);


            if (scacchiera[nuovaRiga][nuovaCol] instanceof Pedone p){
                ultimoTurnoInteressante = turno;
                if ((nuovaRiga == 0 || nuovaRiga == 7) && !bot ) promozione(nuovaRiga, nuovaCol, scegliPezzo(nuovaRiga, nuovaCol , p));

                if (col != nuovaCol && scacchiera[riga][nuovaCol] instanceof Pedone ep && ep.isEnPassantabile())
                    scacchiera[riga][nuovaCol] = new Vuoto(riga, nuovaCol);
            }

            try {
                if (scacchiera[rigaEnpassant][colEnpassant] instanceof Pedone p)
                    p.setEnPassantabile(false);
            } catch (Exception e) {}

            if (scacchiera[nuovaRiga][nuovaCol] instanceof Pedone && Math.abs(nuovaRiga - riga) == 2){
                    rigaEnpassant = nuovaRiga;
                    colEnpassant = nuovaCol;
            }
    }

    /**
     * Mostra un dialogo per scegliere il pezzo in cui promuovere il Pedone.
     *
     * @param nuovaRiga riga della casella di promozione
     * @param nuovaCol  colonna della casella di promozione
     * @param p         il Pedone da promuovere
     * @return il pezzo scelto dal giocatore
     */
    private Pezzo scegliPezzo(int nuovaRiga , int nuovaCol , Pedone p){
		String[] opzioni = {"Cavallo", "Alfiere", "Torre" , "Donna"};
		Pezzo[] opzioniPezzi = {
				new Cavallo(p.isBianco(), nuovaRiga, nuovaCol), new Alfiere(p.isBianco(), nuovaRiga, nuovaCol),
				new Torre(p.isBianco(), nuovaRiga, nuovaCol) , new Donna(p.isBianco(), nuovaRiga, nuovaCol)
			};

		int scelta = JOptionPane.showOptionDialog(
					null, 
					"scegli pezzo in cui promuovere",
					"Menu di Scelta",                
					JOptionPane.DEFAULT_OPTION,
					JOptionPane.QUESTION_MESSAGE,
					null ,
					opzioni,  
					opzioni[3] 
			);
		return opzioniPezzi[scelta];
	}

    /**
     * Restituisce il numero del turno corrente.
     *
     * @return il turno corrente (parte da 1)
     */
    public int getTurno() {
        return turno;
    }

    /**
     * Imposta il numero del turno corrente.
     *
     * @param turno il nuovo valore del turno
     */
    public void setTurno(int turno) {
        this.turno = turno;
    }

    /**
     * Restituisce la matrice 8×8 che rappresenta la posizione corrente.
     *
     * @return la scacchiera corrente
     */
    public Pezzo[][] getScacchiera() {
        return scacchiera;
    }

    /**
     * Indica se l'ultimo scacco rilevato è a carico del giocatore bianco.
     *
     * @return {@code true} se il bianco è sotto scacco
     */
    public boolean isScaccoPerBianco() {
        return scaccoPerBianco;
    }

    /**
     * Restituisce il turno dell'ultima mossa interessante (cattura o avanzamento di pedone).
     *
     * @return numero del turno dell'ultima mossa rilevante
     */
    public int getUltimoTurnoInteressante() {
        return ultimoTurnoInteressante;
    }

    /**
     * Imposta il turno dell'ultima mossa interessante.
     * Usato durante il caricamento di una partita salvata.
     *
     * @param ultimoTurnoInteressante il valore da impostare
     */
    public void setUltimoTurnoInteressante(int ultimoTurnoInteressante) {
        this.ultimoTurnoInteressante = ultimoTurnoInteressante;
    }

}
 
 