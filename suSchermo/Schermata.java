package progettoScacchi.suSchermo;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

import progettoScacchi.Bot;
import progettoScacchi.Main;
import progettoScacchi.Scacchiera;
import progettoScacchi.Utility;
import progettoScacchi.pezzi.*;

/**
 * Finestra di gioco principale che gestisce l'interfaccia grafica della partita.
 * <p>
 * Implementa {@link javax.swing.event.MouseInputListener} per intercettare
 * i clic e i movimenti del mouse sulla scacchiera. Gestisce:
 * <ul>
 *   <li>Creazione e aggiornamento della griglia di {@link Casella}.</li>
 *   <li>Selezione dei pezzi e visualizzazione delle mosse possibili.</li>
 *   <li>Esecuzione delle mosse del giocatore e (opzionalmente) del {@link progettoScacchi.Bot}.</li>
 *   <li>Rilevamento di scacco, scacco matto, stallo e patta.</li>
 *   <li>Salvataggio e caricamento della partita su file.</li>
 *   <li>Navigazione avanti/indietro tra i turni salvati.</li>
 * </ul>
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Casella
 * @see progettoScacchi.Scacchiera
 * @see progettoScacchi.Bot
 */
public class Schermata implements MouseInputListener {
	protected JFrame jframe = new JFrame();
	protected Bot bot;
	protected Casella[][] casella = new Casella[8][8];
	protected Scacchiera scacchiera;
	protected JTextField testoSopra;
	protected JTextField testoSotto;
	protected int rigaMouse , colonnaMouse;
	protected Pezzo[][] mp;
	protected Pezzo pezzoSelezionato;
	protected Pezzo pezzoInCuiAndare;
	protected JButton salva , esci;
	protected int numeroPartita;
	protected int numeroSalvataggio;
	protected boolean conBot;
	protected Timer timerErore;
	protected int posizione;
	protected int posizioneOriginale;
	protected int vecchiaRigaMossa1 = 0 , vecchiaColMossa1 = 0 , vecchiaRigaMossa2 = 0 , vecchiaColMossa2 = 0;


	public Schermata(boolean conBot , int difficolta){
		creaSchermata();
		this.scacchiera = new Scacchiera();
		for (int i = 0; i < casella.length; i++) {
			for (int j = 0; j < casella[i].length; j++) {
				casella[i][j] = new Casella(i, j , scacchiera.getScacchiera()[i][j]);
				jframe.add(casella[i][j].getCasella());
			}
		}
		this.conBot = conBot;
		if (conBot) this.bot = new Bot(difficolta);
		this.numeroPartita = Main.getNumeroPartita();
		this.posizione = 1;
		this.posizioneOriginale = 1;
		Main.setNumeroPartita(Main.getNumeroPartita() +1);
		jframe.setVisible(true);

		try {
				salvaSuFile();
			} catch (IOException e1) {}
	}

	public Schermata(String filePath) throws FileNotFoundException{
		caricaDaFile(new File(filePath));

		this.posizione = this.scacchiera.getTurno();
		this.posizioneOriginale = posizione;

		creaSchermata();
		aggiornaTesto();
		aggiornaScacchiera();
		jframe.setVisible(true);
	}

	public boolean checkTurno(){
		if (scacchiera.getTurno() % 2 == 1) return true;
		else return false;
	}

	public void trovaMossaFattaDalBot(Pezzo[][] scelta){
		boolean prima = true;
		casella[vecchiaRigaMossa1][vecchiaColMossa1].setMossaPrecedentemente(false);
		casella[vecchiaRigaMossa2][vecchiaColMossa2].setMossaPrecedentemente(false);
		casella[vecchiaRigaMossa1][vecchiaColMossa1].mouseExited();
		casella[vecchiaRigaMossa2][vecchiaColMossa2].mouseExited();

		for (int i = 0; i < scelta.length; i++) {
			for (int j = 0; j < scelta.length; j++) {
				if (!scelta[i][j].equals(scacchiera.getScacchiera()[i][j])){
					casella[i][j].setMossaPrecedentemente(true);;
					casella[i][j].mouseExited();

					if (prima){
						vecchiaRigaMossa1 = i;
						vecchiaColMossa1 = j;
						prima = false;
					}
					else {
						vecchiaRigaMossa2 = i;
						vecchiaColMossa2 = j;						
					}
					
				}
			}
		}
	}

