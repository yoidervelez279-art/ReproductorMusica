package entidades;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Artista {

    @JsonProperty("Nombre")
    private String nombre;

    @JsonProperty("Tipo")
    private String tipo;

    @JsonProperty("Pais")
    private String pais;

    @JsonProperty("Foto")
    private String foto;

    @JsonProperty("Canciones")
    private List<Cancion> canciones;

    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public String getPais() { return pais; }
    public String getFoto() { return foto; }
    public List<Cancion> getCanciones() { return canciones; }

    @Override
    public String toString() {
        return nombre;
    }
}