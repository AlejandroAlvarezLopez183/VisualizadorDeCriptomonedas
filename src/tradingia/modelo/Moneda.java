package tradingia.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true) // This is good practice
public class Moneda {

    // Assumes your Supabase column is named 'nombre'
    private String nombre;

    // Tells Jackson to map the 'api_symbol' column from Supabase
    // to this 'apiSymbol' variable in Java.
    @JsonProperty("api_symbol")
    private String apiSymbol;

    private boolean favorita;

    // Getters and Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApiSymbol() { return apiSymbol; }
    public void setApiSymbol(String apiSymbol) { this.apiSymbol = apiSymbol; }
    public boolean isFavorita() { return favorita; }
    public void setFavorita(boolean favorita) { this.favorita = favorita; }
}