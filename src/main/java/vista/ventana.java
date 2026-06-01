package vista;


import java.awt.Color;
import java.awt.Font;
import java.util.Locale;

// CAMBIOS RESPECTO A LA VERSIÓN ANTERIOR (Manejo_Eventos_MN):
//  NUEVO: Bloque estático para aplicar FlatLaf al inicio.
//         Cambia toda la apariencia visual de Swing a un diseño
//         moderno y plano sin necesidad de componentes extra.
//  NUEVO: Botón "IMPORTAR JSON" para cargar contactos
//         desde un archivo .json externo.
//  NUEVO: Botón "EXPORTAR JSON" para guardar todos los
//         contactos en formato JSON.
//  NUEVO: Etiqueta de estado que informa al usuario
//         qué operación JSON se realizó y dónde se guardó.
// ============================================================

import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatLightLaf;// NUEVO: Import de FlatLightLaf — tema claro moderno de FlatLaf 3.2.5

import controlador.logica_ventana;

public class ventana extends JFrame {

    private static final long serialVersionUID = 1L;

    //  Componentes de la vista
    public JPanel contentPane;
    public JTabbedPane pestañas;
    public JPanel panelGestion, panelEstadisticas;
    public JTextField txt_nombres;
    public JTextField txt_telefono;
    public JTextField txt_email;
    public JTextField txt_buscar;
    public JCheckBox  chb_favorito;
    public JComboBox<String> cmb_categoria;
    public JButton btn_add;
    public JButton btn_modificar;
    public JButton btn_eliminar;
    public JButton btn_exportar;

    // NUEVO : Botón para importar contactos desde un archivo JSON externo.
    // Conectado a un JFileChooser en el controlador para que el usuario elija el archivo.
    public JButton btn_importarJson;

    // NUEVO : Botón para exportar todos los contactos al formato JSON.
    // Genera un archivo "contactos_exportados.json" en la carpeta del usuario.
    public JButton btn_exportarJson;

    // NUEVO : Etiqueta de retroalimentación JSON.
    // Muestra mensajes como "JSON exportado en: C:/Users/.../contactos.json"
    public JLabel lbl_estadoJson;

    public JTable tablaContactos;
    public DefaultTableModel modeloTabla;
    public JProgressBar barraProgreso;
    public JLabel lbl_totalContactos;
    public JLabel lbl_cantFavoritos;

    // NUEVO BLOQUE ESTÁTICO : Aplicación de FlatLaf

    // Se ejecuta UNA SOLA VEZ cuando la clase se carga en memoria.
    // FlatLaf.setup() instala un LookAndFeel moderno en toda la JVM,
    // por eso debe llamarse ANTES de crear cualquier componente Swing.
    //
    // FlatLightLaf - tema claro con bordes redondeados y colores modernos.
    // Si se quisiera tema oscuro, cambiar a: FlatDarkLaf.setup()

    static {
        try {
            // NUEVO: Instala FlatLightLaf como Look and Feel de toda la aplicación.
            // Esto reemplaza el Look and Feel por defecto (Metal) de Java Swing.
            FlatLightLaf.setup(); // NUEVO: activación del tema moderno FlatLaf
        } catch (Exception e) {
            // Si FlatLaf falla (ej: classpath incorrecto), Swing usa el L&F por defecto.
            System.err.println("FlatLaf no pudo cargarse, usando L&F por defecto: " + e.getMessage());
        }
    }

