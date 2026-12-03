package tradingia.api;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Contenedor centralizado de servicios compartidos y ejecutor de tareas en segundo plano.
 * Evita crear múltiples clientes HTTP (OkHttpClient) y conexiones innecesarias en cada vista.
 */
public class AppContext {
    private final BinanceService binanceService;
    private final SupabaseService supabaseService;
    private final NewsService newsService;
    private final DatabaseService databaseService;
    private final CurrencyService currencyService;
    private final PredictionService predictionService;
    private final ExecutorService executor;

    public AppContext() {
        this.binanceService = new BinanceService();
        this.supabaseService = new SupabaseService();
        this.newsService = new NewsService();
        this.databaseService = new DatabaseService();
        this.currencyService = new CurrencyService();
        this.predictionService = new PredictionService();
        this.executor = Executors.newCachedThreadPool(runnable -> {
            Thread t = new Thread(runnable);
            t.setDaemon(true);
            t.setName("tradingia-worker");
            return t;
        });
    }

    public BinanceService getBinanceService() { return binanceService; }
    public SupabaseService getSupabaseService() { return supabaseService; }
    public NewsService getNewsService() { return newsService; }
    public DatabaseService getDatabaseService() { return databaseService; }
    public CurrencyService getCurrencyService() { return currencyService; }
    public PredictionService getPredictionService() { return predictionService; }
    public ExecutorService getExecutor() { return executor; }

    public void shutdown() {
        executor.shutdownNow();
    }
}

