package ui;

import bl.logic.Aplicacion;
import bl.exceptions.PersistenciaException;
import tl.Controller;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Aplicacion aplicacion = new Aplicacion(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        Controller controlador = new Controller(aplicacion);
        try {
            controlador.cargarCuentas();
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return;
        }
        try {
            controlador.cargarCatalogo();
        } catch (PersistenciaException e) {
            System.out.println("Catalogo pendiente de integrar. Las cuentas estan disponibles");
        }
        new Menu(controlador).ejecutar();
    }
}
