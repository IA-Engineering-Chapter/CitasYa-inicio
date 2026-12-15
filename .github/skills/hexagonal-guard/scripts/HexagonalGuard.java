import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Revisa las dependencias entre capas mediante los imports de archivos Java. */
public class HexagonalGuard {
    private static final Pattern IMPORTACION = Pattern.compile(
            "(?m)^[\\t ]*import\\s+(?:static\\s+)?([\\w.]+(?:\\.\\*)?)\\s*;");
    private static final Pattern INFRASTRUCTURE = Pattern.compile("(?:^|\\.)infrastructure(?:\\.|$)");
    private static final Pattern ADAPTER_OUT = Pattern.compile("(?:^|\\.)adapter\\.out(?:\\.|$)");

    public static void main(String[] args) {
        if (args.length != 1 || !Files.isDirectory(Path.of(args[0]))) {
            System.err.println("Uso: java HexagonalGuard.java <carpeta-de-fuentes>");
            System.exit(1);
        }

        try (Stream<Path> archivos = Files.walk(Path.of(args[0]))) {
            boolean incumplimientos = false;
            for (Path archivo : archivos.filter(Files::isRegularFile)
                    .filter(ruta -> ruta.toString().endsWith(".java")).sorted().toList()) {
                incumplimientos |= revisar(Path.of(args[0]), archivo);
            }
            if (incumplimientos) {
                System.exit(1);
            }
        } catch (IOException | java.io.UncheckedIOException excepcion) {
            System.err.println("No se pudo completar la revisión: " + excepcion.getMessage());
            System.exit(1);
        }
    }

    private static boolean revisar(Path raiz, Path archivo) throws IOException {
        List<String> lineas = Files.readAllLines(archivo);
        boolean incumplimientos = false;
        boolean comentarioBloque = false;
        String ruta = "/" + raiz.relativize(archivo).toString().replace('\\', '/') + "/";
        StringBuilder codigo = new StringBuilder();

        for (String linea : lineas) {
            for (int posicion = 0; posicion < linea.length(); posicion++) {
                if (comentarioBloque) {
                    if (linea.startsWith("*/", posicion)) {
                        comentarioBloque = false;
                        posicion++;
                        codigo.append(' ');
                    }
                } else if (linea.startsWith("/*", posicion)) {
                    comentarioBloque = true;
                    posicion++;
                } else if (linea.startsWith("//", posicion)) {
                    break;
                } else {
                    codigo.append(linea.charAt(posicion));
                }
            }
            codigo.append('\n');
        }

        Matcher importacion = IMPORTACION.matcher(codigo);
        int numeroLinea = 1;
        int posicionAnterior = 0;
        while (importacion.find()) {
            for (int posicion = posicionAnterior; posicion < importacion.start(); posicion++) {
                if (codigo.charAt(posicion) == '\n') {
                    numeroLinea++;
                }
            }
            posicionAnterior = importacion.start();
            String dependencia = importacion.group(1);
            if (ruta.contains("/domain/") && (perteneceA(dependencia, "org.springframework")
                    || perteneceA(dependencia, "jakarta"))) {
                informar(archivo, numeroLinea, "R1", "domain no debe importar Spring ni Jakarta");
                incumplimientos = true;
            }
            if (ruta.contains("/application/") && INFRASTRUCTURE.matcher(dependencia).find()) {
                informar(archivo, numeroLinea, "R2", "application no debe importar infrastructure");
                incumplimientos = true;
            }
            if (ruta.contains("/adapter/in/") && ADAPTER_OUT.matcher(dependencia).find()) {
                informar(archivo, numeroLinea, "R3", "adapter/in no debe importar adapter/out");
                incumplimientos = true;
            }
        }
        return incumplimientos;
    }

    private static boolean perteneceA(String dependencia, String paquete) {
        return dependencia.equals(paquete) || dependencia.startsWith(paquete + ".");
    }

    private static void informar(Path archivo, int linea, String regla, String mensaje) {
        System.out.println(archivo + ":" + linea + " " + regla + " " + mensaje);
    }
}