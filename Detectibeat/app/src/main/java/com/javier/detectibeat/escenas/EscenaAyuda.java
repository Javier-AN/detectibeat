package com.javier.detectibeat.escenas;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;

import com.javier.detectibeat.R;
import com.javier.detectibeat.elementos.Boton;
import com.javier.detectibeat.elementos.Disparo;
import com.javier.detectibeat.elementos.Enemigo;
import com.javier.detectibeat.elementos.Fondo;
import com.javier.detectibeat.elementos.Protagonista;

import java.util.ArrayList;

/**
 * Esta Escena es similar a la EscenaJugando, pero mucho mas simple. Consiste en un tutorial sobre
 * como jugar.
 *
 * @author Javier AN
 */

public class EscenaAyuda extends Escena {

    /**
     * Sucesion de pasos del tutorial.
     */
    private enum ePaso {
        PULSAVOLAR,
        VOLANDO,
        PULSADISPARAR,
        DISPARANDO,
        FIN,
        INTENTALO
    }

    /**
     * Paso actual.
     */
    private ePaso paso;

    /**
     * Botones para manejar al personaje.
     */
    private Rect btnVolar, btnDisparar;
    /**
     * Boton para volver al menu.
     */
    private Boton btnSalir;
    /**
     * Indice del dedo que se esta usando para volar.
     */
    private int dedoVolar;

    /**
     * Personaje que controla el usuario.
     */
    private Protagonista prota;
    /**
     * Enemigo.
     */
    private Enemigo enemigo;
    /**
     * Array con los fondos que realizan el efecto parallax.
     */
    private Fondo[] parallax;
    /**
     * Disparos.
     */
    private ArrayList<Disparo> disparos;

    /**
     * Filtros de distintos colores para destacar u oscurecer zonas de la pantalla.
     */
    private Bitmap filtroRojo, filtroVerde, filtroOscuro;
    /**
     * Formato del texto del tutorial.
     */
    private Paint paintTxt;

    /**
     * Temporizador.
     */
    private int contador;

    private int sizeBala, velocidadBala;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     */
    public EscenaAyuda(Context context, int anchoPantalla, int altoPantalla) {
        super(context, anchoPantalla, altoPantalla, eEscena.AYUDA);

        paso = ePaso.PULSAVOLAR;
        contador = 0;
        dedoVolar = -1;
        disparos = new ArrayList();

        // Obtiene los datos de las SharedPreferences
        SharedPreferences preferencias = context.getSharedPreferences(
                "Detectibeat", Context.MODE_PRIVATE);

        // Los botones volar y disparar son simples Rects (mitad de la pantalla cada uno)
        btnVolar = new Rect(0, 0, anchoPantalla / 2, altoPantalla);
        btnDisparar = new Rect(anchoPantalla / 2, 0, anchoPantalla, altoPantalla);

        // Botones
        btnSalir = new Boton(getImagen(R.drawable.botonmicro), "x",
                getPixels(2.25f), getPixels(3),
                anchoPantalla - getPixels(3), 0, textoNormal);

        // Personaje
        prota = new Protagonista(getImagen(R.drawable.prota), 2,
                anchoPantalla / 5, altoPantalla * 2 / 5, altoPantalla / 8);
        sizeBala = prota.getAlto() / 4;
        velocidadBala = getPixels(0.4f);

        // Enemigo
        enemigo = new Enemigo(getImagen(R.drawable.silencio_negra), 2,
                anchoPantalla * 4 / 5, altoPantalla * 2 / 5,
                getPixels(4), 0, 2, 10);
        reinciar();

        // Fondos parallax
        parallax = new Fondo[3];
        parallax[0] = new Fondo(getImagen(R.drawable.fondo0), getPixels(0.01f),
                getPixels(7.5f), getPixels(1));
        parallax[1] = new Fondo(getImagen(R.drawable.fondo1), getPixels(0.05f),
                getPixels(18.75f), getPixels(9.5f));
        parallax[2] = new Fondo(getImagen(R.drawable.fondo2), getPixels(0.15f),
                getPixels(16.25f), getPixels(10.75f));

        // El filtro para oscurecer cuando está pausado
        filtroOscuro = Bitmap.createScaledBitmap(getImagen(R.drawable.filtro),
                anchoPantalla, altoPantalla, false);
        filtroVerde = Bitmap.createScaledBitmap(getImagen(R.drawable.filtroverde),
                anchoPantalla / 2, altoPantalla, false);
        filtroRojo = Bitmap.createScaledBitmap(getImagen(R.drawable.filtrorojo),
                anchoPantalla / 2, altoPantalla, false);

        // La fuente para el texto
        paintTxt = new Paint(textoNormal);
        paintTxt.setColor(Color.BLACK);
        paintTxt.setTextSize(getPixels(2.5f));
    }


