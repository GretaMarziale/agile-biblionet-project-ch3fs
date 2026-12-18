package it.univaq.agile.biblionet;

import java.util.*;
import java.time.LocalDate;

public class SistemaBiblioteca {
	// Contatore progressivo per le tessere. Parte da 1 e aumenta di 1 ogni volta che qualcuno si registra.
	private int contatoreTessere = 1;
	// Rubrica delle persone registrate: si cerca con il codice della tessera
	private Map<String, Persona> persone = new HashMap<>();
	// Il catalogo dei libri della biblioteca
	private Catalogo catalogo;
	// Tutti i prestiti in corso: si cerca con l'ISBN del libro prestato.
	// LinkedHashMap ricorda l'ordine in cui i prestiti sono stati fatti (serve all'elenco di UE-09)
	private Map<String, Prestito> prestitiAttivi = new LinkedHashMap<>();
	private Politiche politiche = new Politiche();


	// Costruttore senza catalogo: ne crea uno vuoto (così i test di registrazione continuano a funzionare)
	public SistemaBiblioteca() {
		this(new Catalogo(new ArrayList<>()));
	}

	// Costruttore con il catalogo della biblioteca
	public SistemaBiblioteca(Catalogo catalogo) {
		this.catalogo = catalogo;
	}
	
	// Politiche di prestito
	public Politiche getPolitiche() {
		return politiche;
	}

	// Registrazione di una persona
	public Persona registra(String nome, String cognome, Ruolo ruolo) {
		// Senza ruolo non si può creare la tessera: la registrazione non si fa
		if (ruolo == null) return null;
		// Crea il codice della tessera unendo prefisso e contatore formattato a 4 cifre (poiché sono circa 6000 iscritti)
		String codice = ruolo.getPrefisso() + String.format("%04d", contatoreTessere++);
		// Crea la nuova persona e la salva nella rubrica
		Persona persona = new Persona(nome, cognome, ruolo, codice);
		persone.put(codice, persona);
		// Restituisce la persona registrata
		return persona;
	}

	// Cerca una persona con il codice della tessera. Se non esiste restituisce null
	public Persona trovaPersona(String codiceTessera) {
		return persone.get(codiceTessera);
	}

	// Accesso al servizio: la persona inserisce la tessera. Se non esiste restituisce null
	public Persona accedi(String codiceTessera) {
		return trovaPersona(codiceTessera);
	}
	
	// Solo il responsabile può impostare le durate; durate non valide vengono rifiutate
	public boolean impostaDurataPrestiti(String codiceTessera, int durataStandard, int durataNovita) {
		Persona persona = trovaPersona(codiceTessera);
		if (persona == null || persona.getRuolo() != Ruolo.RESPONSABILE) return false;
		return politiche.impostaDurate(durataStandard, durataNovita);
	}
	
	// Prenotazione di un libro da parte di una persona, indicata con la tessera
	public boolean prenota(String codiceTessera, String isbn) {
		return catalogo.prenotaLibro(trovaPersona(codiceTessera), catalogo.trovaLibro(isbn));
	}
	
	// Vero se la tessera appartiene a un bibliotecario (solo lui può usare le funzioni del banco)
	private boolean isBibliotecario(String codiceTessera) {
		Persona p = trovaPersona(codiceTessera);
		return p != null && p.getRuolo() == Ruolo.BIBLIOTECARIO;
	}

	// Registra il prestito: associa la persona al libro, se è possibile.
	// Lo può fare solo il bibliotecario: la sua tessera è il primo parametro
	public Prestito registraPrestito(String tesseraBibliotecario, String codiceTessera, String isbn) {
		if (!isBibliotecario(tesseraBibliotecario)) return null;
		Persona persona = trovaPersona(codiceTessera);
		Libro libro = catalogo.trovaLibro(isbn);
		// Se la persona o il libro non esistono, il prestito non si fa
		if (persona == null || libro == null) return null;
		// Solo un utente può prendere in prestito, e solo se il libro non è già in prestito
		if (!persona.isIdoneaAlPrestito() || prestitiAttivi.containsKey(isbn)) return null;
		// Se qualcuno è in coda, la copia è riservata al primo: solo lui può ritirarla
		Persona primoInCoda = libro.primoInCoda();
		if (primoInCoda != null) {
			if (!primoInCoda.equals(persona)) return null;
			// Ritira la copia: esce dalla coda
			libro.rimuoviPrimoDallaCoda();
	    } else if (!libro.isDisponibile()) {
	    	// Nessuno in coda, ma il libro non è disponibile: non si presta
	    	return null;
	    }
		// Creiamo il prestito, segniamo il libro non disponibile e ricordiamo il prestito
		// La scadenza dipende dal tipo di libro e dalle durate decise dal responsabile
		LocalDate oggi = LocalDate.now();
		Prestito prestito = new Prestito(persona, libro, oggi, politiche.calcolaScadenza(libro, oggi));
		libro.setDisponibile(false);
		prestitiAttivi.put(isbn, prestito);
		return prestito;
	}

