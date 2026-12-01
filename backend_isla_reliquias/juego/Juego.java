package juego;

import SistemaTurnos.AccionesJugador;
import SistemaTurnos.GestorTurnos;
import casillas.Casilla;
import casillas.Pantano;
import casillas.Tablero;
import jugador.Jugador;
import objetos.Reliquia;

import java.util.ArrayList;
import java.util.Scanner;

// Menu principal y ciclo del juego en consola
/**
 * Clase principal encargada de gestionar la interfaz de consola, el menú de inicio
 * y el ciclo principal de turnos de "La Isla de las Reliquias".
 * Coordina la interacción entre los usuarios, el tablero, el gestor de turnos y el cliente API.
 * 
 * @author Ernesto Gutiérrez, Diego Nieto, Luis Torres
 * @version 1.0
 */
public class Juego {
    /**
     * Dirección URL base donde se encuentra el backend del juego.
     */
    public static final String URL_API = "http://127.0.0.1:8000";

    /**
     * Punto de entrada principal de la aplicación.
     * Inicializa el lector de consola y el cliente HTTP, desplegando el menú principal en un bucle
     * hasta que el usuario decida salir.
     * 
     * @param args Argumentos de línea de comandos.
     */
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        ClienteApi cliente = new ClienteApi(URL_API);

