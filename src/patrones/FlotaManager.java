package patrones;

import modelo.Camion;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.lang.reflect.Modifier;

public class FlotaManager {
    // Patrón Singleton
    private static FlotaManager instancia;
    private List<Camion> camiones;
    private final String RUTA_ARCHIVO = "data/camiones.json";

    // Gson configurado para excluir campos transient
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .excludeFieldsWithModifiers(Modifier.TRANSIENT)
            .create();

    // Constructor privado para el Singleton
    private FlotaManager() {
        this.camiones = new ArrayList<>();
    }

    public static FlotaManager getInstancia() {
        if (instancia == null) {
            instancia = new FlotaManager();
        }
        return instancia;
    }

    // --- LÓGICA DE NEGOCIO ---
    public List<Camion> getCamiones() {
        return new ArrayList<>(camiones);
    }

    public Optional<Camion> buscarCamionPorId(int id) {
        return camiones.stream()
                .filter(c -> c.getId() == id)
                .findFirst();
    }

    public boolean agregarCamion(Camion camion) {
        if (camion == null || buscarCamionPorId(camion.getId()).isPresent()) {
            return false;
        }
        camiones.add(camion);
        return true;
    }

    public boolean eliminarCamion(int id) {
        return camiones.removeIf(c -> c.getId() == id);
    }

    // --- PERSISTENCIA JSON ---
    public void cargarCamiones() {
        System.out.println("[PERSISTENCIA] Intentando cargar datos desde " + RUTA_ARCHIVO);

        java.io.File archivo = new java.io.File(RUTA_ARCHIVO);
        if (!archivo.exists()) {
            System.out.println("[PERSISTENCIA] Archivo no existe. Creando datos de ejemplo.");
            crearDatosDeEjemplo();
            return;
        }

        if (archivo.length() == 0) {
            System.out.println("[PERSISTENCIA] Archivo vacío. Creando datos de ejemplo.");
            crearDatosDeEjemplo();
            return;
        }

        try (FileReader reader = new FileReader(RUTA_ARCHIVO)) {
            // Define el tipo de la lista para Gson
            Type tipoListaCamiones = new TypeToken<ArrayList<Camion>>() {}.getType();

            // Deserializa el JSON a la lista de camiones
            List<Camion> camionesCargados = gson.fromJson(reader, tipoListaCamiones);

            // CORRECCIÓN CRÍTICA: Inicializar el Patrón State después de la carga
            if (camionesCargados != null && !camionesCargados.isEmpty()) {
                for (Camion camion : camionesCargados) {
                    System.out.println("[DEBUG] Inicializando estado para camión ID: " + camion.getId());
                    camion.inicializarEstado();
                    System.out.println("[DEBUG] Camión ID: " + camion.getId() +
                            " - Estado: " + camion.getEstadoNombre() +
                            " - Tiempo: " + camion.getTiempoRestanteServicio() + " min");
                }
                this.camiones = camionesCargados;
                System.out.println("[PERSISTENCIA] Carga exitosa. " + this.camiones.size() + " camiones cargados.");
            } else {
                System.out.println("[PERSISTENCIA] Lista vacía o nula. Creando datos de ejemplo.");
                crearDatosDeEjemplo();
            }

        } catch (JsonSyntaxException e) {
            System.err.println("[PERSISTENCIA] ERROR: Archivo JSON corrupto. " + e.getMessage());
            System.out.println("[PERSISTENCIA] Creando nuevo archivo con datos de ejemplo...");
            // Renombrar el archivo corrupto para backup
            renombrarArchivoCorrupto();
            crearDatosDeEjemplo();
        } catch (IOException e) {
            System.err.println("[PERSISTENCIA] ERROR: No se pudo leer el archivo. " + e.getMessage());
            System.out.println("[PERSISTENCIA] Creando datos de ejemplo...");
            crearDatosDeEjemplo();
        } catch (Exception e) {
            System.err.println("[PERSISTENCIA] ERROR inesperado: " + e.getMessage());
            System.out.println("[PERSISTENCIA] Creando datos de ejemplo...");
            crearDatosDeEjemplo();
        }
    }

    public void guardarCamiones() {
        try {
            // Asegurar que el directorio existe
            java.io.File directorio = new java.io.File("data");
            if (!directorio.exists()) {
                directorio.mkdirs();
            }

            try (FileWriter writer = new FileWriter(RUTA_ARCHIVO)) {
                gson.toJson(this.camiones, writer);
                System.out.println("[PERSISTENCIA] Datos guardados correctamente en " + RUTA_ARCHIVO);
            }
        } catch (IOException e) {
            System.err.println("[PERSISTENCIA] ERROR al guardar: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- MÉTODOS AUXILIARES ---
    private void renombrarArchivoCorrupto() {
        try {
            java.io.File archivoCorrupto = new java.io.File(RUTA_ARCHIVO);
            if (archivoCorrupto.exists()) {
                java.io.File backup = new java.io.File(RUTA_ARCHIVO + ".corrupto.backup");
                if (archivoCorrupto.renameTo(backup)) {
                    System.out.println("[PERSISTENCIA] Archivo corrupto renombrado a: " + backup.getName());
                }
            }
        } catch (Exception e) {
            System.err.println("[PERSISTENCIA] No se pudo renombrar el archivo corrupto: " + e.getMessage());
        }
    }

    private void crearDatosDeEjemplo() {
        System.out.println("[PERSISTENCIA] Creando datos de ejemplo...");
        camiones.clear();

        // Crear camiones básicos
        camiones.add(new Camion(1, "ABC-123", "Ford F-350"));
        camiones.add(new Camion(2, "DEF-456", "Chevy C-20"));
        camiones.add(new Camion(3, "GHI-789", "Grúa Mediana"));
        camiones.add(new Camion(4, "JKL-012", "Grúa Pesada"));

        System.out.println("[PERSISTENCIA] " + camiones.size() + " camiones de ejemplo creados.");

        // Guardar los datos de ejemplo
        guardarCamiones();
    }

    // --- MÉTODOS DE UTILIDAD ---
    public void mostrarEstadoFlota() {
        System.out.println("\n=== ESTADO ACTUAL DE LA FLOTA ===");
        if (camiones.isEmpty()) {
            System.out.println("No hay camiones en la flota.");
        } else {
            for (Camion camion : camiones) {
                System.out.println("  - " + camion.toString());
            }
        }
        System.out.println("================================\n");
    }

    // --- MÉTODOS DE SERVICIO ---
    public Optional<Camion> encontrarCamionDisponible() {
        return camiones.stream()
                .filter(c -> "Disponible".equals(c.getEstadoNombre()))
                .findFirst();
    }

    public void actualizarTiemposServicio() {
        for (Camion camion : camiones) {
            if (camion.getTiempoRestanteServicio() > 0) {
                camion.setTiempoRestanteServicio(camion.getTiempoRestanteServicio() - 1);
                if (camion.getTiempoRestanteServicio() == 0) {
                    camion.liberar();
                }
            }
        }
    }

    // Método para obtener camión por ID o lanzar excepción
    public Camion obtenerCamionPorId(int id) {
        return buscarCamionPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Camión ID " + id + " no encontrado"));
    }
}