	public void mossaDelBot(){
		Pezzo [][] mappa = Utility.copiaScacchiera(scacchiera.getScacchiera());
		Pezzo[][] scelta = bot.trovaPosMigliore(mappa, checkTurno());

		trovaMossaFattaDalBot(scelta);
		mostraMessaggio("mossa del bot", false);

		scacchiera.impostaScacchiera(scelta);
		aggiornaCaselle(scelta);
		
		scacchiera.setTurno(scacchiera.getTurno() +1);

		try { salvaSuFile(); } catch (Exception e) {}
		posizione++;
	}

	public void aggiornaCaselle(Pezzo[][] nuovaPosizione){
		for (int i = 0; i < nuovaPosizione.length; i++) {
			for (int j = 0; j < nuovaPosizione.length; j++) {
				casella[i][j].setPezzoContenuto(nuovaPosizione[i][j]);
				casella[i][j].aggiornaImmagine();
			}
		}
	}

	protected ArrayList<String> leggiFile(File file) throws FileNotFoundException {
		ArrayList<String> dati = new ArrayList<>();

        Scanner s = new Scanner(file);
        while(s.hasNext()) {
            dati.add(s.nextLine());
        }
        s.close();

		return dati;
	}

	protected void creaSchermata(){
		jframe.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		jframe.setSize(656,798);
		jframe.setLayout(null);
		jframe.setLocationRelativeTo(null);
		jframe.setResizable(false);

		aggiungiBottoneSalva();
		aggiungiTesto();
		aggiungiBottoneEsci();
		aggiungiBottoneIndietro();
		aggiungiBottoneAvanti();

		jframe.addMouseListener(this);
		jframe.addMouseMotionListener(this);
	}

