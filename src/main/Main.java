package main;

import patrones.SistemaGruasFacade;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Sistema de Gestión de Grúas con Patrones ===");

        SistemaGruasFacade fachada = SistemaGruasFacade.getInstancia();

        try {
            fachada.cargarDatosIniciales();

            System.out.println("\n--- ESTADO INICIAL DE LA FLOTA ---");
            fachada.mostrarEstadoCamiones();
            fachada.mostrarEstadisticas();

            // 1. Pruebas de funcionalidad CORRECTA
            System.out.println("\n--- PRUEBAS DE FUNCIONALIDAD ---");

            System.out.println("\n>>> Reservando camiones DISPONIBLES:");
            fachada.procesarSolicitud(2, 60, "Cliente A", "111-111");
            fachada.procesarSolicitud(3, 45, "Cliente B", "222-222");
            fachada.mostrarEstadoCamiones();

            System.out.println("\n>>> Intentando reservar camión OCUPADO:");
            fachada.procesarSolicitud(2, 30, "Cliente C", "333-333");
            fachada.mostrarEstadoCamiones();

            System.out.println("\n>>> Intentando reservar camión INEXISTENTE:");
            fachada.procesarSolicitud(99, 30, "Cliente D", "444-444");

            System.out.println("\n>>> Liberando camiones:");
            fachada.liberarCamion(2);
            fachada.liberarCamion(3);
            fachada.mostrarEstadoCamiones();

            System.out.println("\n>>> Intentando liberar camión YA DISPONIBLE:");
            fachada.liberarCamion(2);

            System.out.println("\n>>> Reserva automática (primer disponible):");
            fachada.procesarSolicitudAutomatica(30, "Cliente E", "555-555");
            fachada.mostrarEstadoCamiones();

            // 2. Guardar estado final
            fachada.guardarDatosFinales();

            // 3. Resumen final
            System.out.println("\n" + "=".repeat(70));
            System.out.println("🎉 ¡FUNCIONO!");
            System.out.println("=".repeat(70));
            System.out.println("✅ PATRONES IMPLEMENTADOS:");
            System.out.println("   ├── Singleton: Una instancia global del sistema");
            System.out.println("   ├── State: Comportamiento según estado (Disponible/Ocupado)");
            System.out.println("   ├── Facade: Interfaz simplificada con validaciones");
            System.out.println("   └── Persistencia: Datos conservados en JSON");
            System.out.println("\n🛡️  VALIDACIONES IMPLEMENTADAS:");
            System.out.println("   ├── Verificación de estado antes de reservar");
            System.out.println("   ├── Verificación de estado antes de liberar");
            System.out.println("   ├── Manejo de camiones inexistentes");
            System.out.println("   └── Reserva automática del primer disponible");
            System.out.println("=".repeat(70));

        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}