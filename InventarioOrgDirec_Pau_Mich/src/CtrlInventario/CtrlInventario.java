
package CtrlInventario;

import Vista.UIPrincipal;
import java.io.IOException;
import javax.swing.JOptionPane;

import modelo.ArchivoInventario;
import modelo.Producto;

public class CtrlInventario {

    

    ArchivoInventario objArch;
    UIPrincipal objVista;
    int[] posiciones = new int[100];

    public CtrlInventario(UIPrincipal objVista) throws IOException {
        this.objArch = new ArchivoInventario("inventario.dat");
        this.objVista = objVista;
       this.listar();
    }

    public void listar() {
        try {
            objVista.modelo.setRowCount(0);//este metodo borra lo que habia en la tabla
            int total = objArch.totalRegistros(); // se cuentan los productos y se leen uno por uno
            int filaTabla = 0;

            for (int i = 0; i < total; i++) {
                Producto p = objArch.leer(i);

                if (p != null && p.estado) {// si existe y esta activo se agrega en la tabla
                    posiciones[filaTabla] = i;// almacena la posición real del producto en el archivo  
                    objVista.modelo.addRow(new Object[]{p.id, p.nombre, p.descripcion, p.existencia, p.estado});
                    filaTabla++;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void eliminar() {

        try {
       
            int fila = objVista.tblProductos.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(objVista, "Seleccione un registro");
                return;
            }

            int posReal = posiciones[fila];// se utilia el posReal en lugar de fila para eliminar exactamente el  registro que se desea
            Producto p = objArch.leer(posReal);
            p.estado = false; // se elimina un producto, pero no se borra del archivo
            objArch.guardar(p, posReal);
            listar();
            limpiar();
            JOptionPane.showMessageDialog(objVista, "Registro eliminado");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void guardar() {
        try { //
            int idNuevo = Integer.parseInt(objVista.txtId.getText());
            int total = objArch.totalRegistros();
            for (int i = 0; i < total; i++) {
                Producto existente = objArch.leer(i);
                if (existente != null && existente.estado) {
                    if (existente.id == idNuevo) {
                        JOptionPane.showMessageDialog(objVista, "El producto ya se encuentra registrado");
                        return;
                    }
                }
            }

            int pos = objArch.totalRegistros();

            Producto p = new Producto(
                    idNuevo,
                    objVista.txtNombre.getText(),
                    objVista.txtDescripcion.getText(),
                    Integer.parseInt(objVista.txtExistencia.getText()),
                    true
            );

            objArch.guardar(p, pos);
            listar();
            limpiar();
            JOptionPane.showMessageDialog(objVista, "Producto guardado");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void actualizar() {
        try {
            int fila = objVista.tblProductos.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(objVista, "Ingrese un ID para actualizar");
                return;
            }

            Producto p = new Producto(
                    Integer.parseInt(objVista.txtId.getText()),
                    objVista.txtNombre.getText(),
                    objVista.txtDescripcion.getText(),
                    Integer.parseInt(objVista.txtExistencia.getText()),
                    true
            );

            int posReal = posiciones[fila];// nos permite actualizar de forma correcta el registro del archivo
            objArch.guardar(p, posReal);
            listar();
            limpiar();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void buscar() {
        if (objVista.txtId.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(objVista, "Ingrese un ID para buscar");
                objVista.txtId.requestFocus();
                return;
            }
        
        int idBuscar = Integer.parseInt(objVista.txtId.getText());
        boolean encontrado = false; // 
        try {

            for (int fila = 0; fila < objVista.modelo.getRowCount(); fila++) {
                int posReal = posiciones[fila];
                Producto p = objArch.leer(posReal);
                if (p != null && p.estado) {
                    if (idBuscar == p.id) {
                        objVista.txtNombre.setText(p.nombre);
                        objVista.txtDescripcion.setText(p.descripcion);
                        objVista.txtExistencia.setText(String.valueOf(p.existencia));
                        objVista.tblProductos.setRowSelectionInterval(fila, fila); // marca la fila perteneciente al producto buscado
                        encontrado = true;
                        break;
                    }
                }
            }

            if (!encontrado) {
                limpiar();
                JOptionPane.showMessageDialog(objVista, "No se encuentra el registro");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void limpiar() {

        objVista.txtId.setText("");
        objVista.txtNombre.setText("");
       objVista.txtDescripcion.setText("");
        objVista.txtExistencia.setText("");

        objVista.tblProductos.clearSelection();

        objVista.txtId.requestFocus();
    }

    public void seleccionarFila(){
    int fila = objVista.tblProductos.getSelectedRow();

        if (fila == -1) {
            return;
        }

        try {
            int posReal = posiciones[fila];// permite mostrar el resultado correcto del producto seleccionado
            Producto p = objArch.leer(posReal);
            objVista.txtId.setText(String.valueOf(p.id));
            objVista.txtNombre.setText(p.nombre);
            objVista.txtDescripcion.setText(p.descripcion);
            objVista.txtExistencia.setText(String.valueOf(p.existencia));

        } catch (IOException ex) {
            System.getLogger(UIPrincipal.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