    public ventana(Locale localizacion) {
        ResourceBundle rb = ResourceBundle.getBundle("recursos_idiomas.mensajes", localizacion);

        setTitle(rb.getString("titulo"));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        setBounds(100, 100, 1040, 820);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // CONFIGURACIÓN DE PESTAÑAS
        pestañas = new JTabbedPane(SwingConstants.TOP);
        pestañas.setBounds(10, 10, 1005, 770);
        contentPane.add(pestañas);

        //  PANEL DE GESTIÓN
        panelGestion = new JPanel();
        panelGestion.setLayout(null);
        pestañas.addTab(rb.getString("tab.gestion"), panelGestion);

        // Etiquetas
        JLabel lbl_etiqueta1 = new JLabel(rb.getString("label.nombres"));
        lbl_etiqueta1.setBounds(25, 41, 150, 13);
        lbl_etiqueta1.setFont(new Font("Tahoma", Font.BOLD, 15));
        panelGestion.add(lbl_etiqueta1);

        JLabel lbl_etiqueta2 = new JLabel(rb.getString("label.telefono"));
        lbl_etiqueta2.setBounds(25, 80, 150, 13);
        lbl_etiqueta2.setFont(new Font("Tahoma", Font.BOLD, 15));
        panelGestion.add(lbl_etiqueta2);

        JLabel lbl_etiqueta3 = new JLabel("EMAIL:");
        lbl_etiqueta3.setBounds(25, 122, 150, 13);
        lbl_etiqueta3.setFont(new Font("Tahoma", Font.BOLD, 15));
        panelGestion.add(lbl_etiqueta3);

        // Campos de texto
        txt_nombres = new JTextField();
        txt_nombres.setBounds(124, 28, 427, 31);
        txt_nombres.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelGestion.add(txt_nombres);

        txt_telefono = new JTextField();
        txt_telefono.setBounds(124, 69, 427, 31);
        txt_telefono.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelGestion.add(txt_telefono);

        txt_email = new JTextField();
        txt_email.setBounds(124, 110, 427, 31);
        txt_email.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelGestion.add(txt_email);

        // Favorito y categoría
        chb_favorito = new JCheckBox("CONTACTO FAVORITO");
        chb_favorito.setBounds(24, 170, 193, 21);
        chb_favorito.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelGestion.add(chb_favorito);

        cmb_categoria = new JComboBox<>();
        cmb_categoria.setBounds(300, 167, 251, 31);
        panelGestion.add(cmb_categoria);

        String[] categorias = {"Elija una Categoria", "Familia", "Amigos", "Trabajo"};
        for (String cat : categorias) {
            cmb_categoria.addItem(cat);
        }

        // Botones CRUD
        btn_add = new JButton(rb.getString("btn.agregar"));
        btn_add.setFont(new Font("Tahoma", Font.PLAIN, 15));
        btn_add.setBounds(601, 28, 125, 55);
        panelGestion.add(btn_add);

        btn_modificar = new JButton("MODIFICAR");
        btn_modificar.setFont(new Font("Tahoma", Font.PLAIN, 15));
        btn_modificar.setBounds(736, 28, 125, 55);
        panelGestion.add(btn_modificar);

        btn_eliminar = new JButton("ELIMINAR");
        btn_eliminar.setFont(new Font("Tahoma", Font.PLAIN, 15));
        btn_eliminar.setBounds(871, 28, 125, 55);
        panelGestion.add(btn_eliminar);

        // Botón exportar TXT
        btn_exportar = new JButton(rb.getString("btn.exportar"));
        btn_exportar.setFont(new Font("Tahoma", Font.PLAIN, 15));
        btn_exportar.setBounds(871, 160, 125, 35);
        panelGestion.add(btn_exportar);

        // NUEVO BLOQUE JSON
        // Se añaden dos botones y una etiqueta exclusivos para las operaciones JSON.
        // Permiten al usuario importar contactos desde un JSON externo
        // y exportar la lista actual al formato JSON.

        // NUEVO : Botón IMPORTAR JSON
        // Al pulsarlo abre un JFileChooser para elegir el .json a cargar.
        btn_importarJson = new JButton("IMPORTAR JSON"); // NUEVO
        btn_importarJson.setFont(new Font("Tahoma", Font.PLAIN, 13)); // NUEVO
        btn_importarJson.setBounds(601, 100, 170, 35); // NUEVO
        panelGestion.add(btn_importarJson); // NUEVO

        // NUEVO : Botón EXPORTAR JSON
        // Guarda la lista actual en un archivo JSON con Gson (formato legible).
        btn_exportarJson = new JButton("EXPORTAR JSON"); // NUEVO
        btn_exportarJson.setFont(new Font("Tahoma", Font.PLAIN, 13)); // NUEVO
        btn_exportarJson.setBounds(601, 143, 170, 35); // NUEVO
        panelGestion.add(btn_exportarJson); // NUEVO

        // NUEVO : Etiqueta de estado para informar al usuario
        // sobre el resultado de la última operación JSON (éxito/error/ruta).
        lbl_estadoJson = new JLabel("Estado JSON: sin operaciones recientes"); // NUEVO
        lbl_estadoJson.setFont(new Font("Tahoma", Font.ITALIC, 11)); // NUEVO
        lbl_estadoJson.setForeground(new Color(70, 130, 180)); // NUEVO: color azul informativo
        lbl_estadoJson.setBounds(25, 615, 971, 20); // NUEVO
        panelGestion.add(lbl_estadoJson); // NUEVO


        // CONFIGURACIÓN DE LA JTABLE
        String[] columnas = {"Nombre", "Teléfono", "Email", "Categoría", "Favorito"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaContactos = new JTable(modeloTabla);
        JScrollPane scrLista = new JScrollPane(tablaContactos);
        scrLista.setBounds(25, 220, 971, 370);
        panelGestion.add(scrLista);

        // CONFIGURACIÓN DE LA JPROGRESSBAR
        barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setBounds(25, 597, 971, 15);
        barraProgreso.setStringPainted(true);
        panelGestion.add(barraProgreso);

        // PANEL DE ESTADÍSTICAS
        panelEstadisticas = new JPanel();
        panelEstadisticas.setLayout(null);
        pestañas.addTab(rb.getString("tab.estadisticas"), panelEstadisticas);

        lbl_totalContactos = new JLabel(rb.getString("label.total") + " 0");
        lbl_totalContactos.setFont(new Font("Tahoma", Font.BOLD, 18));
        lbl_totalContactos.setBounds(50, 50, 400, 30);
        panelEstadisticas.add(lbl_totalContactos);

        lbl_cantFavoritos = new JLabel("Contactos Favoritos: 0");
        lbl_cantFavoritos.setFont(new Font("Tahoma", Font.BOLD, 18));
        lbl_cantFavoritos.setBounds(50, 100, 400, 30);
        panelEstadisticas.add(lbl_cantFavoritos);

        // Instanciar controlador
        new logica_ventana(this);
    }
}
