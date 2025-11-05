package patrones;

import modelo.Camion;
import modelo.Solicitud;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class SistemaGruasFacade {
    // Singleton del Facade
    private static SistemaGruasFacade instancia;
    private final FlotaManager manager;

    // Contador simple para las solicitudes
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

    // --- MÉTODOS PÚBLICOS DEL FACADE ---

    public void cargarDatosIniciales() throws IOException {
        manager.cargarCamiones();
    }

    public void guardarDatosFinales() throws IOException {
        manager.guardarCamiones();
    }

    public void mostrarEstadoCamiones() {
        List<Camion> camiones = manager.getCamiones();
        if (camiones.isEmpty()) {
            System.out.println("No hay camiones registrados.");
            return;
        }
        System.out.println("--- Reporte de Flota ---");
        for (Camion c : camiones) {
            System.out.println(c);
        }
        System.out.println("-------------------------");
    }

    /**
     * Procesa una nueva solicitud de servicio.
     * @param idCamion id del camión a reservar
     * @param tiempoServicio tiempo que estará ocupado
     * @param nombreCliente nombre del cliente
     * @param telefonoCliente teléfono del cliente
     */
    public void procesarSolicitud(int idCamion, int tiempoServicio, String nombreCliente, String telefonoCliente) {
        Optional<Camion> optCamion = manager.buscarCamionPorId(idCamion);

        if (optCamion.isPresent()) {
            Camion camion = optCamion.get();

            // ✅ CORRECCIÓN: Verificar si el camión está disponible ANTES de reservar
            if (!"Disponible".equals(camion.getEstadoNombre())) {
                System.out.println("[FACADE] ERROR: No se puede reservar el camión " + idCamion +
                        " - Estado actual: " + camion.getEstadoNombre());
                return;
            }

            // 1. Lógica principal: Intenta reservar (delega al Patrón State)
            camion.reservar(tiempoServicio);

            // 2. Si la reserva fue exitosa (el estado cambió a Ocupado):
            if ("Ocupado".equals(camion.getEstadoNombre())) {
                // 3. Registrar la Solicitud (simulación)
                Solicitud nuevaSolicitud = new Solicitud(
                        contadorSolicitudes++,
                        nombreCliente,
                        telefonoCliente,
                        tiempoServicio
                );
                nuevaSolicitud.setCamionAsignadoId(idCamion);

                System.out.println("[FACADE] ✅ Solicitud ID " + nuevaSolicitud.getId() +
                        " procesada. Camión " + idCamion + " asignado por " +
                        tiempoServicio + " minutos.");
            } else {
                System.out.println("[FACADE] ❌ La reserva no pudo completarse para el camión " + idCamion);
            }
        } else {
            System.out.println("[FACADE] ❌ ERROR: Camión ID " + idCamion + " no encontrado.");
        }
    }

    public void liberarCamion(int idCamion) {
        Optional<Camion> optCamion = manager.buscarCamionPorId(idCamion);

        if (optCamion.isPresent()) {
            Camion camion = optCamion.get();

            // ✅ CORRECCIÓN: Verificar si el camión está ocupado antes de liberar
            if ("Disponible".equals(camion.getEstadoNombre())) {
                System.out.println("[FACADE] ℹ️  INFO: El camión " + idCamion + " ya está disponible.");
                return;
            }

            // Delega al Patrón State para liberar el camión
            camion.liberar();
            System.out.println("[FACADE] ✅ Camión " + idCamion + " liberado exitosamente.");
        } else {
            System.out.println("[FACADE] ❌ ERROR: Camión ID " + idCamion + " no encontrado.");
        }
    }

    // --- MÉTODOS ADICIONALES ÚTILES ---

    /**
     * Encuentra y reserva el primer camión disponible
     */
    public void procesarSolicitudAutomatica(int tiempoServicio, String nombreCliente, String telefonoCliente) {
        List<Camion> camiones = manager.getCamiones();
        for (Camion camion : camiones) {
            if ("Disponible".equals(camion.getEstadoNombre())) {
                procesarSolicitud(camion.getId(), tiempoServicio, nombreCliente, telefonoCliente);
                return;
            }
        }
        System.out.println("[FACADE] ❌ No hay camiones disponibles en este momento.");
    }

    /**
     * Muestra estadísticas de la flota
     */
    public void mostrarEstadisticas() {
        List<Camion> camiones = manager.getCamiones();
        long disponibles = camiones.stream().filter(c -> "Disponible".equals(c.getEstadoNombre())).count();
        long ocupados = camiones.stream().filter(c -> "Ocupado".equals(c.getEstadoNombre())).count();

        System.out.println("\n--- ESTADÍSTICAS DE FLOTA ---");
        System.out.println("Total de camiones: " + camiones.size());
        System.out.println("Disponibles: " + disponibles);
        System.out.println("Ocupados: " + ocupados);
        System.out.println("Tasa de ocupación: " + (ocupados * 100 / camiones.size()) + "%");
        System.out.println("------------------------------");
    }
}