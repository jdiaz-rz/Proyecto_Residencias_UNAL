package unal.residencias;

public class Estudiante {
    private String id;
    private String nombreCompleto;
    private int puntajeSocioeconomico;
    private boolean asignado;

    public Estudiante(String id, String nombreCompleto, int puntajeSocioeconomico) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.puntajeSocioeconomico = puntajeSocioeconomico;
        this.asignado = false;
    }

    public String getId() { return id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public int getPuntajeSocioeconomico() { return puntajeSocioeconomico; }
    public void setPuntajeSocioeconomico(int puntajeSocioeconomico) { this.puntajeSocioeconomico = puntajeSocioeconomico; }
    public boolean isAsignado() { return asignado; }
    public void setAsignado(boolean asignado) { this.asignado = asignado; }

    /**
     * Criterio de prioridad usado por el arbol AVL y el monticulo:
     * primero el menor puntaje (mayor necesidad); si hay empate, el ID menor.
     * Retorna negativo si a va antes que b, positivo si va despues, 0 si son el mismo.
     */
    public static int compararPorPrioridad(Estudiante a, Estudiante b) {
        if (a.puntajeSocioeconomico != b.puntajeSocioeconomico) {
            return a.puntajeSocioeconomico < b.puntajeSocioeconomico ? -1 : 1;
        }
        return a.id.compareTo(b.id);
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Nombre: " + nombreCompleto + " | Puntaje: " + puntajeSocioeconomico;
    }
}
