package patrones.estado;

import modelo.Camion;

public class Ocupado implements IEstadoCamion {
    private Camion camion;

    public Ocupado(Camion camion) {
        this.camion = camion;
    }

    @Override
    public void reservar(int tiempoServicio) {
        System.out.println("[STATE] Camión " + camion.getId() + " Ocupado. No se puede reservar hasta que finalice el servicio.");
    }

    @Override
    public void liberar() {
        System.out.println("[STATE] Camión " + camion.getId() + " liberado. Vuelve a estar disponible.");

        // 1. Cambiar el estado interno del camión
        camion.setEstado(camion.getEstadoDisponible());

        // 2. Limpiar el tiempo de servicio
        camion.setTiempoRestanteServicio(0);
    }
}