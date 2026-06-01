package modelo;

// CAMBIOS RESPECTO A LA VERSIÓN ANTERIOR (Manejo_Eventos_MN):
//
// NUEVO: Import de anotaciones Gson para controlar
//        la serialización JSON de cada campo.
// NUEVO: Anotaciones @SerializedName de Gson. Definen
//        el nombre exacto de cada campo en el archivo JSON.
//        Sin estas anotaciones Gson usaría los nombres Java.

import com.google.gson.annotations.SerializedName; // NUEVO (Línea 14): Importa la anotación de Gson
                                                     // que mapea campos Java a claves JSON específicas.

// Definición de la clase pública "persona"
public class persona {

    //Campos con anotaciones Gson
    // NUEVO : Cada @SerializedName define como se vera
    // el campo en el JSON exportado/importado.
    // Ejemplo: "nombre" en Java - "nombre" en JSON.
    // Esto hace el JSON legible y compatible con herramientas externas.
    @SerializedName("nombre")    // NUEVO: anotación Gson para el campo nombre en JSON
    private String nombre;

    @SerializedName("telefono")  // NUEVO: anotación Gson para el campo telefono en JSON
    private String telefono;

    @SerializedName("email")     // NUEVO: anotación Gson para el campo email en JSON
    private String email;

    @SerializedName("categoria") // NUEVO: anotación Gson para el campo categoria en JSON
    private String categoria;

    @SerializedName("favorito")  // NUEVO: anotación Gson para el campo favorito en JSON
    private boolean favorito;

    // Constructor vacío requerido por Gson para deserializar desde JSON
    public persona() {
        super();
        this.nombre    = "";
        this.telefono  = "";
        this.email     = "";
        this.categoria = "";
        this.favorito  = false;
    }

    // Constructor con todos los campos
    public persona(String nombre, String telefono, String email, String categoria, boolean favorito) {
        super();
        this.nombre    = nombre;
        this.telefono  = telefono;
        this.email     = email;
        this.categoria = categoria;
        this.favorito  = favorito;
    }

    //  Getters y Setters

    public String getNombre()               { return nombre; }
    public void   setNombre(String nombre)  { this.nombre = nombre; }

    public String getTelefono()                  { return telefono; }
    public void   setTelefono(String telefono)   { this.telefono = telefono; }

    public String getEmail()               { return email; }
    public void   setEmail(String email)   { this.email = email; }

    public String getCategoria()                   { return categoria; }
    public void   setCategoria(String categoria)   { this.categoria = categoria; }

    public boolean isFavorito()                  { return favorito; }
    public void    setFavorito(boolean favorito) { this.favorito = favorito; }

    // Formato CSV para persistencia en archivo .csv
    public String datosContacto() {
        return String.format("%s;%s;%s;%s;%s", nombre, telefono, email, categoria, favorito);
    }

    // Formato de visualización en tabla
    public String formatoLista() {
        return String.format("%-40s%-40s%-40s%-40s", nombre, telefono, email, categoria);
    }
}
