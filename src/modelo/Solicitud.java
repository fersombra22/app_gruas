package modelo;

public class Solicitud {
    private int id;
    private String nombreCliente;
    private String telefonoCliente;
    private int camionAsignadoId;
    private int tiempoEstimadoServicio;

    public Solicitud(int id, String nombreCliente, String telefonoCliente, int tiempoEstimadoServicio) {
        this.id = id;
        this.nombreCliente = nombreCliente;
        this.telefonoCliente = telefonoCliente;
        this.tiempoEstimadoServicio = tiempoEstimadoServicio;
        this.camionAsignadoId = 0; // 0 significa sin asignar inicialmente
    }

    // --- GETTERS Y SETTERS ---

    public int getId() { return id; }
    public String getNombreCliente() { return nombreCliente; }
    public String getTelefonoCliente() { return telefonoCliente; }
    public int getTiempoEstimadoServicio() { return tiempoEstimadoServicio; }
    public int getCamionAsignadoId() { return camionAsignadoId; }

    public void setCamionAsignadoId(int camionAsignadoId) {
        this.camionAsignadoId = camionAsignadoId;
    }
}