public class HistorialMovimientos {
    private NodoHistorial cabeza;
    private NodoHistorial cola;
    private NodoHistorial actual;
    private int tamaño;

    public HistorialMovimientos() {
        cabeza = null;
        cola = null;
        actual = null;
        tamaño = 0;
    }

    public void agregarMovimiento(JuegoLogica.State estado, String descripcion) {
        NodoHistorial nuevoNodo = new NodoHistorial(estado, descripcion);

        // Si hay nodos después del actual, los eliminamos (redo stack)
        if (actual != null) {
            actual.siguiente = null;
            cola = actual;
        }

        if (cabeza == null) {
            cabeza = nuevoNodo;
            cola = nuevoNodo;
        } else {
            cola.siguiente = nuevoNodo;
            nuevoNodo.anterior = cola;
            cola = nuevoNodo;
        }

        actual = cola;
        tamaño++;
    }

    public boolean puedeDeshacer() {
        return actual != null && actual.anterior != null;
    }

    public boolean puedeRehacer() {
        return actual != null && actual.siguiente != null;
    }

    public JuegoLogica.State deshacer() {
        if (!puedeDeshacer()) return null;

        actual = actual.anterior;
        return actual.estado;
    }

    public JuegoLogica.State rehacer() {
        if (!puedeRehacer()) return null;

        actual = actual.siguiente;
        return actual.estado;
    }

    public JuegoLogica.State getEstadoActual() {
        return actual != null ? actual.estado : null;
    }

    public String getDescripcionActual() {
        return actual != null ? actual.descripcion : "";
    }

    public void limpiarDespuesDeActual() {
        if (actual == null) {
            cabeza = null;
            cola = null;
        } else {
            actual.siguiente = null;
            cola = actual;
        }
    }

    public int getTamaño() {
        return tamaño;
    }

    public int getPosicionActual() {
        int pos = 0;
        NodoHistorial temp = cabeza;
        while (temp != null && temp != actual) {
            pos++;
            temp = temp.siguiente;
        }
        return pos;
    }

    private static class NodoHistorial {
        JuegoLogica.State estado;
        String descripcion;
        NodoHistorial anterior;
        NodoHistorial siguiente;

        public NodoHistorial(JuegoLogica.State estado, String descripcion) {
            this.estado = estado;
            this.descripcion = descripcion;
            this.anterior = null;
            this.siguiente = null;
        }
    }
}