package progettoScacchi;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import progettoScacchi.pezzi.*;
import progettoScacchi.suSchermo.Casella;
import progettoScacchi.suSchermo.Schermata;

/**
 * Modalità esercizio: una partita guidata con un numero limitato di mosse.
 * <p>
 * Estende {@link Schermata} specializzando il comportamento per la modalità
 * esercizio, in cui il giocatore deve affrontare una posizione predefinita
 * entro un numero massimo di turni. Le principali differenze rispetto a una
 * partita normale sono:
 * <ul>
 *   <li>La posizione iniziale viene letta da un file di esercizio (formato diverso
 *       da quello delle partite salvate).</li>
 *   <li>Il contatore "Turni rimanenti" sostituisce il numero di turno assoluto.</li>
 *   <li>Al termine dei turni disponibili la partita si blocca.</li>
 *   <li>L'uscita elimina automaticamente il salvataggio temporaneo senza chiedere
 *       conferma.</li>
 * </ul>
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Schermata
 * @see progettoScacchi.Main#menuScegliEsercizio()
 */
public class Esercizio extends Schermata{
    private int turniTotali;
    private boolean seiIlBianco;


    /**
     * Crea un nuovo esercizio caricando la posizione dal file specificato.
     * <p>
     * Imposta automaticamente il Bot con profondità 3, incrementa il contatore
     * delle partite e salva il turno iniziale su file.
     * </p>
     *
     * @param filePath il percorso del file di esercizio (formato testo proprietario)
     * @throws FileNotFoundException se il file non esiste
     */
    public Esercizio(String filePath) throws FileNotFoundException {
        super(filePath);
        this.conBot = true;
		this.numeroPartita = Main.getNumeroPartita();
		Main.setNumeroPartita(Main.getNumeroPartita() +1);
		this.bot = new Bot(3);
		try {
			salvaSuFile();
		} catch (Exception e) {}
    }

	@Override
	protected void aggiungiTesto() {
		this.testoSopra = new JTextField();
		testoSopra.setBounds(70, 0, 500, 60);
		testoSopra.setEditable(false);
		testoSopra.setFont(new Font("arial", Font.ITALIC , 25));
		testoSopra.setEnabled(false);
		testoSopra.setBorder(null);
		testoSopra.setDisabledTextColor(Color.BLACK);
		testoSopra.setBackground(new Color(220, 220, 220));
		testoSopra.setHorizontalAlignment(SwingConstants.CENTER);
		
		this.testoSotto = new JTextField();
		testoSotto.setBounds(70, 60, 500, 60);
		testoSotto.setEditable(false);
		testoSotto.setFont(new Font("arial", Font.ITALIC , 20));
		testoSotto.setEnabled(false);
		testoSotto.setBorder(null);
		testoSotto.setDisabledTextColor(Color.BLACK);
		testoSotto.setText("Turno rimanenti: " + turniTotali);
		testoSotto.setBackground(new Color(220, 220, 220));
		testoSotto.setHorizontalAlignment(SwingConstants.CENTER);
		
		jframe.add(testoSopra);
		jframe.add(testoSotto);
	}

	@Override
	public void aggiornaTesto() {
		testoSopra.setDisabledTextColor(Color.BLACK);
		testoSopra.setText("Tocca al: ");
		if (checkTurno())
			testoSopra.setText(testoSopra.getText() + "Bianco");
		else {
			testoSopra.setText(testoSopra.getText() + "Nero   ");
		}
		testoSotto.setText("Turni rimanenti: " + (turniTotali - (scacchiera.getTurno() /2)));
	}

