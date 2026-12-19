package kg.deluxe.taxi.model;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public final class Json {
 private static final Gson G=new GsonBuilder().serializeNulls().create(); private Json(){}
 public static JsonObject read(InputStream in)throws IOException{try(Reader r=new InputStreamReader(in,StandardCharsets.UTF_8)){JsonElement e=JsonParser.parseReader(r);return e.isJsonObject()?e.getAsJsonObject():new JsonObject();}}
 public static String stringify(Object o){return G.toJson(o);} public static JsonObject object(String s){return JsonParser.parseString(s).getAsJsonObject();}
 public static String str(JsonObject o,String k,String d){return o.has(k)&&!o.get(k).isJsonNull()?o.get(k).getAsString():d;}
 public static double num(JsonObject o,String k,double d){try{return o.get(k).getAsDouble();}catch(Exception e){return d;}}
}
