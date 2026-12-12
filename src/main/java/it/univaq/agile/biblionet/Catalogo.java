package it.univaq.agile.biblionet;
import java.util.*;

public class Catalogo {
	//LinkedHashMap ricorda l'ordine in cui abbiamo inserito gli elementi 
	private Map<String, Libro> mappaLibri = new LinkedHashMap<>();
	
	//Costruttore per popolare inizialmente il catalogo (aggiunta libri prevista nell'UE-08)
	public Catalogo(List<Libro> libriIniziali) { 
		if (libriIniziali != null )
			for (Libro libro : libriIniziali) mappaLibri.put(libro.getIsbn(), libro);
	}
	
	public void mostraLibri() {
	        for (Libro libro : mappaLibri.values()) {
	            System.out.println("Titolo: " + libro.getTitolo());
	            System.out.println("Autori: " + libro.getAutori());
	            System.out.println("Editore: " + libro.getEditore());
	            System.out.println("Anno: " + libro.getAnno());
	            System.out.println("ISBN: " + libro.getIsbn());
	            System.out.println("Genere: " + libro.getGenere());
	            System.out.println("Lingua: " + libro.getLingua());
	            System.out.println("Fascia età: " + libro.getFasciaEta());
	            System.out.println("Novità: " + libro.isNovita());
	            System.out.println("Disponibilità: " + libro.isDisponibile());
	        } 
	} 
	
	public List<Libro> getElencoLibri() { 
		return new ArrayList<>(mappaLibri.values());
	}
	
	// Prenotazione: la persona entra nella coda d'attesa del libro.
	// Se la copia è libera, viene riservata a lei; se è occupata, aspetta il proprio turno.
	public boolean prenotaLibro(Persona persona, Libro libro) { 
		// Serve una persona idonea (un utente iscritto) e un libro presente nel catalogo
		if (persona == null || !persona.isIdoneaAlPrestito()) return false;
		if (libro == null || !mappaLibri.containsKey(libro.getIsbn())) return false;
		// Ricordiamo se la copia è libera prima di mettere la persona in coda
		boolean copiaLibera = libro.isDisponibile();
		// Se la persona è già in coda per questo libro, la prenotazione non si ripete
		if (!libro.aggiungiInCoda(persona)) return false;
		// Con almeno una persona in coda il libro non è più "disponibile"
		libro.setDisponibile(false);
		if (copiaLibera) {
			System.out.println("Prenotazione effettuata con successo per " + libro.getTitolo() +
					". Puoi ritirare la tua copia presso la biblioteca.");
		} else {
			System.out.println("Prenotazione effettuata per " + libro.getTitolo() +
					": sei in posizione " + libro.posizioneInCoda(persona) + " nella coda d'attesa.");
		}
		return true;
	}
	
	// Cerca un libro con il suo ISBN. Se non esiste restituisce null
	public Libro trovaLibro(String isbn) {
		return mappaLibri.get(isbn);
	}
}