	protected void aggiungiTesto(){
		this.testoSopra = new JTextField();
		testoSopra.setBounds(70, 0, 500, 60);
		testoSopra.setEditable(false);
		testoSopra.setFont(new Font("arial", Font.ITALIC , 25));
		testoSopra.setEnabled(false);
		testoSopra.setBorder(null);
		testoSopra.setDisabledTextColor(Color.BLACK);
		testoSopra.setText("Tocca al: Bianco");
		testoSopra.setBackground(new Color(220, 220, 220));
		testoSopra.setHorizontalAlignment(SwingConstants.CENTER);
		
		this.testoSotto = new JTextField();
		testoSotto.setBounds(70, 60, 500, 60);
		testoSotto.setEditable(false);
		testoSotto.setFont(new Font("arial", Font.ITALIC , 20));
		testoSotto.setEnabled(false);
		testoSotto.setBorder(null);
		testoSotto.setDisabledTextColor(Color.BLACK);
		testoSotto.setText("Turno numero: 1");
		testoSotto.setBackground(new Color(220, 220, 220));
		testoSotto.setHorizontalAlignment(SwingConstants.CENTER);
		
		jframe.add(testoSopra);
		jframe.add(testoSotto);
	}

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
			public void actionPerformed(ActionEvent e){
					jframe.dispose();
					try {
						if (Main.menuVuoiSalvare() == 0) salvaSuFile();
					} catch (IOException e1) {}
					Main.menuHome();
			}
		});

		jframe.add(esci);
	}

	private void aggiungiBottoneIndietro(){
		JButton indietro = new JButton();
		indietro.setBounds(0, 60, 70, 60);
		indietro.setBackground(new Color(190, 190, 190));

		ImageIcon iconaOriginale = new ImageIcon("progettoScacchi/suSchermo/immaginiPezzi/FrecciaSinistra.png");
		ImageIcon iconaRidimensionata = new ImageIcon(iconaOriginale.getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH));

		indietro.setIcon(iconaRidimensionata);
		indietro.setOpaque(true);
		indietro.setBorder(null);
		indietro.setFocusable(false);

		indietro.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e){
					try { caricaPosizione(false); } catch (FileNotFoundException e1) {}
			}
		});

		jframe.add(indietro);
	}

	private void aggiungiBottoneAvanti(){
		JButton avanti = new JButton();
		avanti.setBounds(570, 60, 70, 60);
		avanti.setBackground(new Color(190, 190, 190));

		ImageIcon iconaOriginale = new ImageIcon("progettoScacchi/suSchermo/immaginiPezzi/FrecciaDestra.png");
		ImageIcon iconaRidimensionata = new ImageIcon(iconaOriginale.getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH));

		avanti.setIcon(iconaRidimensionata);
		avanti.setOpaque(true);
		avanti.setBorder(null);
		avanti.setFocusable(false);

		avanti.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e){
					try { caricaPosizione(true); } catch (FileNotFoundException e1) {}
			}
		});

		jframe.add(avanti);
	}

	public void salvaSuFile() throws IOException {
		int r1 = -1 , r2 = -1, c1 = -1, c2 = -1; // caselle mosse prima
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
					if (casella[i][j].getPezzoContenuto() instanceof Vuoto) writer.print(".");
					else writer.print(casella[i][j].getPezzoContenuto().getNome());
				}
				writer.println("");
			}
			writer.println(scacchiera.getTurno());
			writer.println(scacchiera.getUltimoTurnoInteressante());
			writer.println(conBot);
			if (conBot) writer.println(bot.getProfondita());
			else writer.println("0");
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

	public void caricaDaFile(File file) throws FileNotFoundException{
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
					boolean puoArroccare = Boolean.parseBoolean(dati.get(16 + count));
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
					boolean puoArroccare = Boolean.parseBoolean(dati.get(16 + count));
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
		this.scacchiera.setTurno(Integer.parseInt(dati.get(8)));
		this.scacchiera.setUltimoTurnoInteressante(Integer.parseInt(dati.get(9)));
		this.conBot = Boolean.parseBoolean(dati.get(10));
		if (this.conBot) this.bot = new Bot(Integer.parseInt(dati.get(11)));

		try {
			vecchiaRigaMossa2 = Integer.parseInt(dati.get(12));
			vecchiaColMossa2 = Integer.parseInt(dati.get(13));
			vecchiaRigaMossa1 = Integer.parseInt(dati.get(14));
			vecchiaColMossa1 = Integer.parseInt(dati.get(15));

			casella[vecchiaRigaMossa1][vecchiaColMossa1].setMossaPrecedentemente(true);
			casella[vecchiaRigaMossa2][vecchiaColMossa2].setMossaPrecedentemente(true);
			
			
		} catch (Exception e) {}
	}

	public void caricaPosizione(boolean avanti) throws FileNotFoundException {
		if (avanti){
			if (posizione < posizioneOriginale) posizione++;
			if (posizione == posizioneOriginale) jframe.addMouseListener(this);
		}
		else {
			if (posizione > 0) posizione--;
			jframe.removeMouseListener(this);
		}

		File file = new File("progettoScacchi/salvataggi/partita" + (numeroPartita) + "/turno" + posizione);
	
		caricaDaFile(file);
		this.scacchiera.setTurno(posizione);
		aggiornaScacchiera();
		aggiornaTesto();
	}

	public Pezzo scegliPezzo(int nuovaRiga , int nuovaCol , Pedone p){
		String[] opzioni = {"Cavallo", "Alfiere", "Torre" , "Donna"};
		Pezzo[] opzioniPezzi = {
				new Cavallo(p.isBianco(), nuovaRiga, nuovaCol), new Alfiere(p.isBianco(), nuovaRiga, nuovaCol),
				new Torre(p.isBianco(), nuovaRiga, nuovaCol) , new Donna(p.isBianco(), nuovaRiga, nuovaCol)
			};

			// showOptionDialog restituisce l'indice dell'array scelto (0, 1, 2...)
			int scelta = JOptionPane.showOptionDialog(
					null,                          // Componente genitore (null = centrato a schermo)
					"scegli pezzo in cui promuovere", // Messaggio nel corpo del popup
					"Menu di Scelta",                 // Titolo della finestra
					JOptionPane.DEFAULT_OPTION,       // Tipo di bottoni
					JOptionPane.QUESTION_MESSAGE,     // Icona da mostrare
					null , // Icona personalizzata (null usa quella di default)
					opzioni,                          // L'array con le etichette dei bottoni
					opzioni[3]                        // Bottone selezionato di default
			);
		return opzioniPezzi[scelta];
	}

	public void muovi(int riga , int col , int nuovaRiga , int nuovaCol){
		scacchiera.muovi(riga, col, nuovaRiga, nuovaCol, false);

		if (casella[nuovaRiga][nuovaCol].getPezzoContenuto() instanceof Pedone && (nuovaRiga == 0 || nuovaRiga == 7)){
			casella[nuovaRiga][nuovaCol].setPezzoContenuto(scacchiera.getScacchiera()[nuovaRiga][nuovaCol]);
			casella[nuovaRiga][nuovaCol].aggiornaImmagine();
		}
	}

    @Override
	public void mouseDragged(MouseEvent e) {
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		int rigaVecchia = rigaMouse;
		int colonnaVecchia = colonnaMouse;

		casella[rigaVecchia][colonnaVecchia].mouseExited();

		this.rigaMouse = Math.min(Math.max((e.getY() - 150),0)/ 80,7);
		this.colonnaMouse = Math.min((e.getX() - 8) / 80, 7);

		casella[rigaMouse][colonnaMouse].mouseEntered();
	}

	public void aggiornaScacchiera(){
		for (int i = 0; i < casella.length; i++) {
			for (int j = 0; j < casella.length; j++) {
				casella[i][j].setPezzoContenuto(scacchiera.getScacchiera()[i][j]);
				casella[i][j].aggiornaImmagine();
				if (casella[i][j].isMossaPrecedentemente()) casella[i][j].mouseExited();
			}
		}
	}


	public void aggiornaTesto(){
		testoSopra.setDisabledTextColor(Color.BLACK);
		testoSopra.setText("Tocca al: ");
		if (checkTurno())
			testoSopra.setText(testoSopra.getText() + "Bianco");
		else {
			testoSopra.setText(testoSopra.getText() + "Nero   ");
		}
		testoSotto.setText("Turno numero: " + scacchiera.getTurno());
	}
	

	public void mostraMessaggio(String m , boolean messaggioDiFinePartita){
		if (timerErore != null && timerErore.isRunning()){
			timerErore.stop();
		}
		testoSopra.setDisabledTextColor(Color.RED);
		testoSopra.setText(m);

		timerErore = new Timer(1500, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				if (!messaggioDiFinePartita){
					aggiornaTesto();
				}

			}
		});

		timerErore.setRepeats(false);
		timerErore.start();
	}

	@Override
    public void mouseClicked(MouseEvent e) {
		boolean pezzoDiverso;

		if (casella[rigaMouse][colonnaMouse].getPezzoContenuto() instanceof CasellaAttaccata) pezzoInCuiAndare = casella[rigaMouse][colonnaMouse].getPezzoContenuto();
		else {
			pezzoSelezionato = casella[rigaMouse][colonnaMouse].getPezzoContenuto();
			pezzoInCuiAndare = null;
		}

		if (pezzoInCuiAndare == null) pezzoDiverso = true;
		else pezzoDiverso = false;

		// se ho clicko su un pezzo diverso da quello clickato in precedenza tolgo le vecchie caselle attaccate

		if (pezzoDiverso && mp != null){
			for (int i = 0; i < casella.length; i++) {
				for (int j = 0; j < casella.length; j++) {
					if (casella[i][j].getPezzoContenuto() instanceof CasellaAttaccata) {
						casella[i][j].setPezzoContenuto(scacchiera.getScacchiera()[i][j]);
						casella[i][j].aggiornaImmagine();
					}
				}
			}
		}

		
		// guardo se il pezzo selezionate è del colore giusto in base al turno
			if (checkTurno() && !pezzoSelezionato.isBianco() && !(scacchiera.getScacchiera()[rigaMouse][colonnaMouse] instanceof Vuoto) ) {
				mostraMessaggio("seleziona un pezzo bianco" , false);
				return;
			}
        	else if (!checkTurno() && pezzoSelezionato.isBianco() && !(scacchiera.getScacchiera()[rigaMouse][colonnaMouse] instanceof Vuoto)) {
				mostraMessaggio("seleziona un pezzo nero" , false);
				return;
			}



		// genero le mosse possibili del pezzo sulla casella clickata (se possibile)
			try {
				mp = pezzoSelezionato.generaMossePossibiliSottoScacco(scacchiera.getScacchiera());
			} catch (Exception c) {
				mp = null;
			}



		
		// stampo a schermo le mosse possibili generate
		if (mp != null){
			for (int i = 0; i < mp.length; i++) {
				for (int j = 0; j < mp.length; j++) {
					if (mp[i][j] instanceof CasellaAttaccata){
						casella[i][j].setVecchioImFilPat(casella[i][j].getImmagineFilePath());
						casella[i][j].setPezzoContenuto(mp[i][j]);
						casella[i][j].aggiornaImmagine();	
					}
				}
			}
		}

		
		if (pezzoInCuiAndare instanceof CasellaAttaccata){

			casella[vecchiaRigaMossa1][vecchiaColMossa1].setMossaPrecedentemente(false);
			casella[vecchiaRigaMossa2][vecchiaColMossa2].setMossaPrecedentemente(false);

			casella[pezzoSelezionato.getRiga()][pezzoSelezionato.getCol()].setMossaPrecedentemente(true);
			casella[pezzoInCuiAndare.getRiga()][pezzoInCuiAndare.getCol()].setMossaPrecedentemente(true);

			casella[vecchiaRigaMossa1][vecchiaColMossa1].mouseExited();
			casella[vecchiaRigaMossa2][vecchiaColMossa2].mouseExited();

			casella[pezzoSelezionato.getRiga()][pezzoSelezionato.getCol()].mouseExited();
			casella[pezzoInCuiAndare.getRiga()][pezzoInCuiAndare.getCol()].mouseExited();

			vecchiaRigaMossa1 = pezzoSelezionato.getRiga();
			vecchiaColMossa1 = pezzoSelezionato.getCol();
			
			vecchiaRigaMossa2 = pezzoInCuiAndare.getRiga();
			vecchiaColMossa2 = pezzoInCuiAndare.getCol();


			// guardo se la mossa è un arrocco lato corto
			if (pezzoSelezionato instanceof Re && (pezzoInCuiAndare.getCol() - pezzoSelezionato.getCol()) == 3){
				scacchiera.arrocco(true, pezzoSelezionato.isBianco());
				aggiornaTesto();	
			}
			// guardo se la mossa è un arrocco lato lungo
			else if (pezzoSelezionato instanceof Re && (pezzoSelezionato.getCol() - pezzoInCuiAndare.getCol()) == 4){
				scacchiera.arrocco(false, pezzoSelezionato.isBianco());
				aggiornaTesto();
			}
			else {
				muovi(pezzoSelezionato.getRiga(), pezzoSelezionato.getCol(), pezzoInCuiAndare.getRiga(), pezzoInCuiAndare.getCol());
				
			}
		
			aggiornaScacchiera();

			try {
				salvaSuFile();
			} catch (IOException e1) {}
			
			
			if (scacchiera.checkForPatta()){
				jframe.removeMouseListener(this);
				mostraMessaggio("patta per 50 mosse noiose" , true);
				return;
			}

			if (scacchiera.senzaMossePossibili(pezzoSelezionato.isBianco()) && !scacchiera.checkForScacco()){
				jframe.removeMouseListener(this);
				mostraMessaggio("patta per stallo" , true);
				return;
			}

			if (scacchiera.checkForTripliceRipetizione()){
				jframe.removeMouseListener(this);
				mostraMessaggio("patta per triplice ripetizione" , true);
				return;
			}

			if (scacchiera.checkForScacco()) {
				mostraMessaggio("scacco" , false);
				if (scacchiera.senzaMossePossibili(pezzoSelezionato.isBianco())){
					jframe.removeMouseListener(this);
					mostraMessaggio("scacco matto" , true);
					return;
				}

			}
			else {
				aggiornaTesto();
			}


			if (conBot){
				mossaDelBot();
			}


			pezzoInCuiAndare = null;
			pezzoSelezionato = null;
			mp = null;
			
			posizione++;
			posizioneOriginale = scacchiera.getTurno();
		}

    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    public Casella[][] getCasella() {
        return casella;
    }

	public Scacchiera getScacchiera() {
		return scacchiera;
	}

	public JFrame getJframe() {
		return jframe;
	}

	public void setJframe(JFrame jframe) {
		this.jframe = jframe;
	}


	public void setCasella(Casella[][] casella) {
		this.casella = casella;
	}

	public void setScacchiera(Scacchiera scacchiera) {
		this.scacchiera = scacchiera;
	}

	public JTextField getTestoSopra() {
		return testoSopra;
	}

	public void setTestoSopra(JTextField testo) {
		this.testoSopra = testo;
	}

	public int getRigaMouse() {
		return rigaMouse;
	}

	public void setRigaMouse(int rigaMouse) {
		this.rigaMouse = rigaMouse;
	}

	public int getColonnaMouse() {
		return colonnaMouse;
	}

	public void setColonnaMouse(int colonnaMouse) {
		this.colonnaMouse = colonnaMouse;
	}

	public Pezzo[][] getMp() {
		return mp;
	}

	public void setMp(Pezzo[][] mp) {
		this.mp = mp;
	}

	public Pezzo getPezzoSelezionato() {
		return pezzoSelezionato;
	}

	public void setPezzoSelezionato(Pezzo pezzoSelezionato) {
		this.pezzoSelezionato = pezzoSelezionato;
	}

	public Pezzo getPezzoInCuiAndare() {
		return pezzoInCuiAndare;
	}

	public void setPezzoInCuiAndare(Pezzo pezzoInCuiAndare) {
		this.pezzoInCuiAndare = pezzoInCuiAndare;
	}

	public JButton getSalva() {
		return salva;
	}

	public void setSalva(JButton salva) {
		this.salva = salva;
	}

	public JButton getEsci() {
		return esci;
	}

	public void setEsci(JButton esci) {
		this.esci = esci;
	}

	public int getNumeroPartita() {
		return numeroPartita;
	}

	public void setNumeroPartita(int numeroSalvataggio) {
		this.numeroPartita = numeroSalvataggio;
	}

	public boolean isConBot() {
		return conBot;
	}

	public void setConBot(boolean conBot) {
		this.conBot = conBot;
	}

}
 