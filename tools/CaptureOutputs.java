import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Runs the main() of every class listed in a file and saves each one's stdout to
 * <outDir>/<fully.qualified.Name>.txt. Used by tools/compare_js_java.py to check that
 * every JS solution prints exactly what its Java twin prints.
 *
 * usage: java -cp out:<dir of this class> CaptureOutputs <classes.txt> <outDir>
 */
public class CaptureOutputs {
    public static void main(String[] args) throws Exception {
        List<String> classes = Files.readAllLines(Path.of(args[0]));
        Path outDir = Path.of(args[1]);
        Files.createDirectories(outDir);
        PrintStream realOut = System.out;
        ExecutorService ex = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(null, r, "main", 1L << 28);   // big stack for deep recursion
            t.setDaemon(true);
            return t;
        });
        int fail = 0;
        for (String c : classes) {
            if (c.isBlank()) continue;
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            System.setOut(new PrintStream(buf, true, "UTF-8"));
            Future<?> f = ex.submit(() -> {
                Method m = Class.forName(c).getMethod("main", String[].class);
                m.invoke(null, (Object) new String[0]);
                return null;
            });
            String err = null;
            try { f.get(30, TimeUnit.SECONDS); } catch (Exception e) { err = e.toString(); }
            System.out.flush();
            System.setOut(realOut);
            if (err != null) { fail++; realOut.println("FAIL " + c + " " + err); }
            Files.writeString(outDir.resolve(c + ".txt"), buf.toString("UTF-8"));
        }
        realOut.println("captured " + classes.size() + " Java outputs, failures: " + fail);
        System.exit(0);
    }
}
