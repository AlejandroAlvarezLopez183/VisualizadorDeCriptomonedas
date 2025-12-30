package tradingia.modelo;

import java.util.Arrays;
import java.util.List;

public class Noticia {
    private final String titulo;
    private final String resumen;
    private final String fuente;
    private final String fecha;
    private final String cuerpo;
    private final List<String> tags;

    public Noticia(String titulo, String resumen, String fuente, String fecha, String cuerpo, String... tags) {
        this.titulo = titulo;
        this.resumen = resumen;
        this.fuente = fuente;
        this.fecha = fecha;
        this.cuerpo = cuerpo;
        this.tags = Arrays.asList(tags);
    }

    public String getTitulo() { return titulo; }
    public String getResumen() { return resumen; }
    public String getFuente() { return fuente; }
    public String getFecha() { return fecha; }
    public String getCuerpo() { return cuerpo; }
    public List<String> getTags() { return tags; }
}