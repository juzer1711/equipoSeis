# DogApp 2 — equipoSeis

Continuación académica de DogApp, agenda de citas para mascotas. Esta copia inicia un repositorio independiente: no se importará el historial Git del proyecto 1.

- Repositorio: https://github.com/juzer1711/equipoSeis
- Proyecto Firebase creado por el equipo: `dogapppro2-equipo-seis`.
- Aplicación Android actual: `com.example.dogapp` (namespace y applicationId).
- Nombre interno del proyecto Gradle: `DogApp`.
- Jira del proyecto 2: (https://correounivalle-team-c1om7tv1.atlassian.net/jira/software/projects/DOG2/boards/38?filter=&groupBy=none&atlOrigin=eyJpIjoiZDkwMGE4OTMwMzQzNDZiM2JlOTFkMzM5ZThiMDExYWIiLCJwIjoiaiJ9)
- [Contrato de arquitectura e integración compartido](https://docs.google.com/document/d/1QJlRDIR8ad4fLAtUSY5d1xMsQwWs-zOt/edit?usp=sharing&ouid=116126031491031244498&rtpof=true&sd=true): fuente de las firmas y acuerdos detallados. Consultar su estado de aprobación; las propuestas pendientes no representan código ya implementado.

## Estado real de la base

La base conserva Home, alta, detalle y edición de citas del proyecto 1. HU-1 sustituye el ingreso biométrico por login y registro con Firebase Authentication. Esta rama migra la persistencia de citas a Firestore y conserva Retrofit y Glide para razas e imágenes. El listado de HU-2 y la adaptación de la base compartida están implementados; esto no implica que el PR esté integrado ni que HU-3/HU-4/HU-5 estén completamente validadas.

El responsable reportó compilación y validación funcional del Login. Las pruebas manuales reportadas no equivalen a pruebas instrumentadas ni demuestran que las citas ya se guarden en Firestore.

HU-0.1 está implementada en esta rama: Splash animado local, fondo azul oscuro, texto DogApp y transición a Login tras una espera de cinco segundos. Splash se retira de la pila. Login presenta ahora el formulario de correo y contraseña de HU-1. Este estado no implica que la rama ya esté integrada en `main`.

Hilt, Firebase Authentication y Firestore están configurados. `DogAppApplication` inicializa Hilt; `FirebaseModule` proporciona `FirebaseAuth` y `FirebaseFirestore`. `CitaRepository` recibe ambos servicios por constructor y `CitaViewModel` recibe los Repository. Las pantallas de citas tienen `@AndroidEntryPoint`. `NetworkModule` proporciona Retrofit y `DogApiService` mediante `@Provides` y `@Singleton`; `RazaRepository` recibe la interfaz por constructor. Se retiró el antiguo `RetrofitClient`, sin duplicar clientes ni crear servicios de red desde la UI.

Las pruebas locales usan JUnit, `core-testing:2.2.0`, `kotlinx-coroutines-test:1.9.0` y `mockito-core:5.20.0`. Se conservan tres casos de Splash, ocho de Login y cuatro escenarios de la carga de Home. Los resultados comprobados se distinguen de lo reportado manualmente en sus respectivas secciones.

No marcar como terminada una HU del proyecto 2 por reutilizar su pantalla anterior: el almacenamiento y la autenticación deben migrarse y probarse.

## Requisitos del proyecto 2

La fuente oficial es el PDF `HU_miniproyectoDogApp_Pro2.pdf`; Jira organizará sus criterios y responsables.

| Historia | Resultado requerido |
| --- | --- |
| HU-0.1 | Splash animado durante cinco segundos; avanzar a Login sin regresar al splash con Atrás. |
| HU-1 | Login y registro con email/contraseña mediante Firebase Authentication; sustituye el ingreso biométrico. |
| HU-2 | Consultar citas desde Firestore conservando lista, diseño y navegación. |
| HU-3 | Crear citas en Firestore y conservar formulario, validaciones y API de razas/imágenes. |
| HU-4 | Recuperar detalle y eliminar en Firestore; regresar a Home tras completar el borrado. |
| HU-5 | Editar la cita en Firestore y mostrar el resultado actualizado en Home. |

La rúbrica exige MVVM con Repository, Dagger Hilt, Firebase Authentication, Firestore y pruebas unitarias con JUnit y Mockito para al menos el 50 % de los métodos del ViewModel. No equivale a cobertura del 50 % de líneas. También exige seguimiento en Jira y participación visible en GitHub.

El PDF pide retirar código que quede sin funcionamiento. La biometría y sus recursos sin uso se retiraron al conectar el nuevo Login. La persistencia local de citas, sus dependencias y constantes sin consumidores se retiraron en esta rama. No existe migración automática de registros antiguos de Room ni sincronización entre dos fuentes de citas.

## Arquitectura y reglas compartidas

Se conserva Kotlin, Fragments, XML, Data Binding, Navigation, LiveData y corrutinas. No usar Compose ni añadir capas o dependencias sin justificar y acordar su necesidad.

Flujo de acceso a datos: **Fragment → ViewModel → Repository → Firestore / Firebase Authentication / Retrofit**. La UI observa los resultados mediante LiveData.

- Los Fragments presentan datos, reciben eventos, muestran mensajes y navegan. No acceden directamente a Firebase, DAO o Retrofit.
- Los ViewModel coordinan validación y operaciones. Publican LiveData con MutableLiveData privados y no conservan vistas, bindings o Fragments.
- Hilt proporciona Firebase, Retrofit y DogApiService mediante proveedores; los Repository reciben sus dependencias por constructor. No mezclar esa inyección con la creación manual de los mismos servicios en cada pantalla.
- Los Repository concentran el acceso a datos. La escritura debe estar completada antes de publicar éxito o navegar; lanzar una petición no equivale a confirmarla.
- `suspend` permite suspender una función, pero no inicia una corrutina ni cambia de hilo por sí solo. Login y citas esperan las operaciones de Firebase con `Task.await()` mediante `kotlinx-coroutines-play-services`; no publican éxito al limitarse a enviar la petición.
- Observar con `viewLifecycleOwner` y liberar el binding en `onDestroyView()`.
- Reutilizar el modelo y Repository de citas para las cuatro pantallas; no duplicarlos por HU.
- Mantener textos, colores y catálogos en recursos. Los síntomas siguen siendo un catálogo local.
- Persistir `imagenUrl`: Home y Detalle presentan la misma URL. Cambiar de raza al editar requiere acordar y aplicar la política de renovación y fallo de imagen.

Estas son reglas del equipo para aplicar la rúbrica y los ejemplos; no todos los nombres o decisiones son exigencias literales del profesor.

## Estructura

Bajo `app/src/main/java/com/example/dogapp/`:

| Paquete | Responsabilidad |
| --- | --- |
| `ui` | Fragments de splash, login, home, nuevacita, detalle y editarcita; Adapter y ViewHolder. |
| `viewmodel` | Estado y coordinación de pantallas. Splash controla su espera; Login y CitaViewModel usan inyección y LiveData. |
| `repository` | Acceso a citas, API y autenticación; LoginRepository recibe FirebaseAuth por constructor. |
| `model` | Cita compartida: id documental String, turno Long y datos de la cita; también respuestas de API. |
| `di` | Proveedores de Hilt: FirebaseModule para FirebaseAuth/Firestore y NetworkModule para Retrofit/DogApiService. |
| `utils` | Constantes realmente compartidas. |
| `webservice` | Interfaz DogApiService; Retrofit y el servicio se proporcionan desde di/NetworkModule. |

Los layouts están en `app/src/main/res/layout`; las rutas en `app/src/main/res/navigation/nav_graph.xml`.

Las pruebas unitarias van en `app/src/test/java/com/example/dogapp/`, siguiendo los paquetes del código. `app/src/androidTest/` corresponde a pruebas de dispositivo, no sustituye el requisito de pruebas unitarias de ViewModel.

## HU-0.1 Splash implementada

- [fragment_splash.xml](app/src/main/res/layout/fragment_splash.xml) utiliza Data Binding, el azul oscuro existente y el texto compartido DogApp. Lottie reproduce y repite [splash_dog.json](app/src/main/res/raw/splash_dog.json), sin imágenes externas. La animación dura tres segundos por ciclo; su duración es independiente de los cinco segundos de pantalla.
- [SplashFragment](app/src/main/java/com/example/dogapp/ui/splash/SplashFragment.kt) infla el binding, obtiene su ViewModel mediante `by viewModels()`, observa con `viewLifecycleOwner` y libera el binding en `onDestroyView()`.
- [SplashViewModel](app/src/main/java/com/example/dogapp/viewmodel/SplashViewModel.kt) inicia una corrutina en `init`, ejecuta `delay(5_000L)` y publica `abrirLogin`. No bloquea el hilo principal ni accede a Firebase o API. No necesita Repository ni dependencias inyectadas para esta lógica.
- El temporizador se conserva durante una rotación porque pertenece al ViewModel. Cuenta tiempo transcurrido, incluido el paso a segundo plano; no mide cinco segundos acumulados de visibilidad. Tras recreación del proceso se crea otra instancia y comienza otra espera. Reanudar una pantalla desde recientes no equivale a un arranque nuevo.
- El Fragment consume la señal mediante `consumirAperturaLogin()` y ejecuta la acción del [grafo](app/src/main/res/navigation/nav_graph.xml). Splash es el destino inicial; `popUpTo` inclusivo lo retira al abrir Login, evitando regresar a él con Atrás.
- Esta pantalla no compila ni precarga datos de la app. La espera y su organización son decisiones de implementación para cumplir la HU; no se atribuyen literalmente a los ejemplos del profesor. LiveData y corrutinas siguen el patrón de clase.

### Validación de Splash

- El responsable reportó compilación y prueba manual: presentación, animación, paso a Login y salida al escritorio con Atrás. También confirmó las comprobaciones de rotación y segundo plano. Son pruebas manuales reportadas, no pruebas instrumentadas.
- Se revisaron Fragment, ViewModel, XML, navegación y referencias sin encontrar problemas bloqueantes. Se observó cierta falta de fluidez en el emulador; no se ha establecido su causa ni documentado una comparación con dispositivo físico.
- Se ejecutó `:app:testDebugUnitTest --tests com.example.dogapp.viewmodel.SplashViewModelTest --offline` con `BUILD SUCCESSFUL`: tres pruebas, cero fallos, cero errores y cero omitidas. Comprueban ausencia de señal antes de cinco segundos, señal al completar el tiempo y consumo sin reiniciar el temporizador.
- [SplashViewModelTest](app/src/test/java/com/example/dogapp/viewmodel/SplashViewModelTest.kt) utiliza JUnit, `InstantTaskExecutorRule`, `StandardTestDispatcher`, sustitución/restauración de `Dispatchers.Main` y tiempo virtual. Los tests no verifican apariencia ni navegación real; tampoco acreditan por sí solos el mínimo global de pruebas de todos los ViewModel.
- Splash no utiliza Mockito porque no tiene colaboradores que simular. Login y Home sí sustituyen sus Repository con Mockito; las demás operaciones de citas todavía necesitan pruebas.

## HU-1 Login y registro implementados

### Flujo y responsabilidades

1. [LoginFragment](app/src/main/java/com/example/dogapp/ui/login/LoginFragment.kt) recoge el formulario y entrega acciones al ViewModel. Observa con `viewLifecycleOwner`, presenta Toast y navega; no accede directamente a Firebase. Libera el binding al destruir su vista.
2. [LoginViewModel](app/src/main/java/com/example/dogapp/viewmodel/LoginViewModel.kt) rechaza campos vacíos y solicitudes simultáneas, inicia `viewModelScope.launch` y publica progreso, éxito y error mediante LiveData. La cancelación se propaga, no se transforma en un fallo de credenciales.
3. [LoginRepository](app/src/main/java/com/example/dogapp/repository/LoginRepository.kt) recibe FirebaseAuth mediante `@Inject constructor`. Ejecuta login o registro y espera su Task con `await()`, sin bloquear el hilo. Los errores se propagan al ViewModel.
4. [FirebaseModule](app/src/main/java/com/example/dogapp/di/FirebaseModule.kt) proporciona el servicio externo con `@Provides` y `@Singleton`. Es infraestructura compartida, aunque se incorporó durante HU-1.
5. El Fragment consume la señal atendida y abre Home retirando Login de la pila. No se añadió un salto automático por sesión persistida.

### Interfaz y recursos

- [fragment_login.xml](app/src/main/res/layout/fragment_login.xml) conserva Kotlin/XML y Data Binding: correo hasta 40 caracteres, contraseña numérica hasta seis, labels flotantes y contorno blanco al enfocar.
- Login y Regístrate se habilitan con ambos campos completos y se bloquean durante la operación. Las guardas del ViewModel protegen además las llamadas desde Kotlin.
- Los textos están agrupados en [strings.xml](app/src/main/res/values/strings.xml); valores simples en [colors.xml](app/src/main/res/values/colors.xml) y estados visuales en [res/color](app/src/main/res/color).
- El botón es naranja siguiendo el criterio escrito, aunque la captura del PDF lo presenta rosado. Regístrate queda debajo de Login, separado por un margen.
- La limpieza no modifica el perro ni el nombre del launcher: la imagen heredada incluye cuello/pecho y el nombre visible continúa siendo `DogApp`, mientras el criterio escribe `dogApp`. Estas observaciones no se dan por corregidas.
- Se retiraron dependencia, permiso, textos y animación biométricos sin consumidores. Lottie permanece por Splash; Retrofit y Glide permanecen por las citas. Room fue retirado con la adaptación de HU-2.

### Configuración y diferencias con clase

- La app Android registrada en Firebase debe coincidir con `com.example.dogapp`. El archivo de configuración está en `app/google-services.json`; Authentication requiere habilitar el proveedor Correo electrónico/contraseña en la consola.
- Se utiliza Firebase BoM `34.7.0`: la combinación probada con BoM `35.2.0` seleccionaba Firebase Auth con metadatos Kotlin incompatibles con el compilador del proyecto.
- Hilt `2.59.2` se procesa mediante KSP; su complemento se conserva aunque Room ya no se utiliza. El ejemplo del profesor usa kapt para Hilt; no se copian sus versiones antiguas.
- La inyección por constructor, proveedores, ViewModel y LiveData siguen los patrones observados en clase. El ejemplo Firebase usa callbacks; `Task.await()` es una adaptación del equipo para esperar realmente el resultado en una función suspendida. No es código literal del profesor.
- Dependencias agrupadas por responsabilidad en el catálogo y el módulo; pruebas locales separadas de pruebas instrumentadas. No añadir capas o actualizar versiones como parte de una limpieza.

### Pruebas y alcance

[LoginViewModelTest](app/src/test/java/com/example/dogapp/viewmodel/LoginViewModelTest.kt) contiene ocho pruebas: éxito y error de login y registro, rechazo de campos vacíos y bloqueo de solicitudes repetidas en ambas operaciones. Usa el ViewModel real con Repository simulado, JUnit, Mockito, InstantTaskExecutorRule y un dispatcher de prueba. No requiere emulador, Internet, Hilt en ejecución ni Firebase real.

- El responsable reportó las ocho pruebas aprobadas y validación funcional manual. Tras la limpieza del 9 de diciembre de 2026 se ejecutó `gradlew.bat assembleDebug :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.LoginViewModelTest --tests com.example.dogapp.viewmodel.SplashViewModelTest --offline` con `BUILD SUCCESSFUL`. Los reportes XML confirman ocho tests de Login y tres de Splash: once en total, cero fallos, cero errores y cero omitidos. No se ejecutaron pruebas instrumentadas ni se volvió a probar Firebase real durante esa limpieza.
- Las pruebas no verifican el renderizado, los Toast en pantalla, la navegación real ni el servicio Firebase. Esos aspectos requieren comprobación manual o instrumentada.
- Se ejercitan directamente dos de los cuatro métodos públicos de LoginViewModel (`iniciarSesion` y `registrarUsuario`); `consumirError` y `consumirIngreso` no tienen pruebas directas. Este inventario equivale al 50 % de esos cuatro métodos, no a cobertura medida de líneas ni al cumplimiento global de todos los ViewModel.
- Mockito `5.20.0` reemplaza `5.14.2` por la incompatibilidad de su Byte Buddy anterior con Java 25. La advertencia de carga dinámica del agente no es un test fallido; configurar el agente explícitamente queda como ajuste separado, no se cambia aquí.
- Antes de dar por cerrada la validación manual, comprobar login válido e inválido, registro nuevo y duplicado, límites de entrada, campos sin llenar y comportamiento de Atrás.

## HU-2 Home y base compartida de Firestore

### Flujo y criterios

- [HomeFragment](app/src/main/java/com/example/dogapp/ui/home/HomeFragment.kt) conserva Data Binding, observa LiveData con `viewLifecycleOwner`, libera el binding y solicita `cargarCitas()` en `onStart()`. Al volver de otra pantalla se consulta nuevamente; no hay escucha en tiempo real.
- [CitaViewModel](app/src/main/java/com/example/dogapp/viewmodel/CitaViewModel.kt) bloquea cargas simultáneas, publica lista/carga/error y libera la carga en `finally`. Un fallo no se convierte en lista vacía; la cancelación se propaga.
- [CitaRepository](app/src/main/java/com/example/dogapp/repository/CitaRepository.kt) consulta la subcolección del usuario autenticado, ordena por `turno`, solicita `Source.SERVER` y espera con `await()`. Sin sesión comunica error. La lectura actual no utiliza la caché como alternativa al servidor.
- [fragment_home.xml](app/src/main/res/layout/fragment_home.xml) conserva fondo blanco, encabezado oscuro con curva inferior izquierda, título y marca. [item_cita.xml](app/src/main/res/layout/item_cita.xml) presenta tarjetas elevadas con imagen circular, nombre, síntoma y turno; Glide usa la URL almacenada.
- El FAB rosado abre Nueva Cita. Seleccionar una tarjeta envía el ID documental String al Detalle. Login se retira de la pila al autenticar, conservando la salida al escritorio con Atrás desde Home.
- Carga, vacío, error y reintento son mejoras del equipo, no criterios adicionales atribuidos al profesor. Los cuatro tests de carga no verifican el aspecto visual ni la navegación real.

### Contrato remoto implementado

Rutas:
- Citas: `usuarios/{uid}/citas/{citaId}`.
- Contador: `usuarios/{uid}/contadores/citas`, con `ultimoTurno` entero.

El UID procede de Firebase Authentication, no del correo ni de un campo editable. La colección de citas no está en la raíz. Registrar una cuenta no crea citas ni migra los registros locales del proyecto anterior.

| Dato | Representación |
| --- | --- |
| `id` | String recuperado del ID documental; no se duplica como campo persistido. |
| `turno` | Long positivo almacenado como número entero. |
| Datos | Strings: nombreMascota, raza, nombrePropietario, telefono, sintoma, imagenUrl. |

`orderBy("turno")` excluye documentos que no tengan ese campo; un turno inválido o un documento incompatible puede hacer fallar la conversión del listado. Para una prueba manual, usar el UID de la sesión, tipos correctos y una URL real de imagen. Si se insertan registros manuales y después se crea desde la app, mantener `ultimoTurno` en el mayor turno asignado para no introducir duplicados.

Firmas compartidas de `CitaRepository`:
- `suspend fun obtenerCitas(): List<Cita>`
- `suspend fun obtenerCitaPorId(citaId: String): Cita?`
- `suspend fun insertarCita(cita: Cita): Cita`
- `suspend fun actualizarCita(cita: Cita)`
- `suspend fun eliminarCita(citaId: String)`

La creación asigna ID automático y turno mediante una transacción que escribe cita y contador juntos. Editar usa `update`, conserva ID/turno/síntoma y no crea silenciosamente un documento inexistente. El borrado no disminuye el contador. Todas las escrituras se esperan antes de publicar éxito.

Estas piezas adelantan la base compartida para HU-3/HU-4/HU-5; no equivalen a la validación completa de esas historias. Sus responsables deben reutilizarlas y completar sus pruebas.

### Relación con el curso y pruebas

La separación ViewModel/Repository, LiveData y corrutinas se observa en clase 8; Hilt por constructor y proveedores en clase 11. El ejemplo Firebase consulta con `collection().get()`, pero desde el Fragment: DogApp conserva esa operación en Repository conforme al acuerdo MVVM. `await()`, rutas por usuario, transacción de turnos y recarga en `onStart()` son adaptaciones del equipo, no nombres o mecanismos exigidos literalmente en el ejemplo.

[CitaViewModelHomeTest](app/src/test/java/com/example/dogapp/viewmodel/CitaViewModelHomeTest.kt) prueba cuatro escenarios de `cargarCitas()`: lista con datos, lista vacía, error y bloqueo de consultas simultáneas. Usa Application y Repository simulados; no accede a Firebase, API ni dispositivo. Se retiraron logs de diagnóstico de Login y de la consulta Home que impedían ejercitar los errores en JVM; no se deshabilitan globalmente las comprobaciones de Android.

Los cuatro escenarios ejercitan un método de CitaViewModel, no cuatro. Las otras operaciones todavía necesitan pruebas para completar la rúbrica del proyecto; no se declara cobertura global del 50 % como cumplida.

### Validación y pendientes

- El responsable reportó compilación y los cuatro tests de Home aprobados. El 13 de diciembre de 2026 se ejecutó `gradlew.bat assembleDebug :app:testDebugUnitTest --offline` con `BUILD SUCCESSFUL`. Los reportes XML confirman 4 tests de Home, 8 de Login, 3 de Splash y 1 de plantilla: 16 aprobados, cero fallos, cero errores y cero omitidos. La prueba de plantilla no acredita comportamiento de HU-2. No se ejecutaron pruebas instrumentadas ni operaciones reales en Firestore durante esta revisión.
- El autor del PR reportó lista vacía y creación desde el formulario seguida de aparición en Home. Es evidencia manual reportada, no una prueba ejecutada por esta revisión.
- Pendiente de comprobar manualmente: cita real con imagen y turno, selección del documento correcto, Atrás desde Home, recarga tras crear/editar/eliminar, persistencia al reabrir y aislamiento entre dos cuentas.
- No se inspeccionaron las reglas desplegadas de Firestore. Deben limitar el acceso a la ruta del UID autenticado e incluir los permisos requeridos por la transacción del contador; no abrir la base globalmente para hacer una prueba.
- No se añadieron Flow, escucha en tiempo real, capas nuevas ni dependencias adicionales para estos ajustes.


## HU-3 Nueva Cita implementada

### Flujo y responsabilidades

- [NuevaCitaFragment](app/src/main/java/com/example/dogapp/ui/nuevacita/NuevaCitaFragment.kt) conserva Data Binding, obtiene el ViewModel mediante `by viewModels()`, observa LiveData con `viewLifecycleOwner` y libera el binding en `onDestroyView()`.
- [CitaViewModel](app/src/main/java/com/example/dogapp/viewmodel/CitaViewModel.kt) coordina la carga de razas, validación del formulario, obtención de la imagen y almacenamiento de la cita mediante corrutinas.
- [RazaAdapter](app/src/main/java/com/example/dogapp/ui/adapter/RazaAdapter.kt) filtra el catálogo por las letras iniciales de cada raza, sin distinguir mayúsculas y minúsculas. Las sugerencias aparecen desde dos caracteres.
- [RazaRepository](app/src/main/java/com/example/dogapp/repository/RazaRepository.kt) reutiliza Retrofit para consultar el catálogo y obtener imágenes de razas y subrazas.
- [CitaRepository](app/src/main/java/com/example/dogapp/repository/CitaRepository.kt) reutiliza la infraestructura compartida de Firebase Authentication y Firestore. La creación asigna un ID documental y un turno mediante una transacción.
- El Fragment muestra el resultado de la operación y regresa a Home después de confirmar el almacenamiento exitoso.

### Interfaz y criterios de aceptación

| Criterio | Implementación | Validación manual |
| --- | --- | --- |
| C1 | Toolbar oscura, título centrado y navegación hacia Home. | Aprobado |
| C2 | Nombre de la mascota con máximo 15 caracteres. | Aprobado |
| C3 | Autocompletado de razas por prefijo desde dos caracteres. | Aprobado |
| C4 | Nombre del propietario con máximo 30 caracteres. | Aprobado |
| C5 | Teléfono exclusivamente numérico, máximo 10 dígitos. | Aprobado |
| C6 | Selector local con las seis opciones de síntomas. | Aprobado |
| C7 | Botón deshabilitado mientras falte un campo obligatorio. | Aprobado |
| C8 | Mensaje "Selecciona un síntoma" cuando no se selecciona uno. | Aprobado |
| C9 | Botón habilitado con texto blanco en negrita. | Aprobado |
| C10 | Creación en Firestore y visualización de la cita en Home. | Aprobado |

La interfaz conserva los recursos y el diseño heredados del proyecto anterior. Se reforzaron las validaciones del ViewModel y se corrigió el comportamiento del autocompletado sin añadir dependencias.

### Validaciones y manejo de errores

- Nombre de la mascota obligatorio y máximo 15 caracteres.
- Nombre del propietario obligatorio y máximo 30 caracteres.
- Teléfono obligatorio, exclusivamente numérico y máximo 10 dígitos.
- Síntoma obligatorio antes de guardar.
- Raza perteneciente al catálogo obtenido desde la API.
- Imagen válida antes de realizar la escritura.
- Bloqueo de solicitudes simultáneas mediante el estado de guardado.
- Manejo de errores de catálogo, imagen y almacenamiento mediante LiveData.

Las restricciones adicionales del ViewModel complementan las validaciones de la interfaz. No se modificaron las operaciones correspondientes a Detalle y Edición.

### API de razas e imágenes

Se conserva la conversión JSON mediante Gson. NetworkModule proporciona Retrofit y DogApiService como singleton; RazaRepository recibe el servicio por constructor, siguiendo el patrón de proveedores de clase 11. No se conserva un cliente global paralelo.

URL base: `https://dog.ceo/`.

| Operación | Endpoint |
| --- | --- |
| Catálogo de razas | `api/breeds/list/all` |
| Imagen por raza | `api/breed/{raza}/images/random` |
| Imagen por subraza | `api/breed/{raza}/{subraza}/images/random` |

Se mantienen los endpoints específicos por raza y subraza para obtener imágenes correspondientes a la selección del usuario. Esta decisión conserva la implementación compartida y atiende el resultado funcional esperado; permanece visible la discrepancia con el endpoint global mencionado en el PDF.

### Integración con Firebase Firestore

Se reutiliza el contrato remoto establecido durante HU-2:

- Citas: `usuarios/{uid}/citas/{citaId}`.
- Contador: `usuarios/{uid}/contadores/citas`.

Cada cita almacena nombreMascota, raza, nombrePropietario, telefono, sintoma, imagenUrl y turno.

La transacción permite almacenar la cita y actualizar el contador conjuntamente. El ID documental se recupera desde Firestore y no se duplica como atributo.

No se añadieron colecciones, modelos, Repository ni configuraciones de Firebase paralelas.

### Pruebas unitarias

[CitaViewModelNuevaCitaTest](app/src/test/java/com/example/dogapp/viewmodel/CitaViewModelNuevaCitaTest.kt) contiene 14 pruebas unitarias implementadas con JUnit, Mockito, InstantTaskExecutorRule y kotlinx-coroutines-test.

| Escenario | Resultado |
| --- | --- |
| Carga exitosa del catálogo | Aprobado |
| Error al cargar las razas | Aprobado |
| Nombre de mascota vacío | Aprobado |
| Nombre de mascota superior a 15 caracteres | Aprobado |
| Nombre del propietario inválido | Aprobado |
| Teléfono inválido | Aprobado |
| Síntoma sin seleccionar | Aprobado |
| Catálogo no disponible | Aprobado |
| Raza inválida | Aprobado |
| Creación exitosa con imagen | Aprobado |
| Error al obtener la imagen | Aprobado |
| URL de imagen vacía | Aprobado |
| Error de almacenamiento | Aprobado |
| Bloqueo de solicitudes simultáneas | Aprobado |

Las pruebas utilizan Repository simulados y no requieren Firebase real, conexión a Internet ni emulador. Se simulan las llamadas a Android Log dentro de la clase de pruebas, sin desactivar globalmente las comprobaciones de Android.

Los escenarios ejercitan directamente `cargarRazas()` y `guardarCita()`. La cantidad de pruebas no equivale al porcentaje de métodos cubiertos ni a una medición de cobertura de líneas.

### Resultados de validación

Se ejecutaron los siguientes comandos:

- `gradlew.bat :app:assembleDebug --no-configuration-cache`
- `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.CitaViewModelNuevaCitaTest --no-configuration-cache`
- `gradlew.bat :app:testDebugUnitTest --no-configuration-cache`
- `gradlew.bat :app:installDebug --no-configuration-cache`

Resultados reportados:

| Clase de prueba | Aprobadas |
| --- | --- |
| ExampleUnitTest | 1/1 |
| SplashViewModelTest | 3/3 |
| LoginViewModelTest | 8/8 |
| CitaViewModelHomeTest | 4/4 |
| CitaViewModelNuevaCitaTest | 14/14 |
| Total | 30/30 |

Los reportes XML confirman cero fallos, cero errores y cero pruebas omitidas.

El responsable reportó la instalación exitosa en el emulador Pixel 8 y la aprobación manual de los diez criterios de aceptación. También verificó directamente en Firebase Console el documento creado, sus siete atributos y el contador de turnos.

Se comprobó manualmente el regreso a Home, la imagen correspondiente a la raza, la ausencia de duplicados durante la prueba y la persistencia después de reabrir la aplicación.

Estas comprobaciones manuales no equivalen a pruebas instrumentadas. No se declara cobertura global del 50 % de los ViewModel ni se certifican las reglas remotas de seguridad de Firestore.

### Alcance de la contribución

La contribución se concentra en HU-3 Nueva Cita, reutilizando la arquitectura MVVM, Repository, Hilt, Retrofit y Firebase establecida por el equipo.

No se modificaron las versiones de dependencias, la configuración de Firebase ni las operaciones de HU-4 y HU-5. La validación de esas historias corresponde a sus responsables.

La integración en main queda sujeta a la revisión y aprobación del Pull Request.


## HU-5 Editar Cita implementada

### Objetivo

Permitir al administrador de la veterinaria modificar los datos de una cita existente, manteniendo actualizada la agenda y conservando la identidad del documento almacenado en Firebase Firestore.

### Flujo y responsabilidades

- [EditarCitaFragment](app/src/main/java/com/example/dogapp/ui/editarcita/EditarCitaFragment.kt) conserva Data Binding, obtiene el ViewModel mediante `by viewModels()`, observa LiveData con `viewLifecycleOwner` y libera el binding en `onDestroyView()`.
- La pantalla recibe el identificador documental `citaId` de la cita seleccionada desde Detalle.
- [CitaViewModel](app/src/main/java/com/example/dogapp/viewmodel/CitaViewModel.kt) recupera la cita original, coordina las validaciones y realiza la actualización mediante corrutinas.
- [RazaAdapter](app/src/main/java/com/example/dogapp/ui/adapter/RazaAdapter.kt) se reutiliza para filtrar las razas por sus letras iniciales desde dos caracteres, sin distinguir mayúsculas y minúsculas.
- [RazaRepository](app/src/main/java/com/example/dogapp/repository/RazaRepository.kt) reutiliza Retrofit y DogApiService mediante la infraestructura de inyección de Hilt.
- [CitaRepository](app/src/main/java/com/example/dogapp/repository/CitaRepository.kt) actualiza el documento existente en Firestore y espera la confirmación de la escritura.
- El Fragment presenta el resultado de la operación y regresa a Home después de confirmar la actualización exitosa.

### Interfaz y criterios de aceptación

[fragment_editar_cita.xml](app/src/main/res/layout/fragment_editar_cita.xml) conserva el diseño heredado, los componentes Material y los recursos compartidos con Nueva Cita.

| Criterio | Implementación | Validación manual reportada |
| --- | --- | --- |
| C1 | Fondo blanco, toolbar oscura con curvas inferiores, título centrado y flecha rosada que regresa al detalle. | Aprobado |
| C2 | Nombre de la mascota precargado, hint flotante, borde morado y máximo 15 caracteres. | Aprobado |
| C3 | Autocompletado de razas por prefijo desde dos caracteres mediante el catálogo de Dog API. | Aprobado |
| C4 | Nombre del propietario precargado, hint flotante, borde morado y máximo 30 caracteres. | Aprobado |
| C5 | Teléfono precargado, entrada numérica y máximo 10 dígitos. | Aprobado |
| C6 | Botón rosado con icono y esquinas redondeadas, deshabilitado cuando falta un campo obligatorio. | Aprobado; comprobaciones individuales pendientes de confirmar |
| C7 | Botón habilitado con los cuatro campos completos y texto blanco en negrita. | Aprobado |
| C8 | Actualización del documento en Firestore y visualización de los cambios en Home. | Aprobado |

El responsable reportó el cumplimiento de los ocho criterios de aceptación sobre la base disponible de HU-4. La validación definitiva de la navegación queda sujeta a la integración de dicha historia.

### Validaciones y manejo de errores

Se reutilizan las validaciones existentes del ViewModel:

- Disponibilidad de la cita original antes de actualizar.
- Nombre de la mascota obligatorio y máximo 15 caracteres.
- Nombre del propietario obligatorio y máximo 30 caracteres.
- Teléfono obligatorio, exclusivamente numérico y máximo 10 dígitos.
- Raza perteneciente al catálogo obtenido desde la API.
- Normalización de espacios y comparación de razas sin distinguir mayúsculas y minúsculas.
- Bloqueo de solicitudes simultáneas mediante el estado de guardado.
- Manejo de errores de imagen y almacenamiento mediante LiveData.
- Conservación de los datos originales cuando la actualización falla.

La contribución de HU-5 corrige el autocompletado reutilizando RazaAdapter y añade pruebas sobre la lógica de edición existente. No se duplican las validaciones ni se crean nuevos ViewModel o Repository.

### Política de imágenes

- Si la raza no cambia, se conserva la imagen original.
- Si la raza cambia, se obtiene una nueva imagen correspondiente a la raza seleccionada.
- Si la consulta de imagen falla o devuelve una URL vacía, se cancela la actualización.
- La imagen se almacena en el mismo documento de la cita.

Se mantienen los endpoints específicos de raza y subraza utilizados durante HU-3.

| Operación | Endpoint |
| --- | --- |
| Catálogo de razas | `api/breeds/list/all` |
| Imagen por raza | `api/breed/{raza}/images/random` |
| Imagen por subraza | `api/breed/{raza}/{subraza}/images/random` |

Esta política reutiliza la implementación compartida y conserva la discrepancia documentada entre el endpoint global mencionado en el PDF y el requisito de obtener una imagen correspondiente a la raza elegida.

### Integración con Firebase Firestore

Se reutiliza el contrato remoto establecido durante HU-2:

`usuarios/{uid}/citas/{citaId}`

La actualización utiliza la operación `update` sobre el documento existente.

| Atributo | Comportamiento |
| --- | --- |
| ID documental | Se conserva |
| turno | Se conserva |
| sintoma | Se conserva |
| nombreMascota | Editable |
| raza | Editable |
| nombrePropietario | Editable |
| telefono | Editable |
| imagenUrl | Se conserva o actualiza según la raza |

La edición no crea una cita adicional ni incrementa el contador de turnos.

No se añadieron colecciones, configuraciones de Firebase, modelos ni mecanismos de persistencia paralelos.

### Pruebas unitarias

[CitaViewModelEditarCitaTest](app/src/test/java/com/example/dogapp/viewmodel/CitaViewModelEditarCitaTest.kt) contiene 20 pruebas unitarias implementadas con JUnit, Mockito, InstantTaskExecutorRule y kotlinx-coroutines-test.

| Escenario | Resultado |
| --- | --- |
| Recuperación de la cita original por ID | Aprobado |
| Edición sin cita seleccionada | Aprobado |
| Nombre de mascota vacío | Aprobado |
| Nombre de mascota superior a 15 caracteres | Aprobado |
| Nombre del propietario vacío | Aprobado |
| Nombre del propietario superior a 30 caracteres | Aprobado |
| Teléfono vacío | Aprobado |
| Teléfono superior a 10 dígitos | Aprobado |
| Teléfono con caracteres no numéricos | Aprobado |
| Raza inválida | Aprobado |
| Catálogo de razas no disponible | Aprobado |
| Conservación de imagen cuando no cambia la raza | Aprobado |
| Obtención de imagen al cambiar la raza | Aprobado |
| Error al obtener la imagen | Aprobado |
| URL de imagen vacía | Aprobado |
| Error de actualización en Repository | Aprobado |
| Bloqueo de actualizaciones simultáneas | Aprobado |
| Conservación del ID, turno y síntoma | Aprobado |
| Consumo del estado de actualización exitosa | Aprobado |
| Consumo del mensaje de error | Aprobado |

Las pruebas utilizan Application y Repository simulados. No requieren Firebase real, conexión a Internet ni emulador.

Se simulan las llamadas a Android Log dentro de la clase de pruebas, siguiendo la estrategia utilizada en HU-3, sin desactivar globalmente las comprobaciones de Android.

### Inventario de métodos evaluados

Las pruebas de HU-5 ejercitan los siguientes métodos del CitaViewModel:

- `cargarCitaPorId()`
- `cargarRazas()`
- `actualizarCita()`
- `consumirCitaActualizada()`
- `consumirErrorEditarCita()`

Al considerar conjuntamente las pruebas de HU-2, HU-3 y HU-5, se obtiene el siguiente inventario:

| Método | Estado |
| --- | --- |
| cargarCitaPorId | Evaluado |
| eliminarCita | Pendiente |
| cargarCitas | Evaluado |
| cargarRazas | Evaluado |
| guardarCita | Evaluado |
| consumirCitaEliminada | Pendiente |
| consumirCitaSeleccionada | Pendiente |
| consumirCitaGuardada | Pendiente |
| consumirErrorNuevaCita | Ejercitado |
| actualizarCita | Evaluado |
| consumirCitaActualizada | Evaluado |
| consumirErrorEditarCita | Evaluado |

Resultado del inventario:

- Métodos declarados: 12.
- Métodos ejercitados: 8.
- Métodos no identificados en las pruebas: 4.
- Porcentaje de métodos ejercitados: 66,67 %.
- Mínimo solicitado: 50 %.

Incluso excluyendo consumirErrorNuevaCita por no disponer de una comprobación independiente de su resultado, se obtienen 7 de 12 métodos, equivalentes al 58,33 %.

Este cálculo corresponde a la revisión de los métodos declarados y las llamadas realizadas por las pruebas. No equivale a una medición instrumental de cobertura de métodos, líneas o ramas, ni certifica el porcentaje global de todos los ViewModel.

### Resultados de validación

Se ejecutaron los siguientes comandos:

- `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.CitaViewModelEditarCitaTest --no-configuration-cache`
- `gradlew.bat :app:assembleDebug :app:testDebugUnitTest --no-configuration-cache`

Ambas ejecuciones finalizaron con BUILD SUCCESSFUL.

| Clase de prueba | Aprobadas |
| --- | --- |
| ExampleUnitTest | 1/1 |
| SplashViewModelTest | 3/3 |
| LoginViewModelTest | 8/8 |
| CitaViewModelHomeTest | 4/4 |
| CitaViewModelNuevaCitaTest | 14/14 |
| CitaViewModelEditarCitaTest | 20/20 |
| Total | 50/50 |

Los reportes XML confirman cero fallos, cero errores y cero pruebas omitidas.

El responsable reportó la validación funcional en el emulador, incluyendo:

- Recuperación y precarga de los datos originales.
- Modificación de los campos editables.
- Autocompletado de razas por prefijo.
- Actualización de la imagen al cambiar la raza.
- Regreso automático a Home después de guardar.
- Visualización de los datos actualizados.
- Persistencia de los cambios después de reiniciar la aplicación.

Las comprobaciones manuales no equivalen a pruebas instrumentadas. Las pruebas unitarias con Repository simulados tampoco certifican el funcionamiento real de Firebase, la red o las reglas remotas de seguridad.

### Contrato de integración con HU-4

HU-5 se desarrolla en una rama independiente:

`feature/cristian/HU-5-editar-cita`

La rama parte del commit `0cce9eb`, correspondiente a la integración de HU-3 mediante el Pull Request #4.

Se conserva el contrato de navegación existente:

- Argumento obligatorio: `citaId`.
- Tipo de dato: String.
- Identidad: ID documental de Firestore.
- Acción: `action_detalleFragment_to_editarCitaFragment`.
- Destino: `editarCitaFragment`.
- Regreso mediante la flecha: detalle de la cita.
- Regreso después de actualizar: Home.

No se modificaron DetalleFragment, fragment_detalle.xml ni nav_graph.xml durante esta contribución.

Una vez integrada HU-4, se deberá actualizar la rama de HU-5, revisar posibles conflictos y repetir las pruebas unitarias y funcionales de navegación.

### Alcance de la contribución

Responsable: Cristian Camilo Ospina Escobar.

La contribución se concentra en la validación y finalización de HU-5, reutilizando la arquitectura MVVM, Repository, Hilt, Retrofit y Firebase establecida por el equipo.

Archivos de código correspondientes a esta contribución:

- `EditarCitaFragment.kt`: reutilización de RazaAdapter para el autocompletado.
- `CitaViewModelEditarCitaTest.kt`: implementación de 20 pruebas unitarias.

No se modificaron las versiones de dependencias, la configuración de Firebase, el modelo Cita, los Repository ni la lógica de producción del CitaViewModel.

La integración en main queda sujeta a la incorporación de HU-4, la validación conjunta y la aprobación del Pull Request.





## Evidencia del código de clase

Los siguientes archivos pertenecen a proyectos de referencia externos a este repositorio:

- `clase11_univalle/.../AppExample.kt`: Application con `@HiltAndroidApp`.
- `clase11_univalle/.../di/Module.kt`: `@Module`, `@InstallIn`, `@Provides` y proveedores de Retrofit/Room.
- `clase11_univalle/.../viewmodel/InventoryViewModel.kt`: `@HiltViewModel`, Repository inyectado por constructor, LiveData y `viewModelScope.launch`.
- `clase11_univalle/.../repository/InventoryRepository.kt`: DAO y servicio recibidos mediante `@Inject constructor`.
- `clase11_univalle/app/src/test/java/com/example/clase8/viewmodel/InventoryViewModelTest.kt`: JUnit, Mockito, InstantTaskExecutorRule y dispatcher de pruebas.
- `clase11_univalle_firebase/.../repository/LoginRepository.kt`: registro Firebase mediante callbacks.
- `clase11_univalle_firebase/.../view/fragment/HomeFragment.kt`: ejemplo de escritura y consulta Firestore. Sus llamadas directas desde UI no se adoptan como regla de arquitectura de DogApp.

En los archivos de clase abreviados con `...`, el prefijo es `app/src/main/java/com/example/clase8/` para el proyecto Hilt y `app/src/main/java/com/appmovil/loginfirestore/` para Firebase.

## Decisiones compartidas y pendientes de integración

1. **Identidad y turno:** se adopta Firestore, conforme al criterio 6 de HU-2 y la rúbrica; la mención de Room del criterio 3 se considera heredada. El equipo separa ID documental y turno consecutivo por usuario; esta adaptación no es una exigencia literal del PDF.
2. **Propiedad:** la ruta implementada es `usuarios/{uid}/citas/{citaId}`, usando la sesión autenticada. Comprobar las reglas desplegadas y el aislamiento entre cuentas: elegir una ruta por UID desde Android no basta para autorizar el acceso.
3. **Navegación:** `citaId` es String en grafo, callbacks, Home, Detalle y Edición. No volver a introducir Int ni utilizar turno o posición de tarjeta como identidad.
4. **Sesión:** confirmar el comportamiento al reabrir tras Splash; no copiar automáticamente el salto por sesión persistida del ejemplo.
5. **Resultados:** Login y citas utilizan funciones suspendidas con `await()`, errores y operación en curso. Reutilizar las firmas implementadas del Repository de citas. El contrato detallado se mantendrá en el documento compartido, sin definiciones contradictorias.
6. **Imágenes:** el PDF menciona un endpoint aleatorio global y exige imagen de la raza elegida. Mantener esta discrepancia visible hasta confirmar la interpretación; no modificar rutas unilateralmente.
7. **Pruebas:** inventariar métodos de cada ViewModel y acordar el cálculo del mínimo. Como objetivo del equipo, cubrir al menos la mitad en cada ViewModel y verificar éxito y errores de las operaciones principales.

La base remota está implementada en esta rama. Sus responsables deben revisar los puntos pendientes y completar la integración y las pruebas de cada HU, sin crear modelos, colecciones o Repository paralelos.

## Orden de preparación y contribución

1. Revisar exclusiones, documentación y estructura mínima.
2. Cerrar contratos de identidad, datos, resultados y navegación.
3. Configurar y verificar dependencias comunes, Firebase y Hilt.
4. Comprobar la base antes de publicar el primer commit en `main` del repositorio vacío.
5. Desarrollar cada tarea en una rama y revisarla mediante PR. La publicación inicial no autoriza aportes posteriores directos a `main`.

Ejemplo de rama: `feature/juan/CLAVE-login-registro`, sustituyendo CLAVE por la tarea real de Jira. Commits con tipo y componente: `feat(login): ...`, `fix(edicion): ...`, `test(viewmodel): ...`, `docs: ...`, `chore(di): ...`.

Cada PR debe explicar el cambio, los criterios atendidos y la validación real. Mantener la plantilla de `.github/pull_request_template.md`. No afirmar pruebas de ejecución solo por compilar ni incluir cachés, configuración personal o credenciales administrativas.

Los integrantes administrarán el mismo proyecto Firebase con sus cuentas individuales y permisos acordados. Los usuarios que se registren en DogApp son cuentas de Firebase Authentication, no colaboradores de consola.

## Abrir y validar

Abrir esta carpeta como proyecto existente en Android Studio y sincronizar Gradle. Se conservan por ahora las versiones copiadas del proyecto 1; no se actualizarán automáticamente para igualar las del ejemplo.

- Compilación: `gradlew.bat assembleDebug`.
- Pruebas locales: `gradlew.bat testDebugUnitTest`.
- Solo Splash: `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.SplashViewModelTest`.
- Solo Login: `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.LoginViewModelTest`.
- Solo Home: `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.CitaViewModelHomeTest`.

La app inicia en Splash y abre Login con Firebase Authentication. Las citas utilizan Firestore bajo el UID de la sesión. Login/registro, consultas de servidor y transacciones requieren conexión; crear también consulta catálogo e imagen. Splash utiliza recursos locales. Las reglas remotas de acceso deben verificarse por separado: esta revisión del código no demuestra su configuración.


## Organización de tests del ViewModel compartido

Se mantiene un único CitaViewModel de producción. Sus tests se separan por responsabilidad:


| Clase de pruebas | Responsabilidad |
| --- | --- |
| [CitaViewModelHomeTest](app/src/test/java/com/example/dogapp/viewmodel/CitaViewModelHomeTest.kt) | HU-2: listado, vacío, error y bloqueo de consultas simultáneas. |
| [CitaViewModelNuevaCitaTest](app/src/test/java/com/example/dogapp/viewmodel/CitaViewModelNuevaCitaTest.kt) | HU-3: catálogo, validaciones y guardado. |
| [CitaViewModelEditarCitaTest](app/src/test/java/com/example/dogapp/viewmodel/CitaViewModelEditarCitaTest.kt) | HU-5: recuperación, validaciones, edición, imágenes, errores y estados de actualización. |

[CitaViewModelDetalleTest](app/src/test/java/com/example/dogapp/viewmodel/CitaViewModelDetalleTest.kt) contiene ocho casos de HU-4, ya incorporados desde main. HU-5 mantiene su suite independiente CitaViewModelEditarCitaTest, indicada en la tabla anterior. Se mantiene un único ViewModel de producción; no crear otro solo para organizar sus tests.

Los nombres y esta separación son un acuerdo de legibilidad del equipo, no una exigencia literal del profesor. InventoryViewModelTest de clase 11 agrupa sus casos en una clase: ambas organizaciones permiten probar el mismo ViewModel con Repository simulados.

Para medir cobertura en Android Studio, ejecutar el paquete completo con **Run with Coverage**. Ejecutar una sola clase muestra lo ejercitado por esa ejecución. Distinguir métodos, líneas y ramas: muchos casos aprobados no demuestran el mínimo de métodos solicitado. No se añade configuración de JaCoCo para reproducir la ejecución del IDE.

### Verificación del 14 de diciembre de 2026

Se ejecutó `gradlew.bat :app:testDebugUnitTest --offline` con **BUILD SUCCESSFUL**. Los XML confirman **30 pruebas aprobadas**, cero fallos, errores u omitidas: Home 4, Nueva Cita 14, Login 8, Splash 3 y plantilla 1. La plantilla no acredita comportamiento de una HU. La ejecución fue sin cobertura: no certifica porcentajes ni funcionamiento real de Firebase, red o navegación.

El reporte registra el aviso de Mockito sobre la carga dinámica de Byte Buddy. Actualmente no impide las pruebas; advierte de restricciones futuras del JDK. Configurar Mockito como agente explícito queda como ajuste separado de herramientas, sin ocultar el aviso mediante opciones de la JVM.

Solo Nueva Cita: `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.CitaViewModelNuevaCitaTest`.

### Verificación previa de HU-5 (antes de incorporar HU-4)

Se ejecutó `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.CitaViewModelEditarCitaTest --no-configuration-cache` con BUILD SUCCESSFUL en 14 segundos.

Los reportes XML confirman 20 pruebas de edición aprobadas, cero fallos, cero errores y cero omitidas.

Posteriormente se ejecutó `gradlew.bat :app:assembleDebug :app:testDebugUnitTest --no-configuration-cache` con BUILD SUCCESSFUL en 7 segundos.

Resultado general: 50 pruebas aprobadas.

- Splash: 3.
- Login: 8.
- Home: 4.
- Nueva Cita: 14.
- Editar Cita: 20.
- Plantilla: 1.

El inventario conjunto de métodos del CitaViewModel identifica 8 de 12 métodos ejercitados, equivalentes al 66,67 %. Este resultado no corresponde a una ejecución instrumental con cobertura.

Estos resultados e inventario corresponden a la rama anterior a incorporar HU-4, no a la combinación actual. La validación conjunta posterior se registra al final de este documento.

Solo Editar Cita: `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.CitaViewModelEditarCitaTest --no-configuration-cache`.

## HU-4: detalle y eliminación en Firestore

HU-4 fue integrada en main mediante el PR #7. Esta rama de HU-5 incorpora esos cambios y tiene validación conjunta; la aprobación y el merge del PR de HU-5 siguen pendientes.

- [DetalleFragment](app/src/main/java/com/example/dogapp/ui/detalle/DetalleFragment.kt) recibe citaId como String y observa el registro recuperado por CitaViewModel y CitaRepository. Presenta nombre, turno, raza, síntoma, propietario, teléfono y la URL de imagen persistida mediante Glide.
- [fragment_detalle.xml](app/src/main/res/layout/fragment_detalle.xml) conserva fondo blanco, toolbar gris con esquinas inferiores curvas, flecha rosada, tarjetas y botones flotantes de eliminar y editar.
- La consulta y eliminación siguen Fragment → ViewModel → Repository → Firestore. La ruta corresponde al usuario autenticado; no se duplica el modelo ni se accede a Firebase desde la pantalla.
- El ViewModel limpia la selección antes de consultar e informa ID vacío, documento inexistente y fallo de lectura. El Fragment limpia su referencia local y deshabilita Editar/Eliminar mientras no existe un registro cargado. Es una mejora del equipo, no un requisito adicional literal del PDF.
- La confirmación de borrado es opcional según el PDF. Al aceptar, se espera delete().await() antes de publicar éxito, consumir el resultado y regresar al Home existente; Home vuelve a consultar en onStart(). Cancelar no solicita el borrado. Eliminar no renumera turnos.
- Editar transmite el mismo citaId a HU-5. La finalización del autocompletado y las pruebas de edición se mantienen en el PR de HU-5: se retiraron de HU-4 el cambio a RazaAdapter en Edición y su suite duplicada. El formulario y la actualización heredados de la base compartida no se eliminan.
- No se añade bloqueo de eliminaciones repetidas: queda fuera del alcance acordado de esta entrega.

### Validación del 16 de diciembre de 2026

Se ejecutó `gradlew.bat :app:testDebugUnitTest --offline` con BUILD SUCCESSFUL. Los XML confirman 38 pruebas aprobadas: Detalle 8, Home 4, Nueva Cita 14, Login 8, Splash 3 y plantilla 1; cero fallos, errores u omitidas. La ejecución no mide cobertura ni verifica servicios remotos reales.

Los ocho casos de Detalle comprueban consulta correcta, documento inexistente con mensaje, ID vacío sin consulta, fallo de lectura, borrado correcto, ID vacío sin borrado, error de eliminación y consumo de estados.

El responsable confirmó manualmente los datos del registro, navegación a Home y Edición, cancelación y eliminación, y ausencia del registro eliminado al reabrir la aplicación. Estas verificaciones no son pruebas instrumentadas ni certifican las reglas remotas de Firestore. El incidente de Login durante la prueba se diagnosticó como un fallo de conectividad/DNS del emulador, no como un cambio de HU-4.

La rama de HU-5 incorpora main con HU-4 y conserva eliminarCita(citaId: String), errorDetalle y el autocompletado de HU-5. Edición ya observa el error de carga; existe una sola suite de edición y se ejecutaron las pruebas conjuntas. No se duplican modelo, Repository ni configuración de servicios.

Solo Detalle: `gradlew.bat :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.CitaViewModelDetalleTest`.

## Validación conjunta HU-4 y HU-5: 16 de diciembre de 2026

- Se incorporó main con HU-4 en la rama feature/cristian/HU-5-editar-cita. Los dos conflictos del README se resolvieron conservando la documentación de ambas historias.
- [EditarCitaFragment](app/src/main/java/com/example/dogapp/ui/editarcita/EditarCitaFragment.kt) observa errorDetalle con viewLifecycleOwner, consume el mensaje atendido y muestra un Toast si falla la carga o la cita no existe. El botón de edición permanece deshabilitado sin registro seleccionado. No se consulta Firebase desde el Fragment.
- Se ejecutó `gradlew.bat :app:testDebugUnitTest --offline` con BUILD SUCCESSFUL. Los XML confirman 58 tests aprobados: Detalle 8, Editar Cita 20, Home 4, Nueva Cita 14, Login 8, Splash 3 y plantilla 1. Cero fallos, errores u omitidos. No fue una ejecución con cobertura ni una prueba de Firebase real.
- El responsable confirmó manualmente: apertura y precarga de Edición, regreso al detalle sin guardar, actualización sin cambiar raza y actualización cambiando raza. Home mostró los datos actualizados y la nueva imagen al cambiar raza. Son verificaciones manuales reportadas, no pruebas instrumentadas.
- Se conservan ID, turno y síntoma al editar; si no cambia la raza se reutiliza la URL, y si cambia se obtiene una nueva antes de actualizar. La escritura se espera antes de regresar a Home.
- Se mantiene una sola clase de tests de edición, CitaViewModelEditarCitaTest; las pruebas duplicadas retiradas de HU-4 no se reintroducen. Los casos adicionales de espacios y ceros iniciales quedan como refuerzo opcional, no como funcionalidad pendiente del PDF.
- Las advertencias del procesador Hilt y de OpenJDK no impidieron ejecutar la suite. Los resultados no certifican las reglas remotas de Firestore ni el porcentaje global de cobertura de ViewModel.
- La rama queda lista para revisión del PR de HU-5. Esta descripción no implica aprobación ni merge automático en main.
