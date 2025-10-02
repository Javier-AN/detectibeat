package com.javier.detectibeat.escenas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;

import com.javier.detectibeat.R;

/**
 * Escena inicial de la aplicacion, en la que se muestra el titulo, una imagen del protagonista y
 * una indicacion sobre la orientacion de la pantalla.
 *
 * @author Javier AN
 */

public class EscenaPulsa extends Escena {

    /**
     * Imagen con el titulo del juego.
     */
    private Bitmap titulo;

    /**
     * Imagenes de los dos dibujos del protagonista.
     */
    private Bitmap dbpensando, dblotengo;

    /**
     * Imagen del protagonista que se debe mostrar (una de las anteriores).
     */
    private Bitmap dibujoActual;

    /**
     * Fase de la animacion en la que esta.
     */
    private int animacion;

    /**
     * Velocidad a la que se mueven los elementos animados.
     */
    private int velocidad;

    /**
     * Posiciones del titulo.
     */
    private int posicionTitulo;
    /**
     * Posiciones del dibujo.
     */
    private int posicionDb;

    /**
     * Temporizador para hacer una pausa antes de las animaciones.
     */
    private int espera;

    /**
     * Temporizador para hacer que el texto inicial parpadee.
     */
    private int parpadeo;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     */
    public EscenaPulsa(Context context, int anchoPantalla, int altoPantalla) {
        super(context, anchoPantalla, altoPantalla, eEscena.PULSA);

        titulo = Bitmap.createScaledBitmap(getImagen(R.drawable.titulo), getPixels(24.18f), getPixels(6.96f), false);
        dbpensando = Bitmap.createScaledBitmap(getImagen(R.drawable.dbpensando), getPixels(10.6f), getPixels(17), false);
        dblotengo = Bitmap.createScaledBitmap(getImagen(R.drawable.dblotengo), getPixels(14.4f), getPixels(19.4f), false);
        dibujoActual = dbpensando;

        animacion = 0;
        velocidad = 0;
        posicionDb = getPixels(11);
        posicionTitulo = -titulo.getHeight();
        espera = 0;
        parpadeo = 0;
    }


    /**
     * Gestiona las pulsaciones en pantalla. Activa la animacion anterior al cambio de escena al
     * pulsar con un dedo.
     *
     * @param motionEvent Objeto con informacion acerca de la pulsacion.
     */
    @Override
    public void onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getActionMasked() == MotionEvent.ACTION_DOWN
                && animacion == 0) {
            // Inicia la animacion
            animacion = 1;
            dibujoActual = dblotengo;
        }
    }


    /**
     * Recalcula la posicion de los elementos segun una animacion programada.
     */
    @Override
    public void actualizarFisica() {
        switch (animacion) {
            case 0:
                // Parpadea el texto
                parpadeo++;
                break;
            case 1:
                // Hace una pausa
                espera++;
                if (espera > 30) {
                    animacion = 2;
                }
                break;
            case 2:
                // Mueve el dibujo hacia la izquierda hasta que desaparece
                int aceleracion = -(getPixels(0.1f) == 0 ? 1 : getPixels(0.1f));
                velocidad += aceleracion;
                int maxima = posicionDb + dblotengo.getWidth() < getPixels(1.5f) ?
                        posicionDb + dblotengo.getWidth() + 1 : getPixels(1.5f);
                velocidad = velocidad > -maxima ? velocidad : -maxima;
                posicionDb += velocidad;
                if (posicionDb + dblotengo.getWidth() < 0) {
                    animacion = 3;
                }
                break;
            case 3:
                // Baja el titulo hasta que esta en su sitio
                velocidad = getPixels(0.3f) == 0 ? 1 : getPixels(0.3f);
                posicionTitulo += velocidad;
                if (posicionTitulo >= getPixels(1)) {
                    posicionTitulo = getPixels(1);
                    tipo = eEscena.MENU;
                }
                break;
        }
    }

    /**
     * Dibuja en pantalla todos los elementos (textos indicativos, dibujos y el titulo).
     *
     * @param canvas Canvas en el que se pinta.
     */
    @Override
    public void dibujar(Canvas canvas) {
        super.dibujar(canvas);

        // Muestra el titulo y el dibujo
        canvas.drawBitmap(dibujoActual, posicionDb, getPixels(7.5f), null);
        canvas.drawBitmap(titulo,
                (anchoPantalla - titulo.getWidth()) / 2, posicionTitulo, null);

        // Al inicio, muestra el texto
        if (animacion == 0) {
            canvas.drawText(getString(R.string.rotate),
                    getPixels(33), getPixels(10.5f), textoNormal);
            canvas.drawText(getString(R.string.landscape),
                    getPixels(33), getPixels(12.5f), textoNormal);
            // Este texto parpadea
            if (parpadeo % 90 < 60) {
                canvas.drawText(getString(R.string.touch),
                        anchoPantalla / 2, getPixels(4), textoMayus);
            }
        }
    }

}
