# ◈ TradingIA — Visualizador de Criptomonedas

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-007396?style=for-the-badge&logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-Local%20DB-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Binance API](https://img.shields.io/badge/Binance-Spot%20API-F3BA2F?style=for-the-badge&logo=binance&logoColor=black)

Aplicación de escritorio en **JavaFX** con diseño **Dark Fintech** para monitorear el mercado de criptomonedas en tiempo real, analizar gráficas interactivas con señales técnicas de confluencia y gestionar un portafolio personal con persistencia local en SQLite.

---

##  Características Principales

- ** Dashboard en Tiempo Real (`Home`)**
  - Métricas en vivo del portafolio (valor total, ganancia/pérdida en MXN y %, tipo de cambio USD/MXN en vivo y mejor activo 24h).
  - **Lista de Seguimiento (`Watchlist`)** conectada a tus criptomonedas favoritas en SQLite.
  - **Movers del Mercado (24h)** y gráfico de distribución del portafolio con navegación directa al detalle de cada activo.

- ** Mercado de Criptomonedas y Favoritos**
  - Catálogo local en SQLite precargado con **20 criptomonedas** populares de Binance Spot.
  - Precios y cambios porcentuales 24h en vivo mediante petición *batch* a Binance.
  - Buscador instantáneo, sistema de favoritos (`★ / ☆`) y alta de pares personalizados desde la interfaz.

- **Gráficas Interactivas + Motor de Confluencia Técnica**
  - Alternancia entre **Gráfica de Línea** y **Velas Japonesas (Candlestick)** en `Canvas` responsivo con tooltips OHLC.
  - Horizontes de tiempo configurables: `1H` (actualización automática cada 10s), `1D`, `1S`, `1M`, `3M` y `1A`.
  - **Estadísticas 24h** en encabezado (precio actual, cambio %, máximo, mínimo y volumen).
  - **Señales técnicas (`COMPRA` / `VENTA` / `MANTENER`)** con porcentaje de confianza y explicación detallada, combinando:
    - Cruce de medias móviles exponenciales (**EMA 9 / EMA 21**)
    - **MACD (12, 26, 9)**
    - **RSI 14** con detección de salida de sobrecompra/sobreventa
    - **Bandas de Bollinger (20, 2σ)**
    - Confirmación de volumen, filtro anti-lateralidad y *cooldown* anti-ruido.

- **Gestión de Portafolio (CRUD Local)**
  - Registro, edición y eliminación de transacciones en SQLite (`tradingia.db`) con soporte para cantidades fraccionarias.
  - Cálculo automático de precio promedio ponderado, ganancia/pérdida (P/L) en MXN y gráfico de distribución.
  - Conversión **USD → MXN** en vivo con caché de 1 hora y valor de respaldo.

- **Noticias del Mercado** *(Opcional)*
  - Consulta de noticias de criptomonedas en español vía NewsAPI y lectura integrada en `WebView`.

---

## Stack Tecnológico

| Capa | Tecnología |
| :--- | :--- |
| **Lenguaje** | Java 17 |
| **Interfaz Gráfica** | JavaFX 21 (`controls`, `fxml`, `web`) + `theme.css` |
| **Datos de Mercado** | Binance Spot API (`binance-connector-java` + `OkHttp`) |
| **Persistencia Local** | SQLite (`sqlite-jdbc`) |
| **Serialización JSON** | Jackson (`jackson-databind`) |
| **Pruebas Unitarias** | JUnit 5 (`junit-jupiter`) |
| **Gestión de Proyecto** | Apache Maven |

---

## Estructura del Proyecto

```text
VisualizadorDeCriptomonedas/
├── pom.xml                          # Configuración Maven y dependencias
├── .env.example                     # Plantilla de variables de entorno opcionales
├── src/tradingia/
│   ├── Launcher.java                # Punto de entrada principal
│   ├── TradingIA.java               # Inicialización JavaFX y preferencias
│   ├── api/
│   │   ├── AppContext.java          # Contenedor de servicios y pool de hilos
│   │   ├── BinanceService.java      # Velas (klines) y tickers 24h (individual/batch)
│   │   ├── DatabaseService.java     # SQLite local (tablas transacciones y criptos)
│   │   ├── PredictionService.java   # Motor de confluencia técnica (EMA/MACD/RSI/BB)
│   │   ├── CurrencyService.java     # Tipo de cambio USD/MXN en vivo con caché
│   │   └── NewsService.java         # Cliente de NewsAPI (opcional)
│   ├── modelo/                      # Modelos: Moneda, Transaccion, Candlestick, Articulo
│   └── UI/
│       ├── Estilos.java             # Paleta Dark Fintech y utilidades de tema
│       ├── theme.css                # Hoja de estilos global JavaFX
│       ├── MenuPrincipal.java       # Navegación y ciclo de vida de vistas
│       └── componentes/             # Vistas y paneles modulares (Home, Portafolio, Mercado, Gráficas)
└── test/tradingia/
    └── PortfolioAndPredictionTest.java
```

---

## Instalación y Ejecución

### Requisitos previos
- **JDK 17** o superior
- **Apache Maven 3.8+** (o IntelliJ IDEA con Maven integrado)

### Ejecutar con Maven
```bash
git clone https://github.com/tu-usuario/VisualizadorDeCriptomonedas.git
cd VisualizadorDeCriptomonedas
mvn javafx:run
```

### Ejecutar desde IntelliJ IDEA
1. Abre la carpeta del proyecto y recarga Maven (`Reload All Maven Projects`).
2. Ejecuta la clase `tradingia.Launcher`.

### Configuración opcional (Noticias)
La aplicación funciona **100% sin configuración adicional** (usa SQLite local y la API pública de Binance).  
Si además deseas habilitar la sección de **Noticias**, configura la variable de entorno `NEWS_API_KEY` (ver [.env.example](.env.example)):

```bash
export NEWS_API_KEY="tu_api_key_de_newsapi"
```

---

## Pruebas Unitarias

```bash
mvn test
```

---

## Aviso

Este proyecto tiene fines educativos e informativos. Las señales técnicas generadas por el motor de confluencia no constituyen asesoría financiera. Opera siempre bajo tu propia responsabilidad.

