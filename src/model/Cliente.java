package model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Cliente extends Socket {
    
    private DataOutputStream salida;
    private DataInputStream entradaServidor;
    
    public Cliente(String server, int puerto) throws IOException {
        super(server, puerto);
    }
    
    // iniciar cliente y enviar código
    public void iniciarCliente(String codigo) throws IOException {
        System.out.println("Conectando con el servidor...");
        
        salida = new DataOutputStream(this.getOutputStream());
        salida.writeUTF(codigo); // Envío código bibliográfico
        
        entradaServidor = new DataInputStream(this.getInputStream());
        String respuesta = entradaServidor.readUTF(); // Recibo resultado
        
        System.out.println(respuesta);
    }
    
    // Verifico la estructura
    public static boolean esCodigoValido(String codigo) {
        // Formato (3 letras, guion, 4 dígitos, guion, 1 letra)
        return codigo.matches("^[A-Z]{3}-\\d{4}-[A-Z]$");
    }
    
    public static void main(String[] args) throws IOException {
        int puertoServer = 2002; //mi año nacimiento
        String server = "localhost"; 
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== Cliente de iniciado ===");
        System.out.println("Conectado a: " + server + " con puerto:" + puertoServer);
        System.out.println("\n=== Sistema de Consulta Bibliográfica ===");
        System.out.println("Ingrese el código del recurso o digite 'EXIT' para salir");
        System.out.println("Formato: AAA-####-T\n");
        
        while (true) {
            System.out.print("Ingrese código bibliográfico o digite 'EXIT': ");
            String entradaCodigo = scanner.nextLine().trim().toUpperCase();
            
            if (entradaCodigo.equalsIgnoreCase("EXIT")) {
                System.out.println("\nFinalizando conexión...");
                // Enviar EXIT al servidor
                try {
                    Cliente clienteSalida = new Cliente(server, puertoServer);
                    clienteSalida.iniciarCliente("EXIT");
                    clienteSalida.close();
                } catch (IOException e) {
                    System.out.println("Error al cerrar: " + e.getMessage());
                }
                break;
            }
            
            if (!esCodigoValido(entradaCodigo)) {
                System.out.println("❌ Formato inválido. Use el formato: AAA-####-T (Ej: QTI-0234-L)\n");
                continue;
            }
            
            try {
                Cliente cliente = new Cliente(server, puertoServer);
                cliente.iniciarCliente(entradaCodigo); // Inicio cliente enviándole el código validado
                cliente.close();
                System.out.println(); 
            } catch (IOException e) {
                System.out.println("Error al conectar con el servidor: " + e.getMessage());
            }
        }
        
        scanner.close();
        System.out.println("¡Adiosito!");
    }
}