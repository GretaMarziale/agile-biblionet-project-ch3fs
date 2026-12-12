package it.univaq.agile.biblionet;
import java.util.*;

public class Libro {
	private String titolo;
	private List<String> autori;
	private String editore;
	private int anno;
	private String isbn;
	private String genere;
	private String lingua;
	private String fasciaEta;
	private boolean novita;
	private boolean disponibile;
	// Utenti in attesa, conservati nell'ordine in cui hanno prenotato
	private Queue<Persona> codaAttesa = new LinkedList<>();
	
	public Libro(String titolo,List<String> autori,String editore,int anno,String isbn,
			String genere,String lingua,String fasciaEta,boolean novita,boolean disponibile) {
		 this.titolo = titolo;
		 this.autori = autori;
		 this.editore = editore;
		 this.anno = anno;
		 this.isbn = isbn;
		 this.genere = genere;
		 this.lingua = lingua;
		 this.fasciaEta = fasciaEta;
		 this.novita = novita;
		 this.disponibile = disponibile;
	}
	public String getTitolo() {
	    return titolo;
	}
	public void setTitolo(String titolo) {
        this.titolo = titolo;
    }
	public List<String> getAutori() {
	    return autori;
	}
	public void setAutori(List<String> autori) {
        this.autori = autori;
    }

	public String getEditore() {
	    return editore;
	}

    public void setEditore(String editore) {
        this.editore = editore;
    }
	public int getAnno() {
	    return anno;
	}
	 public void setAnno(int anno) {
	        this.anno = anno;
	}

	public String getIsbn() {
		return isbn;
	}

	public String getGenere() {
	    return genere;
	}
	public void setGenere(String genere) {
	        this.genere = genere;
	}
	public String getLingua() {
	    return lingua;
	}
	public void setLingua(String lingua) {
        this.lingua = lingua;
    }
	public String getFasciaEta() {
	    return fasciaEta;
	}
	public void setFasciaEta(String fasciaEta) {
	    this.fasciaEta = fasciaEta;
	}
	public boolean isNovita() {
	    return novita;
	}
	public void setNovita(boolean novita) {
        this.novita = novita;
    }
	public boolean isDisponibile() {
		return disponibile;
	}
	public void setDisponibile(boolean disponibile) {
		this.disponibile = disponibile;
	}
	
	// Aggiunge una persona in fondo alla coda.
	// Restituisce false se la persona è nulla o è già in coda.
	public boolean aggiungiInCoda(Persona persona) {
	    if (persona == null || codaAttesa.contains(persona)) return false;
	    return codaAttesa.add(persona);
	}

	// Restituisce la persona che ha la precedenza, senza rimuoverla.
	public Persona primoInCoda() {
	    return codaAttesa.peek();
	}

	// Rimuove dalla coda la persona che ha ritirato il libro.
	public Persona rimuoviPrimoDallaCoda() {
	    return codaAttesa.poll();
	}

	// Restituisce la posizione della persona: 1 è il primo posto.
	// Restituisce 0 se la persona non è in coda.
	public int posizioneInCoda(Persona persona) {
	    int posizione = 1;
	    for (Persona personaInCoda : codaAttesa) {
	        if (personaInCoda.equals(persona)) {
	            return posizione;
	        }
	        posizione++;
	    }
	    return 0;
	}

}


