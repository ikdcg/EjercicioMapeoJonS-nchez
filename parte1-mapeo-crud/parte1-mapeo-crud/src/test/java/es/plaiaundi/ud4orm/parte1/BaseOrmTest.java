package es.plaiaundi.ud4orm.parte1;

import java.util.function.Consumer;
import java.util.function.Function;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/**
 * Base de los tests. Cada test arranca con un SessionFactory nuevo y una base de datos
 * H2 vacia (hbm2ddl.auto=create), asi que los tests son independientes entre si.
 * NO MODIFICAR (el alumnado no puede tocar los tests).
 */
abstract class BaseOrmTest {

    protected SessionFactory sf;

    @BeforeEach
    void abrirSessionFactory() {
        HibernateUtil.cerrar();
        sf = HibernateUtil.getSessionFactory();
    }

    @AfterEach
    void cerrarSessionFactory() {
        HibernateUtil.cerrar();
    }

    /** Ejecuta el trabajo en una sesion y una transaccion nuevas (commit al final, rollback si falla). */
    protected <R> R enTx(Function<Session, R> trabajo) {
        Session s = sf.openSession();
        Transaction tx = null;
        try {
            tx = s.beginTransaction();
            R resultado = trabajo.apply(s);
            tx.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            s.close();
        }
    }

    /**
     * Abre una Session NUEVA (sin transaccion), ejecuta el trabajo y la cierra. Sirve para probar repositorios,
     * que gestionan ellos mismos las transacciones. Lo que devuelve queda "detached" (sesion cerrada).
     */
    protected <R> R conSesion(Function<Session, R> trabajo) {
        Session s = sf.openSession();
        try {
            return trabajo.apply(s);
        } finally {
            s.close();
        }
    }

    /** Igual que enTx pero sin valor de retorno. */
    protected void ejecutar(Consumer<Session> trabajo) {
        enTx(s -> {
            trabajo.accept(s);
            return null;
        });
    }

    /** Ejecuta un SELECT nativo que devuelve un unico numero (por ejemplo un count). */
    protected long contarNativo(String sql) {
        Object resultado = enTx(s -> s.createNativeQuery(sql).getSingleResult());
        return ((Number) resultado).longValue();
    }

    /** Cuenta las columnas con ese nombre en esa tabla (consulta al catalogo de H2). */
    protected long columnas(String tabla, String columna) {
        return contarNativo("select count(*) from information_schema.columns where table_schema = 'PUBLIC'"
                + " and upper(table_name) = '" + tabla.toUpperCase() + "'"
                + " and upper(column_name) = '" + columna.toUpperCase() + "'");
    }

    /** Cuenta las tablas con ese nombre en el esquema PUBLIC. */
    protected long tablas(String tabla) {
        return contarNativo("select count(*) from information_schema.tables where table_schema = 'PUBLIC'"
                + " and upper(table_name) = '" + tabla.toUpperCase() + "'");
    }
}
