package it.univaq.agile.biblionet;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.*;

public class PrestitoTest {
	private SistemaBiblioteca biblioteca;
	private Persona utente;
	private Persona bibliotecario;
	private Libro harryPotter;
	private Libro promessiSposi;

	@BeforeEach
	void preparaBiblioteca() {
		// Lista degli autori di Harry Potter
		List<String> autoriHarryPotter = new ArrayList<>();
		autoriHarryPotter.add("J.K. Rowling");
		// Lista degli autori de I promessi sposi
		List<String> autoriPromessiSposi = new ArrayList<>();
		autoriPromessiSposi.add("Alessandro Manzoni");

		// Harry Potter è disponibile
		harryPotter = new Libro("Harry Potter", autoriHarryPotter, "Salani", 2000,
				"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		// I promessi sposi non è disponibile
		promessiSposi = new Libro("I promessi sposi", autoriPromessiSposi, "Mondadori", 1827,
				"978-88-04-7", "Romanzo", "Italiano", "14+", false, false);

		// Lista dei libri con cui creiamo il catalogo
		List<Libro> libri = new ArrayList<>();
		libri.add(harryPotter);
		libri.add(promessiSposi);
		Catalogo catalogo = new Catalogo(libri);

		biblioteca = new SistemaBiblioteca(catalogo);
		utente = biblioteca.registra("Aurora", "Braconi", Ruolo.UTENTE);
		bibliotecario = biblioteca.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);
	}
		
	@Test
	@DisplayName("UE-07: Dato che un utente idoneo è al banco, ...")
	void testPersonaRitrovataDallaTessera() {
		// Registriamo un utente
		SistemaBiblioteca sistema = new SistemaBiblioteca();
		Persona persona = sistema.registra("Aurora", "Braconi", Ruolo.UTENTE);
		// Cerchiamo la persona con il codice della sua tessera
		Persona trovata = sistema.trovaPersona(persona.getCodiceTessera());
		// Deve essere proprio la persona che abbiamo registrato
		assertSame(persona, trovata);
	}

	@Test
	@DisplayName("... quando il bibliotecario scansiona tessera e libro, allora il sistema associa l'utente alla copia")
	void testPrestitoAssociaUtenteELibro() {
		// Il bibliotecario inserisce la tessera dell'utente e l'ISBN di Harry Potter
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");
		// Il prestito esiste e collega quell'utente a quel libro
		assertNotNull(prestito);
		assertSame(utente, prestito.getPersona());
		assertSame(harryPotter, prestito.getLibro());
	}
	
	@Test
	@DisplayName("Una tessera inesistente non corrisponde a nessuna persona")
	void testTesseraInesistente() {
		SistemaBiblioteca sistema = new SistemaBiblioteca();
		// Cerchiamo un codice che non abbiamo mai creato: non deve trovare nessuno
		assertNull(sistema.trovaPersona("U9999"));
	}
	
	@Test
	@DisplayName("Il catalogo ritrova un libro dal suo ISBN")
	void testLibroRitrovatoDallIsbn() {
		// Lista degli autori del libro
		List<String> autori = new ArrayList<>();
		autori.add("J.K. Rowling");
		// Creiamo un catalogo con un solo libro
		Libro libro = new Libro("Harry Potter", autori, "Salani", 2000,
				"978-88-04-6", "Fantasy", "Italiano", "10-12", true, true);
		List<Libro> libri = new ArrayList<>();
		libri.add(libro);
		Catalogo catalogo = new Catalogo(libri);
		// Cerchiamo il libro con il suo ISBN
		Libro trovato = catalogo.trovaLibro("978-88-04-6");
		// Deve essere proprio quel libro
		assertSame(libro, trovato);
	}

	@Test
	@DisplayName("Un ISBN inesistente non corrisponde a nessun libro")
	void testIsbnInesistente() {
		// Catalogo senza libri
		Catalogo catalogo = new Catalogo(new ArrayList<>());
		// Un ISBN che non esiste non deve trovare nessun libro
		assertNull(catalogo.trovaLibro("000-00-00-0"));
	}
	
	@Test
	@DisplayName("Un utente iscritto è idoneo al prestito")
	void testUtenteIdoneoAlPrestito() {
		// Registriamo un utente
		SistemaBiblioteca sistema = new SistemaBiblioteca();
		Persona utente = sistema.registra("Aurora", "Braconi", Ruolo.UTENTE);
		// Un utente può prendere un libro in prestito
		assertTrue(utente.isIdoneaAlPrestito());
	}

	@Test
	@DisplayName("Un bibliotecario non è idoneo al prestito")
	void testBibliotecarioNonIdoneoAlPrestito() {
		// Registriamo un bibliotecario
		SistemaBiblioteca sistema = new SistemaBiblioteca();
		Persona bibliotecario = sistema.registra("Anna", "Verdi", Ruolo.BIBLIOTECARIO);
		// Un bibliotecario non può prendere un libro in prestito con la sua tessera di servizio
		assertFalse(bibliotecario.isIdoneaAlPrestito());
	}
	
