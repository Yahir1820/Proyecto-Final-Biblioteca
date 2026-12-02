# Proyecto Final POO - Biblioteca

### Integrantes:
- Peña Ramírez Ángel Antonio
- Salazar Díaz Jorge Otilio
- Tejeda Jiménez Alan Yahir

Dominio trabajado: Biblioteca

## 1. Investigación del Dominio y Reglas de Negocio:   
Una biblioteca académica o pública opera como un ecosistema dinámico donde convergen tres pilares fundamentales que garantizan el acceso ordenado y equitativo al conocimiento.

En primer lugar, la **gestión del acervo documental** trasciende el simple almacenamiento físico; implica un riguroso proceso de catalogación, clasificación taxonómica y control de existencias de libros, revistas especializadas, tesis y materiales de consulta restringida, lo que permite mantener actualizado el inventario y responder con precisión a las necesidades de consulta de la comunidad.

En segundo lugar, el **control de usuarios** establece un padrón seguro y segmentado que clasifica a los miembros según su perfil institucional (estudiantes, docentes o bibliotecarios), regulando sus privilegios de acceso y manteniendo un registro transparente de su historial y estados de cuenta para prevenir pérdidas del patrimonio bibliográfico.

Finalmente, el **flujo de circulación de materiales** regula el pulso operativo de la institución a través de transacciones controladas: desde la validación de la elegibilidad del lector y la disponibilidad del ejemplar hasta la autorización de préstamos a domicilio o en sala, la recepción de devoluciones y el cálculo automatizado de sanciones por retraso, asegurando un ciclo transaccional fluido y sustentable.

### Procesos principales del dominio: 
- **Gestión de Acervo**: Alta de nuevos ejemplares, consulta catalográfica, actualización de inventario y baja lógica por deterioro o extravío.   
- **Gestión de Usuarios**: Registro de lectores y personal, consulta de historial/adeudos, actualización de datos de contacto y suspensión o baja lógica.   
- **Circulación (Préstamos y Devoluciones)**: Validación de disponibilidad y elegibilidad del solicitante, generación de préstamos con plazos diferenciados, recepción de devoluciones y cálculo automático de multas.   

### Roles participantes:
- **Bibliotecario**: Administrador operativo encargado de registrar materiales y usuarios, autorizar préstamos, procesar devoluciones y gestionar bajas lógicas.   
- **Lector (Estudiante / Docente)**: Usuario acreditado que consulta el catálogo y solicita el préstamo de materiales bajo condiciones diferenciadas según su perfil.

### Reglas de Negocio (RN):
- **RN-01 (Elegibilidad y stock del material)**: Solo pueden salir en préstamo externo materiales con estado activo (activo = true) y con al menos un ejemplar disponible (ejemplaresDisponibles > 0). Las obras clasificadas como LibroConsulta son exclusivamente para uso interno en sala y nunca salen a domicilio.   
- **RN-02 (Límite de préstamos simultáneos)**: Un Estudiante puede mantener un máximo de 3 materiales prestados de forma simultánea, mientras que un Docente tiene un límite de 5 materiales.   
- **RN-03 (Plazos de préstamo diferenciados)**: El plazo base de préstamo depende del tipo de material: 7 días naturales para Libro, 5 días para Tesis y 3 días para Revista. Si el lector es Docente, recibe 3 días adicionales sobre el plazo base.   
- **RN-04 (Bloqueo por adeudos o retrasos)**: Ningún lector puede tramitar un nuevo préstamo si tiene préstamos vencidos sin devolver, multas pendientes por liquidar o su cuenta inactiva (activo = false).   
- **RN-05 (Tarifa de multa diferenciada por material)**: Cada día natural de retraso genera una multa diaria distinta según la naturaleza del material: $10.00$ MXN/día para Libro, $15.00$ MXN/día para Tesis y $5.00$ MXN/día para Revista.   
- **RN-06 (Integridad en bajas lógicas)**: No se permite dar de baja (activo = false) a un MaterialBibliografico con ejemplares actualmente prestados, ni a un Usuario con préstamos activos o adeudos pendientes.

