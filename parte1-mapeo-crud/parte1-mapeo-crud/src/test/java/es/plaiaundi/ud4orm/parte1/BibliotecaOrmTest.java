package es.plaiaundi.ud4orm.parte1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/**
 * Tests de la Parte 1. El nombre de cada test indica el TODO que valida (t1_4_* -> TODO 1.4).
 * Los tests t1_2 y t1_3 usan la API de Hibernate directamente, para no depender del resto de TODOs.
 */
class BibliotecaOrmTest extends BaseOrmTest {

    /** Inserta con la API de Hibernate (sin pasar por CrudBiblioteca). */
    private int guardar(Libro libro) {
        return enTx(s -> {
            s.persist(libro);
            return libro.getId();
        });
    }

    private Libro tolkien() {
        return new Libro("El senor de los anillos", "J.R.R. Tolkien", 1954, "Fantasia");
    }

    // ---------------------------------------------------------------- TODO 1.1

    @Test
    void t1_1_sessionFactoryArranca() {
        assertNotNull(sf);
        assertFalse(sf.isClosed());
    }

    // ---------------------------------------------------------------- TODO 1.2 (mapeo XML)

    @Test
    void t1_2_libroXmlGuardaYRecuperaTodasLasPropiedades() {
        int id = guardar(tolkien());
        assertTrue(id > 0, "el id debe ser autogenerado");

        Libro leido = enTx(s -> s.get(Libro.class, id));
        assertNotNull(leido);
        assertEquals("El senor de los anillos", leido.getTitulo());
        assertEquals("J.R.R. Tolkien", leido.getAutor());
        assertEquals(1954, leido.getAnoPublicacion());
        assertEquals("Fantasia", leido.getGenero());
    }

    @Test
    void t1_2_libroXmlTablaYColumnas() {
        assertEquals(1, tablas("libros_hibernate"));
        assertEquals(1, columnas("libros_hibernate", "ano_publicacion"));
        assertEquals(1, columnas("libros_hibernate", "genero"));
    }

    // ---------------------------------------------------------------- TODO 1.3 (mapeo con anotaciones)

    @Test
    void t1_3_miembroTablaYColumnas() {
        assertEquals(1, tablas("miembros_hibernate"));
        assertEquals(1, columnas("miembros_hibernate", "fecha_registro"));
    }

    @Test
    void t1_3_miembroIdAutogenerado() {
        int[] ids = enTx(s -> {
            Miembro a = new Miembro("Ane", "Etxeberria", "ane@mail.eus", LocalDate.of(2024, 9, 1));
            Miembro b = new Miembro("Jon", "Agirre", "jon@mail.eus", LocalDate.of(2024, 9, 2));
            s.persist(a);
            s.persist(b);
            return new int[] {a.getId(), b.getId()};
        });
        assertTrue(ids[0] > 0);
        assertTrue(ids[1] > ids[0], "cada miembro debe recibir un id distinto");
    }

    @Test
    void t1_3_miembroGuardaYRecuperaFecha() {
        int id = enTx(s -> {
            Miembro m = new Miembro("Ane", "Etxeberria", "ane@mail.eus", LocalDate.of(2024, 9, 1));
            s.persist(m);
            return m.getId();
        });
        Miembro leido = enTx(s -> s.get(Miembro.class, id));
        assertEquals(LocalDate.of(2024, 9, 1), leido.getFechaRegistro());
        assertEquals("Etxeberria", leido.getApellido());
    }

    // ---------------------------------------------------------------- TODO 1.4 a 1.9 (CRUD de Libro)

    @Test
    void t1_4_insertarLibroDevuelveIdYPersiste() {
        int id = enTx(s -> CrudBiblioteca.insertarLibro(s, tolkien()));
        assertTrue(id > 0);
        Libro leido = enTx(s -> s.get(Libro.class, id));
        assertNotNull(leido, "tras el commit el libro debe estar en la base de datos");
        assertEquals("El senor de los anillos", leido.getTitulo());
    }

