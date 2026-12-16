package es.plaiaundi.ud4orm.parte1;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

/**
 * Arranque de Hibernate. Mantiene un unico SessionFactory (es caro de crear) para toda la aplicacion.
 */
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    /**
     * Devuelve el SessionFactory, creandolo la primera vez.
     */
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
        		StandardServiceRegistry registry = new StandardServiceRegistryBuilder().configure().build();
        		try{
        			sessionFactory = new MetadataSources(registry).buildMetadata().buildSessionFactory();
        		} catch(Exception e) {
        			 StandardServiceRegistryBuilder.destroy(registry);
        	            throw e;
        		}
        	}
        return sessionFactory;
    }	

    /**
     * Cierra el SessionFactory (los tests lo usan para empezar cada prueba con una BD limpia).
     */
    public static synchronized void cerrar() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
        sessionFactory = null;
    }
}
