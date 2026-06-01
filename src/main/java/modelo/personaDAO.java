package modelo;

// CAMBIOS RESPECTO A LA VERSIÓN ANTERIOR (Manejo_Eventos_MN):
// LÍNEA 17-21  NUEVO: Imports de Gson y clases Java NIO/IO
//               necesarios para leer/escribir archivos JSON.
//			    NUEVO: Método exportarJSON() — serializa la lista
//               de contactos a JSON usando Gson con formato legible.
// LÍNEA 153    NUEVO: Método importarDesdeJSON() — deserializa un
//               archivo JSON externo y lo carga como lista de personas.
// LÍNEA 176    NUEVO: Método getArchivoCSV() — getter para que el
//               controlador pueda obtener la ruta del CSV.

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;           // NUEVO : necesario para indicarle a Gson
//   el tipo genérico List<persona> al deserializar.
import java.nio.charset.StandardCharsets; // NUEVO : garantiza lectura/escritura UTF-8.
import java.nio.file.Files;               // NUEVO : API moderna para leer archivos JSON.
import java.nio.file.Paths;              // NUEVO : rutas de archivos de forma portable.
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;             // NUEVO (Línea 28): clase principal de la librería Gson.
import com.google.gson.GsonBuilder;      // NUEVO (Línea 29): constructor de instancias Gson con configuración.
import com.google.gson.reflect.TypeToken; // NUEVO (Línea 30): utilidad para indicar tipos genéricos a Gson.

public class personaDAO {

    //  Atributos privados
    private File archivo;
    private persona persona;

    // NUEVO: Instancia de Gson compartida, configurada con:
    //  - setPrettyPrinting() - el JSON generado usa sangría legible.
    //  - serializeNulls()    - si un campo es null, lo escribe en JSON como null (no lo omite).
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()   // NUEVO: JSON con formato indentado para legibilidad
            .serializeNulls()      // NUEVO: incluye campos nulos en el JSON exportado
            .create();

    //  Constructor
    public personaDAO(persona persona) {
        this.persona = persona;
        String rutaHome = System.getProperty("user.home");
        archivo = new File(rutaHome + "/gestionContactos");
        prepararArchivo();
    }

