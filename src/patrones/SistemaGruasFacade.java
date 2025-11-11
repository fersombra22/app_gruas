package patrones;

import java.io.IOException;

public class SistemaGruasFacade {
    // Singleton del Facade (CORRECTO - NO TOCAR)
    private static SistemaGruasFacade instancia;
    private final FlotaManager manager;
    private int contadorSolicitudes = 1;

    private SistemaGruasFacade() {
        this.manager = FlotaManager.getInstancia();
    }

    public static SistemaGruasFacade getInstancia() {
        if (instancia == null) {
            instancia = new SistemaGruasFacade();
        }
        return instancia;
    }

    // --- INTERFAZ SIMPLIFICADA DEL FACADE (CORREGIDA) ---

    /**
     * Inicializa todo el sistema de grúas
     */
    public void iniciarSistema() throws IOException {
        manager.cargarCamiones();
        System.out.println("🚛 SISTEMA DE GRÚAS INICIADO");
    }

    /**
     * Cierra el sistema guardando todos los datos
     */
    public void cerrarSistema() throws IOException {
        manager.guardarCamiones();
        System.out.println("💾 SISTEMA DE GRÚAS CERRADO - Datos guardados");
    }

    /**
     * Solicita una grúa disponible automáticamente
     * @param minutos Tiempo de servicio requerido
     * @param cliente Información del cliente
     * @return ID de la grúa asignada o -1 si no hay disponibles
     */
    public int solicitarGrua(int minutos, String cliente) {
        var gruaDisponible = manager.encontrarCamionDisponible();

        if (gruaDisponible.isPresent()) {
            int idGrua = gruaDisponible.get().getId();
            boolean exito = reservarGrua(idGrua, minutos, cliente);
            return exito ? idGrua : -1;
        }

        System.out.println("❌ No hay grúas disponibles en este momento");
        return -1;
    }

    /**
     * Solicita una grúa específica por su ID
     * @param idGrua ID de la grúa específica
     * @param minutos Tiempo de servicio requerido
     * @param cliente Información del cliente
     * @return true si la reserva fue exitosa
     */
    public boolean solicitarGruaEspecifica(int idGrua, int minutos, String cliente) {
        var grua = manager.buscarCamionPorId(idGrua);

        if (grua.isEmpty()) {
            System.out.println("❌ No existe la grúa con ID: " + idGrua);
            return false;
        }

        if (!"Disponible".equals(grua.get().getEstadoNombre())) {
            System.out.println("❌ La grúa " + idGrua + " no está disponible. Estado: " + grua.get().getEstadoNombre());
            return false;
        }

        return reservarGrua(idGrua, minutos, cliente);
    }

    /**
     * Libera una grúa que estaba en servicio
     * @param idGrua ID de la grúa a liberar
     * @return true si la liberación fue exitosa
     */
    public boolean liberarGrua(int idGrua) {
        var grua = manager.buscarCamionPorId(idGrua);

        if (grua.isEmpty()) {
            System.out.println("❌ No existe la grúa con ID: " + idGrua);
            return false;
        }

        if ("Disponible".equals(grua.get().getEstadoNombre())) {
            System.out.println("ℹ️ La grúa " + idGrua + " ya está disponible");
            return true;
        }

        grua.get().liberar();
        System.out.println("✅ Grúa " + idGrua + " liberada exitosamente");
        return true;
    }

    /**
     * Muestra un reporte completo del estado del sistema
     */
    public void mostrarReporte() {
        var gruas = manager.getCamiones();

        if (gruas.isEmpty()) {
            System.out.println("📊 No hay grúas registradas en el sistema");
            return;
        }

        System.out.println("\n📊 REPORTE DEL SISTEMA DE GRÚAS");
        System.out.println("=================================");

        long disponibles = gruas.stream()
                .filter(g -> "Disponible".equals(g.getEstadoNombre()))
                .count();
        long ocupadas = gruas.size() - disponibles;

        System.out.println("Total de grúas: " + gruas.size());
        System.out.println("Disponibles: " + disponibles);
        System.out.println("Ocupadas: " + ocupadas);
        System.out.println("Tasa de ocupación: " + (gruas.size() > 0 ?
                String.format("%.1f", (ocupadas * 100.0 / gruas.size())) + "%" : "0%"));

        System.out.println("\n--- DETALLE POR GRÚA ---");
        for (var grua : gruas) {
            String estado = grua.getEstadoNombre();
            String tiempo = estado.equals("Ocupado") ?
                    " (" + grua.getTiempoRestanteServicio() + " min restantes)" : "";

            // ✅ CORREGIDO: Usar getMatricula() en lugar de getPatente()
            System.out.printf("Grúa %d: %s - %s | %s%s%n",
                    grua.getId(), grua.getMatricula(), grua.getModelo(), estado, tiempo);
        }
        System.out.println("========================\n");
    }

    /**
     * Avanza el tiempo de simulación (reduce tiempos de servicio)
     */
    public void avanzarTiempo() {
        manager.actualizarTiemposServicio();
        System.out.println("⏰ Tiempo avanzado - servicios actualizados");
    }

    /**
     * Muestra solo las grúas disponibles
     */
    public void mostrarGruasDisponibles() {
        var disponibles = manager.getCamiones().stream()
                .filter(g -> "Disponible".equals(g.getEstadoNombre()))
                .toList();

        if (disponibles.isEmpty()) {
            System.out.println("ℹ️ No hay grúas disponibles en este momento");
            return;
        }

        System.out.println("\n🟢 GRÚAS DISPONIBLES:");
        disponibles.forEach(g ->
                // ✅ CORREGIDO: Usar getMatricula() en lugar de getPatente()
                System.out.printf("  - Grúa %d: %s - %s%n",
                        g.getId(), g.getMatricula(), g.getModelo())
        );
        System.out.println();
    }

    // --- MÉTODOS PRIVADOS (COMPLEJIDAD OCULTA AL CLIENTE) ---

    /**
     * Método interno para procesar la reserva - EL CLIENTE NO VE ESTO
     */
    private boolean reservarGrua(int idGrua, int minutos, String cliente) {
        try {
            var grua = manager.obtenerCamionPorId(idGrua);
            grua.reservar(minutos);

            // Registro interno que el cliente no necesita conocer
            registrarSolicitudInterna(idGrua, minutos, cliente);

            System.out.println("✅ Grúa " + idGrua + " asignada a '" + cliente + "' por " + minutos + " minutos");
            return true;

        } catch (Exception e) {
            System.out.println("❌ Error al asignar grúa " + idGrua + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Registro interno de solicitud - COMPLEJIDAD OCULTA
     */
    private void registrarSolicitudInterna(int idGrua, int minutos, String cliente) {
        String idSolicitud = "SOL-" + (contadorSolicitudes++);
        // Esto es interno - el cliente no interactúa con solicitudes directamente
        System.out.println("📋 [Interno] Solicitud " + idSolicitud +
                " - Grúa: " + idGrua +
                " - Cliente: " + cliente +
                " - Tiempo: " + minutos + "min");
    }
}