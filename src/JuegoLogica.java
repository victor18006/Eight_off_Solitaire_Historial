import java.util.Stack;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Collections;

public class JuegoLogica {
    private Baraja baraja;
    private ListaDobleCircular<Carta>[] columnas;
    private ListaDobleCircular<Carta>[] fundaciones;
    private Carta[] reservas;
    private HistorialMovimientos historial;
    private boolean juegoTerminado;
    private boolean modoHistorial;
    private boolean primerMovimiento;
    private Random random;

    @SuppressWarnings("unchecked")
    public JuegoLogica() {
        baraja = new Baraja();
        columnas = new ListaDobleCircular[8];
        fundaciones = new ListaDobleCircular[4];
        reservas = new Carta[8];
        historial = new HistorialMovimientos();
        juegoTerminado = false;
        modoHistorial = false;
        primerMovimiento = true;
        random = new Random();

        for (int i = 0; i < 8; i++) {
            columnas[i] = new ListaDobleCircular<>();
            reservas[i] = null;
        }
        for (int i = 0; i < 4; i++) {
            fundaciones[i] = new ListaDobleCircular<>();
        }

        repartirCartas();
        guardarEstado("Estado inicial");
    }

    private void repartirCartas() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 6; j++) {
                Carta carta = baraja.robarCarta();
                columnas[i].insertarFin(carta);
            }
        }

        for (int i = 0; i < 4; i++) {
            if (!baraja.estaVacia()) {
                reservas[i] = baraja.robarCarta();
            }
        }
    }

    private void guardarEstado(String descripcion) {
        State s = new State();
        s.columnas = deepCopyLists(columnas);
        s.fundaciones = deepCopyLists(fundaciones);
        s.reservas = reservas.clone();
        historial.agregarMovimiento(s, descripcion);
    }

    @SuppressWarnings("unchecked")
    private ListaDobleCircular<Carta>[] deepCopyLists(ListaDobleCircular<Carta>[] src) {
        ListaDobleCircular<Carta>[] copy = new ListaDobleCircular[src.length];
        for (int i = 0; i < src.length; i++) {
            ListaDobleCircular<Carta> newList = new ListaDobleCircular<>();
            NodoDoble<Carta> nodo = src[i].getInicio();
            if (nodo != null) {
                do {
                    newList.insertarFin(nodo.getDato());
                    nodo = nodo.getSig();
                } while (nodo != src[i].getInicio());
            }
            copy[i] = newList;
        }
        return copy;
    }

    public boolean puedeMoverEntreColumnas(Carta origen, Carta destino) {
        if (destino == null) {
            return true;
        }
        return origen.getPalo() == destino.getPalo() && origen.getValor() == destino.getValor() - 1;
    }

    public boolean puedeMoverAFundacion(Carta carta, int fundacion) {
        Carta topFundacion = fundaciones[fundacion].obtenerFin();
        if (topFundacion == null) {
            return carta.getValor() == 1;
        }
        return carta.getPalo() == topFundacion.getPalo() && carta.getValor() == topFundacion.getValor() + 1;
    }

    public boolean puedeMoverAReserva(int reserva) {
        return reservas[reserva] == null;
    }

    /*public boolean canMoveEntreColumnas(int origenCol, int destinoCol) {
        if (origenCol < 0 || origenCol >= 8 || destinoCol < 0 || destinoCol >= 8) return false;
        Carta cartaOrigen = columnas[origenCol].obtenerFin();
        if (cartaOrigen == null) return false;
        Carta cartaDestino = columnas[destinoCol].obtenerFin();
        return puedeMoverEntreColumnas(cartaOrigen, cartaDestino);
    }*/
    public boolean canMoveEntreColumnas(int origenCol, int destinoCol) {
        if (origenCol < 0 || origenCol >= 8 || destinoCol < 0 || destinoCol >= 8) return false;
        ListaDobleCircular<Carta> origen = columnas[origenCol];
        ListaDobleCircular<Carta> destino = columnas[destinoCol];

        if (origen.estaVacia()) return false;

        // contar reservas libres
        int reservasLibres = 0;
        for (Carta c : reservas) if (c == null) reservasLibres++;
        int maxCartasMovibles = reservasLibres + 1;

        // construir la secuencia descendente (desde el final hacia atrás)
        NodoDoble<Carta> nodo = origen.getFin();
        if (nodo == null) return false;

        Carta actual = nodo.getDato();
        java.util.List<Carta> bloque = new java.util.ArrayList<>();
        bloque.add(actual);

        NodoDoble<Carta> previo = nodo.getAnt();
        while (bloque.size() < maxCartasMovibles && previo != null && previo != origen.getFin()) {
            Carta cPrev = previo.getDato();
            // Condición CORRECTA: la carta anterior debe ser EXACTAMENTE +1 en valor (descendente al visualizar)
            if (cPrev.getPalo().equals(actual.getPalo()) && cPrev.getValor() == actual.getValor() + 1) {
                bloque.add(0, cPrev); // añadimos al inicio para mantener orden de movimiento
                actual = cPrev;
                previo = previo.getAnt();
            } else {
                break;
            }
        }

        // carta que quedará en la "base" del bloque (la primera que se colocará sobre destino)
        Carta cartaBase = bloque.get(0);

        // validar con destino
        Carta topDestino = destino.obtenerFin();
        if (topDestino == null) {
            // si destino vacío: según tus reglas, normalmente solo reyes (13) pueden ir a columna vacía
            return cartaBase.getValor() == 13;
        } else {
            // la carta base debe cumplir regla: mismo palo (según tu requerimiento) y valor = topDestino.valor - 1
            return cartaBase.getPalo().equals(topDestino.getPalo())
                    && cartaBase.getValor() == topDestino.getValor() - 1;
        }
    }

    public boolean canMoveACeldaLibre(int columna) {
        if (columna < 0 || columna >= 8) return false;
        if (columnas[columna].obtenerFin() == null) return false;
        for (Carta c : reservas) {
            if (c == null) return true;
        }
        return false;
    }

    public boolean canMoveDesdeCeldaALaColumna(int reserva, int destinoCol) {
        if (reserva < 0 || reserva >= 8 || destinoCol < 0 || destinoCol >= 8) return false;
        Carta c = reservas[reserva];
        if (c == null) return false;
        Carta cartaDestino = columnas[destinoCol].obtenerFin();
        return puedeMoverEntreColumnas(c, cartaDestino);
    }

    public boolean canMoveAFundacionDesdeColumna(int columna, int fundacion) {
        if (columna < 0 || columna >= 8 || fundacion < 0 || fundacion >= 4) return false;
        Carta carta = columnas[columna].obtenerFin();
        if (carta == null) return false;
        return puedeMoverAFundacion(carta, fundacion);
    }

    public boolean canMoveAFundacionDesdeCelda(int reserva, int fundacion) {
        if (reserva < 0 || reserva >= 8 || fundacion < 0 || fundacion >= 4) return false;
        Carta c = reservas[reserva];
        if (c == null) return false;
        return puedeMoverAFundacion(c, fundacion);
    }

    public List<Integer> getColumnasValidasParaCarta(Carta carta) {
        List<Integer> columnasValidas = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Carta topColumna = columnas[i].obtenerFin();
            if (puedeMoverEntreColumnas(carta, topColumna)) {
                columnasValidas.add(i);
            }
        }
        return columnasValidas;
    }

    public List<Integer> getFundacionesValidasParaCarta(Carta carta) {
        List<Integer> fundacionesValidas = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (puedeMoverAFundacion(carta, i)) {
                fundacionesValidas.add(i);
            }
        }
        return fundacionesValidas;
    }

    public List<Integer> getReservasLibres() {
        List<Integer> reservasLibres = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            if (reservas[i] == null) {
                reservasLibres.add(i);
            }
        }
        return reservasLibres;
    }

    // MÉTODOS DE MOVIMIENTO CORREGIDOS - solo guardan el estado después del movimiento
    /*public boolean moverEntreColumnas(int origenCol, int destinoCol) {
        if (!canMoveEntreColumnas(origenCol, destinoCol)) return false;
        Carta cartaOrigen = columnas[origenCol].obtenerFin();

        Carta carta = columnas[origenCol].eliminarFin();
        columnas[destinoCol].insertarFin(carta);

        guardarEstado(String.format("Mover %s de columna %d a columna %d",
                cartaOrigen.toString(), origenCol + 1, destinoCol + 1));

        verificarVictoria();
        return true;
    }*/
    public boolean moverEntreColumnas(int origenCol, int destinoCol) {
        if (!canMoveEntreColumnas(origenCol, destinoCol)) return false;

        ListaDobleCircular<Carta> origen = columnas[origenCol];
        ListaDobleCircular<Carta> destino = columnas[destinoCol];

        // contar reservas libres
        int reservasLibres = 0;
        for (Carta c : reservas) if (c == null) reservasLibres++;
        int maxCartasMovibles = reservasLibres + 1;

        // formar bloque válido (descendente y mismo palo) — igual lógica que en canMove...
        NodoDoble<Carta> nodo = origen.getFin();
        Carta actual = nodo.getDato();
        java.util.List<Carta> bloque = new java.util.ArrayList<>();
        bloque.add(actual);

        NodoDoble<Carta> previo = nodo.getAnt();
        while (bloque.size() < maxCartasMovibles && previo != null && previo != origen.getFin()) {
            Carta cPrev = previo.getDato();
            if (cPrev.getPalo().equals(actual.getPalo()) && cPrev.getValor() == actual.getValor() + 1) {
                bloque.add(0, cPrev);
                actual = cPrev;
                previo = previo.getAnt();
            } else break;
        }

        int n = bloque.size(); // cuántas cartas vamos a mover (ya es <= maxCartasMovibles)

        // eliminar las n últimas cartas del origen y añadirlas al destino en el mismo orden
        java.util.List<Carta> cartasAMover = origen.eliminarUltimasCartas(n);
        for (Carta c : cartasAMover) {
            destino.insertarFin(c);
        }

        // guardar historial (si así lo haces en tu juego)
        guardarEstado(String.format("Mover %d cartas de columna %d a columna %d: %s",
                n, origenCol + 1, destinoCol + 1, cartasAMover.toString()));

        verificarVictoria();
        return true;
    }

    public boolean moverAReserva(int columna) {
        if (!canMoveACeldaLibre(columna)) return false;
        Carta carta = columnas[columna].obtenerFin();

        carta = columnas[columna].eliminarFin();
        for (int i = 0; i < 8; i++) {
            if (reservas[i] == null) {
                reservas[i] = carta;
                break;
            }
        }

        guardarEstado(String.format("Mover %s de columna %d a reserva",
                carta.toString(), columna + 1));

        return true;
    }

    public boolean moverAReserva(int columna, int reservaDestino) {
        if (!canMoveAReserva(columna, reservaDestino)) return false;
        Carta carta = columnas[columna].obtenerFin();

        carta = columnas[columna].eliminarFin();
        reservas[reservaDestino] = carta;

        guardarEstado(String.format("Mover %s de columna %d a reserva %d",
                carta.toString(), columna + 1, reservaDestino + 1));

        return true;
    }

    public boolean canMoveAReserva(int columna, int reservaDestino) {
        if (columna < 0 || columna >= 8 || reservaDestino < 0 || reservaDestino >= 8) return false;
        if (columnas[columna].obtenerFin() == null) return false;
        return reservas[reservaDestino] == null;
    }

    public boolean moverDesdeReservaAColumna(int reserva, int destinoCol) {
        if (!canMoveDesdeCeldaALaColumna(reserva, destinoCol)) return false;
        Carta carta = reservas[reserva];

        reservas[reserva] = null;
        columnas[destinoCol].insertarFin(carta);

        guardarEstado(String.format("Mover %s de reserva %d a columna %d",
                carta.toString(), reserva + 1, destinoCol + 1));

        verificarVictoria();
        return true;
    }

    public boolean moverAFundacionDesdeColumna(int columna, int fundacion) {
        if (!canMoveAFundacionDesdeColumna(columna, fundacion)) return false;
        Carta carta = columnas[columna].obtenerFin();

        carta = columnas[columna].eliminarFin();
        fundaciones[fundacion].insertarFin(carta);

        guardarEstado(String.format("Mover %s de columna %d a fundación %d",
                carta.toString(), columna + 1, fundacion + 1));

        verificarVictoria();
        return true;
    }

    public boolean moverAFundacionDesdeReserva(int reserva, int fundacion) {
        if (!canMoveAFundacionDesdeCelda(reserva, fundacion)) return false;
        Carta carta = reservas[reserva];

        reservas[reserva] = null;
        fundaciones[fundacion].insertarFin(carta);

        guardarEstado(String.format("Mover %s de reserva %d a fundación %d",
                carta.toString(), reserva + 1, fundacion + 1));

        verificarVictoria();
        return true;
    }

    public boolean moverEntreReservas(int reservaOrigen, int reservaDestino) {
        if (!canMoveEntreReservas(reservaOrigen, reservaDestino)) return false;
        Carta carta = reservas[reservaOrigen];

        reservas[reservaDestino] = reservas[reservaOrigen];
        reservas[reservaOrigen] = null;

        guardarEstado(String.format("Mover %s de reserva %d a reserva %d",
                carta.toString(), reservaOrigen + 1, reservaDestino + 1));

        return true;
    }

    public boolean canMoveEntreReservas(int reservaOrigen, int reservaDestino) {
        if (reservaOrigen < 0 || reservaOrigen >= 8 || reservaDestino < 0 || reservaDestino >= 8) {
            return false;
        }
        return reservas[reservaOrigen] != null && reservas[reservaDestino] == null;
    }

    public Move moverAutomaticamenteDesdeColumna(int columna) {
        Carta carta = columnas[columna].obtenerFin();
        if (carta == null) return null;

        for (int f = 0; f < 4; f++) {
            if (canMoveAFundacionDesdeColumna(columna, f)) {
                return new Move(MoveType.COL_FND, columna, f);
            }
        }

        for (int c = 0; c < 8; c++) {
            if (c != columna && canMoveEntreColumnas(columna, c)) {
                return new Move(MoveType.COL_COL, columna, c);
            }
        }

        return null;
    }

    public Move moverAutomaticamenteDesdeReserva(int reserva) {
        Carta carta = reservas[reserva];
        if (carta == null) return null;

        for (int f = 0; f < 4; f++) {
            if (canMoveAFundacionDesdeCelda(reserva, f)) {
                return new Move(MoveType.CEL_FND, reserva, f);
            }
        }

        for (int c = 0; c < 8; c++) {
            if (canMoveDesdeCeldaALaColumna(reserva, c)) {
                return new Move(MoveType.CEL_COL, reserva, c);
            }
        }

        return null;
    }

    // MÉTODO DE PISTA ALEATORIO
    public Move sugerirMovimiento() {
        List<Move> movimientosPosibles = new ArrayList<>();

        // Buscar todos los movimientos posibles a fundaciones (prioridad alta)
        for (int i = 0; i < 8; i++) {
            for (int f = 0; f < 4; f++) {
                if (canMoveAFundacionDesdeColumna(i, f)) {
                    movimientosPosibles.add(new Move(MoveType.COL_FND, i, f));
                }
            }
        }

        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 4; f++) {
                if (canMoveAFundacionDesdeCelda(r, f)) {
                    movimientosPosibles.add(new Move(MoveType.CEL_FND, r, f));
                }
            }
        }

        // Si no hay movimientos a fundaciones, buscar movimientos entre columnas
        if (movimientosPosibles.isEmpty()) {
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    if (i != j && canMoveEntreColumnas(i, j)) {
                        movimientosPosibles.add(new Move(MoveType.COL_COL, i, j));
                    }
                }
            }
        }

        // Si aún no hay movimientos, buscar movimientos desde reservas a columnas
        if (movimientosPosibles.isEmpty()) {
            for (int r = 0; r < 8; r++) {
                for (int j = 0; j < 8; j++) {
                    if (canMoveDesdeCeldaALaColumna(r, j)) {
                        movimientosPosibles.add(new Move(MoveType.CEL_COL, r, j));
                    }
                }
            }
        }

        // Si aún no hay movimientos, buscar movimientos a reservas
        if (movimientosPosibles.isEmpty()) {
            for (int i = 0; i < 8; i++) {
                if (canMoveACeldaLibre(i)) {
                    for (int r = 0; r < 8; r++) {
                        if (reservas[r] == null) {
                            movimientosPosibles.add(new Move(MoveType.COL_CEL, i, r));
                        }
                    }
                }
            }
        }

        // Si hay movimientos posibles, elegir uno aleatorio
        if (!movimientosPosibles.isEmpty()) {
            Collections.shuffle(movimientosPosibles, random);
            return movimientosPosibles.get(0);
        }

        return null;
    }

    private void verificarVictoria() {
        for (int i = 0; i < 4; i++) {
            if (fundaciones[i].getTamaño() != 13) {
                return;
            }
        }
        juegoTerminado = true;
    }

    public boolean esVictoria() {
        return juegoTerminado;
    }

    public boolean hayMovimientosPosibles() {
        return sugerirMovimiento() != null;
    }

    // SISTEMA DE HISTORIAL CORREGIDO
    public boolean puedeDeshacer() {
        return historial.getTamaño() > 1 && historial.puedeDeshacer() && !modoHistorial;
    }

    public boolean puedeRehacer() {
        return historial.puedeRehacer() && !modoHistorial;
    }

    public void deshacer() {
        if (puedeDeshacer()) {
            State estadoAnterior = historial.deshacer();
            if (estadoAnterior != null) {
                aplicarEstado(estadoAnterior);
            }
        }
    }

    public void rehacer() {
        if (puedeRehacer()) {
            State estadoSiguiente = historial.rehacer();
            if (estadoSiguiente != null) {
                aplicarEstado(estadoSiguiente);
            }
        }
    }

    public boolean puedeDeshacerHistorial() {
        return historial.getTamaño() > 1 && historial.puedeDeshacer();
    }

    public boolean puedeRehacerHistorial() {
        return historial.puedeRehacer();
    }

    public void deshacerHistorial() {
        if (puedeDeshacerHistorial()) {
            State estado = historial.deshacer();
            if (estado != null) {
                aplicarEstado(estado);
            }
        }
    }

    public void rehacerHistorial() {
        if (puedeRehacerHistorial()) {
            State estado = historial.rehacer();
            if (estado != null) {
                aplicarEstado(estado);
            }
        }
    }

    public void aplicarEstadoDesdeHistorial() {
        modoHistorial = false;
        historial.limpiarDespuesDeActual();
    }

    public void activarModoHistorial() {
        modoHistorial = true;
    }

    public boolean isModoHistorial() {
        return modoHistorial;
    }

    public boolean isJuegoTerminado() {
        return juegoTerminado;
    }

    private void aplicarEstado(State estado) {
        columnas = deepCopyLists(estado.columnas);
        fundaciones = deepCopyLists(estado.fundaciones);
        reservas = estado.reservas.clone();
        juegoTerminado = false;
    }

    public String getDescripcionMovimientoActual() {
        return historial.getDescripcionActual();
    }

    public int getPosicionHistorial() {
        return historial.getPosicionActual();
    }

    public int getTamañoHistorial() {
        return historial.getTamaño();
    }

    public ListaDobleCircular<Carta>[] getColumnas() { return columnas; }
    public ListaDobleCircular<Carta>[] getFundaciones() { return fundaciones; }
    public Carta[] getReservas() { return reservas; }

    public static class Move {
        public MoveType type;
        public int origen, destino;
        public Move(MoveType t, int o, int d) {
            type = t; origen = o; destino = d;
        }

        public boolean ejecutar(JuegoLogica juego) {
            switch (type) {
                case COL_COL: return juego.moverEntreColumnas(origen, destino);
                case COL_CEL:
                    return juego.moverAReserva(origen, destino);
                case CEL_COL: return juego.moverDesdeReservaAColumna(origen, destino);
                case COL_FND: return juego.moverAFundacionDesdeColumna(origen, destino);
                case CEL_FND: return juego.moverAFundacionDesdeReserva(origen, destino);
                default: return false;
            }
        }

        @Override
        public String toString() {
            return type + " from " + origen + " to " + destino;
        }
    }

    public enum MoveType { COL_COL, COL_CEL, CEL_COL, COL_FND, CEL_FND }

    public static class State {
        public ListaDobleCircular<Carta>[] columnas;
        public ListaDobleCircular<Carta>[] fundaciones;
        public Carta[] reservas;
    }
}