    //  Preparación del archivo CSV
    private void prepararArchivo() {
        if (!archivo.exists()) {
            archivo.mkdir();
        }
        archivo = new File(archivo.getAbsolutePath(), "datosContactos.csv");
        if (!archivo.exists()) {
            try {
                archivo.createNewFile();
                String encabezado = String.format("%s;%s;%s;%s;%s",
                        "NOMBRE", "TELEFONO", "EMAIL", "CATEGORIA", "FAVORITO");
                escribir(encabezado);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Escritura en CSV
    private void escribir(String texto) {
        try (FileWriter escribir = new FileWriter(archivo.getAbsolutePath(), true)) {
            escribir.write(texto + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized boolean escribirArchivo() {
        escribir(persona.datosContacto());
        return true;
    }

    //  Lectura del CSV
    public synchronized List<persona> leerArchivo() throws IOException {
        StringBuilder contactos = new StringBuilder();
        try (FileReader leer = new FileReader(archivo.getAbsolutePath())) {
            int c;
            while ((c = leer.read()) != -1) {
                contactos.append((char) c);
            }
        }
        String[] datos = contactos.toString().split("\n");
        List<persona> personas = new ArrayList<>();
        for (String contacto : datos) {
            if (!contacto.isEmpty() && !contacto.startsWith("NOMBRE;")) {
                try {
                    String[] campos = contacto.split(";");
                    if (campos.length >= 5) {
                        persona p = new persona();
                        p.setNombre(campos[0]);
                        p.setTelefono(campos[1]);
                        p.setEmail(campos[2]);
                        p.setCategoria(campos[3]);
                        p.setFavorito(Boolean.parseBoolean(campos[4].trim()));
                        personas.add(p);
                    }
                } catch (Exception e) {
                    // Línea corrupta ignorada
                }
            }
        }
        return personas;
    }

    // Actualización del CSV
    public synchronized void actualizarContactos(List<persona> personas) throws IOException {
        if (archivo.exists()) {
			archivo.delete();
		}
        prepararArchivo();
        for (persona p : personas) {
            escribir(p.datosContacto());
        }
    }

    //  Verificación de duplicados
    public synchronized boolean existeContacto(String nombre, String telefono) {
        try {
            List<persona> listaExistente = leerArchivo();
            for (persona p : listaExistente) {
                if (p.getNombre() != null && p.getTelefono() != null) {
                    if (p.getNombre().equalsIgnoreCase(nombre.trim()) ||
                            p.getTelefono().equals(telefono.trim())) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error al verificar duplicados: " + e.getMessage());
        }
        return false;
    }

    // NUEVO MÉTODO : exportarJSON()
    // DESCRIPCIÓN: Serializa la lista completa de contactos a un
    //   archivo JSON en la carpeta gestionContactos del usuario.
    //   Usa Gson con setPrettyPrinting() para producir JSON legible.
    //
    // PARÁMETROS:
    //   personas - lista de objetos persona a serializar.
    //   rutaDestino - ruta completa del archivo .json de salida.
    //
    // TECNOLOGÍA: Gson 2.10.1 (com.google.code.gson)

    public synchronized void exportarJSON(List<persona> personas, String rutaDestino) throws IOException {
        // NUEVO: Gson convierte la List<persona> a texto JSON formateado
        String json = gson.toJson(personas); // NUEVO: serialización con Gson

        // NUEVO: Escritura del JSON en disco con codificación UTF-8
        Files.write(Paths.get(rutaDestino), json.getBytes(StandardCharsets.UTF_8)); // NUEVO
        System.out.println("JSON exportado correctamente en: " + rutaDestino);
    }


    // NUEVO MÉTODO : importarDesdeJSON
    // ----------------------------------------------------------------
    // DESCRIPCIÓN: Lee un archivo JSON externo y deserializa su contenido
    //   a una List<persona> usando Gson + TypeToken.
    //   Cada contacto importado se agrega también al archivo CSV.
    //
    // PARÁMETROS:
    //   rutaOrigen - ruta completa del archivo .json a importar.
    //
    // RETORNA: Lista de personas cargadas desde el JSON.
    //
    // TECNOLOGÍA: Gson 2.10.1 con TypeToken para tipos genéricos.

    public synchronized List<persona> importarDesdeJSON(String rutaOrigen) throws IOException {
        // NUEVO: Lee el archivo JSON completo como String con UTF-8
        String contenidoJson = new String(Files.readAllBytes(Paths.get(rutaOrigen)),
                StandardCharsets.UTF_8); // NUEVO

        // NUEVO: TypeToken le indica a Gson que debe deserializar como List<persona>
        //   (necesario porque Java borra los tipos genéricos en tiempo de ejecución)
        Type tipoLista = new TypeToken<List<persona>>() {}.getType(); // NUEVO: TypeToken Gson

        // NUEVO: Deserialización del JSON a objetos Java
        List<persona> importadas = gson.fromJson(contenidoJson, tipoLista); // NUEVO

        if (importadas == null) {
            return new ArrayList<>();
        }

        // NUEVO: Persiste cada contacto importado en el CSV si no es duplicado
        for (persona p : importadas) {
            if (!existeContacto(p.getNombre(), p.getTelefono())) {
                persona = p;
                escribirArchivo(); // Reutiliza el método existente de escritura CSV
            }
        }

        System.out.println("Importados " + importadas.size() + " contactos desde JSON.");
        return importadas;
    }

    // NUEVO : Getter para obtener la ruta del CSV desde el controlador
    public String getArchivoCSV() {
        return archivo.getAbsolutePath(); // NUEVO: expone la ruta para mensajes informativos
    }
}
