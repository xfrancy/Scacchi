package progettoScacchi.suSchermo;
import java.awt.Component;
import java.awt.Dimension;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import javax.swing.*;

import progettoScacchi.Main;
import progettoScacchi.pezzi.*;

/**
 * Rappresenta una singola casella della scacchiera grafica.
 * <p>
 * Ogni casella è composta da un {@link JLabel} Swing che mostra:
 * <ol>
 *   <li>Lo sfondo (chiaro o scuro) in base al tema grafico scelto.</li>
 *   <li>L'immagine del pezzo contenuto, sovrapposta allo sfondo.</li>
 *   <li>Eventualmente l'icona di {@link CasellaAttaccata}, sovrapposta ai precedenti.</li>
 * </ol>
 * Risponde agli eventi del mouse per aggiornare visivamente lo sfondo
 * (hover, ultima mossa evidenziata).
 * </p>
 *
 * @author Francesco Bortoletti
 * @version 1.0
 * @see Schermata
 * @see progettoScacchi.pezzi.Pezzo
 */
public class Casella {

    /** Percorso dell'immagine del pezzo precedentemente visualizzato (usato per CasellaAttaccata). */
    private String vecchioImFilPat;

    /** Percorso corrente dell'immagine del pezzo contenuto. */
    private String immagineFilePath;

    /** Percorso corrente dell'immagine di sfondo della casella. */
    private String casellaFilePath;

    /** Nome del tema grafico corrente (es. "Classico", "Legno", "Pietra"). */
    private String tema;

    /**
     * {@code true} se questa casella ha fatto parte dell'ultima mossa eseguita;
     * in tal caso viene evidenziata con uno sfondo "mosso".
     */
    private boolean mossaPrecedentemente = false;

    /** Il componente Swing che rappresenta visivamente la casella. */
    private JLabel casella;

    /** Il pezzo attualmente contenuto in questa casella. */
    private Pezzo pezzoContenuto;

    /** Indice di riga della casella sulla scacchiera (0–7). */
    private int i;

    /** Indice di colonna della casella sulla scacchiera (0–7). */
    private int j;

    /**
     * Crea una nuova casella nella posizione specificata con il pezzo dato.
     * <p>
     * Imposta le dimensioni (80×80 px), la posizione assoluta nella finestra
     * e lo sfondo iniziale in base alla parità di (i + j) e al tema corrente.
     * </p>
     *
     * @param i              riga della casella (0–7)
     * @param j              colonna della casella (0–7)
     * @param pezzoContenuto il pezzo da mostrare nella casella (o {@link progettoScacchi.pezzi.Vuoto})
     */
    public Casella(int i , int j , Pezzo pezzoContenuto) {
        this.tema = Main.getStileScacchiera();
        this.casella = new JLabel();
        this.i = i;
        this.j = j;
		casella.setBounds(this.j * 80, (this.i * 80) +120, 80, 80);

		if ((j + i) % 2 == 0) this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "Scuro.png";
		else this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "Chiaro.png";

		casella.setOpaque(true);
        this.pezzoContenuto = pezzoContenuto;

        aggiornaImmagine();  
    }

    /**
     * Aggiorna l'icona del {@link JLabel} sovrapponendo lo sfondo e l'immagine
     * del pezzo contenuto. Se il pezzo è una {@link CasellaAttaccata}, viene
     * aggiunto anche il livello con il pezzo sottostante ({@link #vecchioImFilPat}).
     */
    public void aggiornaImmagine(){
        ArrayList<String> immagini = new ArrayList<>();
        immagini.add(casellaFilePath);

        immagineFilePath = "progettoScacchi/suSchermo/immaginiPezzi/";
        immagineFilePath += this.pezzoContenuto.getClass().getSimpleName();
        immagineFilePath += (this.pezzoContenuto.isBianco()) ? "Bianco" : "Nero";
        immagineFilePath += ".png";

        immagini.add(immagineFilePath);

        if (this.pezzoContenuto instanceof CasellaAttaccata) {
            immagini.add(vecchioImFilPat);
            casella.setIcon(sovrapponiImmagini(immagini));
        }
        else casella.setIcon(sovrapponiImmagini(immagini));
    }

    /**
     * Forza l'aggiornamento dell'icona usando esplicitamente sfondo, immagine
     * del pezzo e il livello aggiuntivo salvato in {@link #vecchioImFilPat}.
     * Usato internamente per la visualizzazione della casella attaccata in hover.
     */
    private void imponiImmagine(){
        ArrayList<String> immagini = new ArrayList<>();
        immagini.add(casellaFilePath);
        immagini.add(immagineFilePath);
        immagini.add(vecchioImFilPat);
        casella.setIcon(sovrapponiImmagini(immagini));  
    }

    /**
     * Aggiorna lo sfondo al variante "selezionato" quando il mouse entra nella casella.
     * Se la casella contiene una {@link CasellaAttaccata}, mostra l'icona specifica
     * per la selezione ({@code CasellaAttaccataSelezionata.png}).
     */
    public void mouseEntered(){
		if ((j + i) % 2 == 0) this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "ScuroSelezionato.png";
		else this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "ChiaroSelezionato.png";

        if (pezzoContenuto instanceof CasellaAttaccata) {
            this.immagineFilePath = "progettoScacchi/suSchermo/immaginiPezzi/CasellaAttaccataSelezionata.png";
            imponiImmagine();
            return;
        }
        aggiornaImmagine();
    }

