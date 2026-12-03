# Análisis del Proyecto: TradingIA (Visualizador de Criptomonedas)

## 1. Resumen General y Stack Tecnológico

**TradingIA** es una aplicación de escritorio desarrollada en **Java 17** con **JavaFX 21** y gestionada con **Maven** (`pom.xml`), orientada a visualizar precios de criptomonedas, gestionar un portafolio personal con persistencia local y consultar noticias del mercado.

### Dependencias e Integraciones Actuales
- **UI**: JavaFX 21 (`javafx-controls`, `javafx-fxml`, `javafx-web`) con un sistema de estilos oscuro centralizado en `Estilos.java`.
- **Datos de Mercado**: `binance-connector-java` (`BinanceService.java`) para obtener velas históricas (*klines*) y precios actuales.
- **Catálogo de Monedas**: **Supabase** vía REST (`OkHttp` + `Jackson` en `SupabaseService.java`) usando las variables de entorno `SUPABASE_URL` y `SUPABASE_KEY`.
- **Noticias**: **NewsAPI** (`NewsService.java`) usando `NEWS_API_KEY` y renderizado dentro de la app con `WebView` (`VistaWebNoticia.java`).
- **Base de Datos Local**: **SQLite** (`sqlite-jdbc` en `DatabaseService.java`) almacenando transacciones en `tradingia.db`.

---

## 2. Lo que el proyecto tiene actualmente

- **Flujo de inicio**: Pantalla de carga (`PantallaDeCarga`) con transición de 3 segundos hacia `MenuPrincipal` y un diálogo de bienvenida (`AvisoBienvenidaDialog`).
- **Navegación lateral (`PanelNavegacion`) y barra superior (`BarraSuperior`)** con estética Dark Mode.
- **Vista Home (`VistaHome`)**: Dashboard con tarjetas de métricas (`PanelMetricas`), lista de seguimiento (`PanelWatchlist`), resumen rápido de portafolio (`PanelPortafolio`) y movers del mercado (`PanelMovers`).
- **Vista Portafolio (`VistaPortafolio`)**:
  - Cálculo de valor total, ganancia/pérdida (P/L) en MXN y mejor activo (`PanelResumenPortafolio`).
  - Tabla de activos agregados (`TablaActivosPortafolio`) y gráfico de distribución (`GraficoDistribucionPortafolio`).
  - Diálogo para registrar nuevas compras (`AddTransactionDialog`) con buscador de monedas y autocompletado del precio actual.
- **Vista Mercado / Monedas (`VistaListaMonedas`) y Detalle (`VistaDetalleMoneda`)**:
  - Listado de criptomonedas desde Supabase en segundo plano.
  - Gráfica de línea (`ComponenteGrafica`) con selección de periodos (`1H`, `1D`, `1S`, `1M`, `3M`, `1A`), actualización automática cada 10s en `1H`, tooltips y marcadores visuales de señales (`BUY`/`SELL`/`HOLD`).
- **Vista Noticias (`VistaListaNoticias` y `VistaWebNoticia`)**: Carga asíncrona de artículos en español y apertura en navegador embebido.

---

## 3. Fallas y Bugs Detectados

### Críticos (Pueden romper la app o congelar la UI)
1. **División por cero en compras fraccionarias (`TablaActivosPortafolio.java:69`)**
   - El cálculo de fecha promedio hace `fechaPonderada / (long) cantidad`.
   - En criptomonedas es muy común comprar fracciones menores a 1 (ej. `0.5` BTC). Al castear `(long) 0.5` el resultado es `0`, provocando un **`ArithmeticException: / by zero`**.
2. **Crash al añadir transacción si Binance no responde (`AddTransactionDialog.java:125`)**
   - `binanceService.getKlines(...).get(0).getClose()` asume que la lista siempre tiene al menos un elemento. Si falla la red o el símbolo es inválido, lanza **`IndexOutOfBoundsException`**.
3. **Bloqueo del hilo de interfaz (UI Freeze)**
   - `VistaPortafolio.java` ejecuta consultas a SQLite y peticiones HTTP a Binance en un bucle síncrono dentro del hilo de JavaFX.
   - `AddTransactionDialog.java` llama a `supabaseService.getMonedas()` y `binanceService.getKlines(...)` directamente en el hilo de UI.
