package com.javier.detectibeat.escenas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;

import com.javier.detectibeat.BaseDatos;
import com.javier.detectibeat.R;
import com.javier.detectibeat.elementos.Boton;

import java.util.ArrayList;

/**
 * Escena que muestra las mejores puntuaciones recogidas en la base de datos
 *
 * @author Javier AN
 */

public class EscenaRecords extends Escena {

    /**
     * Imagen de titulo.
     */
    private Bitmap titulo;
    /**
     * Imagen de la corona que se muestra encima del primer puesto.
     */
    private Bitmap corona;
    /**
     * Boton para volver al menu.
     */
    private Boton btnSalir;
    /**
     * Nombres de los jugadores ordenados por mejor puntuacion.
     */
    private ArrayList<String> nombres;
    /**
     * Puntuaciones ordenadas.
     */
    private ArrayList<String> puntos;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     */
    public EscenaRecords(Context context, int anchoPantalla, int altoPantalla) {
        super(context, anchoPantalla, altoPantalla, eEscena.RECORDS);

        titulo = Bitmap.createScaledBitmap(getImagen(R.drawable.titulo),
                getPixels(24.18f), getPixels(6.96f), false);
        btnSalir = new Boton(getImagen(R.drawable.botonmicro), "x",
                getPixels(2.25f), getPixels(3),
                anchoPantalla - getPixels(3), 0, textoNormal);
        corona = Bitmap.createScaledBitmap(getImagen(R.drawable.corona),
                getPixels(1.25f), getPixels(1), false);

        BaseDatos bd = new BaseDatos(context, null, 1);
        bd.consultar();
        nombres = bd.getNombres();
        puntos = bd.getPuntos();
    }


    /**
     * Gestiona las pulsaciones en pantalla. Vuelve al menu si se pulsa el Boton salir.
     *
     * @param motionEvent Objeto con informacion acerca de la pulsacion.
     */
    @Override
    public void onTouchEvent(MotionEvent motionEvent) {
        int action = motionEvent.getActionMasked();
        int index = motionEvent.getActionIndex();
        int x = (int) motionEvent.getX(index);
        int y = (int) motionEvent.getY(index);
        if (action == MotionEvent.ACTION_DOWN && btnSalir.contains(x,y)) {
            tipo = eEscena.MENU;
        }
    }


    /**
     * Dibuja en pantalla todos los elementos (el titulo del juego, las mejores puntuaciones y el
     * boton para volver al menu).
     *
     * @param canvas Canvas en el que se pinta.
     */
    @Override
    public void dibujar(Canvas canvas) {
        super.dibujar(canvas);
        canvas.drawBitmap(titulo,
                (anchoPantalla - titulo.getWidth()) / 2, getPixels(1), null);

        if (!nombres.isEmpty()) {
            canvas.drawText(1 + ". " + nombres.get(0),
                    anchoPantalla / 2, getPixels(11), textoNormal);
            canvas.drawText(puntos.get(0),
                    anchoPantalla / 2, getPixels(14), textoMayus);
            canvas.drawBitmap(corona,
                    anchoPantalla / 2 + getPixels(2), getPixels( 8.25f), null);

            int max = nombres.size() > 5 ? 5 : nombres.size();
            int posicionX, posicionY;
            for (int i = 1; i < max; i++) {
                posicionX = i % 2 == 1 ? anchoPantalla / 4 : anchoPantalla * 3 / 4;
                posicionY = i % 2 == 1 ?
                        getPixels(i * 3 + 13.5f) : getPixels((i - 1) * 3 + 13.5f);
                canvas.drawText((i + 1) + ". " + nombres.get(i),
                        posicionX, posicionY, textoNormal);
                canvas.drawText(puntos.get(i),
                        posicionX, posicionY + getPixels(3), textoMayus);
            }
        } else {
            // Si no hay ninguna puntuacion muestra un mensaje avisando al respecto
            canvas.drawText(getString(R.string.emptyrecords),
                    anchoPantalla / 2, altoPantalla / 2, textoMayus);
        }

        btnSalir.dibujar(canvas);
    }
}
