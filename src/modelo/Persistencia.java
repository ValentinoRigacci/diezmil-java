package modelo;

import java.io.*;
import java.util.ArrayList;

public class Persistencia {
    private static final String ARCHIVO_PARTIDA = "partidaGuardada.dat";
    private static final String ARCHIVO_JUGADORES = "jugadores.dat";

    public static void guardarPartida(Partida partida) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARCHIVO_PARTIDA))) {
            out.writeObject(partida);
        }
    }

    public static Partida cargarPartida() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ARCHIVO_PARTIDA))) {
            return (Partida) in.readObject();
        }
    }

    public static boolean hayPartidaGuardada() {
        return new File(ARCHIVO_PARTIDA).exists();
    }

    public static void borrarPartidaGuardada() {
        File archivo = new File(ARCHIVO_PARTIDA);
        if (archivo.exists()) {
            archivo.delete();
        }
    }

    public static void guardarJugadores(ArrayList<Jugador> jugadores) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARCHIVO_JUGADORES))) {
            out.writeObject(jugadores);
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Jugador> cargarJugadores() {
        File archivo = new File(ARCHIVO_JUGADORES);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
            return (ArrayList<Jugador>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }
}