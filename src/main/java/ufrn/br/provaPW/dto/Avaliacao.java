package ufrn.br.provaPW.dto;

import java.io.Serializable;

public class Avaliacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private String autor;
    private int estrelas;
    private String comentario;

    public Avaliacao() {}

    public Avaliacao(String autor, int estrelas, String comentario) {
        this.autor = autor;
        this.estrelas = estrelas;
        this.comentario = comentario;
    }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public int getEstrelas() { return estrelas; }
    public void setEstrelas(int estrelas) { this.estrelas = estrelas; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
}
