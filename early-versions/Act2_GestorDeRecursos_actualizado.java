/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package act.pkg2_gestorderecursos_actualizado;

import java.util.Scanner;

/**
 * 
 * @author carlo
 */
public class Act2_GestorDeRecursos_actualizado {

    // Variables para el "inventario"
    static final int CAPACIDADMAXIMA = 50;
    static final String[] ids = new String[CAPACIDADMAXIMA];
    static final String[] nombres = new String[CAPACIDADMAXIMA];
    static final int[] cantidades = new int[CAPACIDADMAXIMA];
    static int totalRegistros = 0; 

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean salir = false;

        System.out.println("Bienvenido a Laboratorio Halcon, ¿En busca de algun recurso?");

        // Estructura repetitiva (Menú)
        while (!salir) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Registrar recurso");
            System.out.println("2. Inventario");
            System.out.println("3. Salir");
            System.out.print("Seleccione una opcion (1-3): ");
            
            String opcion = scanner.nextLine();

            if (opcion.equals("1")) {
                // Llama a la función de registro
                registrarRecurso(scanner); 
            } else if (opcion.equals("2")) {
                // Llama a la función de inventario
                mostrarInventario();
            } else if (opcion.equals("3")) {
                System.out.println("FINALIZANDO... ¡Hasta luego! :) ");
                salir = true; 
            } else {
                System.out.println(" Opcion invalida.");
            }
        }
        scanner.close();
    }

    
    // REGISTRO DE RECURSOS
    public static void registrarRecurso(Scanner scanner) {
        System.out.println("\n--- REGISTRO DE UN RECURSO NUEVO ---");
        
        if (totalRegistros >= CAPACIDADMAXIMA) {
            System.out.println(" El inventario esta lleno, expanda la capacidad.");
            return; 
        }

        System.out.print("Ingrese el ID del recurso (ej. Recurso_01): ");
        String id = scanner.nextLine().trim();
        
        System.out.print("Ingrese el nombre del recurso: ");
        String nombre = scanner.nextLine().trim();
        
        System.out.print("Ingrese la cantidad disponible: ");
        String cantidadStr = scanner.nextLine().trim();

        boolean hayError = false;

        // Validación 1: Campos vacíos
        if (id.isEmpty() || nombre.isEmpty()) {
            System.out.println(" Error: El ID, el nombre y la cantidad no pueden estar vacios.");
            hayError = true;
        }

        // Validación 2: Cantidad > 0
        int cantidad = 0;
        try {
            cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) {
                System.out.println(" Error: La cantidad debe ser mayor a cero.");
                hayError = true;
            }
        } catch (NumberFormatException e) {
            System.out.println(" Error: Verifique que la cantidad sea un numero valido mayor a 0 (no letras).");
            hayError = true;
        }

        // Si no existe ningún error procede a guardar el recurso
        if (!hayError) {
            ids[totalRegistros] = id;
            nombres[totalRegistros] = nombre;
            cantidades[totalRegistros] = cantidad;
            totalRegistros++; 
            System.out.println("El Recurso '" + nombre + "' se ha registrado exitosamente.");
        }
    }

    
    // INVENTARIO
    public static void mostrarInventario() {
        System.out.println("\n--- INVENTARIO ---");
        
        if (totalRegistros == 0) {
            System.out.println("El inventario se encuentra vacio.");
        } else {
            for (int i = 0; i < totalRegistros; i++) {
                System.out.println("ID: " + ids[i] + " / Nombre: " + nombres[i] + " / Cantidad: " + cantidades[i]);
            }
            System.out.println("\n RESUMEN DE INVENTARIO. Total de recursos: " + totalRegistros);
        }
    }
}