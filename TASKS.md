# Plan de Tareas (Roadmap Inicial) — TradingIA

Lista priorizada para empezar a estabilizar, limpiar y evolucionar el proyecto paso a paso.

---

## Fase 1: Estabilización y Bugs Críticos (Completada)
- [x] **Corregir bug de división por cero en `TablaActivosPortafolio.java`**: Usar aritmética `double` para la fecha ponderada (`(long) (fechaPonderada / cantidad)`) y evitar truncamiento cuando `cantidad < 1.0`.
- [x] **Evitar crash en `AddTransactionDialog.java`**: Validar que `binanceService.getKlines(...)` no esté vacío antes de hacer `.get(0)` y mostrar un estado de error/fallback si falla.
- [x] **Agregar validación visual en `AddTransactionDialog.java`**: Validar campos numéricos, rango de hora/minuto y mostrar mensajes de error claros sin cerrar el diálogo si hay datos inválidos.
- [x] **Detener `Timeline` al cambiar de vista**: Implementar un ciclo de vida simple (ej. interfaz `VistaConRecursos` o método `dispose()` en `MenuPrincipal`) para detener el `Timeline` de `ComponenteGrafica` al navegar desde el menú lateral.

## Fase 2: Rendimiento y Concurrencia (Completada)
- [x] **Hacer asíncrona la carga de `VistaPortafolio.java`**: Mover las consultas de SQLite y Binance a un hilo en segundo plano (`Task` de JavaFX) mostrando un indicador de carga.
- [x] **Hacer asíncrona la carga en `AddTransactionDialog.java`**: Cargar la lista de monedas de Supabase y el precio actual de Binance sin bloquear el hilo de UI.
- [x] **Centralizar servicios**: Compartir instancias únicas de `BinanceService`, `SupabaseService`, `NewsService` y `DatabaseService` desde `MenuPrincipal` (o un `AppContext`).

## Fase 3: Higiene del Proyecto y Mantenimiento (Completada)
- [x] **Crear `.gitignore` y limpiar el repositorio**: Ignorar `target/`, `build/`, `dist/`, `.idea/`, `*.db` y remover los `.class` ya trackeados en Git.
- [x] **Eliminar archivos heredados de Ant/NetBeans**: Remover `build.xml`, `nbproject/`, `dist/` y `manifest.mf` si el proyecto se compila exclusivamente con Maven.
- [x] **Limpiar código muerto**: Evaluar y eliminar `Interfaz_De_Inicio.java`, `VistaDetalleNoticia.java` y `Noticia.java`.
- [x] **Añadir soporte de `.env.example`**: Documentar las variables `SUPABASE_URL`, `SUPABASE_KEY` y `NEWS_API_KEY`.

## Fase 4: Datos Reales y Mejoras Funcionales (Completada)
- [x] **Conectar `VistaHome` a datos reales**: Alimentar `PanelMetricas`, `PanelPortafolio`, `PanelWatchlist` y `PanelMovers` con datos reales de SQLite y Binance.
- [x] **Completar CRUD en `DatabaseService`**: Permitir editar y eliminar transacciones (y opcionalmente registrar ventas) desde `VistaPortafolio`.
- [x] **Tipo de cambio real en `CurrencyService`**: Consumir una API gratuita de USD→MXN con caché y valor de respaldo.
- [x] **Persistir preferencia del aviso de bienvenida**: Guardar el estado de *"No volver a mostrar"* usando `java.util.prefs.Preferences` o una tabla de configuración en SQLite.

## Fase 5: UI/UX y Evolución (Completada)
- [x] **Unificar tema oscuro**: Migrar `ComponenteGrafica`, `TablaActivosPortafolio`, `GraficoDistribucionPortafolio` y `VistaWebNoticia` a `Estilos.java` (o migrar a un archivo `styles.css`).
- [x] **Mejorar señales de trading (`PredictionService`)**: Reemplazar las señales aleatorias por indicadores técnicos reales (ej. cruce de medias móviles SMA/EMA o RSI) como primer paso antes de integrar un modelo de IA real.
- [x] **Agregar pruebas unitarias (JUnit 5)**: Cubrir cálculos de portafolio (P/L, promedios, fracciones) y mapeo de respuestas de API.

