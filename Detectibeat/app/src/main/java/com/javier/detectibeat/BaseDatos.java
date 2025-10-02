package com.javier.detectibeat;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * Gestiona la base de datos de la app.
 *
 * @author Javier AN
 */
public class BaseDatos extends SQLiteOpenHelper {

    /**
     * Base de datos.
     */
    private SQLiteDatabase bd;
    /**
     * Coleccion de nombres de jugadores ordenados por mejor puntuacion.
     */
    private ArrayList<String> nombres;
    /**
     * Coleccion de puntuaciones ordenadas.
     */
    private ArrayList<String> puntos;


    /**
     * @param context Contexto en el que se instancia esta clase.
     * @param factory Factory de cursores, puede ser null.
     * @param version Version de la base de datos.
     */
    public BaseDatos(Context context, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, "Records", factory, version);
        bd = getWritableDatabase();
        nombres = new ArrayList();
        puntos = new ArrayList();
    }


    /**
     * Crea la tabla puntuaciones.
     */
    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(
                "CREATE TABLE Puntuaciones (" +
                        "ID INTEGER primary key autoincrement," +
                        "Puntuacion INTEGER," +
                        "Nombre TEXT)"
        );
    }

    /**
     * Crea la tabla puntuaciones si no existe.
     */
    @Override
    public void onUpgrade(SQLiteDatabase database, int oldV, int newV) {
        database.execSQL(
                "CREATE TABLE IF NOT EXISTS Puntuaciones (" +
                        "ID INTEGER primary key autoincrement," +
                        "Puntuacion INTEGER," +
                        "Nombre TEXT)"
        );
    }


    /**
     * Introduce una nueva puntuacion en la BD.
     *
     * @param nombre     Nombre del jugador.
     * @param puntuacion Puntuacion obtenida.
     */
    public void insertarPuntuacion(String nombre, int puntuacion) {
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("puntuacion", puntuacion);
        bd.insert("Puntuaciones", "nombre, puntuacion", cv);
    }


    /**
     * Actualiza las listas de nombres y puntuaciones segun la base de datos.
     */
    public void consultar() {
        Cursor cursor = bd.rawQuery(
                "SELECT Nombre, Puntuacion " +
                        "FROM Puntuaciones " +
                        "ORDER BY Puntuacion DESC",
                null);

        while (cursor.moveToNext()) {
            nombres.add(cursor.getString(cursor.getColumnIndex("Nombre")));
            puntos.add("" + cursor.getInt(cursor.getColumnIndex("Puntuacion")));
        }

        cursor.close();
    }

    /**
     * @return Una lista con los nombre de jugador de la base de datos ordenados de mayor a menor
     * puntuacion.
     */
    public ArrayList<String> getNombres() {
        return nombres;
    }

    /**
     * @return Una lista las puntuaciones de la base de datos ordenados de mayor a menor.
     */
    public ArrayList<String> getPuntos() {
        return puntos;
    }
}