4. **Fuga de recursos / Timelines huérfanos (`VistaDetalleMoneda.java` / `ComponenteGrafica.java`)**
   - El `Timeline` que refresca la gráfica cada 10 segundos solo se detiene al pulsar el botón *"← Regresar a Monedas"*. Si el usuario cambia de vista desde el menú lateral (`PanelNavegacion`), el `Timeline` sigue corriendo indefinidamente en segundo plano haciendo peticiones a Binance.

### Funcionales y de Validación
5. **Validación silenciosa en `AddTransactionDialog.java`**
   - Si el usuario deja vacíos o escribe mal la hora, minuto, cantidad o precio, la excepción se captura con `System.err.println` y el diálogo se cierra devolviendo `null`, sin avisar al usuario qué falló.
6. **Datos simulados / desconectados de la realidad**
   - `PredictionService.java`: Las "Señales IA" son números aleatorios (`Random`), no un modelo real ni indicadores técnicos.
   - `CurrencyService.java`: El tipo de cambio USD→MXN está fijo en `17.50`.
   - `VistaHome.java`: `PanelMetricas`, `PanelWatchlist`, `PanelMovers` y `PanelPortafolio` muestran datos estáticos hardcodeados, sin conexión a SQLite ni a Binance.
7. **Preferencias y secciones sin implementar**
   - El checkbox *"No volver a mostrar"* en `TradingIA.java` solo imprime en consola y no persiste la preferencia.
   - La sección *"Comentarios"* en `PanelNavegacion.java` no tiene vista asociada.
   - `DatabaseService.java` solo soporta `INSERT` y `SELECT` (no se pueden editar ni eliminar transacciones, ni registrar ventas).

---

## 4. Cosas que Mejorar (Arquitectura, UI y Mantenimiento)

### Arquitectura y Rendimiento
- **Reutilización de servicios y clientes HTTP**: Actualmente cada vista instancia `new BinanceService()`, `new SupabaseService()` o `new NewsService()`, creando múltiples instancias de `OkHttpClient` (cada una con su propio pool de hilos/conexiones). Conviene usar **inyección de dependencias** o un contenedor de servicios compartido.
- **Separación de capas**: `TablaActivosPortafolio.ActivoAgregado` mezcla lógica de negocio financiera con el componente visual de tabla. Debería vivir en `tradingia.modelo` o en un `PortfolioService`.
- **Manejo de errores visible para el usuario**: Reemplazar `e.printStackTrace()` y `System.err.println` por alertas/estados vacíos claros en la UI (ej. si faltan `SUPABASE_URL` o `NEWS_API_KEY`).
- **Configuración de variables de entorno**: Soportar un archivo `.env` local (con un `.env.example` documentado) en lugar de depender únicamente de la configuración de entorno del IDE.

### Interfaz de Usuario (UI/UX)
- **Consistencia de tema oscuro**: Varios componentes aún no están migrados a `Estilos.java` (`ComponenteGrafica`, `TablaActivosPortafolio`, `GraficoDistribucionPortafolio`, `VistaWebNoticia`).
- **CSS externo**: Mover los estilos inline repetidos en cadenas de texto a una hoja `.css` de JavaFX facilitará el mantenimiento (especialmente para `TableView`, `LineChart` y `ScrollPane`).
- **Pequeño detalle CSS**: En `VistaListaNoticias.java:105-108` se define `-fx-border-color` dos veces en el mismo estilo.

### Higiene del Repositorio y Calidad
- **Archivos compilados en Git**: `git status` muestra archivos `.class` dentro de `target/` rastreados por Git. Es urgente añadir un `.gitignore` limpio y sacar `target/`, `build/`, `dist/` y `.idea/` del control de versiones.
- **Sistemas de build duplicados**: Coexisten archivos de **Maven** (`pom.xml`) y de **Ant/NetBeans** (`build.xml`, `nbproject/`, `dist/`, `manifest.mf`). Conviene quedarse solo con Maven.
- **Código muerto**: Clases que no se usan en el flujo actual (`Interfaz_De_Inicio.java`, `VistaDetalleNoticia.java`, `Noticia.java`).
- **Testing**: No existe carpeta `src/test` ni pruebas unitarias (JUnit), especialmente críticas para los cálculos de portafolio (P/L, promedio ponderado, conversiones).

