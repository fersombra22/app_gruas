package main;

import patrones.SistemaGruasFacade;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Sistema de Gestión de Grúas con Patrones ===");

        SistemaGruasFacade fachada = SistemaGruasFacade.getInstancia();

        try {
            // ✅ CORREGIDO: Usar nuevos métodos del Facade
            fachada.iniciarSistema();

            System.out.println("\n--- ESTADO INICIAL DE LA FLOTA ---");
            fachada.mostrarReporte();
            fachada.mostrarGruasDisponibles();

            // 1. Pruebas de funcionalidad CORRECTA
            System.out.println("\n--- PRUEBAS DE FUNCIONALIDAD ---");

            System.out.println("\n>>> Reservando grúas DISPONIBLES:");
            fachada.solicitarGruaEspecifica(2, 60, "Cliente A");
            fachada.solicitarGruaEspecifica(3, 45, "Cliente B");
            fachada.mostrarReporte();

            System.out.println("\n>>> Intentando reservar grúa OCUPADA:");
            fachada.solicitarGruaEspecifica(2, 30, "Cliente C");
            fachada.mostrarReporte();

            System.out.println("\n>>> Intentando reservar grúa INEXISTENTE:");
            fachada.solicitarGruaEspecifica(99, 30, "Cliente D");

            System.out.println("\n>>> Liberando grúas:");
            fachada.liberarGrua(2);
            fachada.liberarGrua(3);
            fachada.mostrarReporte();

            System.out.println("\n>>> Intentando liberar grúa YA DISPONIBLE:");
            fachada.liberarGrua(2);

            System.out.println("\n>>> Reserva automática (primer disponible):");
            fachada.solicitarGrua(30, "Cliente E");
            fachada.mostrarReporte();

            // ✅ CORREGIDO: Avanzar tiempo de simulación
            System.out.println("\n>>> Avanzando tiempo de simulación:");
            fachada.avanzarTiempo();
            fachada.mostrarReporte();

            // 2. Guardar estado final
            fachada.cerrarSistema();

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
            System.out.println("   ├── Manejo de grúas inexistentes");
            System.out.println("   └── Reserva automática del primer disponible");
            System.out.println("=".repeat(70));

        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}