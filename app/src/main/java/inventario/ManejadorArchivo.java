package inventario;

import android.os.Environment;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class ManejadorArchivo {
    private final String nArchivo = "Lista.lgsl";
    private Gson g = new Gson();

    public boolean procesarGuardado(String textoJson) {
        try {
            File f = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), nArchivo);
            ArrayList<EstructuraDatos> lista = recuperarLista();

            EstructuraDatos nuevo = g.fromJson(textoJson, EstructuraDatos.class);
            lista.add(nuevo);

            FileWriter fw = new FileWriter(f);
            fw.write(g.toJson(lista));
            fw.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public ArrayList<EstructuraDatos> recuperarLista() {
        try {
            File f = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), nArchivo);
            if (!f.exists() || f.length() == 0) return new ArrayList<>();

            FileReader fr = new FileReader(f);
            Type tLista = new TypeToken<ArrayList<EstructuraDatos>>(){}.getType();
            ArrayList<EstructuraDatos> lista = g.fromJson(fr, tLista);
            fr.close();
            return lista != null ? lista : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}