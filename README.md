# DogApp 2 — equipoSeis

Continuación académica de DogApp, agenda de citas para mascotas. Esta copia inicia un repositorio independiente: no se importará el historial Git del proyecto 1.

- Repositorio: https://github.com/juzer1711/equipoSeis
- Proyecto Firebase creado por el equipo: `dogapppro2-equipo-seis`.
- Aplicación Android actual: `com.example.dogapp` (namespace y applicationId).
- Nombre interno del proyecto Gradle: `DogApp`.
- Jira del proyecto 2: pendiente de crear y enlazar.
- [Contrato de arquitectura e integración compartido](https://docs.google.com/document/d/1QJlRDIR8ad4fLAtUSY5d1xMsQwWs-zOt/edit?usp=sharing&ouid=116126031491031244498&rtpof=true&sd=true): fuente de las firmas y acuerdos detallados. Consultar su estado de aprobación; las propuestas pendientes no representan código ya implementado.

## Estado real de la base

La base conserva Home, alta, detalle y edición de citas del proyecto 1. HU-1 sustituye el ingreso biométrico por login y registro con Firebase Authentication. Las citas todavía utilizan Room; las razas e imágenes se consultan mediante Retrofit y se presentan con Glide. Esta rama no implementa aún su migración a Firestore.

El responsable reportó compilación y validación funcional del Login. Las pruebas manuales reportadas no equivalen a pruebas instrumentadas ni demuestran que las citas ya se guarden en Firestore.

HU-0.1 está implementada en esta rama: Splash animado local, fondo azul oscuro, texto DogApp y transición a Login tras una espera de cinco segundos. Splash se retira de la pila. Login presenta ahora el formulario de correo y contraseña de HU-1. Este estado no implica que la rama ya esté integrada en `main`.

Hilt y Firebase Authentication están configurados para HU-1: `DogAppApplication` inicializa Hilt y `FirebaseModule` proporciona `FirebaseAuth` a `LoginRepository`. La Activity anfitriona y Login tienen `@AndroidEntryPoint`; `LoginViewModel` usa `@HiltViewModel`. La adaptación de los Repository y ViewModel de citas a Hilt sigue pendiente. Firestore aún no está configurado.

Las pruebas locales usan JUnit, `core-testing:2.2.0`, `kotlinx-coroutines-test:1.9.0` y `mockito-core:5.20.0`. Se conservan tres casos de Splash y ocho de Login. Los resultados comprobados se distinguen de lo reportado manualmente en sus respectivas secciones.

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

El PDF pide retirar código que quede sin funcionamiento. La biometría y sus recursos sin uso se retiraron al conectar el nuevo Login. Room se conserva temporalmente mientras las citas no estén migradas; al completar esa migración se retirarán las piezas y dependencias que ya no tengan uso. No se plantea sincronización Room/Firestore ni dos fuentes paralelas de citas.

## Arquitectura y reglas compartidas

Se conserva Kotlin, Fragments, XML, Data Binding, Navigation, LiveData y corrutinas. No usar Compose ni añadir capas o dependencias sin justificar y acordar su necesidad.

Flujo objetivo: **Fragment → ViewModel → Repository → Firestore / Firebase Authentication / Retrofit**. La UI observa los resultados mediante LiveData.

- Los Fragments presentan datos, reciben eventos, muestran mensajes y navegan. No acceden directamente a Firebase, DAO o Retrofit.
- Los ViewModel coordinan validación y operaciones. Publican LiveData con MutableLiveData privados y no conservan vistas, bindings o Fragments.
- Hilt proporciona las dependencias de Login mediante inyección por constructor y proveedores; las citas todavía deben adaptarse. No mezclar esa inyección con la creación manual de los mismos servicios en cada pantalla.
- Los Repository concentran el acceso a datos. La escritura debe estar completada antes de publicar éxito o navegar; lanzar una petición no equivale a confirmarla.
- `suspend` permite suspender una función, pero no inicia una corrutina ni cambia de hilo por sí solo. HU-1 espera las operaciones de Firebase con `Task.await()` mediante `kotlinx-coroutines-play-services`; no publica éxito al limitarse a enviar la petición.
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
| `viewmodel` | Estado y coordinación de pantallas. Splash controla su espera; Login usa Hilt y LiveData para autenticación. Citas conserva la base heredada. |
| `repository` | Acceso a citas, API y autenticación; LoginRepository recibe FirebaseAuth por constructor. |
| `model` | Cita y respuestas de API; contrato remoto pendiente. |
| `di` | Proveedores de Hilt; FirebaseModule proporciona FirebaseAuth. |
| `utils` | Constantes realmente compartidas. |
| `webservice` | Interfaz Retrofit y cliente existente; su creación se adaptará a Hilt. |
| `data` | DAO y base Room heredados; se retirarán cuando dejen de ser necesarios. |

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
- Splash no utiliza Mockito porque no tiene colaboradores que simular. Login sí lo utiliza para sustituir su Repository; las pruebas de los otros ViewModel siguen pendientes.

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
- Se retiraron dependencia, permiso, textos y animación biométricos sin consumidores. Lottie permanece por Splash; Room, Retrofit y Glide permanecen por las citas.

### Configuración y diferencias con clase

- La app Android registrada en Firebase debe coincidir con `com.example.dogapp`. El archivo de configuración está en `app/google-services.json`; Authentication requiere habilitar el proveedor Correo electrónico/contraseña en la consola.
- Se utiliza Firebase BoM `34.7.0`: la combinación probada con BoM `35.2.0` seleccionaba Firebase Auth con metadatos Kotlin incompatibles con el compilador del proyecto.
- Hilt `2.59.2` se procesa mediante KSP, ya usado por Room. El ejemplo del profesor usa kapt para Hilt; no se copian sus versiones antiguas.
- La inyección por constructor, proveedores, ViewModel y LiveData siguen los patrones observados en clase. El ejemplo Firebase usa callbacks; `Task.await()` es una adaptación del equipo para esperar realmente el resultado en una función suspendida. No es código literal del profesor.
- Dependencias agrupadas por responsabilidad en el catálogo y el módulo; pruebas locales separadas de pruebas instrumentadas. No añadir capas o actualizar versiones como parte de una limpieza.

### Pruebas y alcance

[LoginViewModelTest](app/src/test/java/com/example/dogapp/viewmodel/LoginViewModelTest.kt) contiene ocho pruebas: éxito y error de login y registro, rechazo de campos vacíos y bloqueo de solicitudes repetidas en ambas operaciones. Usa el ViewModel real con Repository simulado, JUnit, Mockito, InstantTaskExecutorRule y un dispatcher de prueba. No requiere emulador, Internet, Hilt en ejecución ni Firebase real.

- El responsable reportó las ocho pruebas aprobadas y validación funcional manual. Tras la limpieza del 9 de diciembre de 2026 se ejecutó `gradlew.bat assembleDebug :app:testDebugUnitTest --tests com.example.dogapp.viewmodel.LoginViewModelTest --tests com.example.dogapp.viewmodel.SplashViewModelTest --offline` con `BUILD SUCCESSFUL`. Los reportes XML confirman ocho tests de Login y tres de Splash: once en total, cero fallos, cero errores y cero omitidos. No se ejecutaron pruebas instrumentadas ni se volvió a probar Firebase real durante esa limpieza.
- Las pruebas no verifican el renderizado, los Toast en pantalla, la navegación real ni el servicio Firebase. Esos aspectos requieren comprobación manual o instrumentada.
- Se ejercitan directamente dos de los cuatro métodos públicos de LoginViewModel (`iniciarSesion` y `registrarUsuario`); `consumirError` y `consumirIngreso` no tienen pruebas directas. Este inventario equivale al 50 % de esos cuatro métodos, no a cobertura medida de líneas ni al cumplimiento global de todos los ViewModel.
- Mockito `5.20.0` reemplaza `5.14.2` por la incompatibilidad de su Byte Buddy anterior con Java 25. La advertencia de carga dinámica del agente no es un test fallido; configurar el agente explícitamente queda como ajuste separado, no se cambia aquí.
- Antes de dar por cerrada la validación manual, comprobar login válido e inválido, registro nuevo y duplicado, límites de entrada, campos sin llenar y comportamiento de Atrás.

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

## Decisiones necesarias antes de fijar el contrato remoto

1. **Identidad y turno:** el PDF conserva la referencia a un ID autogenerado de Room, pero exige Firestore. Confirmar con el profesor cómo representar turno e identificador; no asumir que son el mismo campo.
2. **Propiedad:** el equipo acordó que cada usuario administra sus propias citas. Ratificar las rutas y reglas de acceso propuestas en el contrato antes de implementarlas.
3. **Navegación:** actualmente se usa `citaId: Int`. Acordar el tipo remoto y actualizar todos los emisores/receptores juntos si cambia.
4. **Sesión:** confirmar el comportamiento al reabrir tras Splash; no copiar automáticamente el salto por sesión persistida del ejemplo.
5. **Resultados:** HU-1 utiliza funciones suspendidas con `await()`, errores y operación en curso. Acordar las firmas compartidas de citas y el mecanismo asíncrono antes de migrarlas. El contrato detallado se mantendrá en el documento compartido, sin definiciones contradictorias.
6. **Imágenes:** el PDF menciona un endpoint aleatorio global y exige imagen de la raza elegida. Mantener esta discrepancia visible hasta confirmar la interpretación; no modificar rutas unilateralmente.
7. **Pruebas:** inventariar métodos de cada ViewModel y acordar el cálculo del mínimo. Como objetivo del equipo, cubrir al menos la mitad en cada ViewModel y verificar éxito y errores de las operaciones principales.

Hasta cerrar estos puntos, el modelo local heredado no constituye el contrato definitivo de Firestore. No crear entidades, colecciones o firmas distintas por integrante.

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

La app inicia en Splash y abre el Login con Firebase Authentication; las citas siguen usando Room. Login y registro requieren conexión para completar la autenticación remota. Crear una cita requiere Internet para catálogo e imagen; Splash utiliza recursos locales. Tener HU-1 conectada no implica que las citas pertenezcan ya a cada usuario: su aislamiento y almacenamiento remoto dependen de la migración a Firestore y sus reglas de acceso.