	@Test
	@DisplayName("Dopo il prestito il libro risulta non disponibile")
	void testLibroNonDisponibileDopoIlPrestito() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");
		// Il libro prestato non deve più essere disponibile
		assertFalse(harryPotter.isDisponibile());
	}

	@Test
	@DisplayName("Il prestito registrato si può ritrovare dall'ISBN del libro")
	void testPrestitoRitrovabileDallIsbn() {
		Prestito prestito = biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");
		// Il sistema ricorda il prestito in corso per quel libro
		assertSame(prestito, biblioteca.trovaPrestito("978-88-04-6"));
	}
	
	@Test
	@DisplayName("Un bibliotecario non può prendere un libro in prestito")
	void testPrestitoNegatoAlBibliotecario() {
		// Il bibliotecario non è idoneo: il prestito non si fa
		assertNull(biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), bibliotecario.getCodiceTessera(), "978-88-04-6"));

		// Il libro resta disponibile
		assertTrue(harryPotter.isDisponibile());
	}

	@Test
	@DisplayName("Un libro non disponibile non si può dare in prestito")
	void testPrestitoNegatoSeLibroNonDisponibile() {
		// I promessi sposi non è disponibile
		assertNull(biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-7"));
	}

	@Test
	@DisplayName("Lo stesso libro non si può prestare due volte")
	void testPrestitoNegatoSeLibroGiaInPrestito() {
		// Il primo prestito riesce
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");

		// Il secondo no, perché il libro non è più disponibile
		assertNull(biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6"));
	}

	@Test
	@DisplayName("Con una tessera inesistente non si può fare il prestito")
	void testPrestitoNegatoConTesseraInesistente() {
		assertNull(biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), "U9999", "978-88-04-6"));
	}

	@Test
	@DisplayName("Con un ISBN inesistente non si può fare il prestito")
	void testPrestitoNegatoConIsbnInesistente() {
		assertNull(biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "000-00-00-0"));
	}
	
	 @Test
	 @DisplayName("UE-10: Dato che un utente restituisce un libro al banco, quando il "
	 		+ "bibliotecario ne registra il rientro, allora il sistema rende la copia "
	 		+ "di nuovo disponibile")
	 void testRestituzioneRendeLibroDisponibile() {
		 // Prestiamo Harry Potter all'utente: ora non è disponibile
		 biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");
	
		 // Il bibliotecario registra il rientro del libro
		 boolean restituito = biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
	
		 // La restituzione riesce e il libro è di nuovo disponibile
		 assertTrue(restituito);
		 assertTrue(harryPotter.isDisponibile());
	 }

	 @Test
	 @DisplayName("Dopo il rientro il prestito non risulta più in corso")
	 void testRestituzioneChiudeIlPrestito() {
		 biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");
	
		 biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6");
	
		 // Non c'è più nessun prestito in corso per quel libro
		 assertNull(biblioteca.trovaPrestito("978-88-04-6"));
	 }
	 
	 @Test
	 @DisplayName("Un libro non disponibile che non è in prestito non si può restituire")
	 void testRestituzioneDiLibroNonInPrestito() {
		 // I promessi sposi non è disponibile, ma nessuno lo ha preso in prestito
		 assertFalse(biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-7"));
	
		 // Il libro resta com'era
		 assertFalse(promessiSposi.isDisponibile());
	 }
	 
	 @Test 
	 @DisplayName("Un libro già disponibile non si può restituire") 
	 void testRestituzioneDiLibroDisponibile() { 
		  // Harry Potter è disponibile e nessuno lo ha preso in prestito 
		  boolean risultato = biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6"); 
		  // La restituzione deve fallire 
		  assertFalse(risultato); 
		  // Lo stato del libro non deve cambiare 
		  assertTrue(harryPotter.isDisponibile()); 
	 }  

	 @Test
	 @DisplayName("Con un ISBN inesistente la restituzione non riesce")
	 void testRestituzioneConIsbnInesistente() {
		 assertFalse(biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "000-00-00-0"));
	 }

	@Test
	@DisplayName("Solo il bibliotecario può registrare un prestito")
	void testSoloIlBibliotecarioRegistraIlPrestito() {
		Persona responsabile = biblioteca.registra("Greta", "Rossi", Ruolo.RESPONSABILE);
		// Un utente, un responsabile e una tessera inesistente non possono registrare il prestito
		assertNull(biblioteca.registraPrestito(utente.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6"));
		assertNull(biblioteca.registraPrestito(responsabile.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6"));
		assertNull(biblioteca.registraPrestito("B9999", utente.getCodiceTessera(), "978-88-04-6"));
		// Il libro resta disponibile
		assertTrue(harryPotter.isDisponibile());
	}

	@Test
	@DisplayName("Solo il bibliotecario può registrare una restituzione")
	void testSoloIlBibliotecarioRegistraLaRestituzione() {
		biblioteca.registraPrestito(bibliotecario.getCodiceTessera(), utente.getCodiceTessera(), "978-88-04-6");
		// L'utente non può registrare il rientro del proprio libro
		assertFalse(biblioteca.registraRestituzione(utente.getCodiceTessera(), "978-88-04-6"));
		assertFalse(biblioteca.registraRestituzione("B9999", "978-88-04-6"));
		// Il prestito è ancora in corso
		assertNotNull(biblioteca.trovaPrestito("978-88-04-6"));
		assertTrue(biblioteca.registraRestituzione(bibliotecario.getCodiceTessera(), "978-88-04-6"));
	}

}