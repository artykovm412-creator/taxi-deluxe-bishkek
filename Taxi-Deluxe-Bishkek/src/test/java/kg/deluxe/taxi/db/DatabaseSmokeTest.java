package kg.deluxe.taxi.db;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseSmokeTest {
 @TempDir Path temp;
 @Test void migrationsAreRepeatableAndSeedDemoAccounts() throws Exception {
  Database db=new Database(temp.resolve("taxi.db").toString());
  db.migrate();
  try(Connection c=db.connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT count(*) FROM users")){assertTrue(r.next());assertEquals(3,r.getInt(1));}
  try(Connection c=db.connect();Statement s=c.createStatement()){s.executeUpdate("INSERT INTO orders(id,pickup,destination,fare) VALUES('preserved','A','B',100)");}
  db.migrate();
  try(Connection c=db.connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT count(*) FROM orders WHERE id='preserved'")){assertTrue(r.next());assertEquals(1,r.getInt(1));}
 }
}
