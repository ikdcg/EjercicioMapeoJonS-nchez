package es.plaiaundi.ud4orm.parte1;

/**
 * Libro. Se mapea con XML (libro.hbm.xml), no lleva anotaciones.
 * Hibernate accede a las propiedades por getter/setter y necesita un constructor sin argumentos.
 */
public class Libro {

    private int id;
    private String titulo;
    private String autor;
    private int anoPublicacion;
    private String genero;

    public Libro() {
    }

    public Libro(String titulo, String autor, int anoPublicacion, String genero) {
        this.titulo = titulo;
        this.autor = autor;
        this.anoPublicacion = anoPublicacion;
        this.genero = genero;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public int getAnoPublicacion() {
        return anoPublicacion;
    }

    public void setAnoPublicacion(int anoPublicacion) {
        this.anoPublicacion = anoPublicacion;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    @Override
    public String toString() {
        return "Libro{id=" + id + ", titulo='" + titulo + "', autor='" + autor
                + "', anoPublicacion=" + anoPublicacion + ", genero='" + genero + "'}";
    }
}
