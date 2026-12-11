package it.univaq.agile.biblionet;
import java.util.*; 

public enum Ruolo {
	/* Definiamo i ruoli del sistema; la lettera tra parentesi è il prefisso usato 
	 * nel codice della tessera (U per Utente, B per Bibliotecario, R per Responsabile) */
	UTENTE("U"),
	BIBLIOTECARIO("B"),
	RESPONSABILE("R");
	
	// La variabile che conterrà la lettera del ruolo ("U", "B", "R")
	private final String prefisso;
	
	// Costruttore 
    Ruolo(String prefisso) {
        this.prefisso = prefisso;
    }
    
    // Metodo getter per leggere la lettera
    public String getPrefisso() {
    	return prefisso;
    }
    
    // Le funzioni che il sistema mostra a chi accede con questo ruolo (UE-16)
    public List<String> getFunzioni() {
        List<String> funzioni = new ArrayList<>();
        switch (this) {
            case UTENTE:
                funzioni.add("Consultare il catalogo");
                funzioni.add("Prenotare un libro");
                funzioni.add("Vedere la mia posizione in coda");
                funzioni.add("Vedere i miei prestiti");
                funzioni.add("Rinnovare un prestito");
                break;
            case BIBLIOTECARIO:
                funzioni.add("Registrare un prestito");
                funzioni.add("Registrare una restituzione");
                funzioni.add("Vedere le copie riservate");
                break;
            case RESPONSABILE:
                funzioni.add("Impostare la durata dei prestiti");
                break;
        }
        return funzioni;
    }
}
