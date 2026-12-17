package modelo;

import java.io.*;

public class Persistencia {
    private static final String ARCHIVO_PARTIDA = "partidaGuardada.dat";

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
}