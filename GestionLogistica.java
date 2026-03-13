package gestionlogistica;

import java.util.*;

public class GestionLogistica {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Estructuras de datos
        ArrayList<Integer> ids = new ArrayList<>();
        ArrayList<String> clientes = new ArrayList<>();
        ArrayList<String> ciudades = new ArrayList<>();
        ArrayList<Integer> prioridades = new ArrayList<>();
        ArrayList<Double> pesos = new ArrayList<>();

        // Estructuras de control
        LinkedList<Integer> pendientes = new LinkedList<>();
        Stack<Integer> cancelados = new Stack<>();

        int opcion = 0;

        while (opcion != 8) {
            // Menu principal con estrucutura
            System.out.println("\n==================================================");
            System.out.println("          SISTEMA DE GESTION LOGISTICA            ");
            System.out.println("==================================================");
            System.out.println("  [1] Registrar nuevo pedido");
            System.out.println("  [2] Procesar siguiente envio");
            System.out.println("  [3] Cancelar pedido pendiente");
            System.out.println("  [4] Recuperar ultimo cancelado");
            System.out.println("  [5] Mostrar estado del sistema");
            System.out.println("  [6] Simulacion automatica (Max 5)");
            System.out.println("  [7] Historial de cancelaciones");
            System.out.println("  [8] Salir del programa");
            System.out.println("--------------------------------------------------");
            System.out.print(" Seleccione una opcion: ");
            
            try {
                opcion = sc.nextInt();
            } catch (Exception e) {
                System.out.println("\n ERROR: Entrada no valida.");
                sc.nextLine();
                continue;
            }

            System.out.println("\n--------------------------------------------------");

            switch (opcion) {
                case 1: // Registro y validacion
                    System.out.println(" >>> FORMULARIO DE REGISTRO");
                    System.out.print(" ID unico: ");
                    int id = sc.nextInt();
                    
                    boolean repetido = false;
                    for (int i : ids) { if (i == id) repetido = true; }
                    
                    if (repetido) {
                        System.out.println("\n ERROR: El ID ya existe en el sistema.");
                        break;
                    }

                    System.out.print(" Nombre del Cliente: ");
                    sc.nextLine(); 
                    String cliente = sc.nextLine();
                    System.out.print(" Ciudad Destino: ");
                    String ciudad = sc.nextLine();
                    System.out.print(" Prioridad (1-Baja, 2-Media, 3-Urgente): ");
                    int prio = sc.nextInt();
                    System.out.print(" Peso del paquete (kg): ");
                    double peso = sc.nextDouble();

                    if (prio < 1 || prio > 3 || peso <= 0) {
                        System.out.println("\n [!] ERROR: Datos invalidos (Peso > 0 / Prio 1-3).");
                        break;
                    }

                    // Guardado de datos
                    ids.add(id);
                    clientes.add(cliente);
                    ciudades.add(ciudad);
                    prioridades.add(prio);
                    pesos.add(peso);

                    int idxActual = ids.size() - 1;
                    if (prio == 3) pendientes.addFirst(idxActual);
                    else if (prio == 2) pendientes.add(pendientes.size() / 2, idxActual);
                    else pendientes.addLast(idxActual);
                    
                    System.out.println("\n OK: Pedido registrado correctamente.");
                    break;

                case 2:
                    System.out.println(" >>> PROCESANDO PROXIMO ENVIO");
                    if (pendientes.isEmpty()) {
                        System.out.println(" No hay pedidos pendientes por enviar.");
                    } else {
                        int idxP = pendientes.removeFirst();
                        System.out.println(" Detalle del Pedido:");
                        System.out.println("   - ID: " + ids.get(idxP));
                        System.out.println("   - Cliente: " + clientes.get(idxP));
                        System.out.println("   - Destino: " + ciudades.get(idxP));
                        System.out.println("   - Peso: " + pesos.get(idxP) + " kg");
                        System.out.println("\n [PEDIDO ENTREGADO CON EXITO]");
                    }
                    break;

                case 3: // Cancelacion y traspaso a la pila
                    System.out.println(" >>> CANCELACION DE PEDIDOS");
                    System.out.print(" Ingrese ID a cancelar: ");
                    int idC = sc.nextInt();
                    int posP = -1;
                    for (int i = 0; i < pendientes.size(); i++) {
                        if (ids.get(pendientes.get(i)) == idC) {
                            posP = i;
                            break;
                        }
                    }
                    if (posP != -1) { 
                        cancelados.push(pendientes.remove(posP));
                        System.out.println("\n OK: Pedido removido de envios y movido a cancelados.");
                    } else {
                        System.out.println("\n [!] ERROR: No se encontro el ID en lista de pendientes.");
                    }
                    break;

                case 4: // Recuperacion desde el stack
                    System.out.println(" >>> RECUPERAR ULTIMO CANCELADO");
                    if (!cancelados.isEmpty()) {
                        int idxR = cancelados.pop();
                        int p = prioridades.get(idxR);
                        if (p == 3) pendientes.addFirst(idxR);
                        else if (p == 2) pendientes.add(pendientes.size() / 2, idxR);
                        else pendientes.addLast(idxR);
                        System.out.println("\n OK: El pedido " + ids.get(idxR) + " ha regresado a la cola.");
                    } else {
                        System.out.println(" La pila de cancelaciones esta vacia.");
                    }
                    break;

                case 5: // Estadisticas
                    System.out.println(" >>> ESTADO ACTUAL DEL SISTEMA");
                    System.out.println("  - Pedidos totales: " + ids.size());
                    System.out.println("  - En cola de envio: " + pendientes.size());
                    System.out.println("  - En cancelaciones: " + cancelados.size());
                    
                    double maxW = 0;
                    for (double p : pesos) if (p > maxW) maxW = p;
                    System.out.println("  - Record de peso: " + maxW + " kg");

                    String cTop = "N/A";
                    int maxC = 0;
                    for (int i = 0; i < ciudades.size(); i++) {
                        String actual = ciudades.get(i);
                        int count = 0;
                        for (String c : ciudades) if (c.equalsIgnoreCase(actual)) count++;
                        if (count > maxC) { maxC = count; cTop = actual; }
                    }
                    System.out.println("  - Ciudad con mas demanda: " + cTop);
                    break;

                case 6: // Simulacion con logica condicionasl
                    System.out.println(" >>> SIMULACION DE SALIDA MASIVA");
                    int countS = 0;
                    if (pendientes.isEmpty()) System.out.println(" No hay pedidos para procesar.");
                    while (countS < 5 && !pendientes.isEmpty()) {
                        int idxS = pendientes.get(0);
                        if (pesos.get(idxS) > 20) {
                            System.out.println(" [!] ID " + ids.get(idxS) + ": Cancelado (Excede 20kg)");
                            cancelados.push(pendientes.removeFirst());
                        } else {
                            System.out.println(" [v] ID " + ids.get(idxS) + ": Procesado y enviado.");
                            pendientes.removeFirst();
                        }
                        countS++;
                    }
                    break;

                case 7: // Recorrido de la pila
                    System.out.println(" >>> HISTORIAL DE CANCELACIONES (Pila)");
                    if (cancelados.isEmpty()) {
                        System.out.println(" No hay registros.");
                    } else {
                        System.out.println(" [Ultimo cancelado al inicio]");
                        for (int i = cancelados.size() - 1; i >= 0; i--) {
                            int idxS = cancelados.get(i);
                            System.out.println("  - ID: " + ids.get(idxS) + " | Cliente: " + clientes.get(idxS));
                        }
                    }
                    break;
            }
            System.out.println("--------------------------------------------------");
        }
        System.out.println("\n SALIENDO DEL SISTEMA...");
        sc.close();
    }
}