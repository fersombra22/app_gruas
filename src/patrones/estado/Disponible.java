package patrones.estado;

import modelo.Camion;

public class Disponible implements IEstadoCamion {
    private Camion camion;

    public Disponible(Camion camion) {
        this.camion = camion;
    }

    @Override
    public void reservar(int tiempoServicio) {
        System.out.println("[STATE] Camión " + camion.getId() + " disponible. Reservando por " + tiempoServicio + " min.");

        // 1. Cambiar el estado interno del camión
        camion.setEstado(camion.getEstadoOcupado());

        // 2. Asignar el tiempo de servicio
        camion.setTiempoRestanteServicio(tiempoServicio);
    }

    @Override
    public void liberar() {
        System.out.println("[STATE] Camión " + camion.getId() + " ya estaba disponible. No hay cambios.");
    }
}