    /**
     * Recalcula las posiciones y caracteristicas de los elementos en pantalla si es necesario
     * (si no esta pausado).
     */
    @Override
    public void actualizarFisica() {
        if (paso == ePaso.VOLANDO || paso == ePaso.DISPARANDO) {
            for (Fondo fondo : parallax) {
                fondo.actualizarFisica();
            }
            prota.actualizarFisica();
            enemigo.actualizarFisica();
            for (Disparo disparo : disparos) {
                disparo.actualizarFisica();
                disparo.actualizaFrame();
            }
            detectarColisiones();
            eliminarMuertos();

            contador++;
            if (paso == ePaso.VOLANDO && contador == 500) {
                reinciar();
                paso = ePaso.PULSADISPARAR;
            }
        }
    }

    /**
     * Dibuja en pantalla todos los elementos (fondos, personaje, botones, etc).
     *
     * @param canvas Canvas en el que se pinta.
     */
    @Override
    public void dibujar(Canvas canvas) {
        canvas.drawColor(Color.parseColor("#add8db"));

        // Elementos del juego
        for (Fondo fondo : parallax) {
            fondo.dibujar(canvas);
        }
        for (Disparo disparo : disparos) {
            disparo.dibujar(canvas);
        }
        prota.dibujar(canvas);

        switch (paso) {
            case PULSAVOLAR:
                canvas.drawBitmap(filtroVerde, 0, 0, null);
                canvas.drawBitmap(filtroRojo, anchoPantalla / 2, 0, null);
                canvas.drawText(getString(R.string.helpfly1),
                        anchoPantalla / 2, altoPantalla * 2 / 5, paintTxt);
                canvas.drawText(getString(R.string.helpfly2),
                        anchoPantalla / 2, altoPantalla * 3 / 5, paintTxt);
                break;
            case PULSADISPARAR:
                canvas.drawBitmap(filtroRojo, 0, 0, null);
                canvas.drawBitmap(filtroVerde, anchoPantalla / 2, 0, null);
                canvas.drawText(getString(R.string.helpshot1),
                        anchoPantalla / 2, altoPantalla * 2 / 5, paintTxt);
                canvas.drawText(getString(R.string.helpshot2),
                        anchoPantalla / 2, altoPantalla * 3 / 5, paintTxt);
                break;
            case DISPARANDO:
                enemigo.dibujar(canvas);
                break;
            case INTENTALO:
                canvas.drawBitmap(filtroOscuro, 0, 0, null);
                canvas.drawText(getString(R.string.helpagain),
                        anchoPantalla / 2, altoPantalla / 2, paintTxt);
                break;
            case FIN:
                canvas.drawBitmap(filtroOscuro, 0, 0, null);
                canvas.drawText(getString(R.string.helpend1),
                        anchoPantalla / 2, altoPantalla * 2 / 5, paintTxt);
                canvas.drawText(getString(R.string.helpend2),
                        anchoPantalla / 2, altoPantalla * 3 / 5, paintTxt);
                break;
        }

        btnSalir.dibujar(canvas);
    }


    /**
     * Gestiona las pulsaciones en pantalla permitiendo multitouch mientras se juega, pero no
     * mientras se dan instrucciones.
     *
     * @param motionEvent Objeto con informacion acerca de la pulsacion.
     */
    @Override
    public void onTouchEvent(MotionEvent motionEvent) {
        // Guardo los datos que me interesan en variables
        int action = motionEvent.getActionMasked();
        int index = motionEvent.getActionIndex();
        int x = (int) motionEvent.getX(index);
        int y = (int) motionEvent.getY(index);

        // El funcionamiento es muy similar al del de la clase EscenaJugando, en la cual esta
        // explicado detalladamente.
        if (paso == ePaso.VOLANDO || paso == ePaso.DISPARANDO) {
            onTouchEventJugando(action, index, x, y);
        } else {
            onTouchEventPausa(action, x, y);
        }
    }

