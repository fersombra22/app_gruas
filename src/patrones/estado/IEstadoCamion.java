package patrones.estado;

import modelo.Camion;

public interface IEstadoCamion {
    void reservar(int tiempoServicio);
    void liberar();
}