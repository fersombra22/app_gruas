package modelo;

import patrones.estado.Disponible;
import patrones.estado.IEstadoCamion;
import patrones.estado.Ocupado;
import com.google.gson.annotations.Expose;

public class Camion {
    // ATRIBUTOS FIJOS (para JSON) - INCLUIR en serialización
    @Expose
    private int id;
    @Expose
    private String matricula;
    @Expose
    private String modelo;
    @Expose
    private int tiempoRestanteServicio;

    // ATRIBUTOS DEL PATRÓN STATE - EXCLUIR de serialización
    private transient IEstadoCamion estadoActual;
    private transient IEstadoCamion estadoDisponible;
    private transient IEstadoCamion estadoOcupado;

    // --- CONSTRUCTOR PRINCIPAL (Para crear un camión nuevo en memoria) ---
    public Camion(int id, String matricula, String modelo) {
        this.id = id;
        this.matricula = matricula;
        this.modelo = modelo;
        this.tiempoRestanteServicio = 0;
        inicializarEstados();
    }

    // --- CONSTRUCTOR SECUNDARIO REQUERIDO POR GSON (Para cargar desde JSON) ---
    public Camion() {
        // GSON inicializará los campos @Expose, luego llamaremos a inicializarEstados()
    }

    // --- MÉTODO DE INICIALIZACIÓN DE ESTADOS ---
    private void inicializarEstados() {
        this.estadoDisponible = new Disponible(this);
        this.estadoOcupado = new Ocupado(this);

        // Determinar estado inicial basado en tiempoRestanteServicio
        if (this.tiempoRestanteServicio > 0) {
            this.estadoActual = this.estadoOcupado;
        } else {
            this.estadoActual = this.estadoDisponible;
        }
    }

    // --- MÉTODO DE INICIALIZACIÓN POST-CARGA ---
    public void inicializarEstado() {
        if (this.estadoDisponible == null || this.estadoOcupado == null) {
            inicializarEstados();
        }
    }

    // --- MÉTODOS DE COMPORTAMIENTO (DELEGA AL ESTADO ACTUAL) ---
    public void reservar(int tiempoServicio) {
        asegurarEstadoInicializado();
        this.estadoActual.reservar(tiempoServicio);
    }

    public void liberar() {
        asegurarEstadoInicializado();
        this.estadoActual.liberar();
    }

    // --- MÉTODOS AUXILIARES DE SEGURIDAD ---
    private void asegurarEstadoInicializado() {
        if (this.estadoActual == null) {
            inicializarEstado();
        }
    }

    // --- GETTERS Y SETTERS PARA EL PATRÓN STATE ---
    public void setEstado(IEstadoCamion nuevoEstado) {
        this.estadoActual = nuevoEstado;
    }

    public IEstadoCamion getEstadoDisponible() {
        asegurarEstadoInicializado();
        return estadoDisponible;
    }

    public IEstadoCamion getEstadoOcupado() {
        asegurarEstadoInicializado();
        return estadoOcupado;
    }

    public String getEstadoNombre() {
        asegurarEstadoInicializado();
        return this.estadoActual.getClass().getSimpleName();
    }

    // --- GETTERS Y SETTERS BÁSICOS ---
    public int getId() { return id; }
    public String getMatricula() { return matricula; }
    public String getModelo() { return modelo; }
    public int getTiempoRestanteServicio() { return tiempoRestanteServicio; }

    public void setTiempoRestanteServicio(int tiempoRestanteServicio) {
        this.tiempoRestanteServicio = tiempoRestanteServicio;
        // Actualizar estado si es necesario
        if (tiempoRestanteServicio > 0 && this.estadoActual == getEstadoDisponible()) {
            this.estadoActual = getEstadoOcupado();
        } else if (tiempoRestanteServicio == 0 && this.estadoActual == getEstadoOcupado()) {
            this.estadoActual = getEstadoDisponible();
        }
    }

    // Método toString para fácil visualización
    @Override
    public String toString() {
        return "Camión ID: " + id +
                " | Matrícula: " + matricula +
                " | Modelo: " + modelo +
                " | Estado: " + getEstadoNombre() +
                (tiempoRestanteServicio > 0 ? " (Tiempo: " + tiempoRestanteServicio + " min)" : "");
    }
}