package es.plaiaundi.ud4orm.parte1;

import java.util.List;
import java.util.Optional;

import javax.persistence.NoResultException;

import org.hibernate.Session;

/**
 * Operaciones CRUD con Hibernate sobre Libro y Miembro.
 * <p>
 * Todos los metodos reciben una {@link Session} ya abierta. Quien los llama es responsable de abrir
 * la transaccion y de hacer commit (en la Parte 2 moveremos esa responsabilidad al repositorio).
 */
public final class CrudBiblioteca {

    private CrudBiblioteca() {
    }

    // ------------------------------------------------------------------ Libro (mapeo XML)

    /**
     * Guarda el libro y devuelve el id que le ha asignado la base de datos.
     */
    public static int insertarLibro(Session session, Libro libro) {
        session.persist(libro);

        return libro.getId();
    }

    /**
     * Busca un libro por su clave primaria. Devuelve null si no existe.
     */
    public static Libro buscarLibroPorId(Session session, int id) {	
        // TODO 1.5: recupera el libro por su clave con session.get(...). Devuelve null si no existe.
        return session.get(Libro.class,id);
    }

    /**
     * Devuelve todos los libros ordenados por id.
     */
    public static List<Libro> listarLibros(Session session) {
        // TODO 1.6: consulta HQL. Recuerda: en HQL se escribe el nombre de la CLASE (Libro), no el de la tabla.
    	return session.createQuery("from Libro order by id",Libro.class).getResultList();
    }

    /**
     * Devuelve los libros de un autor (coincidencia exacta), ordenados por id.
     */
    public static List<Libro> buscarLibrosPorAutor(Session session, String autor) {
        // TODO 1.7: HQL con parametro nombrado (:autor) y setParameter. Nunca concatenes el valor en la cadena.
    	return session.createQuery("from Libro Where autor =:autor order by id",Libro.class).setParameter("autor", autor).getResultList();
    }

    /**
     * Cambia el genero de un libro. Devuelve false si el libro no existe.
     */
    public static boolean actualizarGenero(Session session, int id, String nuevoGenero) {
        // TODO 1.8: carga el libro, cambia el genero con el setter y devuelve true.
        // Pregunta para RESPUESTAS.md: por que no hace falta llamar a ningun metodo "update"?
    	
    	Libro libro=session.get(Libro.class,id);
    	
    	if(libro==null) {
    		return false;
    	}
    	libro.setGenero(nuevoGenero);
    	
		return true;
    }

    /**
     * Elimina un libro. Devuelve false si no existia.
     */
    public static boolean eliminarLibro(Session session, int id) {
        // TODO 1.9: carga el libro y eliminalo con session.remove(...). Devuelve false si no existia.
    	Libro libro=session.get(Libro.class,id);
    	
    	if(libro==null) {
    		return false;
    	}
    	session.remove(libro);
    	
    	return true;
    }

    // ------------------------------------------------------------------ Miembro (mapeo con anotaciones)

    /**
     * Guarda el miembro y devuelve su id.
     */
    public static int insertarMiembro(Session session, Miembro miembro) {
        session.persist(miembro);
        return miembro.getId();
    }

    /**
     * Devuelve todos los miembros ordenados por id.
     */
    public static List<Miembro> listarMiembros(Session session) {
        return session.createQuery("from Miembro order by id", Miembro.class).getResultList();
    }

    /**
     * Busca un miembro por email. Optional.empty() si no existe.
     */
    public static Optional<Miembro> buscarMiembroPorEmail(Session session, String email) {
        // TODO 1.10: HQL con :email y getSingleResult(). Si no hay resultado lanza NoResultException:
        // capturala y devuelve Optional.empty(). (Imports ya preparados: NoResultException, Optional.)
        try {
            Miembro miembro = session.createQuery("from Miembro where email = :email", Miembro.class).setParameter("email", email).getSingleResult();

            return Optional.of(miembro);

        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}