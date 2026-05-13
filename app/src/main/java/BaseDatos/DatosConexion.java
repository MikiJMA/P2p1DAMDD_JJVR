package BaseDatos;

import static BaseDatos.DatosHelper.TABLA.COLUM_CORREO;
import static BaseDatos.DatosHelper.TABLA.COLUM_EDAD;
import static BaseDatos.DatosHelper.TABLA.COLUM_ID;
import static BaseDatos.DatosHelper.TABLA.COLUM_NOMBRE;
import static BaseDatos.DatosHelper.TABLA.NOMTABLA;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import DTO.DatosDTO;

public class DatosConexion {
    private SQLiteDatabase sqLiteDatabase;
    private DatosHelper datosHelper;
    private Context ctx;
    private List<DatosDTO> listaObjetos = new ArrayList<>();

    public DatosConexion(Context ctx){
        this.ctx = ctx;
    }

    public DatosConexion open(){
        datosHelper = new DatosHelper(ctx);
        sqLiteDatabase = datosHelper.getWritableDatabase();
        return this;
    }

    public void cerrar(){
        if (datosHelper != null) datosHelper.close();
    }

    public boolean insertar(ContentValues valores){
        return sqLiteDatabase.insert(NOMTABLA, null, valores) > 0;
    }

    public boolean actualizar(String[] id, ContentValues valores){
        return sqLiteDatabase.update(NOMTABLA, valores, COLUM_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }
    public boolean eliminar(String[] id){
        return sqLiteDatabase.delete(NOMTABLA, COLUM_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean leerRegistros(){
        listaObjetos.clear();
        String[] columnas = new String[]{COLUM_ID, COLUM_NOMBRE, COLUM_EDAD, COLUM_CORREO};
        Cursor cursor = sqLiteDatabase.query(NOMTABLA, columnas, null, null, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DatosDTO datosDTO = new DatosDTO();
                datosDTO.setId(cursor.getInt(0));
                datosDTO.setNombre(cursor.getString(1));
                datosDTO.setEdad(cursor.getInt(2));
                datosDTO.setCorreo(cursor.getString(3));
                listaObjetos.add(datosDTO);
            } while (cursor.moveToNext());
            cursor.close();
            return true;
        }
        if (cursor != null) cursor.close();
        return false;
    }

    public List<DatosDTO> regresaListaObjetos(){
        return listaObjetos;
    }
}