        boolean salir = false;
        while (!salir) {
            System.out.println("\n===== LA ISLA DE LAS RELIQUIAS =====");
            System.out.println("1. Registrar");
            System.out.println("2. Nueva partida");
            System.out.println("3. Cargar partida");
            System.out.println("4. Estadisticas");
            System.out.println("5. Ayuda");
            System.out.println("0. Salir");
            System.out.print("Elige una opcion: ");
            String opcion = teclado.nextLine().trim();

            if (opcion.equals("1")) {
                registrarNuevoJugador(teclado, cliente);
            } else if (opcion.equals("2")) {
                nuevaPartida(teclado, cliente);
            } else if (opcion.equals("3")) {
                listarPartidas(teclado, cliente);
            } else if (opcion.equals("4")) {
                mostrarEstadisticas(teclado, cliente);
            } else if (opcion.equals("5")) {
                mostrarAyuda();
            } else if (opcion.equals("0")) {
                salir = true;
            } else {
                System.out.println("OPCION NO VALIDA");
            }
        }
        System.out.println("¡Hasta pronto!");
    }

    /**
     * Solicita y valida por consola el nombre de un jugador, verificando que no esté vacío
     * ni contenga caracteres que puedan romper la estructura del JSON ({@code "} o {@code \}).
     * 
     * @param teclado Instancia de {@link Scanner} para leer la entrada del usuario.
     * @param texto Mensaje descriptivo que se mostrará al pedir el dato.
     * @return El nombre validado y sin espacios extremos.
     */
    public static String pedirNombre(Scanner teclado, String texto) {
        String nombre = "";
        while (nombre.length() == 0 || nombre.indexOf('"') != -1 || nombre.indexOf('\\') != -1) {
            System.out.print(texto);
            nombre = teclado.nextLine().trim();
            if (nombre.length() == 0 || nombre.indexOf('"') != -1 || nombre.indexOf('\\') != -1) {
                System.out.println("EL NOMBRE NO PUEDE ESTAR VACIO NI LLEVAR COMILLAS NI BARRAS");
            }
        }
        return nombre;
    }

    /**
     * Coloca en los atributos de cada clase los valores que entregó la API. Es el método que INSERTA los valores
     * (el que los saca de la API es {@link ClienteApi#obtenerConfiguracion()}). Cada dato se lee del JSON y se pasa
     * directamente al set de la clase a la que pertenece: tamaño del tablero a {@link Tablero}, rondas y acciones por
     * turno a {@link GestorTurnos}, capacidad del inventario a {@link Jugador}, costo de pantano a {@link Pantano},
     * costo de casilla normal a {@link Casilla} y costos de explorar, entregar y abrir el cofre a {@link AccionesJugador}.
     * Debe llamarse ANTES de crear el tablero, los jugadores y el gestor de turnos.
     *
     * @param json Cadena en formato JSON con la configuración, o {@code null} si la API no respondió.
     * @return {@code true} si se colocaron todos los valores; {@code false} si la API no respondió o falta algún dato.
     */
    public static boolean aplicarConfiguracion(String json) {
        if (json == null) {
            System.out.println("NO SE PUDO LEER LA CONFIGURACION DE LA API. NO SE PUEDE INICIAR LA PARTIDA");
            return false;
        }
        String[] claves = {"filas", "columnas", "rondasTotales", "accionesPorTurno", "capacidadInventario", "costoMovimiento", "costoPantano", "costoExplorar", "costoEntregar", "costoAbrirCofre"};
        for (int i = 0; i < claves.length; i++) {
            if (ClienteApi.valorDe(json, claves[i]) == null) {
                System.out.println("LA CONFIGURACION DE LA API NO TRAE EL DATO " + claves[i]);
                return false;
            }
        }
        Tablero.setFilas(Integer.parseInt(ClienteApi.valorDe(json, "filas")));
        Tablero.setColumnas(Integer.parseInt(ClienteApi.valorDe(json, "columnas")));
        GestorTurnos.setRondasTotales(Integer.parseInt(ClienteApi.valorDe(json, "rondasTotales")));
        GestorTurnos.setAccionesPorTurno(Integer.parseInt(ClienteApi.valorDe(json, "accionesPorTurno")));
        Jugador.setCapacidadReliquias(Integer.parseInt(ClienteApi.valorDe(json, "capacidadInventario")));
        Casilla.setCostoNormal(Integer.parseInt(ClienteApi.valorDe(json, "costoMovimiento")));
        Pantano.setCostoPantano(Integer.parseInt(ClienteApi.valorDe(json, "costoPantano")));
        AccionesJugador.setCostoExplorar(Integer.parseInt(ClienteApi.valorDe(json, "costoExplorar")));
        AccionesJugador.setCostoEntregar(Integer.parseInt(ClienteApi.valorDe(json, "costoEntregar")));
        AccionesJugador.setCostoAbrirCofre(Integer.parseInt(ClienteApi.valorDe(json, "costoAbrirCofre")));
        return true;
    }

    /**
     * Configura y ejecuta una partida completa asegurando que los jugadores
     * ya estén previamente registrados en la API.
     *
     * @param teclado Instancia de {@link Scanner} para leer las decisiones de los jugadores.
     * @param cliente Instancia de {@link ClienteApi} para comunicarse con el servidor.
     */
    private static void nuevaPartida(Scanner teclado, ClienteApi cliente) {
        String jsonJugadores = cliente.obtenerJugadores();

        if (jsonJugadores == null || jsonJugadores.equals("[]")) {
            System.out.println("No hay jugadores registrados. Por favor, registre al menos 2 jugadores primero (Opcion 1).");
            return;
        }

        System.out.println("\n--- JUGADORES REGISTRADOS ---");
        int indiceBusqueda = 0;
        int cantidadJugadores = 0;

        while ((indiceBusqueda = jsonJugadores.indexOf("\"jugadorId\"", indiceBusqueda)) != -1) {
            String id = extraerTextoJson(jsonJugadores, "jugadorId", indiceBusqueda);
            String alias = extraerTextoJson(jsonJugadores, "alias", indiceBusqueda);
            System.out.println("- ID: " + id + " | Alias: " + alias);
            indiceBusqueda++;
            cantidadJugadores++;
        }

        if (cantidadJugadores < 2) {
            System.out.println("Se necesitan al menos 2 jugadores registrados para iniciar la partida. Registrelos desde el menu principal.");
            return;
        }

        System.out.print("\nIngrese el ID o Alias del Jugador 1: ");
        String id1 = teclado.nextLine().trim();
        System.out.print("Ingrese el ID o Alias del Jugador 2: ");
        String id2 = teclado.nextLine().trim();

        if (id1.equalsIgnoreCase(id2)) {
            System.out.println("ERROR: LOS DOS JUGADORES DEBEN SER DISTINTOS");
            return;
        }

        if (!jsonJugadores.contains("\"" + id1 + "\"") || !jsonJugadores.contains("\"" + id2 + "\"")) {
            System.out.println("ERROR: Uno o ambos jugadores no coinciden con los registros. Revise los IDs o Alias e intente nuevamente.");
            return;
        }

        if (!aplicarConfiguracion(cliente.obtenerConfiguracion())) {
            return;
        }

        String respuesta = cliente.crearPartida(id1, id2);
        if (respuesta == null) {
            return;
        }

        String partidaId = ClienteApi.valorDe(respuesta, "partidaId");
        String[] orden = ClienteApi.extraerJugadores(respuesta);
        int[] revisionActual = {0};
        Tablero tablero = new Tablero(ClienteApi.extraerTablero(respuesta));
        Casilla campamento = tablero.obtenerCordenadaCasilla(ClienteApi.valorDe(respuesta, "campamento"));

        Jugador[] jugadores = new Jugador[2];
        jugadores[0] = new Jugador(orden[0], campamento.getFila(), campamento.getColumna());
        jugadores[1] = new Jugador(orden[1], campamento.getFila(), campamento.getColumna());

        ArrayList<String> ordenJugadores = new ArrayList<>();
        ordenJugadores.add(orden[0]);
        ordenJugadores.add(orden[1]);
        GestorTurnos gestor = new GestorTurnos();
        gestor.iniciarPartida(ordenJugadores);

        AccionesJugador acciones = new AccionesJugador(tablero, gestor, cliente, partidaId);

        System.out.println();
        System.out.println("PARTIDA CREADA: " + partidaId);
        System.out.println("El orden de juego es: 1) " + orden[0] + "  2) " + orden[1]);
        mostrarTablero(tablero, jugadores);

        boolean abandonar = false;
        while (!gestor.estaFinalizada() && !abandonar) {
            Jugador actual = buscarJugador(jugadores, gestor.obtenerJugadorActual());
            mostrarEstado(gestor, actual, tablero);
            mostrarTablero(tablero, jugadores);

            System.out.println("1. Mover");
            System.out.println("2. Explorar templo (cuesta 1)");
            System.out.println("3. Entregar reliquias (cuesta 1)");
            System.out.println("4. Intentar abrir el cofre (cuesta 1)");
            System.out.println("5. Ver inventario");
            System.out.println("6. Ver pistas");
            System.out.println("7. Terminar turno");
            System.out.println("0. Abandonar partida");
            System.out.print("Elige una opcion: ");
            String opcion = teclado.nextLine().trim();

            String turnoAntes = gestor.obtenerJugadorActual() + gestor.obtenerRonda();

            if (opcion.equals("1")) {
                System.out.print("Coordenada destino (ejemplo B2): ");
                Casilla destino = tablero.obtenerCordenadaCasilla(teclado.nextLine().trim().toUpperCase());
                if (destino == null) {
                    System.out.println("ERROR. LA COORDENADA INGRESADA NO ES VALIDA: FUERA DE LOS LIMITES");
                } else {
                    acciones.procesarMovimiento(actual, destino.getFila(), destino.getColumna());
                }
            } else if (opcion.equals("2")) {
                acciones.procesarExploracion(actual);
                autoguardarPartida(cliente, partidaId, revisionActual, gestor, jugadores, acciones);
            } else if (opcion.equals("3")) {
                acciones.procesarEntrega(actual);
                autoguardarPartida(cliente, partidaId, revisionActual, gestor, jugadores, acciones);
            } else if (opcion.equals("4")) {
                acciones.procesarAperturaCofre(actual, teclado);
                autoguardarPartida(cliente, partidaId, revisionActual, gestor, jugadores, acciones);
            } else if (opcion.equals("5")) {
                mostrarInventario(actual);
                autoguardarPartida(cliente, partidaId, revisionActual, gestor, jugadores, acciones);
            } else if (opcion.equals("6")) {
                acciones.mostrarPistas();
                autoguardarPartida(cliente, partidaId, revisionActual, gestor, jugadores, acciones);
            } else if (opcion.equals("7")) {
                gestor.terminarTurno();
                autoguardarPartida(cliente, partidaId, revisionActual, gestor, jugadores, acciones);
            } else if (opcion.equals("0")) {
                abandonar = true;
                autoguardarPartida(cliente, partidaId, revisionActual, gestor, jugadores, acciones);
            } else {
                System.out.println("OPCION NO VALIDA");
            }

            String turnoDespues = gestor.obtenerJugadorActual() + gestor.obtenerRonda();
            if (!abandonar && !gestor.estaFinalizada() && !turnoAntes.equals(turnoDespues)) {
                System.out.println();
                System.out.println("--- SE TERMINO EL TURNO DE " + actual.getNombreUsuario() + " ---");
            }
        }

        if (gestor.estaFinalizada()) {
            mostrarResultado(jugadores);
        } else {
            System.out.println("PARTIDA ABANDONADA");
        }
    }

    /**
     * Busca y devuelve la instancia de {@link Jugador} cuyo nombre de usuario coincida con el especificado.
     * 
     * @param jugadores Arreglo que contiene a los dos jugadores de la partida.
     * @param nombre Nombre de usuario del jugador que se desea localizar.
     * @return El objeto {@link Jugador} correspondiente.
     */
    public static Jugador buscarJugador(Jugador[] jugadores, String nombre) {
        if (jugadores[0].getNombreUsuario().equals(nombre)) {
            return jugadores[0];
        }
        return jugadores[1];
    }

    /**
     * Imprime en consola el resumen del estado actual del turno: ronda en curso, jugador activo,
     * acciones disponibles, coordenada actual, tipo de casilla, reliquias cargadas y puntos acumulados.
     * 
     * @param gestor Instancia de {@link GestorTurnos} con los datos de rondas y acciones.
     * @param actual El {@link Jugador} que posee el turno actual.
     * @param tablero El {@link Tablero} de la partida para consultar la casilla donde se encuentra el jugador.
     */
    public static void mostrarEstado(GestorTurnos gestor, Jugador actual, Tablero tablero) {
        Casilla casilla = tablero.obtenerCasilla(actual.getFilaActual(), actual.getColumnaActual());
        System.out.println();
        System.out.println("RONDA " + gestor.obtenerRonda() + "/" + GestorTurnos.getRondasTotales()
                + " | TURNO DE: " + actual.getNombreUsuario()
                + " | ACCIONES: " + gestor.obtenerAccionesRestantes());
        System.out.println("Posicion: " + Tablero.convertirACoordenada(actual.getFilaActual(), actual.getColumnaActual())
                + " (" + casilla.getNombreCasilla() + ")"
                + " | Reliquias: " + actual.getCantidadReliquias() + "/" + Jugador.getCapacidadReliquias()
                + " | Puntos: " + actual.getPuntos());
    }

    /**
     * Muestra en consola el contenido del inventario de reliquias que lleva un jugador,
     * así como el total de puntos y de reliquias ya entregadas en el campamento.
     * 
     * @param jugador El {@link Jugador} cuyo inventario se desea visualizar.
     */
    public static void mostrarInventario(Jugador jugador) {
        System.out.println("INVENTARIO DE " + jugador.getNombreUsuario() + ":");
        if (!jugador.tieneReliquias()) {
            System.out.println("  (vacio)");
        }
        Reliquia[] inventario = jugador.getInventarioReliquias();
        for (int i = 0; i < jugador.getCantidadReliquias(); i++) {
            System.out.println("  " + inventario[i].getId() + " - " + inventario[i].getPuntos() + " puntos");
        }
        System.out.println("Puntos entregados: " + jugador.getPuntos()
                + " | Reliquias entregadas: " + jugador.getReliquiasEntregadas());
    }

    /**
     * Dibuja en consola la cuadrícula del tablero con coordenadas (columnas con letras, filas con números),
     * los símbolos de cada terreno, la ubicación de ambos jugadores ({@code 1}, {@code 2} o {@code *})
     * y la leyenda.
     * 
     * @param tablero El {@link Tablero} que contiene las casillas del mapa.
     * @param jugadores Arreglo con los jugadores activos para mostrar sus posiciones.
     */
    public static void mostrarTablero(Tablero tablero, Jugador[] jugadores) {
        String linea = "   .";
        String letras = "   ";
        for (int c = 0; c < Tablero.getColumnas(); c++) {
            linea = linea + "----.";
            letras = letras + "  " + (char) ('A' + c) + "  ";
        }
        System.out.println(letras);
        System.out.println(linea);
        for (int f = 0; f < Tablero.getFilas(); f++) {
            System.out.print(" " + (f + 1) + " |");
            for (int c = 0; c < Tablero.getColumnas(); c++) {
                boolean esta1 = jugadores[0].getFilaActual() == f && jugadores[0].getColumnaActual() == c;
                boolean esta2 = jugadores[1].getFilaActual() == f && jugadores[1].getColumnaActual() == c;
                String marca = " ";
                if (esta1 && esta2) {
                    marca = "*";
                } else if (esta1) {
                    marca = "1";
                } else if (esta2) {
                    marca = "2";
                }
                System.out.print(" " + tablero.obtenerCasilla(f, c).getSimbolo() + marca + " |");
            }
            System.out.println();
            System.out.println(linea);
        }
        System.out.println();
        System.out.println("C = Campamento");
        System.out.println("X = Cofre");
        System.out.println("T = Templo");
        System.out.println("P = Pantano");
        System.out.println("S = Sendero");
        System.out.println("1 = " + jugadores[0].getNombreUsuario() + " | 2 = " + jugadores[1].getNombreUsuario()
                + " | * = los dos juntos");
    }

    /**
     * Muestra en consola el marcador final de ambos jugadores al concluir las rondas de la partida
     * y determina el ganador comparando primero los puntos totales y, en caso de igualdad, la cantidad de reliquias entregadas.
     * 
     * @param jugadores Arreglo con los dos jugadores cuyos puntajes serán evaluados.
     */
    public static void mostrarResultado(Jugador[] jugadores) {
        System.out.println();
        System.out.println("===== FIN DE LA PARTIDA =====");
        for (int i = 0; i < 2; i++) {
            System.out.println(jugadores[i].getNombreUsuario() + ": " + jugadores[i].getPuntos()
                    + " puntos, " + jugadores[i].getReliquiasEntregadas() + " reliquias entregadas");
        }

        Jugador a = jugadores[0];
        Jugador b = jugadores[1];
        if (a.getPuntos() > b.getPuntos()) {
            System.out.println("GANADOR: " + a.getNombreUsuario());
        } else if (b.getPuntos() > a.getPuntos()) {
            System.out.println("GANADOR: " + b.getNombreUsuario());
        } else if (a.getReliquiasEntregadas() > b.getReliquiasEntregadas()) {
            System.out.println("GANADOR POR DESEMPATE (MAS RELIQUIAS ENTREGADAS): " + a.getNombreUsuario());
        } else if (b.getReliquiasEntregadas() > a.getReliquiasEntregadas()) {
            System.out.println("GANADOR POR DESEMPATE (MAS RELIQUIAS ENTREGADAS): " + b.getNombreUsuario());
        } else {
            System.out.println("EMPATE: AMBOS COMPARTEN LA VICTORIA");
        }
    }

    /**
     * Muestra las estadísticas de un jugador consultando a la API.
     * 
     * @param teclado Instancia de {@link Scanner} para leer el ID del jugador.
     * @param cliente Instancia de {@link ClienteApi} para consultar las estadísticas.
     */
    private static void mostrarEstadisticas(Scanner teclado, ClienteApi cliente) {
        System.out.print("\nIngresa el ID del jugador (ej. J1): ");
        String jugadorId = teclado.nextLine().trim().toUpperCase();

        String respuesta = cliente.obtenerEstadisticas(jugadorId);
        if (respuesta != null && respuesta.contains("partidasFinalizadas")) {
            System.out.println("\n--- ESTADISTICAS DE " + ClienteApi.valorDe(respuesta, "alias") + " ---");
            System.out.println("Partidas Finalizadas: " + ClienteApi.valorDe(respuesta, "partidasFinalizadas"));
            System.out.println("Victorias: " + ClienteApi.valorDe(respuesta, "victorias"));
            System.out.println("Puntos Acumulados: " + ClienteApi.valorDe(respuesta, "puntosAcumulados"));
            System.out.println("Reliquias Entregadas: " + ClienteApi.valorDe(respuesta, "reliquiasEntregadas"));
        } else {
            System.out.println("No se encontraron estadísticas para ese jugador.");
        }
    }

    /**
     * Muestra un pequeño manual explicativo de las reglas y el objetivo del juego en consola.
     */
    private static void mostrarAyuda() {
        System.out.println("\n--- AYUDA ---");
        System.out.println("Objetivo: Recolecta reliquias en los templos y descifra el cofre para ganar puntos.");
        System.out.println("Reglas principales:");
        System.out.println("- Moverse cuesta 1 acción (2 en pantanos).");
        System.out.println("- Explorar un templo cuesta 1 acción. Puede darte una pista.");
        System.out.println("- Tienes que entregar las reliquias en el Campamento para sumar los puntos.");
        System.out.println("- Con 2 pistas puedes intentar abrir el Cofre (Cuesta 1 acción).");
    }

    /**
     * Construye manualmente la cadena JSON que representa el snapshot actual de la partida
     * (estado, ronda, turno, acciones restantes, pistas conocidas, jugadores y reliquias entregadas).
     * 
     * @param gestor Instancia de {@link GestorTurnos} con el estado de rondas y turnos.
     * @param jugadores Arreglo con los dos {@link Jugador} de la partida.
     * @param acciones Instancia de {@link AccionesJugador} que contiene las pistas descubiertas.
     * @return Cadena en formato JSON con el estado serializado de la partida.
     */
    private static String construirEstadoJson(GestorTurnos gestor, Jugador[] jugadores, AccionesJugador acciones) {
        String estadoJuego = gestor.estaFinalizada() ? "FINALIZADA" : "EN_CURSO";
        int indiceActual = jugadores[1].getNombreUsuario().equals(gestor.obtenerJugadorActual()) ? 1 : 0;

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"estado\":\"").append(estadoJuego).append("\",");
        json.append("\"ronda\":").append(gestor.obtenerRonda()).append(",");
        json.append("\"indiceJugadorActual\":").append(indiceActual).append(",");
        json.append("\"accionesRestantes\":").append(gestor.obtenerAccionesRestantes()).append(",");

        // Pistas descubiertas (Requerido por RF11)
        json.append("\"pistasConocidas\":[");
        for (int i = 0; i < acciones.getPistasConocidas().size(); i++) {
            json.append("\"").append(acciones.getPistasConocidas().get(i).getContenido()).append("\"");
            if (i < acciones.getPistasConocidas().size() - 1) json.append(",");
        }
        json.append("],");

        // Jugadores (con puntos y reliquias entregadas)
        json.append("\"jugadores\":[");
        for (int i = 0; i < 2; i++) {
            Jugador j = jugadores[i];
            json.append("{");
            json.append("\"jugadorId\":\"").append(j.getNombreUsuario()).append("\",");
            json.append("\"alias\":\"").append(j.getNombreUsuario()).append("\",");
            json.append("\"puntos\":").append(j.getPuntos()).append(",");

            // Reliquias entregadas (Para el desempate RF10)
            json.append("\"entregadas\":[");
            for (int k = 0; k < j.getReliquiasEntregadas(); k++) {
                json.append("\"REL-ENTREGADA\"").append(k < j.getReliquiasEntregadas() - 1 ? "," : "");
            }
            json.append("]");

            json.append("}");
            if (i == 0) json.append(",");
        }
        json.append("]");
        json.append("}");

        return json.toString();
    }

    /**
     * Envía el estado actual de la partida a la API para persistirlo y actualiza el número de revisión
     * si el servidor confirma el guardado.
     * 
     * @param cliente Instancia de {@link ClienteApi} para enviar el estado.
     * @param partidaId Identificador único de la partida.
     * @param revision Arreglo de un elemento con el número de revisión actual (se actualiza al guardar).
     * @param gestor Instancia de {@link GestorTurnos} de la partida.
     * @param jugadores Arreglo con los jugadores de la partida.
     * @param acciones Instancia de {@link AccionesJugador} de la partida.
     */
    private static void autoguardarPartida(ClienteApi cliente, String partidaId, int[] revision, GestorTurnos gestor, Jugador[] jugadores, AccionesJugador acciones) {
        String estadoJson = construirEstadoJson(gestor, jugadores, acciones);
        String respuesta = cliente.guardarEstado(partidaId, revision[0], estadoJson);

        if (respuesta != null && respuesta.contains("\"revision\"")) {
            revision[0] = Integer.parseInt(ClienteApi.valorDe(respuesta, "revision"));
            System.out.println(" [Guardado exitoso - Revision " + revision[0] + "]");
        }
    }

    /**
     * Solicita los datos para registrar un jugador en la API cumpliendo las validaciones (RF01).
     * 
     * @param teclado Instancia de {@link Scanner} para leer nombre y alias.
     * @param cliente Instancia de {@link ClienteApi} para realizar el registro.
     */
    private static void registrarNuevoJugador(Scanner teclado, ClienteApi cliente) {
        System.out.println("\n--- REGISTRO DE JUGADOR ---");
        String nombre = pedirNombre(teclado, "Nombre completo (1-80 caracteres): ");
        System.out.print("Alias unico (3-20 caracteres, letras/numeros/-/_): ");
        String alias = teclado.nextLine().trim();

        String respuesta = cliente.registrarJugador(nombre, alias);
        if (respuesta != null && respuesta.contains("jugadorId")) {
            String idGenerado = ClienteApi.valorDe(respuesta, "jugadorId");
            System.out.println("¡Jugador registrado exitosamente! Tu ID es: " + idGenerado);
        } else {
            System.out.println("Error al registrar. Verifica que el alias no exista o cumpla el formato.");
        }
    }

    /**
     * Consulta y lista todas las partidas asociadas a un jugador (RF12).
     * Muestra el ID, estado, ronda, jugadores y revisión de cada partida.
     * 
     * @param teclado Instancia de {@link Scanner} para leer el filtro del jugador.
     * @param cliente Instancia de {@link ClienteApi} para comunicarse con el servidor.
     */
    private static void listarPartidas(Scanner teclado, ClienteApi cliente) {
        System.out.print("\nIngresa el ID del jugador para listar sus partidas (ej. J1) o presiona Enter para ver todas: ");
        String jugadorId = teclado.nextLine().trim().toUpperCase();

        String respuesta = cliente.listarPartidas(jugadorId);

        if (respuesta == null || respuesta.equals("[]")) {
            System.out.println("No se encontraron partidas.");
            return;
        }

        System.out.println("\n--- LISTA DE PARTIDAS ---");

        int indiceBusqueda = 0;
        int contador = 0;

        while ((indiceBusqueda = respuesta.indexOf("\"partidaId\"", indiceBusqueda)) != -1) {
            contador++;
            String partidaId = extraerTextoJson(respuesta, "partidaId", indiceBusqueda);
            String estado = extraerTextoJson(respuesta, "estado", indiceBusqueda);
            String ronda = extraerNumeroJson(respuesta, "ronda", indiceBusqueda);
            String revision = extraerNumeroJson(respuesta, "revision", indiceBusqueda);

            int indexJugadores = respuesta.indexOf("\"jugadores\"", indiceBusqueda);
            int inicioArreglo = respuesta.indexOf("[", indexJugadores);
            int finArreglo = respuesta.indexOf("]", inicioArreglo);
            String jugadoresStr = respuesta.substring(inicioArreglo + 1, finArreglo).replace("\"", "").replace(",", " vs ");

            System.out.println(contador + ") Partida: " + partidaId
                    + " | Jugadores: " + jugadoresStr
                    + " | Estado: " + estado
                    + " | Ronda: " + ronda
                    + " | Revision: " + revision);

            indiceBusqueda++;
        }
    }

    /**
     * Extrae un valor de texto encerrado entre comillas dentro de una cadena JSON
     * a partir de un índice inicial.
     * 
     * @param json Cadena en formato JSON donde se buscará la clave.
     * @param clave Nombre de la clave cuyo valor de texto se desea extraer.
     * @param desdeIndice Posición inicial desde donde comienza la búsqueda.
     * @return El valor de texto encontrado, o {@code "N/A"} si no se encuentra la clave.
     */
    private static String extraerTextoJson(String json, String clave, int desdeIndice) {
        int posicionClave = json.indexOf("\"" + clave + "\"", desdeIndice);
        if (posicionClave == -1) return "N/A";

        int inicioTexto = json.indexOf("\"", json.indexOf(":", posicionClave)) + 1;
        int finTexto = json.indexOf("\"", inicioTexto);
        return json.substring(inicioTexto, finTexto);
    }

    /**
     * Extrae un valor numérico entero dentro de una cadena JSON a partir de un índice inicial.
     * 
     * @param json Cadena en formato JSON donde se buscará la clave.
     * @param clave Nombre de la clave cuyo valor numérico se desea extraer.
     * @param desdeIndice Posición inicial desde donde comienza la búsqueda.
     * @return El número encontrado en formato {@link String}, o {@code "0"} si no se encuentra la clave.
     */
    private static String extraerNumeroJson(String json, String clave, int desdeIndice) {
        int posicionClave = json.indexOf("\"" + clave + "\"", desdeIndice);
        if (posicionClave == -1) return "0";

        int inicioNumero = json.indexOf(":", posicionClave) + 1;
        while (json.charAt(inicioNumero) == ' ') inicioNumero++;

        int finNumero = inicioNumero;
        while (finNumero < json.length() && Character.isDigit(json.charAt(finNumero))) finNumero++;

        return json.substring(inicioNumero, finNumero);
    }
}
    }
}
