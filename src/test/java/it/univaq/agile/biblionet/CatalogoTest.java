package it.univaq.agile.biblionet;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CatalogoTest {
	private Catalogo catalogo;
	private Persona utente;
	private Persona bibliotecario;
	private Persona responsabile;

	//eseguito prima di ogni test e per creare un catalogo con 2 libri
	@BeforeEach
	void preparaCatalogo() {
		// Lista degli autori del primo libro
		List<String> autoriHarryPotter = new ArrayList<>();
		autoriHarryPotter.add("J.K. Rowling");
		// Lista degli autori del secondo libro
		List<String> autoriPromessiSposi = new ArrayList<>();
		autoriPromessiSposi.add("Alessandro Manzoni");

		//Primo libro: è una novità ed è disponibile
		Libro harryPotter = new Libro("Harry Potter", autoriHarryPotter, "Salani", 2000,
				"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		// Secondo libro: non è una novità e non è disponibile
		Libro promessiSposi = new Libro("I promessi sposi", autoriPromessiSposi, "Mondadori", 1827,
				"978-88-04-7", "Romanzo", "Italiano", "14+", false, false);

		// Lista dei libri con cui creiamo il catalogo
		List<Libro> libri = new ArrayList<>();
		libri.add(harryPotter);
		libri.add(promessiSposi);
		catalogo = new Catalogo(libri);
		// Chi prenota: un utente (idoneo) e un bibliotecario (non idoneo)
		utente = new Persona("Aurora", "Braconi", Ruolo.UTENTE, "U0001");
		bibliotecario = new Persona("Anna", "Verdi", Ruolo.BIBLIOTECARIO, "B0002");
		responsabile = new Persona("Greta", "Rossi", Ruolo.RESPONSABILE, "R0001");
	}

	@Test
	@DisplayName("UE-03A: Dato che l'utente è nella schermata del catalogo, quando visualizza "
			+ "la lista dei libri, allora il sistema mostra l'elenco completo...")
	void testElencoCompleto() {
	//chiedo l'elenco al catalogo
		List<Libro> elenco = catalogo.getElencoLibri();

		// Controlliamo che ci siano 2 libri, nell'ordine in cui li abbiamo inseriti
		assertEquals(2, elenco.size());
		assertEquals("Harry Potter", elenco.get(0).getTitolo());
		assertEquals("I promessi sposi", elenco.get(1).getTitolo());
	}
	
	@Test
	@DisplayName("UE-03A: ... con dettagli,...")
	void testDettagliDelLibro() {
		// Prendiamo il primo libro dell'elenco
		Libro libro = catalogo.getElencoLibri().get(0);
		
		// Lista degli autori che ci aspettiamo
		List<String> autoriAttesi = new ArrayList<>();
		autoriAttesi.add("J.K. Rowling");
		
		// Controlliamo che ogni dettaglio sia quello che abbiamo inserito
		assertEquals("Harry Potter", libro.getTitolo());
		assertEquals(autoriAttesi, libro.getAutori());
		assertEquals("Salani", libro.getEditore());
		assertEquals(2000, libro.getAnno());
		assertEquals("978-88-04-6", libro.getIsbn());
		assertEquals("Fantasy", libro.getGenere());
		assertEquals("Italiano", libro.getLingua());
		assertEquals("10-12", libro.getFasciaEta());
		assertTrue(libro.isNovita());
	}

	@Test
	@DisplayName("UE-03A: ... stato (disponibile o non disponibile)")
	void testStatoDisponibileENonDisponibile() {
		// Chiediamo l'elenco al catalogo
		List<Libro> elenco = catalogo.getElencoLibri();
		
		// Il primo libro deve risultare disponibile, il secondo no
		assertTrue(elenco.get(0).isDisponibile(), "Harry Potter deve risultare disponibile");
		assertFalse(elenco.get(1).isDisponibile(), "I promessi sposi deve risultare non disponibile");
	}

	@Test
	@DisplayName("Un catalogo senza libri restituisce un elenco vuoto")
	void testCatalogoVuoto() {
		// Creiamo un catalogo senza nessun libro
		Catalogo vuoto = new Catalogo(new ArrayList<>());
		// L'elenco deve essere vuoto
		assertTrue(vuoto.getElencoLibri().isEmpty());
	}
	
	@Test
	@DisplayName("UE-04: Dato che l'utente seleziona un libro disponibile, quando clicca su 'Prenota', allora il sistema registra la prenotazione,...")
	void testPrenotazioneLibroDisponibile() {
		// Prendiamo il primo libro del catalogo (Harry Potter, disponibile)
		Libro libro = catalogo.getElencoLibri().get(0);
		// Prenotiamo il libro
		boolean prenotato = catalogo.prenotaLibro(utente, libro);
		// La prenotazione deve essere andata a buon fine
		assertTrue(prenotato);
	}

	@Test
	@DisplayName("UE-04: ... blocca la copia per gli altri")
	void testLibroBloccatoDopoPrenotazione() {
		// Prendiamo Harry Potter, che è disponibile
		Libro libro = catalogo.getElencoLibri().get(0);
		// Prenotiamo il libro
		catalogo.prenotaLibro(utente, libro);
		// Il libro prenotato non deve più essere disponibile
		assertFalse(catalogo.getElencoLibri().get(0).isDisponibile());
	}
	
	@Test
	@DisplayName("Un libro già occupato si può prenotare: la persona entra nella coda d'attesa")
	void testPrenotazioneLibroOccupatoMetteInCoda() {
		// Prendiamo I promessi sposi, che non è disponibile
		Libro libro = catalogo.getElencoLibri().get(1);
		// La prenotazione riesce e la persona è la prima della coda
		assertTrue(catalogo.prenotaLibro(utente, libro));
		assertEquals(1, libro.posizioneInCoda(utente));
	}

	@Test
	@DisplayName("La stessa persona non si può mettere in coda due volte per lo stesso libro")
	void testPrenotazioneDoppiaStessaPersona() {
		// Prendiamo Harry Potter, che è disponibile
		Libro libro = catalogo.getElencoLibri().get(0);
		// La prima prenotazione riesce, la seconda della stessa persona no
		assertTrue(catalogo.prenotaLibro(utente, libro));
		assertFalse(catalogo.prenotaLibro(utente, libro));
	}

	@Test
	@DisplayName("Una seconda persona che prenota lo stesso libro entra in coda in seconda posizione")
	void testSecondaPersonaInCoda() {
		Libro libro = catalogo.getElencoLibri().get(0);
		Persona altroUtente = new Persona("Greta", "Rossi", Ruolo.UTENTE, "U0003");
		catalogo.prenotaLibro(utente, libro);
		assertTrue(catalogo.prenotaLibro(altroUtente, libro));
		// L'ordine di arrivo è rispettato
		assertEquals(1, libro.posizioneInCoda(utente));
		assertEquals(2, libro.posizioneInCoda(altroUtente));
	}

	@Test
	@DisplayName("Un bibliotecario non può prenotare un libro")
	void testPrenotazioneNegataAlBibliotecario() {
		Libro libro = catalogo.getElencoLibri().get(0);
		assertFalse(catalogo.prenotaLibro(bibliotecario, libro));
		// Il libro resta disponibile
		assertTrue(libro.isDisponibile());
	}
	
	@Test
	@DisplayName("Un responsabile non può prenotare un libro")
	void testPrenotazioneNegataAlResponsabile() {
		Libro libro = catalogo.getElencoLibri().get(0);
		assertFalse(catalogo.prenotaLibro(responsabile, libro));
		// Il libro resta disponibile
		assertTrue(libro.isDisponibile());
	}

	@Test
	@DisplayName("Un libro che non è nel catalogo non si può prenotare")
	void testPrenotazioneLibroNonPresenteNelCatalogo() {
		// Creiamo la lista degli autori del libro
		List<String> autori = new ArrayList<>();
		autori.add("J.R.R. Tolkien");
		// Creiamo un libro che non inseriamo nel catalogo
		Libro estraneo = new Libro("Il Signore degli Anelli", autori, "Bompiani", 1954,
				"978-88-04-8", "Fantasy", "Italiano", "14+", false, true);
		// La prenotazione non deve riuscire
		assertFalse(catalogo.prenotaLibro(utente, estraneo));
	}

	@Test
	@DisplayName("Non si può prenotare senza scegliere nessun libro")
	void testPrenotazioneSenzaLibro() {
		// Se non scegliamo nessun libro (null), la prenotazione non deve riuscire
		assertFalse(catalogo.prenotaLibro(utente, null));
	}
	

	@Test
	@DisplayName("Non si può prenotare senza indicare la persona")
	void testPrenotazioneSenzaPersona() {
		Libro libro = catalogo.getElencoLibri().get(0);
		assertFalse(catalogo.prenotaLibro(null, libro));
	}
}