    @Test
    void t1_5_buscarLibroPorId() {
        int id = guardar(tolkien());
        Libro encontrado = enTx(s -> CrudBiblioteca.buscarLibroPorId(s, id));
        assertNotNull(encontrado);
        assertEquals("J.R.R. Tolkien", encontrado.getAutor());
        assertNull(enTx(s -> CrudBiblioteca.buscarLibroPorId(s, 9999)));
    }

    @Test
    void t1_6_listarLibrosOrdenadosPorId() {
        guardar(new Libro("Uno", "A", 2000, "X"));
        guardar(new Libro("Dos", "B", 2001, "Y"));
        guardar(new Libro("Tres", "C", 2002, "Z"));
        List<Libro> libros = enTx(s -> CrudBiblioteca.listarLibros(s));
        assertEquals(3, libros.size());
        assertEquals("Uno", libros.get(0).getTitulo());
        assertEquals("Tres", libros.get(2).getTitulo());
    }

    @Test
    void t1_7_buscarLibrosPorAutor() {
        guardar(tolkien());
        guardar(new Libro("El hobbit", "J.R.R. Tolkien", 1937, "Fantasia"));
        guardar(new Libro("Harry Potter", "J.K. Rowling", 1997, "Fantasia"));

        List<Libro> deTolkien = enTx(s -> CrudBiblioteca.buscarLibrosPorAutor(s, "J.R.R. Tolkien"));
        assertEquals(2, deTolkien.size());
        assertEquals("El senor de los anillos", deTolkien.get(0).getTitulo());
        assertTrue(enTx(s -> CrudBiblioteca.buscarLibrosPorAutor(s, "Nadie")).isEmpty());
    }

    @Test
    void t1_7_buscarLibrosPorAutorUsaParametros() {
        guardar(tolkien());
        // Con concatenacion de cadenas esto devolveria todos los libros (inyeccion HQL)
        List<Libro> resultado = enTx(s -> CrudBiblioteca.buscarLibrosPorAutor(s, "x' or '1'='1"));
        assertTrue(resultado.isEmpty());
    }

    @Test
    void t1_8_actualizarGeneroSinLlamarAUpdate() {
        int id = guardar(tolkien());
        boolean actualizado = enTx(s -> CrudBiblioteca.actualizarGenero(s, id, "Fantasia epica"));
        assertTrue(actualizado);
        assertEquals("Fantasia epica", enTx(s -> s.get(Libro.class, id)).getGenero());
        boolean actualizadoInexistente = enTx(s -> CrudBiblioteca.actualizarGenero(s, 9999, "X"));
        assertFalse(actualizadoInexistente);
    }

    @Test
    void t1_9_eliminarLibro() {
        int id = guardar(tolkien());
        boolean eliminado = enTx(s -> CrudBiblioteca.eliminarLibro(s, id));
        assertTrue(eliminado);
        assertNull(enTx(s -> s.get(Libro.class, id)));
        boolean eliminadoOtraVez = enTx(s -> CrudBiblioteca.eliminarLibro(s, id));
        assertFalse(eliminadoOtraVez, "el segundo borrado ya no encuentra nada");
    }

    // ---------------------------------------------------------------- TODO 1.10

    @Test
    void t1_10_buscarMiembroPorEmail() {
        ejecutar(s -> CrudBiblioteca.insertarMiembro(s, new Miembro("Ane", "Etxeberria", "ane@mail.eus", LocalDate.of(2024, 9, 1))));

        Optional<Miembro> encontrado = enTx(s -> CrudBiblioteca.buscarMiembroPorEmail(s, "ane@mail.eus"));
        assertTrue(encontrado.isPresent());
        assertEquals("Ane", encontrado.get().getNombre());

        Optional<Miembro> ausente = enTx(s -> CrudBiblioteca.buscarMiembroPorEmail(s, "nadie@mail.eus"));
        assertTrue(ausente.isEmpty());
    }
}
