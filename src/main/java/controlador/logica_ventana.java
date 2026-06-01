package controlador;


// CAMBIOS RESPECTO A LA VERSIÓN ANTERIOR (Manejo_Eventos_MN):

// LÍNEA 32  NUEVO: Import de JFileChooser para que el usuario pueda elegir visualmente el archivo JSON.
// LÍNEA 66  NUEVO: Listener registrado para btn_importarJson.
// LÍNEA 70  NUEVO: Listener registrado para btn_exportarJson.
// LÍNEA 210 NUEVO: Método manejarImportarJson() — abre diálogo
//               de selección de archivo y llama a personaDAO para
//               deserializar JSON con Gson.
// LÍNEA 225 NUEVO: Método manejarExportarJson() — serializa la
//               lista de contactos a JSON usando Gson en hilo secundario.
// LÍNEA 346 En actionPerformed(): ramas para los dos nuevos botones.

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.BufferedWriter;
import java.io.File;              // NUEVO : necesario para JFileChooser y rutas de archivo.
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFileChooser;  // NUEVO : permite al usuario elegir archivos visualmente.
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter; // NUEVO (Línea 42): filtra solo archivos .json en el diálogo.

import modelo.persona;
import modelo.personaDAO;
import vista.ventana;

public class logica_ventana implements ActionListener, ListSelectionListener,
        ItemListener, MouseListener, KeyListener {

    private ventana delegado;
    private String nombres, email, telefono, categoria = "";
    private persona persona;
    private List<persona> contactos;
    private boolean favorito = false;
    private SwingWorker<Void, Void> trabajadorBusqueda;

    public logica_ventana(ventana delegado) {
        this.delegado = delegado;
        cargarContactosRegistrados();

        // Listeners existentes (sin cambios)
        this.delegado.btn_add.addActionListener(this);
        this.delegado.btn_eliminar.addActionListener(this);
        this.delegado.btn_modificar.addActionListener(this);
        this.delegado.btn_exportar.addActionListener(this);

        // NUEVO : Registra el listener para importar desde JSON.
        // Cuando el usuario haga clic, se abre un JFileChooser.
        this.delegado.btn_importarJson.addActionListener(this); // NUEVO

        // NUEVO : Registra el listener para exportar a JSON.
        // Cuando el usuario haga clic, se genera el archivo .json en background.
        this.delegado.btn_exportarJson.addActionListener(this); // NUEVO

        this.delegado.cmb_categoria.addItemListener(this);
        this.delegado.chb_favorito.addItemListener(this);
        this.delegado.tablaContactos.addMouseListener(this);
        this.delegado.txt_nombres.addKeyListener(this);
    }

    // Inicialización de campos
    private void incializacionCampos() {
        nombres  = delegado.txt_nombres.getText();
        email    = delegado.txt_email.getText();
        telefono = delegado.txt_telefono.getText();
    }

    // Carga desde CSV
    private void cargarContactosRegistrados() {
        try {
            contactos = new personaDAO(new persona()).leerArchivo();
            if (delegado.modeloTabla != null) {
                delegado.modeloTabla.setRowCount(0);
            }
            if (contactos != null) {
                for (persona contacto : contactos) {
                    if (contacto.getNombre() != null &&
                            !contacto.getNombre().equalsIgnoreCase("NOMBRE") &&
                            !contacto.getNombre().trim().isEmpty()) {
                        Object[] fila = {
                            contacto.getNombre(),
                            contacto.getTelefono(),
                            contacto.getEmail(),
                            contacto.getCategoria(),
                            contacto.isFavorito() ? "Sí" : "No"
                        };
                        delegado.modeloTabla.addRow(fila);
                    }
                }
            }
            actualizarEstadisticas();
        } catch (IOException mi) {
            System.out.println("Error en la carga: " + mi.getMessage());
        }
    }

    // Estadísticas
    private void actualizarEstadisticas() {
        if (contactos != null) {
            int total = contactos.size();
            int favoritos = 0;
            for (persona p : contactos) {
                if (p.isFavorito()) {
					favoritos++;
				}
            }
            delegado.lbl_totalContactos.setText("Total de Contactos: " + total);
            delegado.lbl_cantFavoritos.setText("Contactos Favoritos: " + favoritos);
        }
    }

    // Exportar TXT
    private synchronized void exportarReporte() {
        new Thread(() -> {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("Reporte_Contactos_Michael.txt"))) {
                writer.write("----- REPORTE DE GESTIÓN DE CONTACTOS -----\n");
                writer.write("Usuario: Michael Nivelo \n\n");
                for (persona p : contactos) {
                    writer.write("Nombre: " + p.getNombre() +
                            " | Tel: " + p.getTelefono() +
                            " | Cat: " + p.getCategoria() + "\n");
                }
                dispararBarra();
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(delegado,
                            "Documento exportado como 'Reporte_Contactos_Michael.txt'");
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(delegado, "Error al exportar el documento.");
                });
            }
        }).start();
    }

    // Barra de progreso
    private void dispararBarra() {
        new Thread(() -> {
            for (int i = 0; i <= 100; i += 10) {
                try {
                    Thread.sleep(30);
                    final int val = i;
                    SwingUtilities.invokeLater(() -> delegado.barraProgreso.setValue(val));
                } catch (Exception ignored) {}
            }
            SwingUtilities.invokeLater(() -> delegado.barraProgreso.setValue(0));
        }).start();
    }

    // Limpiar campos
    private void limpiarCampos() {
        delegado.txt_nombres.setText("");
        delegado.txt_telefono.setText("");
        delegado.txt_email.setText("");
        categoria = "";
        favorito  = false;
        delegado.chb_favorito.setSelected(false);
        delegado.cmb_categoria.setSelectedIndex(0);
        cargarContactosRegistrados();
        delegado.tablaContactos.setModel(delegado.modeloTabla);
        delegado.tablaContactos.revalidate();
        delegado.tablaContactos.repaint();
    }

    // DESCRIPCIÓN: Abre un JFileChooser filtrado a archivos .json.
    //   Si el usuario elige un archivo, llama a personaDAO.importarDesdeJSON()
    //   (que usa Gson internamente) y recarga la tabla con los datos nuevos.
    //
    //   El proceso se ejecuta en un Thread secundario para no bloquear
    //   la interfaz gráfica (misma estrategia que el resto de operaciones IO).
    private void manejarImportarJson() { // NUEVO
        // NUEVO: JFileChooser — permite al usuario navegar y seleccionar el archivo JSON
        JFileChooser selector = new JFileChooser(); // NUEVO
        // NUEVO: Filtro de extensión para que solo se muestren archivos .json
        selector.setFileFilter(new FileNameExtensionFilter("Archivos JSON (*.json)", "json")); // NUEVO
        selector.setDialogTitle("Seleccionar archivo JSON para importar"); // NUEVO

        int resultado = selector.showOpenDialog(delegado); // NUEVO: abre el diálogo modal

        if (resultado == JFileChooser.APPROVE_OPTION) { // NUEVO: si el usuario eligió un archivo
            File archivoJson = selector.getSelectedFile(); // NUEVO: obtiene el File elegido

            // NUEVO: Operación en hilo secundario para no congelar la UI durante la lectura IO
            new Thread(() -> { // NUEVO
                try {
                    personaDAO dao = new personaDAO(new persona()); // NUEVO
                    // NUEVO: importarDesdeJSON usa Gson para deserializar el JSON
                    List<persona> importados = dao.importarDesdeJSON(archivoJson.getAbsolutePath()); // NUEVO

                    SwingUtilities.invokeLater(() -> { // NUEVO: regresa al EDT para actualizar UI
                        limpiarCampos(); // NUEVO: recarga la tabla con los nuevos contactos
                        // NUEVO: actualiza la etiqueta de estado con resultado
                        delegado.lbl_estadoJson.setText( // NUEVO
                                "JSON importado: " + importados.size() + " contactos cargados desde " +
                                archivoJson.getName()); // NUEVO
                        JOptionPane.showMessageDialog(delegado, // NUEVO
                                importados.size() + " contactos importados correctamente desde JSON.", // NUEVO
                                "Importación Exitosa", JOptionPane.INFORMATION_MESSAGE); // NUEVO
                    });
                } catch (IOException ex) { // NUEVO
                    SwingUtilities.invokeLater(() -> { // NUEVO
                        delegado.lbl_estadoJson.setText("Error al importar JSON: " + ex.getMessage()); // NUEVO
                        JOptionPane.showMessageDialog(delegado, "Error al importar el JSON: " + ex.getMessage()); // NUEVO
                    });
                }
            }).start(); // NUEVO: inicia el hilo
        }
    } // FIN
    //NUEVO manejarImportarJson

    // NUEVO MÉTODO: manejarExportarJson()
    // DESCRIPCIÓN: Serializa la lista actual de contactos a un archivo
    //   JSON usando Gson (con formato indentado legible).
    //   El archivo se guarda en la carpeta home del usuario.
    //   La operación corre en hilo secundario con synchronized en el DAO.
    private void manejarExportarJson() { // NUEVO
        if (contactos == null || contactos.isEmpty()) { // NUEVO
            JOptionPane.showMessageDialog(delegado, // NUEVO
                    "No hay contactos para exportar.", "Aviso", JOptionPane.WARNING_MESSAGE); // NUEVO
            return; // NUEVO
        }

        // NUEVO: Hilo secundario para no bloquear la UI durante la escritura IO
        new Thread(() -> { // NUEVO
            try {
                // NUEVO: Define la ruta de destino del JSON en la carpeta home del usuario
                String rutaHome = System.getProperty("user.home"); // NUEVO
                String rutaJson = rutaHome + "/gestionContactos/contactos_exportados.json"; // NUEVO

                personaDAO dao = new personaDAO(new persona()); // NUEVO
                // NUEVO: exportarJSON llama a Gson.toJson() internamente
                dao.exportarJSON(contactos, rutaJson); // NUEVO

                dispararBarra();

                SwingUtilities.invokeLater(() -> { // NUEVO: actualiza UI desde EDT
                    // NUEVO: Muestra la ruta exacta donde se guardó el JSON
                    delegado.lbl_estadoJson.setText("JSON exportado en: " + rutaJson); // NUEVO
                    JOptionPane.showMessageDialog(delegado, // NUEVO
                            "Contactos exportados correctamente.\nArchivo: " + rutaJson, // NUEVO
                            "Exportación JSON Exitosa", JOptionPane.INFORMATION_MESSAGE); // NUEVO
                });
            } catch (IOException ex) { // NUEVO
                SwingUtilities.invokeLater(() -> { // NUEVO
                    delegado.lbl_estadoJson.setText("Error exportando JSON: " + ex.getMessage()); // NUEVO
                    JOptionPane.showMessageDialog(delegado, "Error al exportar JSON: " + ex.getMessage()); // NUEVO
                });
            }
        }).start(); // NUEVO: inicia el hilo
    } // FIN NUEVO manejarExportarJson

    @Override
    public void actionPerformed(ActionEvent e) {
        incializacionCampos();

        if (e.getSource() == delegado.btn_add) {
            if ((!nombres.equals("")) && (!telefono.equals("")) && (!email.equals(""))) {
                if ((!categoria.equals("Elija una Categoria")) && (!categoria.equals(""))) {
                    new Thread(() -> {
                        persona personaAux = new persona(nombres, telefono, email, categoria, favorito);
                        personaDAO dao = new personaDAO(personaAux);
                        if (dao.existeContacto(nombres, telefono)) {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(delegado,
                                        "¡Error! Ya existe un contacto con el mismo nombre o teléfono.",
                                        "Contacto Duplicado", JOptionPane.WARNING_MESSAGE);
                            });
                        } else {
                            dao.escribirArchivo();
                            dispararBarra();
                            SwingUtilities.invokeLater(() -> {
                                limpiarCampos();
                                JOptionPane.showMessageDialog(delegado, "Contacto Registrado!!!");
                            });
                        }
                    }).start();
                } else {
                    JOptionPane.showMessageDialog(delegado, "Elija una Categoria!!!");
                }
            } else {
                JOptionPane.showMessageDialog(delegado, "Todos los campos deben ser llenados!!!");
            }

        } else if (e.getSource() == delegado.btn_eliminar) {
            int fila = delegado.tablaContactos.getSelectedRow();
            if (fila != -1) {
                int confirm = JOptionPane.showConfirmDialog(delegado,
                        "¿Eliminar a " + contactos.get(fila).getNombre() + "?",
                        "Confirmar", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        contactos.remove(fila);
                        new personaDAO(new persona()).actualizarContactos(contactos);
                        dispararBarra();
                        limpiarCampos();
                        JOptionPane.showMessageDialog(delegado, "Contacto eliminado");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(delegado, "Error al actualizar el archivo.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(delegado, "Selecciona una fila en la tabla");
            }

        } else if (e.getSource() == delegado.btn_modificar) {
            int fila = delegado.tablaContactos.getSelectedRow();
            if (fila != -1) {
                incializacionCampos();
                persona pModificada = contactos.get(fila);
                pModificada.setNombre(nombres);
                pModificada.setTelefono(telefono);
                pModificada.setEmail(email);
                pModificada.setCategoria(categoria);
                pModificada.setFavorito(favorito);
                try {
                    new personaDAO(new persona()).actualizarContactos(contactos);
                    dispararBarra();
                    limpiarCampos();
                    JOptionPane.showMessageDialog(delegado, "Contacto modificado con éxito");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(delegado, "Error al modificar el registro.");
                }
            } else {
                JOptionPane.showMessageDialog(delegado, "Selecciona un contacto de la tabla para modificar");
            }

        } else if (e.getSource() == delegado.btn_exportar) {
            exportarReporte();

        // NUEVO : Rama para el botón IMPORTAR JSON.
        // Delega al nuevo método manejarImportarJson() que usa JFileChooser + Gson.
        } else if (e.getSource() == delegado.btn_importarJson) { // NUEVO
            manejarImportarJson(); // NUEVO

        // NUEVO : Rama para el botón EXPORTAR JSON.
        // Delega al nuevo método manejarExportarJson() que usa Gson para serializar.
        } else if (e.getSource() == delegado.btn_exportarJson) { // NUEVO
            manejarExportarJson(); // NUEVO
        }
    }

    //  Métodos de eventos
    @Override
	public void valueChanged(ListSelectionEvent e) {}

    private void cargarContacto(int index) {
        delegado.txt_nombres.setText(contactos.get(index).getNombre());
        delegado.txt_telefono.setText(contactos.get(index).getTelefono());
        delegado.txt_email.setText(contactos.get(index).getEmail());
        delegado.chb_favorito.setSelected(contactos.get(index).isFavorito());
        delegado.cmb_categoria.setSelectedItem(contactos.get(index).getCategoria());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        int fila = delegado.tablaContactos.getSelectedRow();
        if (fila != -1) {
			cargarContacto(fila);
		}
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            delegado.btn_add.doClick();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == delegado.txt_nombres) {
            String textoBusqueda = delegado.txt_nombres.getText().trim();
            if (textoBusqueda.isEmpty()) {
                cargarContactosRegistrados();
                return;
            }
            if (trabajadorBusqueda != null && !trabajadorBusqueda.isDone()) {
                trabajadorBusqueda.cancel(true);
            }
            trabajadorBusqueda = new SwingWorker<>() {
                private List<persona> filtrados = new ArrayList<>();
                @Override
                protected Void doInBackground() throws Exception {
                    List<persona> todas = new personaDAO(new persona()).leerArchivo();
                    for (persona p : todas) {
                        if (p.getNombre() != null &&
                                p.getNombre().toLowerCase().contains(textoBusqueda.toLowerCase())) {
                            filtrados.add(p);
                        }
                    }
                    return null;
                }
                @Override
                protected void done() {
                    if (!isCancelled() && delegado.modeloTabla != null) {
                        delegado.modeloTabla.setRowCount(0);
                        for (persona p : filtrados) {
                            if (p.getNombre() != null && !p.getNombre().equalsIgnoreCase("NOMBRE")) {
                                Object[] fila = {
                                    p.getNombre(), p.getTelefono(), p.getEmail(),
                                    p.getCategoria(), p.isFavorito() ? "Sí" : "No"
                                };
                                delegado.modeloTabla.addRow(fila);
                            }
                        }
                    }
                }
            };
            trabajadorBusqueda.execute();
        }
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getSource() == delegado.cmb_categoria) {
            categoria = delegado.cmb_categoria.getSelectedItem().toString();
        } else if (e.getSource() == delegado.chb_favorito) {
            favorito = delegado.chb_favorito.isSelected();
        }
    }

    @Override public void keyTyped(KeyEvent e)       {}
    @Override public void mousePressed(MouseEvent e)  {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e)  {}
    @Override public void mouseExited(MouseEvent e)   {}
}
