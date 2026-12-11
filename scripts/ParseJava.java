import java.nio.file.*;
import java.util.*;
import javax.tools.*;
import com.sun.source.util.JavacTask;
/** Parse syntax only; deliberately does not claim dependency or type checking. */
class ParseJava {
    public static void main(String[] args) throws Exception {
        var compiler=ToolProvider.getSystemJavaCompiler();
        var diagnostics=new DiagnosticCollector<JavaFileObject>();
        try(var manager=compiler.getStandardFileManager(diagnostics,null,java.nio.charset.StandardCharsets.UTF_8)){
            List<Path> sources;
            try(var paths=Files.walk(Path.of("src"))){sources=paths.filter(p->p.toString().endsWith(".java")).sorted().toList();}
            var task=(JavacTask)compiler.getTask(null,manager,diagnostics,List.of("--release","21","-proc:none"),null,manager.getJavaFileObjectsFromPaths(sources));
            task.parse().forEach(unit->{});
            for(var d:diagnostics.getDiagnostics()) System.out.println(d);
            if(diagnostics.getDiagnostics().stream().anyMatch(d->d.getKind()==Diagnostic.Kind.ERROR)) System.exit(1);
            System.out.println("Java syntax OK: "+sources.size()+" files (parse only; not compiled)");
        }
    }
}
