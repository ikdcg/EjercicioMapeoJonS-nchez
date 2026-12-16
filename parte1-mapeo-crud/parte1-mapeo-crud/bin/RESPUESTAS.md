# Parte 1 - Respuestas

Nombre: Jon Sánchez  
Fecha: 02/12/2026

## TODO 1.2 - Los dos errores de `libro.hbm.xml`

- Error 1: Faltaba la propiedad `genero` en el mapeo XML.
- Error 2: El nombre de titulo estaba hecho para 5 letras,lo he quitado.

## TODO 1.8 - ¿Por qué no hace falta llamar a ningún método "update"?

Porque Hibernate utiliza el mecanismo llamado dirty checking.

Cuando un objeto está asociado a una sesión, Hibernate detecta los cambios que hacemos en sus atributos y los guarda automáticamente al hacer commit() de la transacción.

## TODO 1.11 - Experimento con `hbm2ddl.auto`

SQL de un `insert` generado por Hibernate:

```sql
insert into libros_hibernate
    (id, titulo, autor, ano_publicacion, genero)
values
    (default, ?, ?, ?, ?);
```

SQL de un `select`:

```sql
select
    libro0_.id,
    libro0_.titulo,
    libro0_.autor,
    libro0_.ano_publicacion,
    libro0_.genero
from libros_hibernate libro0_
where libro0_.autor=? 
order by libro0_.id;
```

| Valor | ¿Qué hace con las tablas? | ¿Qué ocurre al ejecutar `Main` con una BD vacía? |

| `create` | Borra las tablas existentes y las vuelve a crear. | Crea las tablas y el programa se ejecuta correctamente. |
| `create-drop` | Crea las tablas al iniciar y las elimina al cerrar la SessionFactory. | Crea las tablas, ejecuta el programa y las elimina al finalizar. |
| `update` | Actualiza la estructura de las tablas sin eliminar los datos existentes. | Crea las tablas que no existen. |
| `validate` | Comprueba que las tablas existen y coinciden con las entidades.|Produce un error porque las tablas no existen. |

**¿Cuál usarías en producción y por qué?**

Utilizaría `validate`, porque comprueba que la estructura de la base de datos coincide con las entidades sin borrar ni modificar las tablas.

## TODO 1.12 (ampliación) - XML frente a anotaciones

|Ventaja|Inconveniente|

XML  
Ventaja=Permite configurar el mapeo sin modificar el código Java.
Inconveniente=La configuración está separada de las clases y puede ser más difícil de mantener. 

Anotaciones		
Vemtaja=La configuración está directamente en las clases Java y es fácil de consultar.
Incoveniente=Mezcla la configuración de persistencia con el código de las entidades.