## 2. Estructura del Proyecto
El sistema está desarrollado en Java y organizado de forma modular por paquetes según la responsabilidad de cada grupo de clases:

```
Proyecto-Final-Biblioteca/
└── src/
    ├── App/
    │   └── Main.java
    ├── Excepciones/
    │   ├── BibliotecaException.java
    │   ├── EntidadNoEncontradaException.java
    │   ├── MaterialNoDisponibleException.java
    │   ├── OperacionInvalidaBajaException.java
    │   ├── RegistroDuplicadoException.java
    │   └── UsuarioNoElegibleException.java
    ├── Materiales/
    │   ├── AreaReferencia.java
    │   ├── GradoAcademico.java
    │   ├── Libro.java
    │   ├── LibroConsulta.java
    │   ├── MaterialBibliografico.java
    │   ├── Prestable.java
    │   ├── Revista.java
    │   └── Tesis.java
    ├── Servicios/
    │   ├── Biblioteca.java
    │   ├── DetallePrestamo.java
    │   ├── GeneradorComprobante.java
    │   └── Prestamo.java
    └── Usuarios/
        ├── Bibliotecario.java
        ├── Docente.java
        ├── Estudiante.java
        ├── Lector.java
        └── Usuario.java
```

## 3. Modelado Orientado a Objetos y Ejemplos de Código
### Jerarquías de Herencia (3 niveles reales)
Para evitar jerarquías forzadas y compartir atributos reales mediante visibilidad protected:   
1. Jerarquía de Acervo (MaterialBibliografico):
   - Nivel 1 (Clase Abstracta): MaterialBibliografico concentra # idMaterial, # titulo, # autor, # anioPublicacion, # ejemplaresDisponibles y # activo.   
   - Nivel 2 (Subclases Concretas): Libro (# isbn, # numeroPaginas), Revista (- issn, - numeroEdicion) y Tesis (- gradoAcademico, - institucion).   
   - Nivel 3 (Especialización): LibroConsulta hereda de Libro y añade - areaReferencia y - ubicacionSala, sobrescribiendo las reglas de préstamo para restringir su salida a domicilio.   
2. Jerarquía de Usuarios (Usuario):
   - Nivel 1 (Clase Abstracta): Usuario define # idUsuario, # nombre, # correo y # activo.   
   - Nivel 2: Bibliotecario (- numeroEmpleado, - turno) y Lector (clase abstracta con # adeudoMultas).   
   - Nivel 3: Estudiante (- matricula, - carrera) y Docente (- numeroPersonal, - facultad), ambos heredando de Lector. 

#### Interfaz y Polimorfismo en Ejecución
- Interfaz Prestable: Define el contrato `esPrestableExterno()`, `obtenerDiasPrestamo()` y `calcularMulta(diasRetraso)`. Es implementada por MaterialBibliografico y sobrescrita en Libro, LibroConsulta, Revista y Tesis.   
- Polimorfismo en Lector: Los métodos abstractos `obtenerLimitePrestamos()` y `obtenerDiasExtra()` responden de forma distinta según si la instancia en tiempo de ejecución es Estudiante o Docente

### Mapeo de Relaciones UML
- **Composición (*--):**
  - `Prestamo *-- DetallePrestamo`: Un préstamo crea y controla el ciclo de vida de sus líneas de detalle (de 1 a 5 ítems). Si el préstamo se anula o destruye, sus detalles dejan de existir.   
  - `Biblioteca *-- Prestamo`: La biblioteca gestiona y posee el historial transaccional de préstamos.   
- **Agregación (o--):**
  - `Biblioteca o-- MaterialBibliografico` y `Biblioteca o-- Usuario`: La biblioteca agrupa materiales y usuarios, pero ambas entidades pueden existir de forma independiente fuera de la colección (por ejemplo, al transferir acervo a otra sede o egresar un estudiante).   
- **Asociación (-->):**
  - `Prestamo --> Lector` y `Prestamo --> Bibliotecario`: Vinculan cada operación con el lector solicitante y el bibliotecario que la autorizó.   
  - `DetallePrestamo --> MaterialBibliografico`: Asocia cada línea del préstamo con el material específico prestado.   
- **Dependencia (..>):**
  - `GeneradorComprobante ..> Prestamo`: Recibe momentáneamente un Prestamo como parámetro para construir el recibo de préstamo o devolución sin almacenarlo como atributo.
  
### Ejemplos

#### A. Clase Base y Encapsulación (`Usuarios/Usuario.java`)
La superclase `Usuario` protege sus atributos con modificadores de acceso (`private` y `protected`), centralizando las validaciones de integridad dentro de sus constructores y métodos *getters/setters*.

#### B. Herencia (`Materiales/LibroConsulta.java`)
`LibroConsulta` representa el tercer nivel de herencia (`MaterialBibliografico` → `Libro` → `LibroConsulta`). Reutiliza los atributos y constructor de `Libro` mediante `super(...)` y sobrescribe (`@Override`) las reglas de circulación para impedir préstamos externos (RN-01).

#### C. Clase Abstracta, Interfaz y Polimorfismo (`Prestable, MaterialBibliografico y Main.java`)
La interfaz `Prestable` establece las operaciones de circulación que implementa la clase abstracta `MaterialBibliografico`. En `Main.informacionGeneral()`, se recorre una colección polimórfica List<MaterialBibliografico> donde cada subclase ejecuta su propia versión sobrescrita de `obtenerDiasPrestamo()` y `calcularMulta()`.

## 4. Requisitos funcionales (RF)
| ID    | Requisito                            | CRUD                     | Descripción y Justificación POO                                                                                                                                                                          |
|-------|-------------------------------------------------|--------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| RF-01 | Alta de Material Bibliográfico       | Alta                     | El sistema debe permitir registrar nuevas instancias de Libro, LibroConsulta, Revista o Tesis en el catálogo validando que el ID sea único y los ejemplares sean mayores a 0.                            |
| RF-02 | Consulta y Búsqueda de Acervo        | Consulta                 | El sistema debe permitir listar materiales activos o filtrar por ID, título o autor.                                                                                                                     |
| RF-03 | Actualización de Material            | Actualización            | El sistema debe permitir modificar datos (título, autor, ubicación en sala) o incrementar/ajustar el número de ejemplares disponibles de un material registrado.                                         |
| RF-04 | Baja Lógica de Material              | Eliminación              | El sistema debe permitir desactivar un material por daño o extravío, validando previamente que ningún ejemplar se encuentre en un préstamo activo.                                                       |
| RF-05 | Alta de Usuarios                     | Alta                     | El sistema debe permitir dar de alta cuentas diferenciando entre Estudiante, Docente y Bibliotecario con sus identificadores específicos.                                                                |
| RF-06 | Consulta y Actualización de Usuarios | Consulta / Actualización | El sistema debe permitir consultar el perfil, préstamos vigentes y saldo de multas de un usuario, así como actualizar su correo electrónico o liquidar sus adeudos registrados.                          |
| RF-07 | Baja Lógica de Usuarios              | Eliminación              | El sistema debe permitir inhabilitar la cuenta de un usuario siempre que no tenga préstamos activos ni multas pendientes por pagar.                                                                      |
| RF-08 | Registro de Préstamo                 | Alta                     | El sistema debe permitir crear un Prestamo compuesto por DetallePrestamo, verificando estado activo, límite polimórfico de Lector, disponibilidad y plazo calculado según el tipo de material y usuario. |
| RF-09 | Devolución y Cálculo de Multas       | Actualización            | El sistema debe permitir registrar la entrega de un préstamo, restaurar el stock de ejemplares y calcular la multa por retraso en cada material del detalle.                                            |
| RF-10 | Emisión de Comprobantes y Reporte de Vigentes   | Consulta                | Consultar préstamos activos o vencidos y generar el comprobante textual de préstamo/devolución mediante la dependencia con GeneradorComprobante.                                                         |


### Justificación de requisitos
A través de la herencia, los requisitos de alta de acervo (RF-01) y alta de usuarios (RF-05) agrupan atributos y comportamientos comunes en superclases abstractas como MaterialBibliografico y Usuario. Esto evita la duplicación de código al permitir que las subclases especializadas hereden estas propiedades estructurales básicas mientras extienden sus características particulares.  

Por su parte, el polimorfismo se manifiesta en los flujos operativos clave del sistema:
- Consulta y visualización (RF-02): El uso de métodos polimórficos como `mostrarFicha()` permite recorrer una lista general de materiales y delegar en cada objeto la responsabilidad de desplegar su información específica.
- Validación de límites de préstamo (RF-08): El polimorfismo aplicado en los perfiles de lector permite consultar restricciones dinámicas mediante métodos abstractos como `obtenerLimitePrestamos()`, adaptando la lógica operativa según se trate de un Estudiante o un Docente.
- Cálculo de sanciones y plazos (RF-09): A través de la interfaz Prestable y el método polimórfico `calcularMulta(diasRetraso)`, el sistema calcula de forma transparente las tarifas de multa y los días de préstamo correspondientes a la naturaleza de cada objeto (libro, tesis o revista), eliminando la necesidad de condicionales rígidos y simplificando el mantenimiento del código.

## 5. Tabla de casos de pruebas (JUnit 5)

| ID        | Caso de Prueba (`@Test`)                                  | Resultado Esperado                                                                                         | Explicación y Regla Verificada                                                                                                                                                                    |
|:----------|:----------------------------------------------------------|:-----------------------------------------------------------------------------------------------------------|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **CP-01** | `calcularMulta_aplicaTarifaPorDiaSoloSiHayRetraso`        | `$30.0` con 3 días de retraso; `$0.0` con `0` o `-2` días.                                                 | Verifica que `Libro.calcularMulta(diasRetraso)` aplique la tarifa de `$10.0` por día de atraso y retorne `0.0` cuando no hay días positivos de retraso (RN-05).                                   |
| **CP-02** | `calcularMultaItem_multiplicaTarifaPorCantidad`           | `$40.0` con 2 días y 2 ejemplares; `$0.0` con `0` días.                                                    | Comprueba que `DetallePrestamo.calcularMultaItem(diasRetraso)` escale el cálculo de multa según la cantidad de ejemplares del detalle (`2 días * $10.0 * 2 ejemplares = 40.0`).                   |
| **CP-03** | `registrarMaterial_rechazaIdDuplicadoIgnorandoMayusculas` | Se registra 1 libro y lanzar `RegistroDuplicadoException` al intentar registrar `"l-01"`.                  | Valida que `Biblioteca.registrarMaterial(...)` impida duplicar identificadores sin distinguir entre mayúsculas y minúsculas, manteniendo el catálogo intacto (RF-01).                             |
| **CP-04** | `adeudoMultas_acumulaValidaYSeLiquida`                    | Sin adeudo inicial; acumula `$25.5`; rechaza `-1` con `BibliotecaException`; queda en `0.0` tras liquidar. | Evalúa el ciclo de multas en `Estudiante` (heredado de `Lector`): verificar `tieneAdeudos()`, acumular montos válidos, bloquear valores negativos y limpiar el saldo al liquidar (RN-04 / RF-06). |

### Explicaciones
- **CP-01 (calcularMulta_aplicaTarifaPorDiaSoloSiHayRetraso)**: Instancia un Libro (`L-01`) y prueba el método polimórfico `calcularMulta` con 3 días de retraso (esperando 30.0), 0 días (0.0) y un valor negativo -2 (0.0), asegurando que no se cobren multas inexistentes o negativas.
- **CP-02 (calcularMultaItem_multiplicaTarifaPorCantidad)**: Crea un `DetallePrestamo` con 2 ejemplares del libro y evalúa `calcularMultaItem(2)`, confirmando que se multiplica la multa diaria por la cantidad de copias incluidas en la línea de detalle.
- **CP-03 (registrarMaterial_rechazaIdDuplicadoIgnorandoMayusculas)**: Registra `L-01` en `Biblioteca`, verifica que el catálogo tenga 1 elemento e intenta registrar `l-01`, comprobando que se lanza `RegistroDuplicadoException` y que el tamaño del catálogo sigue siendo 1.
- **CP-04 (adeudoMultas_acumulaValidaYSeLiquida)**: Revisa que un `Estudiante` nuevo no tenga adeudos (`false`), le suma 25.5 de multa verificando `tieneAdeudos()` y `getAdeudoMultas()`, comprueba que agregar -1 lanza `BibliotecaException` y, finalmente, ejecuta `liquidarAdeudo()` para confirmar que el adeudo vuelve a cero (`false`).

## 6. Diagrama UML
![DiagramaUML.png](docs/Diagramas/DiagramaUML.png)

## 7. Interfaz y evidencias de ejecución

### Interfaces
#### Interfaz principal
![01. Interfaz principal.png](docs/Capturas/Interfaces/01.%20Interfaz%20principal.png)

#### Gestión de acervo bibliográfico
![02. Gestión de acervo bibliográfico.png](docs/Capturas/Interfaces/02.%20Gesti%C3%B3n%20de%20acervo%20bibliogr%C3%A1fico.png)

#### Gestión de usuarios y lectores
![03. Gestión de usuarios y lectores.png](docs/Capturas/Interfaces/03.%20Gesti%C3%B3n%20de%20usuarios%20y%20lectores.png)

#### Préstamos y devoluciones
![04. Préstamos y devoluciones.png](docs/Capturas/Interfaces/04.%20Pr%C3%A9stamos%20y%20devoluciones.png)

#### Reportes generales
![05. Reportes.png](docs/Capturas/Interfaces/05.%20Reportes.png)

### Ejecución
#### Alta de nuevo material
![A01. Alta de nuevo material.png](docs/Capturas/Ejecuciones/A01.%20Alta%20de%20nuevo%20material.png)

#### Listar catálogo activo
![A02. Listar catálogo activo.png](docs/Capturas/Ejecuciones/A02.%20Listar%20cat%C3%A1logo%20activo.png)

#### Buscar material por ID o texto
![A03. Buscar material por ID o texto.png](docs/Capturas/Ejecuciones/A03.%20Buscar%20material%20por%20ID%20o%20texto.png)

#### Actualizar datos o stock de material
![A04. Actualizar datos o stock de material.png](docs/Capturas/Ejecuciones/A04.%20Actualizar%20datos%20o%20stock%20de%20material.png)

#### Dar de baja lógica un material
![A05. Dar de baja lógica un material.png](docs/Capturas/Ejecuciones/A05.%20Dar%20de%20baja%20l%C3%B3gica%20un%20material.png)

#### Alta de nuevo usuario
![B01. Alta de nuevo usuario.png](docs/Capturas/Ejecuciones/B01.%20Alta%20de%20nuevo%20usuario.png)

#### Listar usuarios activos
![B02. Listar usuarios activos.png](docs/Capturas/Ejecuciones/B02.%20Listar%20usuarios%20activos.png)

#### Consultar usuario por ID
![B03. Consultar usuario por ID.png](docs/Capturas/Ejecuciones/B03.%20Consultar%20usuario%20por%20ID.png)

#### Actualizar correo electrónico
![B04. Actualizar correo electrónico.png](docs/Capturas/Ejecuciones/B04.%20Actualizar%20correo%20electr%C3%B3nico.png)

#### Liquidar adeudo de multas de lector
![B05. Liquidar adeudo de multas de lector.png](docs/Capturas/Ejecuciones/B05.%20Liquidar%20adeudo%20de%20multas%20de%20lector.png)

NOTA: Para este caso, se registró un préstamo para el lector USR-04, se procesó una devolución tardía (1 día) y luego se liquidó la multa.

#### Dar de baja lógica un usuario
![B06. Dar de baja lógica un usuario.png](docs/Capturas/Ejecuciones/B06.%20Dar%20de%20baja%20l%C3%B3gica%20un%20usuario.png)

#### Registrar nuevo préstamo
![C01. Registrar nuevo préstamo.png](docs/Capturas/Ejecuciones/C01.%20Registrar%20nuevo%20pr%C3%A9stamo.png)

#### Procesar devolución y cálculo de multas
![C02. Procesar devolución y cálculo de multas.png](docs/Capturas/Ejecuciones/C02.%20Procesar%20devoluci%C3%B3n%20y%20c%C3%A1lculo%20de%20multas.png)

#### Listar préstamos activos
![D01. Listar préstamos activos.png](docs/Capturas/Ejecuciones/D01.%20Listar%20pr%C3%A9stamos%20activos.png)

#### Listar préstamos vencidos a la fecha actual
![D02. Listar préstamos vencidos a la fecha actual.png](docs/Capturas/Ejecuciones/D02.%20Listar%20pr%C3%A9stamos%20vencidos%20a%20la%20fecha%20actual.png)

#### Reimprimir comprobante por folio
![D03. Reimprimir comprobante por folio.png](docs/Capturas/Ejecuciones/D03.%20Reimprimir%20comprobante%20por%20folio.png)

#### Demostración del polimorfismo en ejecución
![D04. Demostración del polimorfismo en ejecución.png](docs/Capturas/Ejecuciones/D04.%20Demostraci%C3%B3n%20del%20polimorfismo%20en%20ejecuci%C3%B3n.png)

## 8. Video explicativo
Se adjunta un enlace de YouTube, el cual es un video explicativo acerca del sistema desarrollado más la prueba de ejecución. También se explican los conceptos de Programación Orientado a Objetos (agregación, composición, dependencia, etcétera).

**https://youtu.be/aUpv3Z3Joto**

## 9. Uso de la IA
Se ha utilizado la IA para los siguientes propósitos:
- Explicación y repaso de los conceptos de Programación Orientado a Objetos (asociación, agregación, composición, herencia, entre otros).
- Ayuda para la preparación y ajuste del entorno de pruebas con Maven para las pruebas unitarias.
- Corrección de errores a la hora de realizar el código (por ejemplo: un integrante hace el código y luego se lo pasa a la IA para contrastar soluciones y ver cómo se puede mejorar el código y/o la legibilidad de este mismo).
- Obtener apoyo realizando una lluvia de ideas acerca de qué puede tener un sistema bibliotecario en la vida real.

## 10. Conclusiones
El desarrollo del sistema de gestión bibliotecaria en Java permitió entender de forma integral los principios de la Programación Orientada a Objetos sobre un dominio del mundo real con reglas operativas claras. A través de una arquitectura modular dividida en paquetes (`App`, `Excepciones`, `Materiales`, `Servicios` y `Usuarios`), se logró separar las tareas y modelar procesos como el control del acervo, la administración de los usuarios, el tema de los préstamos, el cálculo de multas y la emisión de comprobantes.

La aplicación de abstracción, encapsulación, herencia y polimorfismo en ejecución hizo posible construir un código mantenible y extensible, evitando código repetido o código espagueti, y dando comportamientos específicos a cada subclase e interfaz según el contexto de la biblioteca. Asimismo, la representación explícita de relaciones estructurales (asociación, agregación, composición y dependencia), el manejo de excepciones del dominio y la validación con pruebas unitarias reforzaron la confiabilidad del sistema frente a escenarios reales y casos límite.

Finalmente, el trabajo en equipo hecho con control de versiones en Git y GitHub, la documentación técnica en el `README.md`, el modelado UML actualizado y la demostración práctica en video se obtiene un producto funcional más la comprensión aplicada del diseño orientado a objetos y del flujo de trabajo en equipo.