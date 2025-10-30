package model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class Servidor extends ServerSocket {
//    Formato
//    AAA-####-T
    
    private Map<Character, String> sedes;
    private Map<Character, String> areas;
    private Map<Character, String> idiomas;
    private Map<Character, String> tiposMaterial;
    
    public Servidor(int puerto) throws IOException {
        super(puerto);
        cargarHashMaps();
    }
    
    // Método para cargar los 4 HashMap con la información
    private void cargarHashMaps() {
        // HashMap de Sedes
        sedes = new HashMap<>();
        sedes.put('C', "Cuenca");
        sedes.put('Q', "Quito");
        sedes.put('G', "Guayaquil");
        sedes.put('A', "Ambato");
        sedes.put('M', "Manta");
        sedes.put('L', "Loja");
        sedes.put('R', "Riobamba");
        sedes.put('I', "Ibarra");
        
        // HashMap de Áreas
        areas = new HashMap<>();
        areas.put('I', "Ingeniería");
        areas.put('S', "Salud");
        areas.put('E', "Economía");
        areas.put('D', "Derecho");
        areas.put('A', "Artes");
        areas.put('T', "Tecnología");
        areas.put('C', "Ciencias");
        
        // HashMap de Idiomas
        idiomas = new HashMap<>();
        idiomas.put('E', "Español");
        idiomas.put('I', "Inglés");
        idiomas.put('P', "Portugués");
        idiomas.put('F', "Francés");
        idiomas.put('Q', "Quechua/Kichwa");
        
        // HashMap de Tipos de Material
        tiposMaterial = new HashMap<>();
        tiposMaterial.put('L', "Libro");
        tiposMaterial.put('R', "Revista");
        tiposMaterial.put('T', "Tesis");
        tiposMaterial.put('M', "Manual");
        tiposMaterial.put('P', "Paper o Artículo");
    }
    
    public void iniciarServidor() {
        System.out.println("=== Servidor de Biblioteca iniciado ===");
        System.out.println("Puerto (año de nacimiento): " + this.getLocalPort());
        System.out.println("Esperando conexiones de clientes...\n");
        
        while (true) {
            try (Socket clienteConectado = this.accept()) {
                System.out.println("Cliente conectado: " + clienteConectado.getInetAddress());
                
                DataInputStream entrada = new DataInputStream(clienteConectado.getInputStream());
                DataOutputStream salidaCliente = new DataOutputStream(clienteConectado.getOutputStream());
                
                String codigo = entrada.readUTF();
                System.out.println("Código recibido: " + codigo);
                
                // si el cliente quiere salir
                if (codigo.equalsIgnoreCase("EXIT")) {
                    System.out.println("Cliente solicitó cerrar conexión.\n");
                    salidaCliente.writeUTF("Conexión cerrada.");
                    continue;
                }
                
                // Procesar el código
                String respuesta = procesarCodigo(codigo);
                salidaCliente.writeUTF(respuesta);
                System.out.println("Respuesta enviada.\n");
                
            } catch (IOException e) {
                System.out.println("Error al atender cliente: " + e.getMessage());
            }
        }
    }
    
    private String procesarCodigo(String codigo) {
        // Validar formato
        if (!codigo.matches("^[A-Z]{3}-\\d{4}-[A-Z]$")) {
            return "❌ Código inválido. Formato esperado: AAA-####-T";
        }
        
        // Dividir el código en sus partes
        String[] partes = codigo.split("-");
        String aaa = partes[0];  // 3 letras
        String correlativo = partes[1];  // 4 dígitos
        String tipoLetra = partes[2];  // 1 letra
        
        // Validar que  no sea 0000
        if (correlativo.equals("0000")) {
            return "❌ Correlativo no permitido.";
        }
        
        // Extraer cada letra
        char letraSede = aaa.charAt(0);
        char letraArea = aaa.charAt(1);
        char letraIdioma = aaa.charAt(2);
        char letraTipo = tipoLetra.charAt(0);
        
        // Buscar en los HashMaps
        String sede = sedes.getOrDefault(letraSede, "Desconocida");
        String area = areas.getOrDefault(letraArea, "Desconocida");
        String idioma = idiomas.getOrDefault(letraIdioma, "Desconocido");
        String tipo = tiposMaterial.getOrDefault(letraTipo, "Desconocido");
        
        
        StringBuilder respuesta = new StringBuilder();
        respuesta.append("\n*** Información del Recurso ***\n");
        respuesta.append("• Código: válido\n");
        respuesta.append("• Sede: ").append(sede).append("\n");
        respuesta.append("• Área: ").append(area).append("\n");
        respuesta.append("• Idioma: ").append(idioma).append("\n");
        respuesta.append("• Tipo de material: ").append(tipo).append("\n");
        respuesta.append("• Correlativo: ").append(correlativo).append("\n");
        
        return respuesta.toString();
    }
    
    public static void main(String[] args) {
        try {
            //  nacimiento como puerto
            int puerto = 2002; 
            Servidor servidor = new Servidor(puerto);
            servidor.iniciarServidor();
        } catch (IOException e) {
            System.out.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
}