import java.lang.reflect.*;
import java.util.*;
import java.util.Arrays;
/** Optional offline render export. Runs with the compile-only API contracts, never in the mod. */
public class DumpMesh {
  public static void main(String[] args) throws Exception {
    Class<?> c=Class.forName("gr.daldon.moresleds.client.ExpeditionModel");
    System.out.println("[");
    boolean first=true;
    for(String name:new String[]{"BODY","TRIM","METAL","CRATES","HARDWARE","COVER","LEFT","RIGHT"}) {
      Field f=c.getDeclaredField(name);f.setAccessible(true);
      for(Object q:(List<?>)f.get(null)) {
        Method points=q.getClass().getDeclaredMethod("p"),shade=q.getClass().getDeclaredMethod("shade");
        points.setAccessible(true);shade.setAccessible(true);
        if(!first)System.out.println(",");first=false;
        System.out.print("{\"material\":\""+name+"\",\"points\":"+Arrays.deepToString((float[][])points.invoke(q))+",\"shade\":"+shade.invoke(q)+"}");
      }
    }
    System.out.println("\n]");
  }
}
