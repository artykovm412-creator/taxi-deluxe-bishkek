package kg.deluxe.taxi.db;

import java.sql.*;
import java.util.*;

/** SQLite access and additive, data-preserving migrations. */
public final class Database {
    private final String url;
    public Database(String path) { this.url = "jdbc:sqlite:" + path; }
    public Connection connect() throws SQLException { Connection c=DriverManager.getConnection(url); try(Statement s=c.createStatement()){s.execute("PRAGMA foreign_keys=ON");} return c; }

    public void migrate() throws SQLException {
        try(Connection c=connect(); Statement s=c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS schema_migrations(version INTEGER PRIMARY KEY, applied_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS users(id TEXT PRIMARY KEY, name TEXT NOT NULL, phone TEXT UNIQUE, login TEXT UNIQUE, password TEXT NOT NULL, role TEXT NOT NULL, blocked INTEGER NOT NULL DEFAULT 0, photo_url TEXT, moderation_status TEXT NOT NULL DEFAULT 'approved', created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, car_make TEXT, car_model TEXT, car_year INTEGER, car_color TEXT, car_plate TEXT, car_class TEXT, license_url TEXT, online INTEGER NOT NULL DEFAULT 0, latitude REAL, longitude REAL, wallet_balance REAL NOT NULL DEFAULT 0, rating REAL NOT NULL DEFAULT 5)");
            s.execute("CREATE TABLE IF NOT EXISTS orders(id TEXT PRIMARY KEY, client_id TEXT, driver_id TEXT, client_name TEXT, client_phone TEXT, driver_name TEXT, driver_car TEXT, pickup TEXT, destination TEXT, pickup_x REAL, pickup_y REAL, destination_x REAL, destination_y REAL, distance_km REAL NOT NULL DEFAULT 0, eta_minutes INTEGER NOT NULL DEFAULT 0, tariff_id TEXT, tariff_name TEXT, payment_method TEXT, fare REAL NOT NULL DEFAULT 0, status TEXT NOT NULL DEFAULT 'Поиск водителя', comment TEXT, scheduled_at TEXT, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, completed_at TEXT, rating INTEGER, review TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS tariffs(id TEXT PRIMARY KEY, name TEXT NOT NULL, base REAL NOT NULL DEFAULT 80, per_km REAL NOT NULL DEFAULT 18, per_minute REAL NOT NULL DEFAULT 2, minimum REAL NOT NULL DEFAULT 100, class_multiplier REAL NOT NULL DEFAULT 1, surge REAL NOT NULL DEFAULT 1)");
            s.execute("CREATE TABLE IF NOT EXISTS saved_addresses(id INTEGER PRIMARY KEY AUTOINCREMENT,user_id TEXT NOT NULL,label TEXT NOT NULL,address TEXT NOT NULL,latitude REAL,longitude REAL)");
            s.execute("CREATE TABLE IF NOT EXISTS search_history(id INTEGER PRIMARY KEY AUTOINCREMENT,user_id TEXT,query TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS payments(id INTEGER PRIMARY KEY AUTOINCREMENT,order_id TEXT,user_id TEXT,amount REAL NOT NULL,method TEXT NOT NULL,status TEXT NOT NULL DEFAULT 'pending',provider_ref TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS ledger(id INTEGER PRIMARY KEY AUTOINCREMENT,order_id TEXT,user_id TEXT,kind TEXT NOT NULL,amount REAL NOT NULL,description TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS payouts(id INTEGER PRIMARY KEY AUTOINCREMENT,driver_id TEXT NOT NULL,amount REAL NOT NULL,status TEXT NOT NULL DEFAULT 'pending',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS complaints(id INTEGER PRIMARY KEY AUTOINCREMENT,order_id TEXT,user_id TEXT,category TEXT,details TEXT,status TEXT DEFAULT 'open',created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS notifications(id INTEGER PRIMARY KEY AUTOINCREMENT,user_id TEXT,title TEXT NOT NULL,body TEXT,read INTEGER DEFAULT 0,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS messages(id INTEGER PRIMARY KEY AUTOINCREMENT,order_id TEXT NOT NULL,sender_id TEXT NOT NULL,body TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS call_logs(id INTEGER PRIMARY KEY AUTOINCREMENT,order_id TEXT,user_id TEXT,phone TEXT,status TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS promo_codes(code TEXT PRIMARY KEY,discount_percent REAL DEFAULT 0,bonus REAL DEFAULT 0,active INTEGER DEFAULT 1,expires_at TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS admin_audit(id INTEGER PRIMARY KEY AUTOINCREMENT,admin_id TEXT,action TEXT NOT NULL,details TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS sessions(token TEXT PRIMARY KEY,user_id TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.execute("CREATE TABLE IF NOT EXISTS sms_codes(phone TEXT PRIMARY KEY,code TEXT NOT NULL,expires_at INTEGER NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS app_settings(setting_key TEXT PRIMARY KEY,setting_value TEXT NOT NULL)");
            s.execute("INSERT OR IGNORE INTO app_settings(setting_key,setting_value) VALUES('surge','1.0')");
            // Safe for databases from earlier project versions: only add missing columns.
            ensureColumn(c,"users","blocked","INTEGER NOT NULL DEFAULT 0"); ensureColumn(c,"users","photo_url","TEXT"); ensureColumn(c,"users","moderation_status","TEXT NOT NULL DEFAULT 'approved'"); ensureColumn(c,"users","online","INTEGER NOT NULL DEFAULT 0"); ensureColumn(c,"users","wallet_balance","REAL NOT NULL DEFAULT 0");
            ensureColumn(c,"orders","comment","TEXT"); ensureColumn(c,"orders","scheduled_at","TEXT"); ensureColumn(c,"orders","rating","INTEGER"); ensureColumn(c,"orders","review","TEXT"); ensureColumn(c,"orders","completed_at","TEXT");
            s.execute("INSERT OR IGNORE INTO schema_migrations(version) VALUES(1)");
            seed(c);
        }
    }
    private static void ensureColumn(Connection c,String table,String column,String declaration)throws SQLException{
        boolean found=false; try(Statement s=c.createStatement();ResultSet r=s.executeQuery("PRAGMA table_info("+table+")")){while(r.next())if(column.equalsIgnoreCase(r.getString("name")))found=true;}
        if(!found)try(Statement s=c.createStatement()){s.execute("ALTER TABLE "+table+" ADD COLUMN "+column+" "+declaration);}
    }
    private static void seed(Connection c)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("INSERT OR IGNORE INTO users(id,name,phone,login,password,role,moderation_status,online,car_make,car_model,car_year,car_color,car_plate,car_class) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)")){
            addUser(p,"u_client_1","Айбек Токтосунов","+996 555 111 111",null,"1234","client","approved",false,null,null,null,null,null,null);
            addUser(p,"u_driver_1","Эрлан Касымов","+996 700 222 222",null,"1234","driver","approved",true,"Toyota","Wish",2012,"Серебристый","01 KG 542 ABK","minivan");
            addUser(p,"u_admin_1","Главный Администратор","+996 777 000 000","admin","admin","admin","approved",false,null,null,null,null,null,null);
        }
        try(Statement s=c.createStatement()){
            s.execute("INSERT OR IGNORE INTO tariffs(id,name,base,per_km,per_minute,minimum,class_multiplier,surge) VALUES('economy','Эконом',80,18,2,100,1,1),('comfort','Комфорт',110,25,2,140,1.2,1),('business','Бизнес',180,38,3,220,1.8,1),('minivan','Минивэн',150,32,2,180,1.5,1)");
        }
    }
    private static void addUser(PreparedStatement p,String id,String n,String phone,String login,String pass,String role,String mod,boolean online,String make,String model,Integer year,String color,String plate,String cls)throws SQLException{
        p.setString(1,id);p.setString(2,n);p.setString(3,phone);p.setString(4,login);p.setString(5,pass);p.setString(6,role);p.setString(7,mod);p.setInt(8,online?1:0);p.setString(9,make);p.setString(10,model);if(year==null)p.setNull(11,Types.INTEGER);else p.setInt(11,year);p.setString(12,color);p.setString(13,plate);p.setString(14,cls);p.executeUpdate();
    }
}
