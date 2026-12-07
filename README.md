# DogApp 2 — equipoSeis

Continuación académica de DogApp, agenda de citas para mascotas. Esta copia inicia un repositorio independiente: no se importará el historial Git del proyecto 1.

- Repositorio: https://github.com/juzer1711/equipoSeis
- Proyecto Firebase creado por el equipo: `dogapppro2-equipo-seis`.
- Aplicación Android actual: `com.example.dogapp` (namespace y applicationId).
- Nombre interno del proyecto Gradle: `DogApp`.
- Jira del proyecto 2: pendiente de crear y enlazar.
- [Contrato de arquitectura e integración compartido](https://docs.google.com/document/d/1QJlRDIR8ad4fLAtUSY5d1xMsQwWs-zOt/edit?usp=sharing&ouid=116126031491031244498&rtpof=true&sd=true): fuente de las firmas y acuerdos detallados. Consultar su estado de aprobación; las propuestas pendientes no representan código ya implementado.

## Estado real de la base

La copia conserva la implementación del proyecto 1: Login biométrico, Home, alta, detalle y edición de citas. La persistencia actual sigue siendo Room; las razas e imágenes se consultan mediante Retrofit y se presentan con Glide.

El responsable reportó compilación correcta desde esta carpeta. Esto no demuestra todavía autenticación ni operaciones con Firebase.

HU-0.1 está implementada en esta rama: Splash animado local, fondo azul oscuro, texto DogApp y transición a Login tras una espera de cinco segundos. Splash se retira de la pila. Login conserva por ahora su implementación biométrica heredada; su sustitución corresponde a HU-1. Este estado no implica que la rama ya esté integrada en `main`.

Todavía no están configurados Hilt, Firebase Authentication, Firestore ni Mockito. JUnit, `core-testing:2.2.0` y `kotlinx-coroutines-test:1.9.0` están declarados para pruebas locales; además de las plantillas, existe `SplashViewModelTest` con tres casos comprobados. El paquete `di` solo contiene un `.gitkeep`; no proporciona dependencias aún.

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

El PDF pide retirar código que quede sin funcionamiento. Room y biometría se conservan temporalmente mientras sus reemplazos no estén conectados; al completar la migración se retirarán las piezas y dependencias que ya no tengan uso. No se plantea sincronización Room/Firestore ni dos fuentes paralelas de citas.

## Arquitectura y reglas compartidas

Se conserva Kotlin, Fragments, XML, Data Binding, Navigation, LiveData y corrutinas. No usar Compose ni añadir capas o dependencias sin justificar y acordar su necesidad.

Flujo objetivo: **Fragment → ViewModel → Repository → Firestore / Firebase Authentication / Retrofit**. La UI observa los resultados mediante LiveData.

- Los Fragments presentan datos, reciben eventos, muestran mensajes y navegan. No acceden directamente a Firebase, DAO o Retrofit.
- Los ViewModel coordinan validación y operaciones. Publican LiveData con MutableLiveData privados y no conservan vistas, bindings o Fragments.
- Hilt proporcionará dependencias mediante inyección por constructor y proveedores. No mezclar esa inyección con la creación manual de los mismos servicios en cada pantalla.
- Los Repository concentran el acceso a datos. La escritura debe estar completada antes de publicar éxito o navegar; lanzar una petición no equivale a confirmarla.
- `suspend` permite suspender una función, pero no inicia una corrutina ni cambia de hilo por sí solo. El mecanismo para esperar resultados de Firebase debe acordarse antes de implementar.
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
| `viewmodel` | Estado y coordinación de pantallas; SplashViewModel controla la espera. La adaptación general a Hilt sigue pendiente. |
| `repository` | Acceso compartido a citas y API; se añadirá autenticación. |
| `model` | Cita y respuestas de API; contrato remoto pendiente. |
| `di` | Proveedores de Hilt; actualmente vacío. |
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
- Mockito no se añade para este caso porque Splash no tiene colaboradores que simular. Su uso en las pruebas de los otros ViewModel sigue pendiente según la rúbrica.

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
5. **Resultados:** acordar firmas, errores, operaciones en curso y mecanismo asíncrono único antes de conectar pantallas. El contrato detallado se mantendrá en el documento compartido, sin definiciones contradictorias.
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

La app inicia en Splash y abre el Login biométrico heredado; las citas siguen usando Room. Crear requiere Internet para catálogo e imagen; Splash utiliza recursos locales. Los pasos de configuración Firebase y Hilt se documentarán al implementarlos; crear el proyecto Firebase en la consola no conecta por sí solo esta aplicación.
