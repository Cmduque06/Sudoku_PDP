package server;

import common.SudokuService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class SudokuServer {
    public static final String SERVICE_NAME = "SudokuService";

    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.createRegistry(1099);
            SudokuService service = new SudokuServiceImpl();
            registry.rebind(SERVICE_NAME, service);
            System.out.println("Servidor activo en puerto 1099. Servicio: " + SERVICE_NAME);
        } catch (Exception e) {
            System.err.println("No se pudo iniciar el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
