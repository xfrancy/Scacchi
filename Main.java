package progettoScacchi;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;

import progettoScacchi.pezzi.*;
import progettoScacchi.suSchermo.Schermata;

/**
 * Classe principale dell'applicazione scacchistica.
 * <p>
 * Gestisce il ciclo di vita dell'applicazione attraverso una serie di menu
 * Swing (JOptionPane). Fornisce metodi statici per:
 * <ul>
 *   <li>Navigare tra home, nuova partita, carica partita ed esercizi.</li>
 *   <li>Scegliere lo stile grafico della scacchiera.</li>
 *   <li>Selezionare la difficoltà del Bot.</li>
 *   <li>Gestire il salvataggio prima dell'uscita.</li>
 * </ul>
 * Mantiene il contatore globale delle partite ({@link #numeroPartita}) e
 * lo stile corrente della scacchiera ({@link #stileScacchiera}).
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Schermata
 * @see Esercizio
 * @see Bot
 */
@SuppressWarnings("unused")
public class Main {

    /** Riferimento alla schermata di gioco attualmente attiva. */
    private static Schermata s;

    /**
     * Contatore globale delle partite. Corrisponde al numero della cartella
     * di salvataggio da utilizzare per la partita successiva.
     */
    private static int numeroPartita = 1;

    /**
     * Stile grafico corrente della scacchiera.
     * Valori possibili: {@code "Classico"}, {@code "Legno"}, {@code "Pietra"}.
     */
    private static String stileScacchiera = "Classico";

    /**
     * Apre un menu di dialogo Swing con le opzioni fornite.
     *
     * @param titolo    titolo della finestra di dialogo
     * @param messaggio oggetto da visualizzare come corpo del dialogo
     *                  (può essere una stringa o un componente Swing)
     * @param opzioni   array di etichette per i bottoni; {@code null} per i bottoni predefiniti
     * @param iconcina  costante JOptionPane per l'icona del messaggio
     *                  (es. {@link JOptionPane#QUESTION_MESSAGE})
     * @return l'indice dell'opzione selezionata, o {@link JOptionPane#CLOSED_OPTION}
     *         se la finestra è stata chiusa
     */
    private static int apriMenu(String titolo , Object messaggio , String[] opzioni , int iconcina){
        int scelta =  JOptionPane.showOptionDialog(
				null,                          // Componente genitore (null = centrato a schermo)
				messaggio, // Messaggio nel corpo del popup
				titolo,                 // Titolo della finestra
				JOptionPane.DEFAULT_OPTION,       // Tipo di bottoni
				iconcina,     // Icona da mostrare
				null , // Icona personalizzata (null usa quella di default)
				opzioni,                          // L'array con le etichette dei bottoni
				null                        // Bottone selezionato di default
		);

        return scelta;
    }

    /**
     * Restituisce la lista dei file presenti nella cartella specificata.
     * Mostra un messaggio di errore e termina l'applicazione se la cartella è vuota.
     *
     * @param filePath il percorso della cartella da scansionare
     * @return la lista dei file trovati
     */
    private static ArrayList<File> trovaFile(String filePath) {
        ArrayList<File> files = new ArrayList<>();
        File cartella = new File(filePath);

        File[] elencoFile = cartella.listFiles();
        if (elencoFile != null) {
            for (File file : elencoFile) {
                    files.add(file);
                
            }
        }

        if (files.isEmpty()) {
            apriMenu("errore" , "non ci sono partite salvate" , null , JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
        return files;
    }

    /**
     * Conta il numero di elementi (file e cartelle) presenti nel percorso indicato.
     *
     * @param percorso il percorso della cartella da analizzare
     * @return il numero di elementi presenti, o 0 in caso di errore
     */
    private static int contaFile(String percorso) {
        Path cartella = Paths.get(percorso); 
        long numeroElementi = 0;

        try (var stream = Files.list(cartella)) {
            numeroElementi = stream.count();
        } catch (IOException e) {}

        return (int) numeroElementi;
    }

    /**
     * Mostra un dialogo che chiede se salvare la partita prima di uscire.
     * <p>
     * Se l'utente sceglie di non salvare, elimina definitivamente la cartella
     * di salvataggio della partita corrente e decrementa {@link #numeroPartita}.
     * </p>
     *
     * @return {@code 0} se l'utente ha scelto di salvare, {@code 1} altrimenti
     */
    public static int menuVuoiSalvare(){
        String[] opzioni = {"salva la partita" , "continua senza salvare"};

        int scelta = apriMenu("Esci", "vuoi salvare prima di uscire?", opzioni, JOptionPane.QUESTION_MESSAGE);

        if (scelta == 0) return 0;

        numeroPartita--;
        Path cartellaTarget = Paths.get("progettoScacchi/salvataggi/partita" + numeroPartita);
        try {
            if (Files.exists(cartellaTarget)) {
                Files.walkFileTree(cartellaTarget, new SimpleFileVisitor<Path>() {
                    // 1. Elimina prima ogni singolo file trovato
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }

                    // 2. Elimina la cartella subito dopo aver rimosso il suo contenuto
                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                        Files.delete(dir);
                        return FileVisitResult.CONTINUE;
                    }
                });
            }
        } catch (IOException e) {}
        return 1;
    }

    /**
     * Mostra il menu di selezione dello stile grafico della scacchiera
     * e aggiorna {@link #stileScacchiera}, poi ritorna al menu principale.
     */
    public static void menuStile(){
        String[] opzioni = {"Classico" , "Legno" , "Pietra"};
        int scelta = apriMenu("Stile scacchiera", "Scegli lo stile della scacchiera", opzioni, JOptionPane.QUESTION_MESSAGE);
        stileScacchiera = opzioni[scelta];
        menuHome();
    }

