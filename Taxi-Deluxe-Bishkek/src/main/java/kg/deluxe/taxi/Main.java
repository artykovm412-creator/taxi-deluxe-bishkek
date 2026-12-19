package kg.deluxe.taxi;

import kg.deluxe.taxi.api.TaxiServer;
import kg.deluxe.taxi.db.Database;

/** Entry point retained for IntelliJ IDEA and the original launch contract. */
public final class Main {
    private Main() {}
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String dbPath = System.getenv().getOrDefault("TAXI_DB", "taxi_deluxe.db");
        Database database = new Database(dbPath);
        database.migrate();
        new TaxiServer(port, database).start();
        System.out.println("Такси Deluxe запущено: http://localhost:" + port);
    }
}