	// Cerca il prestito in corso di un libro dal suo ISBN. Se non è in prestito restituisce null
	public Prestito trovaPrestito(String isbn) {
		return prestitiAttivi.get(isbn);
	}
	
	// Registra il rientro di un libro: chiude il prestito. Se c'è qualcuno in coda la copia resta
	// riservata al primo, altrimenti torna disponibile
	public boolean registraRestituzione(String tesseraBibliotecario, String isbn) {
		// Solo il bibliotecario può registrare un rientro
		if (!isBibliotecario(tesseraBibliotecario)) return false;
		Prestito prestito = prestitiAttivi.get(isbn);
		// Se quel libro non è in prestito, non c'è niente da restituire 
		if (prestito == null) return false; 
		// Chiudiamo il prestito 
		prestitiAttivi.remove(isbn); 
		// Se nessuno è in coda la copia torna disponibile; altrimenti resta riservata al primo della coda
		if (prestito.getLibro().primoInCoda() == null) prestito.getLibro().setDisponibile(true); 
		return true;
	 }
	 
	 // Elenco delle copie riservate (in coda c'è qualcuno e il libro non è ancora stato ritirato).
	 // Lo può vedere solo il bibliotecario: per tutti gli altri (o tessera inesistente) restituisce null
	 public List<Libro> getCopieRiservate(String codiceTessera) {
			Persona richiedente = trovaPersona(codiceTessera);
			if (richiedente == null || richiedente.getRuolo() != Ruolo.BIBLIOTECARIO) return null;
			List<Libro> riservate = new ArrayList<>();
			for (Libro libro : catalogo.getElencoLibri()) {
				if (libro.primoInCoda() != null && !prestitiAttivi.containsKey(libro.getIsbn())) {
					riservate.add(libro);
				}
			}
			return riservate;
	 }

	 // Stampa per il bibliotecario le copie riservate e per chi sono
	 public void mostraCopieRiservate(String codiceTessera) {
		 List<Libro> riservate = getCopieRiservate(codiceTessera);
		 // Se chi chiede non è un bibliotecario il sistema rifiuta
		 if (riservate == null) {
			 System.out.println("Operazione non consentita.");
			 return;
		 }
		 for (Libro libro : riservate) {
			 Persona p = libro.primoInCoda();
			 System.out.println(libro.getTitolo() + " - riservata a " + p.getNome() + " " + p.getCognome()
				+ " (tessera " + p.getCodiceTessera() + ")");
		 }
	 }
	 
	 // Restituisce la posizione di una persona nella coda d'attesa di un libro (1 = è il suo turno). Restituisce 0 se la tessera o l'ISBN non esistono, oppure se la persona non è in coda
	 public int posizioneInCoda(String codiceTessera, String isbn) {
		 Persona persona = trovaPersona(codiceTessera);
		 Libro libro = catalogo.trovaLibro(isbn);
		 if (persona == null || libro == null) return 0;
		 return libro.posizioneInCoda(persona);
	 }
	 
	// Mostra a schermo la posizione in coda, così l'utente sa quando sarà il suo turno
	public void mostraPosizioneInCoda(String codiceTessera, String isbn) {
		 int posizione = posizioneInCoda(codiceTessera, isbn);
		 if (posizione == 0) {
			System.out.println("Non sei in coda per questo libro.");
		 } else if (posizione == 1) {
			System.out.println("Sei il primo in coda: sarai il prossimo ad avere il libro.");
		 } else {
		    System.out.println("Sei in posizione " + posizione + " nella coda d'attesa.");
		 }
	}

