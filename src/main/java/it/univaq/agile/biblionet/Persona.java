package it.univaq.agile.biblionet;
import java.util.*;

public class Persona {
	
	private String nome;
	private String cognome;
	private Ruolo ruolo;
	private String codice;

	public Persona(String nome, String cognome, Ruolo ruolo, String codice) {
	    this.nome = nome;
	    this.cognome = cognome;
	    this.ruolo = ruolo;
	    this.codice = codice;
	}
	
	public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    public String getCodiceTessera() {
        return codice;
    }
    
    @Override
    public boolean equals(Object obj) {
    	if(obj==null || !(obj instanceof Persona)) return false;
    	return codice.equals(((Persona)obj).codice);
    }
    
    @Override 
    public int hashCode() { 
    	return Objects.hashCode(codice); 
    } 
    
    // Una persona è idonea al prestito solo se è un utente iscritto (non un bibliotecario o il responsabile)
 	public boolean isIdoneaAlPrestito() {
 		return ruolo == Ruolo.UTENTE;
 	}
 	
	// Le funzioni che il sistema mostra a questa persona, in base al suo ruolo (UE-16)
	public List<String> getFunzioni() {
		return ruolo.getFunzioni();
	}
}