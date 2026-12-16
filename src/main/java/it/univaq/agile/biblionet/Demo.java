package it.univaq.agile.biblionet;

import java.util.*;

public class Demo {

	public static void main(String[] args) {

		List<String> autoriHarryPotter = new ArrayList<>();
		autoriHarryPotter.add("J.K. Rowling");
		List<String> autoriPromessiSposi = new ArrayList<>();
		autoriPromessiSposi.add("Alessandro Manzoni");
		List<String> autoriSignoreDegliAnelli = new ArrayList<>();
		autoriSignoreDegliAnelli.add("J.R.R. Tolkien");
	
		// Harry Potter è una novità, gli altri due sono libri standard
		Libro harryPotter = new Libro("Harry Potter", autoriHarryPotter, "Salani", 2000,
		"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		Libro promessiSposi = new Libro("I promessi sposi", autoriPromessiSposi, "Mondadori", 1827,
		"978-88-04-7", "Romanzo", "Italiano", "14+", false, true);
		Libro signoreDegliAnelli = new Libro("Il Signore degli Anelli", autoriSignoreDegliAnelli, "Bompiani", 1954,
		"978-88-04-8", "Fantasy", "Italiano", "14+", false, true);
	
		// libri iniziali
		List<Libro> libri = new ArrayList<>();
		libri.add(harryPotter);
		libri.add(promessiSposi);
		libri.add(signoreDegliAnelli);
	
		Catalogo catalogo = new Catalogo(libri);
		SistemaBiblioteca biblioteca = new SistemaBiblioteca(catalogo);
	
		//  UE-01: Registrazione al servizio
		System.out.println("---- UE-01 Registrazione al servizio: Come persona che usa il sistema bibliotecario voglio registrarmi"
				+ " al servizio inserendo i miei dati, così da ottenere un identificativo e accedere alle funzioni del mio ruolo. ----");
		Persona utente = biblioteca.registra("Greta", "Marziale", Ruolo.UTENTE);
		Persona bibliotecario = biblioteca.registra("Aurora", "Mezzetti", Ruolo.BIBLIOTECARIO);
		Persona responsabile = biblioteca.registra("Anna Lou", "Cecchetti", Ruolo.RESPONSABILE);
		Persona utente2 = biblioteca.registra("Luca", "Bianchi", Ruolo.UTENTE);
		Persona utente3 = biblioteca.registra("Sofia", "Conti", Ruolo.UTENTE);
		Persona[] tutti = {utente, bibliotecario, responsabile, utente2, utente3};
		for (Persona p : tutti) {
			System.out.println(p.getNome() + " " + p.getCognome() + " - " + p.getRuolo() + " - tessera " + p.getCodiceTessera());
		}
		// Teniamo le tessere in variabili
		String tessUtente = utente.getCodiceTessera();
		String tessBib = bibliotecario.getCodiceTessera();
		String tessResp = responsabile.getCodiceTessera();
		String tessUtente2 = utente2.getCodiceTessera();
		String tessUtente3 = utente3.getCodiceTessera();
	
		//  UE-16: Accesso al servizio
		System.out.println();
		System.out.println("---- UE-16 Accesso al servizio: Come persona che usa il sistema bibliotecario, voglio "
				+ "accedere al servizio con il mio identificativo (tessera), così da usare le funzioni del mio ruolo. ----");
		Persona[] chiAccede = {utente, utente2, utente3, bibliotecario, responsabile};
		for (Persona p : chiAccede) {
			Persona accesso = biblioteca.accedi(p.getCodiceTessera());
			System.out.println("Accesso con la tessera " + p.getCodiceTessera() + ": " + accesso.getNome() + " " + accesso.getCognome()
			+ " (" + accesso.getRuolo() + ")");
			System.out.println("   Funzioni: " + accesso.getFunzioni());
		}
		System.out.println("Accesso con una tessera inesistente: " + biblioteca.accedi("U9999"));
	
		//  UE-02A: Politiche di prestito
		System.out.println();
		System.out.println("---- UE-02A Politiche di prestito: Come responsabile del sistema bibliotecario, voglio impostare la durata dei prestiti (diversa tra libri standard e novità),  "
				+ "così che il sistema calcoli automaticamente la data di restituzione corretta al momento del prestito. ----");
		System.out.println("Durate di partenza: " + biblioteca.getPolitiche().getDurataStandard() + " giorni (standard), "
		+ biblioteca.getPolitiche().getDurataNovita() + " giorni (novità)");
		System.out.println("- Un utente prova a cambiare le durate: " + biblioteca.impostaDurataPrestiti(tessUtente, 20, 7));
		System.out.println("- Durata non valida (0 giorni): " + biblioteca.impostaDurataPrestiti(tessResp, 0, 7));
		System.out.println("- Il responsabile imposta 20 giorni (standard) e 7 (novità): " + biblioteca.impostaDurataPrestiti(tessResp, 20, 7));
		System.out.println("Nuove durate: " + biblioteca.getPolitiche().getDurataStandard() + " giorni (standard), "
		+ biblioteca.getPolitiche().getDurataNovita() + " giorni (novità)");
	
		// UE-03A: Consultazione catalogo
		System.out.println();
		System.out.println("---- UE-03A Consultazione catalogo: Come utente voglio visualizzare l'intero catalogo, così da poter "
				+ "esplorare tutti i libri disponibili nella biblioteca. ----");
		catalogo.mostraLibri();
	
		//  UE-04: Prenotazione dei libri
		System.out.println();
		System.out.println("---- UE-04 Prenotazione dei libri: Come utente, voglio poter prenotare i libri che mi interessano "
				+ "così da effettuarne il prestito non appena disponibili ----");
		biblioteca.prenota(tessUtente, "978-88-04-7");
		System.out.println("I promessi sposi è disponibile dopo la prenotazione? " + promessiSposi.isDisponibile());
		System.out.println("Seconda prenotazione dello stesso libro riuscita? " + biblioteca.prenota(tessUtente, "978-88-04-7"));
		System.out.println("Il bibliotecario può prenotare? " + biblioteca.prenota(tessBib, "978-88-04-7"));
	
		//  UE-07: Registrazione del prestito (da ora la fa solo il bibliotecario, con la sua tessera)
		System.out.println();
		System.out.println("---- UE-07 Registrazione del prestito: Come bibliotecario, voglio identificare l'utente e la copia al banco,"
				+ " così che posso effettuare la registrazione del prestito ----");
		Prestito prestito = biblioteca.registraPrestito(tessBib, tessUtente, "978-88-04-7");
		System.out.println("Prestito registrato: " + prestito.getPersona().getNome() + " ha ritirato " + prestito.getLibro().getTitolo()
		+ " (che aveva prenotato), da restituire entro il " + prestito.getDataScadenza());
		System.out.println("Posizione in coda di " + utente.getNome() + " dopo il ritiro: " + biblioteca.posizioneInCoda(tessUtente, "978-88-04-7"));
		Prestito prestitoHarry = biblioteca.registraPrestito(tessBib, tessUtente, "978-88-04-6");
		System.out.println("Prestito registrato: " + prestitoHarry.getPersona().getNome() + " ha preso " + prestitoHarry.getLibro().getTitolo()
		+ " (novità), da restituire entro il " + prestitoHarry.getDataScadenza());
		System.out.println("Harry Potter è disponibile? " + harryPotter.isDisponibile());
	
		System.out.println();
		System.out.println("Casi in cui il prestito viene rifiutato (risultato null = rifiutato):");
		System.out.println("- Bibliotecario come richiedente: "
		+ biblioteca.registraPrestito(tessBib, tessBib, "978-88-04-8"));
		System.out.println("- Un utente al posto del bibliotecario: "
		+ biblioteca.registraPrestito(tessUtente2, tessUtente2, "978-88-04-8"));
		System.out.println("- Libro già in prestito: "
		+ biblioteca.registraPrestito(tessBib, tessUtente2, "978-88-04-6"));
		System.out.println("- Tessera inesistente: "
		+ biblioteca.registraPrestito(tessBib, "U9999", "978-88-04-8"));
		System.out.println("- ISBN inesistente: "
		+ biblioteca.registraPrestito(tessBib, tessUtente, "000-00-00-0"));
		Prestito prestitoSignore = biblioteca.registraPrestito(tessBib, tessUtente, "978-88-04-8");
		System.out.println("Prestito registrato: " + prestitoSignore.getPersona().getNome() + " ha preso " + prestitoSignore.getLibro().getTitolo());
	
	    //  UE-17: Coda d'attesa
		System.out.println();
		System.out.println("---- UE-17 Coda d'attesa: Come utente, voglio poter essere inserito nella coda d'attesa di un libro, "
				+ " così da poter comunque prenotare una copia già occupata e ottenerla non appena torna disponibile. ----");
		biblioteca.prenota(tessUtente2, "978-88-04-6");
		biblioteca.prenota(tessUtente3, "978-88-04-6");
		System.out.println("Harry Potter è disponibile? " + harryPotter.isDisponibile());
	
		//  UE-06: Visualizzazione della coda di attesa
		System.out.println();
		System.out.println("---- UE-06 Visualizzazione della coda di attesa: Come utente, voglio poter vedere la mia posizione in coda "
				+ "di attesa, così da sapere quando sarà il mio turno per prendere in prestito il libro. ----");
		System.out.print("Luca: ");
		biblioteca.mostraPosizioneInCoda(tessUtente2, "978-88-04-6");
		System.out.print("Sofia: ");
		biblioteca.mostraPosizioneInCoda(tessUtente3, "978-88-04-6");
		System.out.print("Greta (ha già il libro, non è in coda): ");
		biblioteca.mostraPosizioneInCoda(tessUtente, "978-88-04-6");
	
		//  UE-13: Rinnovo del prestito
		System.out.println();
		System.out.println("---- UE-13 Rinnovo del prestito: Come utente, voglio richiedere online il rinnovo di un libro che ho in prestito, "
				+ "così da prorogare la data di scadenza. ----");
		System.out.println("Scadenza de I promessi sposi prima del rinnovo: " + prestito.getDataScadenza());
		System.out.println("Rinnovo riuscito? " + biblioteca.rinnovaPrestito(tessUtente, "978-88-04-7"));
		System.out.println("Nuova scadenza (stessa durata impostata in UE-02A): " + prestito.getDataScadenza());
		System.out.println();
		System.out.println("Casi in cui il rinnovo viene rifiutato:");
		System.out.println("- Secondo rinnovo dello stesso prestito: " + biblioteca.rinnovaPrestito(tessUtente, "978-88-04-7"));
		System.out.println("- Harry Potter, che ha utenti in coda: " + biblioteca.rinnovaPrestito(tessUtente, "978-88-04-6"));
		System.out.println("- Un utente che non ha preso il libro: " + biblioteca.rinnovaPrestito(tessUtente2, "978-88-04-8"));
		System.out.println("- Libro non in prestito: " + biblioteca.rinnovaPrestito(tessUtente, "000-00-00-0"));
	
		//  UE-09: Visualizzazione dei prestiti
		System.out.println();
		System.out.println("---- UE-09 Visualizzazione dei prestiti: Come utente, voglio visualizzare i prestiti che ho effettuato e le relative scadenze,  "
				+ "così da tenere traccia dei libri che ho preso in prestito e dei tempi di restituzione. ----");
		System.out.println("Prestiti di Greta:");
		biblioteca.mostraPrestiti(tessUtente);
		System.out.println("Prestiti di Luca:");
		biblioteca.mostraPrestiti(tessUtente2);
		System.out.println("Il bibliotecario prova a vedere i prestiti:");
		biblioteca.mostraPrestiti(tessBib);
	
		//  UE-10: Restituzione di una copia
		System.out.println();
		System.out.println("---- UE-10 Restituzione di una copia: Come bibliotecario, voglio registrare la restituzione di una copia al banco,"
				+ " così che il sistema aggiorni lo stato della copia a disponibile. (Nota: se nessuno è in coda, altrimenti la copia diventa riservata al primo utente della coda). ----");
		System.out.println("Un utente prova a registrare la restituzione: " + biblioteca.registraRestituzione(tessUtente, "978-88-04-6"));
		boolean restituito = biblioteca.registraRestituzione(tessBib, "978-88-04-6");
		System.out.println("Restituzione riuscita? " + restituito);
		System.out.println("Harry Potter è disponibile? " + harryPotter.isDisponibile() + " (ha utenti in coda: è riservato al primo)");
		System.out.println("Restituirlo una seconda volta riesce? " + biblioteca.registraRestituzione(tessBib, "978-88-04-6"));
		System.out.println("Restituzione de Il Signore degli Anelli (nessuno in coda): " + biblioteca.registraRestituzione(tessBib, "978-88-04-8"));
		System.out.println("Il Signore degli Anelli è disponibile? " + signoreDegliAnelli.isDisponibile());
	
	
		//  UE-05: Visualizzazione delle prenotazioni
		System.out.println();
		System.out.println("---- UE-05 Visualizzazione delle prenotazioni: Come bibliotecario, voglio visualizzare le copie in stato ‘riservato’ e i dati del relativo destinatario,  "
				+ "così da consegnare la copia corretta all’utente che ne ha effettuato la prenotazione. ----");
		System.out.println("Copie riservate viste dal bibliotecario:");
		biblioteca.mostraCopieRiservate(tessBib);
		System.out.println("Copie riservate viste da un utente:");
		biblioteca.mostraCopieRiservate(tessUtente2);
		System.out.println();
		System.out.println("Consegna della copia (risultato null = rifiutato):");
		System.out.println("- A Sofia, che non è la prima in coda: " + biblioteca.registraPrestito(tessBib, tessUtente3, "978-88-04-6"));
		Prestito prestitoLuca = biblioteca.registraPrestito(tessBib, tessUtente2, "978-88-04-6");
		System.out.println("- A Luca, primo in coda: prestito registrato per " + prestitoLuca.getPersona().getNome()
		+ ", da restituire entro il " + prestitoLuca.getDataScadenza());
		System.out.println("Copie riservate dopo il ritiro:");
		if (biblioteca.getCopieRiservate(tessBib).isEmpty()) System.out.println("Nessuna copia riservata al momento.");
		System.out.print("Sofia, ora che Luca ha ritirato il libro: ");
		biblioteca.mostraPosizioneInCoda(tessUtente3, "978-88-04-6");
	
		// Stato finale
		System.out.println();
		System.out.println("---- Stato finale del catalogo ----");
		for (Libro libro : catalogo.getElencoLibri()) {
			Prestito inCorso = biblioteca.trovaPrestito(libro.getIsbn());
			String stato;
			if (inCorso != null) stato = "in prestito a " + inCorso.getPersona().getNome();
			else if (libro.isDisponibile()) stato = "disponibile";
			else stato = "riservato";
			System.out.println("- " + libro.getTitolo() + ": " + stato);
		}
	}
}