	 // Elenco dei prestiti in corso di una persona, nell'ordine in cui sono stati fatti. Se la tessera non esiste o l'utente non ha prestiti restituisce una lista vuota. Solo gli utenti possono avere prestiti: per bibliotecario e responsabile restituisce null (non autorizzato)
	 public List<Prestito> getPrestiti(String codiceTessera) {
		 List<Prestito> prestitiPersona = new ArrayList<>();
		 Persona persona = trovaPersona(codiceTessera);
	     if (persona == null) return prestitiPersona;
		 if (!persona.isIdoneaAlPrestito()) return null;
		 // Scorriamo i prestiti in corso e teniamo solo quelli della persona
		 for (Prestito prestito : prestitiAttivi.values()) {
			 if (prestito.getPersona().equals(persona)) prestitiPersona.add(prestito);
		 }
		 return prestitiPersona;
	 }

	 // Mostra a schermo i prestiti dell'utente con le relative scadenze, così può tenerne traccia. Ogni Prestito dà il libro (getLibro) e la data di scadenza (getDataScadenza).
	 public void mostraPrestiti(String codiceTessera) {
		 if (trovaPersona(codiceTessera) == null) {
			 System.out.println("Tessera non riconosciuta.");
			 return;
		 }
		 List<Prestito> prestitiPersona = getPrestiti(codiceTessera);
		 // null = la persona non è un utente: il sistema rifiuta
		 if (prestitiPersona == null) {
			 System.out.println("Operazione non consentita.");
			 return;
		 }
		 if (prestitiPersona.isEmpty()) {
			 System.out.println("Non hai nessun prestito in corso.");
			 return;
		 }
		 for (Prestito prestito : prestitiPersona) {
			 System.out.println("- " + prestito.getLibro().getTitolo() + ": da restituire entro il " + prestito.getDataScadenza());
		 }
	 }
		
	 // Restituisce una frase che spiega il motivo se il rinnovo non è possibile. Se il rinnovo è consentito restituisce null (cioè "nessun motivo di rifiuto"). 
	 public String motivoRifiutoRinnovo(String codiceTessera, String isbn) {
		 Persona persona = trovaPersona(codiceTessera);
		 if (persona == null) return "tessera non riconosciuta.";
		 if (catalogo.trovaLibro(isbn) == null) return "ISBN inesistente, il libro non è nel catalogo.";
		 Prestito prestito = prestitiAttivi.get(isbn);
		 // Senza prestito in corso per quel libro non c'è niente da rinnovare
		 if (prestito == null) return "il libro non è in prestito.";
		 // Può rinnovare solo chi ha preso il libro
		 if (!prestito.getPersona().equals(persona)) return "non sei il titolare di questo prestito.";
		 // Un prestito si può rinnovare una sola volta
		 if (prestito.isRinnovato()) return "il prestito è già stato rinnovato (si può rinnovare una sola volta).";
		 // Se qualcuno è in coda il libro spetta a lui: il rinnovo viene rifiutato
		 if (prestito.getLibro().primoInCoda() != null) return "ci sono altri utenti in coda per questo libro.";
		 return null;
	 }

	 // Richiesta di rinnovo di un prestito. Restituisce true se il rinnovo è concesso, false se è rifiutato 
	 // (in tal caso il sistema stampa il motivo, preso da motivoRifiutoRinnovo)
	 public boolean rinnovaPrestito(String codiceTessera, String isbn) {
		 String motivo = motivoRifiutoRinnovo(codiceTessera, isbn);
		 if (motivo != null) {
			 System.out.println("Rinnovo rifiutato: " + motivo);
			 return false;
		 }
		 Prestito prestito = prestitiAttivi.get(isbn);
		 Libro libro = prestito.getLibro();
		 // La nuova scadenza si calcola dalla scadenza attuale, con la durata decisa dal responsabile (UE-02A)
		 prestito.rinnova(politiche.calcolaScadenza(libro, prestito.getDataScadenza()));
		 System.out.println("Rinnovo effettuato: la nuova scadenza è il " + prestito.getDataScadenza() + ".");
		 return true;
	 }
	
}