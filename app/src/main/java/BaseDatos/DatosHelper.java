package BaseDatos;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatosHelper extends SQLiteOpenHelper {

    public static String NOMBREBD = "8S21DB.db";
    public static int VERSIONBD = 1;

    public static class TABLA {
        public static String NOMTABLA = "Datos";
        public static String COLUM_ID = "Id";
        public static String COLUM_NOMBRE = "Nombre";
        public static String COLUM_EDAD = "Edad";
        public static String COLUM_CORREO = "Correo";
    }

    public static String Consulta_crear_tabla = "create table " + TABLA.NOMTABLA +
            " (" + TABLA.COLUM_ID + " integer not null primary key autoincrement, " +
            TABLA.COLUM_NOMBRE + " text, " + TABLA.COLUM_EDAD + " integer, " +
            TABLA.COLUM_CORREO + " text);";

    public DatosHelper(Context context) {
        super(context, NOMBREBD, null, VERSIONBD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(Consulta_crear_tabla);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA.NOMTABLA);
        this.onCreate(db);
    }
}