    /**
     * Ripristina lo sfondo normale (o "mosso" se la casella fa parte dell'ultima mossa)
     * quando il mouse esce dalla casella.
     */
    public void mouseExited(){
        if (mossaPrecedentemente){
            if ((j + i) % 2 == 0) this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "ScuroMosso.png";
		    else this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "ChiaroMosso.png";
        }
		else if ((j + i) % 2 == 0) this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "Scuro.png";
		else this.casellaFilePath = "progettoScacchi/suSchermo/sfondoScacchiera/" + tema + "/" + tema + "Chiaro.png";
        aggiornaImmagine();
    }

    /**
     * Sovrappone più immagini su un {@link JLayeredPane} e le converte in un {@link ImageIcon}.
     * <p>
     * Il livello 0 (sfondo) è visualizzato a 80×80 px, il livello 1 (pezzo) è scalato
     * a 60×60 px con margine di 10 px, i livelli successivi sono a 40×40 px.
     * </p>
     *
     * @param percorsiImmagini lista ordinata dei percorsi delle immagini da sovrapporre
     * @return l'icona risultante dalla sovrapposizione
     */
    private ImageIcon sovrapponiImmagini(ArrayList<String> percorsiImmagini) {
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(80, 80));

        for (int i = 0; i < percorsiImmagini.size(); i++) {
            String percorso = percorsiImmagini.get(i);
            ImageIcon icona = new ImageIcon(percorso);
            JLabel label;
            Image img;
            
            if (i == 0) {
                img = icona.getImage();
                label = new JLabel(new ImageIcon(img));
                label.setBounds(0, 0, 80, 80);
            } else if (i == 1){
                img = icona.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                label = new JLabel(new ImageIcon(img));
                label.setBounds(10,10,60, 60);
            }
            else {
                img = icona.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                label = new JLabel(new ImageIcon(img));
                label.setBounds(20,20,40, 40); 
            }

            layeredPane.add(label, Integer.valueOf(i));
        }

        ImageIcon iconaFinale = componenteToIcon(layeredPane);

        return iconaFinale;
    }

    /**
     * Converte un componente Swing in un {@link ImageIcon} renderizzando
     * il suo contenuto su un {@link BufferedImage}.
     *
     * @param comp il componente da convertire (deve avere una dimensione preferita)
     * @return l'icona risultante
     */
    private ImageIcon componenteToIcon(Component comp) {
        BufferedImage img = new BufferedImage(
            comp.getPreferredSize().width, 
            comp.getPreferredSize().height, 
            BufferedImage.TYPE_INT_ARGB 
        );
        Graphics2D g2d = img.createGraphics();
        comp.setSize(comp.getPreferredSize());
        comp.paint(g2d);
        g2d.dispose();

        return new ImageIcon(img);
    }

    /**
     * Indica se questa casella fa parte dell'ultima mossa eseguita.
     *
     * @return {@code true} se la casella è evidenziata come "mossa precedente"
     */
    public boolean isMossaPrecedentemente() {
        return mossaPrecedentemente;
    }

    /**
     * Imposta se questa casella deve essere evidenziata come parte dell'ultima mossa.
     *
     * @param mossaPrecedentemente {@code true} per abilitare l'evidenziazione
     */
    public void setMossaPrecedentemente(boolean mossaPrecedentemente) {
        this.mossaPrecedentemente = mossaPrecedentemente;
    }

    /**
     * Restituisce il {@link JLabel} Swing che rappresenta questa casella.
     *
     * @return il componente grafico della casella
     */
    public JLabel getCasella() {
        return casella;
    }

    /**
     * Restituisce il pezzo attualmente contenuto in questa casella.
     *
     * @return il pezzo contenuto
     */
    public Pezzo getPezzoContenuto() {
        return pezzoContenuto;
    }

    /**
     * Imposta il pezzo contenuto in questa casella senza aggiornare l'immagine.
     * Chiamare {@link #aggiornaImmagine()} per riflettere la modifica graficamente.
     *
     * @param pezzoContenuto il nuovo pezzo da assegnare
     */
    public void setPezzoContenuto(Pezzo pezzoContenuto) {
        this.pezzoContenuto = pezzoContenuto;
    }

    /**
     * Imposta il percorso dell'immagine del pezzo precedente, usato come
     * livello sottostante quando si visualizza una {@link CasellaAttaccata}.
     *
     * @param vecchioImFilPat il percorso dell'immagine precedente
     */
    public void setVecchioImFilPat(String vecchioImFilPat) {
        this.vecchioImFilPat = vecchioImFilPat;
    }

    /**
     * Restituisce il percorso corrente dell'immagine del pezzo visualizzato.
     *
     * @return il percorso dell'immagine del pezzo
     */
    public String getImmagineFilePath() {
        return immagineFilePath;
    }
}

 