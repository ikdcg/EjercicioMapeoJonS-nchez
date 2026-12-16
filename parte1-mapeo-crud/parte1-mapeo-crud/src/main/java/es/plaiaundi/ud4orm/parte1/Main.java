package es.plaiaundi.ud4orm.parte1;

import java.time.LocalDate;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Programa de demostracion de la Parte 1. Ejecutalo cuando tengas hechos los TODO 1.1 a 1.10.
 * Observa en la consola el SQL que genera Hibernate (hibernate.show_sql=true).
 */
public class Main {

    public static void main(String[] args) {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try {
            System.out.println("== INSERT");
            int id1 = CrudBiblioteca.insertarLibro(session, new Libro("El senor de los anillos", "J.R.R. Tolkien", 1954, "Fantasia"));
            CrudBiblioteca.insertarLibro(session, new Libro("El hobbit", "J.R.R. Tolkien", 1937, "Fantasia"));
            CrudBiblioteca.insertarLibro(session, new Libro("Harry Potter", "J.K. Rowling", 1997, "Fantasia"));
            CrudBiblioteca.insertarMiembro(session, new Miembro("Ane", "Etxeberria", "ane@mail.eus", LocalDate.now()));

            System.out.println("== SELECT");
            CrudBiblioteca.listarLibros(session).forEach(System.out::println);
            System.out.println("Libros de Tolkien: " + CrudBiblioteca.buscarLibrosPorAutor(session, "J.R.R. Tolkien").size());

            System.out.println("== UPDATE");
            CrudBiblioteca.actualizarGenero(session, id1, "Fantasia epica");
            System.out.println(CrudBiblioteca.buscarLibroPorId(session, id1));

            System.out.println("== DELETE");
            System.out.println("Eliminado: " + CrudBiblioteca.eliminarLibro(session, id1));

            Optional<Miembro> miembro = CrudBiblioteca.buscarMiembroPorEmail(session, "ane@mail.eus");
            System.out.println("Miembro: " + miembro.orElse(null));

            // Sin este commit NADA de lo anterior se guardaria definitivamente (se haria rollback al cerrar)
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            session.close();
            HibernateUtil.cerrar();
        }
    }
}
