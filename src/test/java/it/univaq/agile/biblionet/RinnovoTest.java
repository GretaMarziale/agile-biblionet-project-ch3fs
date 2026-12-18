package it.univaq.agile.biblionet;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class RinnovoTest {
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
		Libro harryPotter = new Libro("Harry Potter", autoriHarryPotter, "Salani", 2000,
				"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		Libro signore = new Libro("Il Signore degli Anelli", autoriSignore, "Bompiani", 1954,
				"978-88-04-8", "Fantasy", "Italiano", "14+", false, true);
		List<Libro> libri = new ArrayList<>();
		libri.add(harryPotter);
		libri.add(signore);
		biblioteca = new SistemaBiblioteca(new Catalogo(libri));
		utente1 = biblioteca.registra("Aurora", "Braconi", Ruolo.UTENTE);
		utente2 = biblioteca.registra("Greta", "Rossi", Ruolo.UTENTE);
		bibliotecario = biblioteca.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);
		responsabile = biblioteca.registra("Anna Lou", "Neri", Ruolo.RESPONSABILE);
	}

	@Test
	@DisplayName("UE-13: Dato che un utente ha un libro in prestito, quando ne richiede il rinnovo, allora il sistema proroga la scadenza della stessa durata impostata in UE-02A...")
	void testRinnovoProrogaLaScadenza() {
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		LocalDate vecchiaScadenza = prestito.getDataScadenza();
		// Nessuno è in coda e il prestito non è mai stato rinnovato: il rinnovo riesce
		assertTrue(biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8"));
		// La scadenza si sposta in avanti di 30 giorni (durata di un libro standard)
		assertEquals(vecchiaScadenza.plusDays(30), prestito.getDataScadenza());
		assertTrue(prestito.isRinnovato());
	}
	@Test
	@DisplayName("UE-13: ... solo se nessuno è in coda...")
	void testRinnovoRifiutatoSeQualcunoInCoda() {
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		LocalDate scadenza = prestito.getDataScadenza();
		// Un altro utente prenota lo stesso libro e va in coda
		biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-8");
		assertFalse(biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8"));
		// Il prestito resta com'era
		assertEquals(scadenza, prestito.getDataScadenza());
		assertFalse(prestito.isRinnovato());
	}

	@Test
	@DisplayName("UE-13: ... e il prestito non è già stato rinnovato; altrimenti rifiuta il rinnovo...")
	void testSecondoRinnovoRifiutato() {
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		assertTrue(biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8"));
		LocalDate scadenzaDopoIlRinnovo = prestito.getDataScadenza();
		// Il secondo rinnovo viene rifiutato e la scadenza non cambia
		assertFalse(biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8"));
		assertEquals(scadenzaDopoIlRinnovo, prestito.getDataScadenza());
	}

	@Test
	@DisplayName("UE-13: ... spiegandone il motivo (qualcuno è in coda)")
	void testMotivoRifiutoSeQualcunoInCoda() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		biblioteca.prenota(utente2.getCodiceTessera(), "978-88-04-8");
		assertEquals("ci sono altri utenti in coda per questo libro.",
				biblioteca.motivoRifiutoRinnovo(utente1.getCodiceTessera(), "978-88-04-8"));
	}

	@Test
	@DisplayName("UE-13: ... spiegandone il motivo (il prestito è già stato rinnovato)")
	void testMotivoRifiutoSeGiaRinnovato() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8");
		assertEquals("il prestito è già stato rinnovato (si può rinnovare una sola volta).",
				biblioteca.motivoRifiutoRinnovo(utente1.getCodiceTessera(), "978-88-04-8"));
	}

	@Test
	@DisplayName("UE-13: ... spiegandone il motivo (chi chiede non è il titolare del prestito)")
	void testMotivoRifiutoSeNonTitolare() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		assertEquals("non sei il titolare di questo prestito.",
				biblioteca.motivoRifiutoRinnovo(utente2.getCodiceTessera(), "978-88-04-8"));
	}

	@Test
	@DisplayName("UE-13: ... spiegandone il motivo (il libro non è in prestito)")
	void testMotivoRifiutoSeLibroNonInPrestito() {
		assertEquals("il libro non è in prestito.",
				biblioteca.motivoRifiutoRinnovo(utente1.getCodiceTessera(), "978-88-04-8"));
	}

	@Test
	@DisplayName("UE-13: ... spiegandone il motivo (tessera non riconosciuta)")
	void testMotivoRifiutoConTesseraInesistente() {
		assertEquals("tessera non riconosciuta.",
				biblioteca.motivoRifiutoRinnovo("U9999", "978-88-04-8"));
	}

	@Test
	@DisplayName("UE-13: ... spiegandone il motivo (ISBN inesistente)")
	void testMotivoRifiutoConIsbnInesistente() {
		assertEquals("ISBN inesistente, il libro non è nel catalogo.",
				biblioteca.motivoRifiutoRinnovo(utente1.getCodiceTessera(), "000-00-00-0"));
	}

	@Test
	@DisplayName("Se il rinnovo è consentito non c'è nessun motivo di rifiuto")
	void testNessunMotivoSeIlRinnovoEConsentito() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		assertNull(biblioteca.motivoRifiutoRinnovo(utente1.getCodiceTessera(), "978-88-04-8"));
	}

	@Test
	@DisplayName("La durata del rinnovo dipende dal tipo di libro: 14 giorni per una novità")
	void testRinnovoDiUnaNovita() {
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-6");
		assertTrue(biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-6"));
		// Prestito di 14 giorni + rinnovo di 14 giorni = 28 giorni dal giorno del prestito
		assertEquals(prestito.getDataPrestito().plusDays(28), prestito.getDataScadenza());
	}

	@Test
	@DisplayName("Il rinnovo usa le durate decise dal responsabile")
	void testRinnovoUsaLeDurateDelResponsabile() {
		biblioteca.impostaDurataPrestiti(responsabile.getCodiceTessera(), 20, 7);
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8");
		// 20 giorni di prestito + 20 giorni di rinnovo
		assertEquals(prestito.getDataPrestito().plusDays(40), prestito.getDataScadenza());
	}

	@Test
	@DisplayName("Solo chi ha preso il libro può rinnovare il prestito")
	void testRinnovoRifiutatoAChiNonHaIlLibro() {
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		LocalDate scadenza = prestito.getDataScadenza();
		// Un altro utente e il bibliotecario non possono rinnovare il prestito di utente1
		assertFalse(biblioteca.rinnovaPrestito(utente2.getCodiceTessera(), "978-88-04-8"));
		assertFalse(biblioteca.rinnovaPrestito(bibliotecario.getCodiceTessera(), "978-88-04-8"));
		assertEquals(scadenza, prestito.getDataScadenza());
		assertFalse(prestito.isRinnovato());
	}

	@Test
	@DisplayName("Un libro che non è in prestito non si può rinnovare")
	void testRinnovoDiLibroNonInPrestito() {
		assertFalse(biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8"));
	}

	@Test
	@DisplayName("Con una tessera o un ISBN inesistenti il rinnovo non riesce")
	void testRinnovoConDatiInesistenti() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		assertFalse(biblioteca.rinnovaPrestito("U9999", "978-88-04-8"));
		assertFalse(biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "000-00-00-0"));
	}

	@Test
	@DisplayName("Il prestito rinnovato resta nell'elenco dei prestiti con la nuova scadenza")
	void testRinnovoVisibileNeiPrestiti() {
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente1.getCodiceTessera(), "978-88-04-8");
		LocalDate dataInizialePrestito = prestito.getDataPrestito();
		List<Prestito> prestiti = biblioteca.getPrestiti(utente1.getCodiceTessera());
		biblioteca.rinnovaPrestito(utente1.getCodiceTessera(), "978-88-04-8");
		assertEquals(1, prestiti.size());
		// La data finale di restituzione è quella iniziale (del primo prestito) più 60 (perché 30+30)
		assertEquals(dataInizialePrestito.plusDays(60), prestiti.get(0).getDataScadenza());
	}
	
}
