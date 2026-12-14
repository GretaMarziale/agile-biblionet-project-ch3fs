package it.univaq.agile.biblionet;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class PrestitiUtenteTest {
	private SistemaBiblioteca biblioteca;
	private Persona utente1;
	private Persona utente2;
	private Persona bibliotecario;
	private Persona responsabile;

	
	@BeforeEach
	void preparaBiblioteca() {
		List<String> autoriHarryPotter = new ArrayList<>();
		autoriHarryPotter.add("J.K. Rowling");
		List<String> autoriSignore = new ArrayList<>();
		autoriSignore.add("J.R.R. Tolkien");
		List<String> autoriPromessiSposi = new ArrayList<>();
		autoriPromessiSposi.add("Alessandro Manzoni");

		Libro harryPotter = new Libro("Harry Potter", autoriHarryPotter, "Salani", 2000,
				"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		Libro promessiSposi = new Libro("I promessi sposi", autoriPromessiSposi, "Mondadori", 1827,
				"978-88-04-7", "Romanzo", "Italiano", "14+", false, true);
		Libro signore = new Libro("Il Signore degli Anelli", autoriSignore, "Bompiani", 1954,
				"978-88-04-8", "Fantasy", "Italiano", "14+", false, true);

		List<Libro> libri = new ArrayList<>();
		libri.add(harryPotter);
		libri.add(promessiSposi);
		libri.add(signore);
		biblioteca = new SistemaBiblioteca(new Catalogo(libri));

		utente1 = biblioteca.registra("Aurora", "Braconi", Ruolo.UTENTE);
		utente2 = biblioteca.registra("Greta", "Rossi", Ruolo.UTENTE);
		bibliotecario = biblioteca.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);
		responsabile = biblioteca.registra("Anna Lou", "Neri", Ruolo.RESPONSABILE);
	}

	@Test
	@DisplayName("UE-09: Dato che un utente ha dei prestiti, quando visualizza i propri prestiti, allora il sistema mostra l'elenco dei libri presi in prestito...")
	void testElencoDeiPrestitiDellUtente() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		List<Prestito> prestiti = biblioteca.getPrestiti(utente1.getCodiceTessera());
		// Due prestiti, nell'ordine in cui sono stati fatti
		assertEquals(2, prestiti.size());
		assertEquals("Harry Potter", prestiti.get(0).getLibro().getTitolo());
		assertEquals("Il Signore degli Anelli", prestiti.get(1).getLibro().getTitolo());
	}

	@Test
	@DisplayName("UE-09: ... con le relative date di scadenza")
	void testElencoConLeDateDiScadenza() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		List<Prestito> prestiti = biblioteca.getPrestiti(utente1.getCodiceTessera());
		LocalDate oggi = LocalDate.now();
		// La novità scade dopo 14 giorni, il libro standard dopo 30 (durate di partenza di UE-02A)
		assertEquals(oggi.plusDays(14), prestiti.get(0).getDataScadenza());
		assertEquals(oggi.plusDays(30), prestiti.get(1).getDataScadenza());
	}

	@Test
	@DisplayName("Le scadenze mostrate seguono le durate decise dal responsabile")
	void testScadenzeSecondoLeDurateDelResponsabile() {
		biblioteca.impostaDurataPrestiti(responsabile.getCodiceTessera(), 20, 7);
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		List<Prestito> prestiti = biblioteca.getPrestiti(utente1.getCodiceTessera());
		LocalDate oggi = LocalDate.now();
		assertEquals(oggi.plusDays(7), prestiti.get(0).getDataScadenza());
		assertEquals(oggi.plusDays(20), prestiti.get(1).getDataScadenza());
	}

	@Test
	@DisplayName("Ogni utente vede solo i propri prestiti")
	void testOgnunoVedeSoloIPropriPrestiti() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente2.getCodiceTessera(), "978-88-04-8");
		List<Prestito> prestiti1 = biblioteca.getPrestiti(utente1.getCodiceTessera());
		List<Prestito> prestiti2 = biblioteca.getPrestiti(utente2.getCodiceTessera());
		assertEquals(1, prestiti1.size());
		assertEquals("Harry Potter", prestiti1.get(0).getLibro().getTitolo());
		assertEquals(1, prestiti2.size());
		assertEquals("Il Signore degli Anelli", prestiti2.get(0).getLibro().getTitolo());
	}

	@Test
	@DisplayName("Dopo la restituzione il libro sparisce dall'elenco dei prestiti")
	void testPrestitoRestituitoNonPiuInElenco() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
		List<Prestito> prestiti = biblioteca.getPrestiti(utente1.getCodiceTessera());
		assertEquals(1, prestiti.size());
		assertEquals("Il Signore degli Anelli", prestiti.get(0).getLibro().getTitolo());
	}

	@Test
	@DisplayName("Un libro prenotato e poi ritirato compare tra i prestiti dell'utente")
	void testCopiaRiservataRitirataCompareNeiPrestiti() {
		biblioteca.prenota(utente1.getCodiceTessera(), "978-88-04-7");
		// Finché non lo ritira, non è un prestito
		assertTrue(biblioteca.getPrestiti(utente1.getCodiceTessera()).isEmpty());
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-7");
		List<Prestito> prestiti = biblioteca.getPrestiti(utente1.getCodiceTessera());
		assertEquals(1, prestiti.size());
		assertEquals("I promessi sposi", prestiti.get(0).getLibro().getTitolo());
	}

	@Test
	@DisplayName("Un utente senza prestiti ha un elenco vuoto")
	void testNessunPrestito() {
		assertTrue(biblioteca.getPrestiti(utente1.getCodiceTessera()).isEmpty());
	}

	@Test
	@DisplayName("Con una tessera inesistente l'elenco dei prestiti è vuoto")
	void testTesseraInesistente() {
		assertTrue(biblioteca.getPrestiti("U9999").isEmpty());
	}
	
	@Test
	@DisplayName("Solo gli utenti hanno prestiti: per bibliotecario e responsabile l'elenco è rifiutato (null)")
	void testNonUtenteNonHaPrestiti() {
		assertNull(biblioteca.getPrestiti(bibliotecario.getCodiceTessera()));
		assertNull(biblioteca.getPrestiti(responsabile.getCodiceTessera()));
		// Un utente senza prestiti invece ha un elenco vuoto, non null
		assertNotNull(biblioteca.getPrestiti(utente1.getCodiceTessera()));
	}

}

