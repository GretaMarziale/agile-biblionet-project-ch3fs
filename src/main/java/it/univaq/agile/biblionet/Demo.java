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
	System.out.println(utente.getNome() + " " + utente.getCognome() + " - " + utente.getRuolo()
	+ " - tessera " + utente.getCodiceTessera());
	System.out.println(bibliotecario.getNome() + " " + bibliotecario.getCognome() + " - " + bibliotecario.getRuolo()
	+ " - tessera " + bibliotecario.getCodiceTessera());
	System.out.println(responsabile.getNome() + " " + responsabile.getCognome() + " - " + responsabile.getRuolo()
	+ " - tessera " + responsabile.getCodiceTessera());
	
	// UE-03A: Consultazione catalogo
	System.out.println();
	System.out.println("---- UE-03A Consultazione catalogo: Come utente voglio visualizzare l'intero catalogo, così da poter "
			+ "esplorare tutti i libri disponibili nella biblioteca. ----");
	catalogo.mostraLibri();
	
	//  UE-04: Prenotazione dei libri 
	System.out.println();
	System.out.println("---- UE-04 Prenotazione dei libri: Come utente, voglio poter prenotare i libri che mi interessano "
			+ "così da effettuarne il prestito non appena disponibili ----");
	catalogo.prenotaLibro(utente, promessiSposi);
	System.out.println("Disponibile dopo la prenotazione? " + promessiSposi.isDisponibile());
	System.out.println("Seconda prenotazione dello stesso libro riuscita? " + catalogo.prenotaLibro(utente, promessiSposi));
	
	//  UE-07: Registrazione del prestito
	System.out.println();
	System.out.println("---- UE-07 Registrazione del prestito: Come bibliotecario, voglio identificare l'utente e la copia al banco,"
			+ " così che posso effettuare la registrazione del prestito ----");
	Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");
	System.out.println("Prestito registrato: " + prestito.getPersona().getNome() + " ha preso "
	+ prestito.getLibro().getTitolo());
	System.out.println("Harry Potter è disponibile? " + harryPotter.isDisponibile());
	
	System.out.println();
	System.out.println("Casi in cui il prestito viene rifiutato (risultato null = rifiutato):");
	System.out.println("- Bibliotecario come richiedente: "
	+ biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), bibliotecario.getCodiceTessera(), "978-88-04-8"));
	System.out.println("- Libro già in prestito: "
	+ biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6"));
	System.out.println("- Tessera inesistente: "
	+ biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), "U9999", "978-88-04-8"));
	System.out.println("- ISBN inesistente: "
	+ biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "000-00-00-0"));
	
	//  UE-10: Restituzione di una copia
	System.out.println();
	System.out.println("---- UE-10 Restituzione di una copia: Come bibliotecario, voglio registrare la restituzione di una copia al banco,"
			+ " così che il sistema aggiorni lo stato della copia a disponibile  ----");
	boolean restituito = biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
	System.out.println("Restituzione riuscita? " + restituito);
	System.out.println("Harry Potter è di nuovo disponibile? " + harryPotter.isDisponibile());
	System.out.println("Restituirlo una seconda volta riesce? " + biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6"));
	
	// Stato finale
	System.out.println();
	System.out.println("---- Stato finale del catalogo ----");
	catalogo.mostraLibri();
	}
}