    /**
     * Gestiona las pulsaciones durante el juego. Crea disparos, vuela/deja de hacerlo o sale del
     * juego.
     *
     * @param action Accion realizada.
     * @param index  Indice del dedo.
     * @param x      Posicion X.
     * @param y      Posicion Y.
     */
    private void onTouchEventJugando(int action, int index, int x, int y) {
        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (btnVolar.contains(x, y) && dedoVolar == -1) {
                    dedoVolar = index;
                    prota.setVolando(true);
                } else if (btnSalir.contains(x, y)) {
                    tipo = eEscena.MENU;
                } else if (btnDisparar.contains(x, y)) {
                    if (index <= dedoVolar) {
                        dedoVolar++;
                    }
                    if (paso == ePaso.DISPARANDO) {
                        disparos.add(new Disparo(getImagen(R.drawable.disparo), 1,
                                prota.getPosicionX(), prota.getPosicionY(),
                                sizeBala, velocidadBala));
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (index == dedoVolar) {
                    prota.setVolando(false);
                    dedoVolar = -1;
                } else if (index < dedoVolar) {
                    dedoVolar--;
                }
                break;
        }
    }

    /**
     * Gestiona las pulsaciones durante las explicaciones. Pasa al siguiente paso o sale del juego.
     *
     * @param action Accion realizada.
     * @param x      Posicion X.
     * @param y      Posicion Y.
     */
    private void onTouchEventPausa(int action, int x, int y) {
        if (action == MotionEvent.ACTION_DOWN) {
            if (btnSalir.contains(x, y)) {
                tipo = eEscena.MENU;
            } else {
                switch (paso) {
                    case PULSAVOLAR:
                        if (btnVolar.contains(x, y))
                            paso = ePaso.VOLANDO;
                        break;
                    case PULSADISPARAR:
                        if (btnDisparar.contains(x, y))
                            paso = ePaso.DISPARANDO;
                        break;
                    case INTENTALO:
                        paso = ePaso.PULSAVOLAR;
                        break;
                    case FIN:
                        tipo = eEscena.MENU;
                        break;
                }
            }
        }
    }


    /**
     * Elimina enemigos y disparos, resetea el personaje y la puntuación a los valores iniciales
     * y pone el juego en el estado inicial.
     */
    private void reinciar() {
        enemigo.setVida(2);
        disparos.clear();
        prota.setPosicionY(anchoPantalla / 5);
        prota.setVolando(false);
        prota.setVelocidad(-getPixels(0.5f));
        prota.actualizaFrame();
        dedoVolar = -1;
        contador = 0;
    }


    /**
     * Comprueba si hay colisiones entre los distintos elementos en pantalla.
     * Indica que se ha perdido si el protagonista colisiona.
     * Resta vida al enemigo si colisionan con un disparo y elimina el disparo.
     */
    private void detectarColisiones() {
        // Colisiones del protagonista
        if (prota.getHitbox().contains(prota.getPosicionX(), 0) ||
                prota.getHitbox().contains(prota.getPosicionX(), altoPantalla)) {
            reinciar();
            paso = ePaso.INTENTALO;
        }
        // Colisiones de los disparos
        for (int i = disparos.size() - 1; i >= 0; i--) {
            Disparo d = disparos.get(i);
            if (Rect.intersects(enemigo.getHitbox(), d.getHitbox())) {
                enemigo.restarVida();
                disparos.remove(d);
            }
        }

    }


    /**
     * Elimina a los disparos y enemigos que ya no estan en pantalla y a los enemigos a los que no
     * les queda vida.
     */
    private void eliminarMuertos() {
        if (enemigo.getVida() == 0) {
            paso = ePaso.FIN;
        }
        for (int i = disparos.size() - 1; i >= 0; i--) {
            Disparo d = disparos.get(i);
            if (d.getPosicionX() > anchoPantalla) {
                disparos.remove(d);
            }
        }
    }

}