    @Override
    public void caricaDaFile(File file) throws FileNotFoundException {
      	ArrayList<String> dati = leggiFile(file);
		casella = new Casella[8][8];
		Pezzo[][] mappa = new Pezzo[8][8];
		int count = 0;

		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				char pezzo = dati.get(i).charAt(j);
				boolean bianco = Character.isUpperCase(pezzo);
				pezzo = Character.toLowerCase(pezzo);
				if (pezzo == 'p'){
					if ((i == 1 && !bianco) || (i == 6 && bianco)) casella[i][j] = new Casella(i, j, new Pedone(bianco, i, j,true));
					else casella[i][j] = new Casella(i, j, new Pedone(bianco, i, j,false));
				}
				else if (pezzo == 't'){
					boolean puoArroccare = Boolean.parseBoolean(dati.get(14 + count));
					casella[i][j] = new Casella(i, j, new Torre(bianco, i, j , puoArroccare));
					count++;
				}
				else if (pezzo == 'c'){
					casella[i][j] = new Casella(i, j, new Cavallo(bianco, i, j));
				}
				else if (pezzo == 'a'){
					casella[i][j] = new Casella(i, j, new Alfiere(bianco, i, j));
				}
				else if (pezzo == 'd'){
					casella[i][j] = new Casella(i, j, new Donna(bianco, i, j));
				}
				else if (pezzo == 'r'){
					boolean puoArroccare = Boolean.parseBoolean(dati.get(14 + count));
					casella[i][j] = new Casella(i, j, new Re(bianco, i, j, puoArroccare));
					count++;
				} 
				else {
					casella[i][j] = new Casella(i, j, new Vuoto(i, j ));
				}
				mappa[i][j] = casella[i][j].getPezzoContenuto();
				jframe.add(casella[i][j].getCasella());
			}
		}
		this.scacchiera = new Scacchiera(mappa);
		this.turniTotali= Integer.parseInt(dati.get(8));
        this.seiIlBianco = Boolean.parseBoolean(dati.get(9));
		if (seiIlBianco) this.scacchiera.setTurno(1);
		else this.scacchiera.setTurno(0);

		try {
			casella[Integer.parseInt(dati.get(10))][Integer.parseInt(dati.get(11))].setMossaPrecedentemente(true);
			casella[Integer.parseInt(dati.get(12))][Integer.parseInt(dati.get(13))].setMossaPrecedentemente(true);
		} catch (Exception e) {}
    }

	@Override
	public void salvaSuFile() throws IOException {
		int r1 = 0 , r2 = 0, c1 = 0, c2 = 0; // caselle mosse prima
		boolean prima = true;
		File salvataggio = new File("progettoScacchi/salvataggi/partita" + numeroPartita + "/turno" + scacchiera.getTurno());
		// pulisco le caselle attaccate
		for (int i = 0; i < casella.length; i++) {
			for (int j = 0; j < casella.length; j++) {
				if (casella[i][j].getPezzoContenuto() instanceof CasellaAttaccata) {
					casella[i][j].setPezzoContenuto(scacchiera.getScacchiera()[i][j]);
					casella[i][j].aggiornaImmagine();
				}
			}
		}


        try (PrintWriter writer = new PrintWriter(new FileWriter(salvataggio.getPath()))) {
			for (int i = 0; i < casella.length; i++) {
				for (int j = 0; j < casella.length; j++) {

					if (casella[i][j].isMossaPrecedentemente()) {
						if (prima){
							r1 = i; c1 = j;
							prima = false;
						}
						else {
							r2 = i; c2 = j;
						}
					}

					writer.print(casella[i][j].getPezzoContenuto().getNome());
				}
				writer.println("");
			}
			writer.println(turniTotali);
			writer.println(seiIlBianco);

			writer.println(r1);
			writer.println(c1);
			writer.println(r2);
			writer.println(c2);

			// possibilita di arrocco
			for (int i = 0; i < casella.length; i++) {
				for (int j = 0; j < casella.length; j++) {
					if (scacchiera.getScacchiera()[i][j] instanceof Torre t ){
						writer.println(t.isPuoArroccare());
					}
					if (scacchiera.getScacchiera()[i][j] instanceof Re r ){
						writer.println(r.isPuoArroccare());
					}
				}
			}
        }
	}

	@Override
	protected void aggiungiBottoneEsci() {
			esci = new JButton();
		esci.setBounds(570, 0, 70, 60);
		esci.setBackground(new Color(190, 190, 190));

		ImageIcon iconaOriginale = new ImageIcon("progettoScacchi/suSchermo/immaginiPezzi/Home.png");
		ImageIcon iconaRidimensionata = new ImageIcon(iconaOriginale.getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH));

		esci.setIcon(iconaRidimensionata);
		esci.setOpaque(true);
		esci.setBorder(null);
		esci.setFocusable(false);

		esci.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent f){
				jframe.dispose();
				Main.setNumeroPartita(Main.getNumeroPartita() -1);
				Path cartellaTarget = Paths.get("progettoScacchi/salvataggi/partita" + numeroPartita);
				try {
					if (Files.exists(cartellaTarget)) {
						Files.walkFileTree(cartellaTarget, new SimpleFileVisitor<Path>() {
							@Override
							public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
								Files.delete(file);
								return FileVisitResult.CONTINUE;
							}

							@Override
							public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
								Files.delete(dir);
								return FileVisitResult.CONTINUE;
								}
						});
					}
    		    } catch (IOException e) {}



					Main.menuHome();
			}
		});

		jframe.add(esci);
	}

	@Override
	protected void aggiungiBottoneSalva() {
		JLabel salva;
		salva = new JLabel();
		salva.setBounds(0, 0, 70, 60);
		salva.setBackground(new Color(220, 220, 220));
		salva.setOpaque(true);
		salva.setBorder(null);
		salva.setFocusable(false);


		jframe.add(salva);
	}
	@Override
	public void mouseClicked(MouseEvent e) {

		super.mouseClicked(e);
		if ((scacchiera.getTurno() /2) >= turniTotali){
            jframe.removeMouseListener(this);
			this.mostraMessaggio("hai finito le mosse", true);
        }
	}
}
 