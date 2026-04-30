package entidades;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Cancion {

    @JsonProperty("Titulo")
    private String titulo;

    @JsonProperty("Archivo")
    private String archivo;

    @JsonProperty("Letra")
    private String letra;

    public String getTitulo() { return titulo; }
    public String getArchivo() { return archivo; }
    public String getLetra() { return letra; }

    @Override
    public String toString() {
        return titulo;
    }
}