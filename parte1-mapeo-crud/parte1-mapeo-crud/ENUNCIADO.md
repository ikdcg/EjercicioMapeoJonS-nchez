# Parte 1 - Mapeo y CRUD con Hibernate

**Diapositivas 7 a 21** · **Tareas: TODO 1.1 a 1.12**

## Objetivo

Arrancar Hibernate, mapear dos clases a tablas (una con **XML**, otra con **anotaciones**) y hacer un CRUD sin escribir ni una linea de SQL.

## Punto de partida

```
parte1-mapeo-crud/
├── pom.xml                                   dependencias: Hibernate 5.6 + H2 + JUnit
└── src/main
    ├── java/es/plaiaundi/ud4orm/parte1/
    │   ├── HibernateUtil.java                arranque del SessionFactory        (TODO 1.1)
    │   ├── Libro.java                        entidad mapeada con XML
    │   ├── Miembro.java                      entidad mapeada con anotaciones    (TODO 1.3)
    │   ├── CrudBiblioteca.java               operaciones CRUD                   (TODO 1.4 - 1.10)
    │   └── Main.java                         programa de demostracion
    └── resources/
        ├── hibernate.cfg.xml                 configuracion de Hibernate
        └── libro.hbm.xml                     mapeo XML de Libro                 (TODO 1.2)
```

```mermaid
flowchart LR
    A[Main / tests] --> B[CrudBiblioteca]
    B --> C[Session]
    C --> D[SessionFactory]
    D -->|lee| E[hibernate.cfg.xml]
    E --> F[libro.hbm.xml]
    E --> G[Miembro.java con anotaciones]
    D --> H[(H2 en memoria)]
```

## Tareas

### TODO 1.1 - Arrancar Hibernate (`HibernateUtil`)
Construye el `SessionFactory`: registro de servicios (`configure()` lee `hibernate.cfg.xml`), `MetadataSources`, `buildMetadata()` y `buildSessionFactory()`. Si falla, destruye el registro.
Test: `t1_1_*`.

### TODO 1.2 - Mapeo con XML (`libro.hbm.xml`)
El fichero tiene **dos errores**. Los tests `t1_2_*` fallan y sus mensajes te dicen por que. Encuentralos y corrigelos. Fijate en la diferencia entre `name` (atributo Java) y `column` (columna de la tabla).

### TODO 1.3 - Mapeo con anotaciones (`Miembro`)
`Miembro` ya lleva `@Entity` y `@Id`, pero le faltan tres anotaciones: `@Table(name = "miembros_hibernate")`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` y `@Column(name = "fecha_registro")`. Los atributos que se llaman igual que su columna no necesitan `@Column`.
Test: `t1_3_*`.

### TODO 1.4 - Insertar (`insertarLibro`)
Persiste el libro y devuelve su id. Fijate en que **no** has asignado el id: lo hace la base de datos y Hibernate lo copia al objeto.

### TODO 1.5 - Buscar por clave (`buscarLibroPorId`)
`session.get(...)`. Devuelve `null` si no existe.

### TODO 1.6 - Listar con HQL (`listarLibros`)
Consulta HQL `from Libro order by id`. En HQL se escribe el nombre de la **clase**, no el de la tabla.

### TODO 1.7 - HQL con parametro (`buscarLibrosPorAutor`)
Usa un parametro nombrado (`:autor`) y `setParameter`. Hay un test que intenta una inyeccion: pasara si usas parametros.

### TODO 1.8 - Actualizar (`actualizarGenero`)
Carga el libro y cambia su genero con el setter. **No hay ningun `update`**. Explica en `RESPUESTAS.md` por que funciona.

### TODO 1.9 - Eliminar (`eliminarLibro`)
Carga el libro y eliminalo con `session.remove(...)`.

### TODO 1.10 - Buscar un miembro por email (`buscarMiembroPorEmail`)
HQL + `getSingleResult()`, que lanza `NoResultException` cuando no hay resultado. Captura la excepcion y devuelve `Optional.empty()`.

### TODO 1.11 - Experimento con `hbm2ddl.auto` y `show_sql` (sin codigo)
1. Ejecuta `Main` y copia a `RESPUESTAS.md` el SQL de un `insert` y el de un `select`.
2. Cambia `hibernate.hbm2ddl.auto` a `validate` y ejecuta `Main`: ¿que ocurre y por que?
3. Cambia a `create-drop` y a `update`. Rellena la tabla de `RESPUESTAS.md`.
4. Deja el valor en `create` al terminar.

### TODO 1.12 (ampliacion) - Migrar `Libro` de XML a anotaciones
Anota `Libro` con `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`. Cambia en `hibernate.cfg.xml` el `<mapping resource=...>` por `<mapping class=...>` y borra `libro.hbm.xml`. Los tests tienen que seguir en verde sin tocarlos. Anota en `RESPUESTAS.md` una ventaja y un inconveniente de cada forma de mapear.

## Comprobacion

- `mvn test` -> todos los tests en verde.
- `Main` imprime los libros y deja de dar errores.