    /**
     * Mostra il menu di selezione della difficoltà del Bot.
     *
     * @return la profondità di ricerca corrispondente alla difficoltà scelta
     *         (1 = Dilettante, 2 = Intermedio, 3 = Esperto)
     */
    public static int menuDifficolta(){
        String[] opzioni = {"Dilettante" , "Intermedio" , "Esperto"};
        int scelta = apriMenu("Difficolta Avversario", "Scegli la difficolta dell'avversario", opzioni, JOptionPane.ERROR_MESSAGE);
        return scelta+1;
    }

    /**
     * Mostra il menu principale dell'applicazione.
     * <p>
     * Permette di scegliere tra: caricare una partita, avviarne una nuova,
     * avviare un esercizio o cambiare lo stile della scacchiera.
     * </p>
     */
    public static void menuHome(){
		String[] opzioni = {"carica Partita" , "nuova Partita" , "Esercizio","Stile Scacchiera"};

        int scelta = apriMenu("Menu home", "scegli cosa vuoi fare", opzioni, JOptionPane.QUESTION_MESSAGE);


        if (scelta == 0) try { menuCaricaPartita(); } catch (Exception e) {}

        if (scelta == 1)  menuNuovaPartita();

        if (scelta == 2) menuScegliEsercizio();

        if (scelta == 3) menuStile();
	}

    /**
     * Mostra il menu per avviare una nuova partita.
     * <p>
     * L'utente sceglie tra partita contro il Bot (con scelta della difficoltà)
     * o partita in due giocatori. Crea la cartella di salvataggio corrispondente.
     * </p>
     */
    public static void menuNuovaPartita(){
        int scelta = apriMenu(
            "Seleziona tipo partita", 
            "che tipo di partita vuoi", 
            new String[]{"Partita con Bot" , "Partita in due giocatori"}, 
            JOptionPane.QUESTION_MESSAGE);

        File cartellaPartita = new File("progettoScacchi/salvataggi/partita" + numeroPartita);
        cartellaPartita.mkdir();
        if (scelta == 0){
            int difficolta = menuDifficolta();
            s = new Schermata(true , difficolta);
        }
        if (scelta == 1) s = new Schermata(false , 0);
    }

    /**
     * Mostra il menu per caricare una partita salvata in precedenza.
     * <p>
     * Presenta una tendina con le cartelle di salvataggio disponibili e
     * carica l'ultimo turno registrato della partita selezionata.
     * </p>
     */
    public static void menuCaricaPartita(){
        ArrayList<File> files = trovaFile("progettoScacchi/salvataggi");
        String[] nomiFile = new String[files.size()];

        for (int i = 0; i < nomiFile.length; i++) 
            nomiFile[i] = files.get(i).getName().replace(".txt", "");

        JComboBox<String> tendinaPartite = new JComboBox<String>(nomiFile);

        int scelta = apriMenu("carica partita",tendinaPartite,null ,JOptionPane.QUESTION_MESSAGE);

        if (scelta != JOptionPane.OK_OPTION) {
            System.exit(0);
        }

        int fileIndex = tendinaPartite.getSelectedIndex();

        int turnoNumero = contaFile("progettoScacchi/salvataggi/partita" + fileIndex);
        try { 
            s = new Schermata("progettoScacchi/salvataggi/partita" + fileIndex + "/turno" + turnoNumero);
            s.setNumeroPartita(fileIndex);
        } catch (Exception e) {}
    }

    /**
     * Mostra il menu per scegliere ed avviare un esercizio.
     * <p>
     * Presenta una tendina con i file presenti nella cartella {@code esercizi},
     * crea la cartella di salvataggio temporanea e avvia un {@link Esercizio}.
     * </p>
     */
    public static void menuScegliEsercizio(){
        ArrayList<File> files = trovaFile("progettoScacchi/esercizi");
        String[] nomiFile = new String[files.size()];

        for (int i = 0; i < nomiFile.length; i++) 
            nomiFile[i] = files.get(i).getName().replace(".txt", "");

        JComboBox<String> tendinaPartite = new JComboBox<String>(nomiFile);

        int scelta = apriMenu("Scegli esercizio",tendinaPartite,null ,JOptionPane.QUESTION_MESSAGE);

        if (scelta != JOptionPane.OK_OPTION) {
            System.exit(0);
        }

        int fileIndex = tendinaPartite.getSelectedIndex();
        File cartellaPartita = new File("progettoScacchi/salvataggi/partita" + numeroPartita);
        cartellaPartita.mkdir();

        try { s = new Esercizio("progettoScacchi/esercizi/esercizio" + fileIndex + ".txt");} catch (FileNotFoundException e) {}
    }

    /**
     * Punto di ingresso dell'applicazione.
     * <p>
     * Inizializza {@link #numeroPartita} contando le cartelle di salvataggio
     * esistenti, poi apre il menu principale.
     * </p>
     *
     * @param args argomenti della riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        numeroPartita = contaFile("progettoScacchi/salvataggi");
        Main.menuHome();
    }

    /**
     * Restituisce il numero della prossima partita da salvare.
     *
     * @return il numero di partita corrente
     */
    public static int getNumeroPartita() {
        return numeroPartita;
    }

    /**
     * Imposta il numero della partita corrente.
     *
     * @param numeroPartita il nuovo valore
     */
    public static void setNumeroPartita(int numeroPartita) {
        Main.numeroPartita = numeroPartita;
    }

    /**
     * Restituisce il nome dello stile grafico corrente della scacchiera.
     *
     * @return lo stile corrente (es. {@code "Classico"}, {@code "Legno"}, {@code "Pietra"})
     */
    public static String getStileScacchiera() {
        return stileScacchiera;
    }
    
}

 