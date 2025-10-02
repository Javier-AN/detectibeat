package com.javier.detectibeat.escenas;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.view.MotionEvent;

import com.javier.detectibeat.BaseDatos;
import com.javier.detectibeat.R;
import com.javier.detectibeat.elementos.Boton;
import com.javier.detectibeat.elementos.Disparo;
import com.javier.detectibeat.elementos.Enemigo;
import com.javier.detectibeat.elementos.Fondo;
import com.javier.detectibeat.elementos.Protagonista;

import java.util.ArrayList;
import java.util.Random;

/**
 * Escena del juego propiamente dicho. Muestra un fondo, un personaje que maneja el usuario,
 * enemigos generados aleatoriamente, etc. Tiene diferentes estados.
 *
 * @author Javier AN
 */
public class EscenaJugando extends Escena {

    /**
     * Enumerado de los posibles estados en los que puede estar esta escena.
     */
    public enum eEstado {
        INICIO,
        JUGANDO,
        PAUSA,
        FIN
    }

    /**
     * Estado actual del juego.
     */
    private eEstado estado;

    /**
     * Controles del peersonaje.
     */
    private Rect btnVolar, btnDisparar;
    /**
     * Boton de pausa.
     */
    private Boton btnPausa;
    /**
     * Botones que se muestran cuando el juego esta pausado.
     */
    private Boton btnVolver, btnContinuar;
    /**
     * Indice del dedo que se esta usando para volar.
     */
    private int dedoVolar;


    /**
     * Personaje que controla el usuario.
     */
    private Protagonista prota;
    /**
     * Array con los fondos que realizan el efecto parallax.
     */
    private Fondo[] parallax;
    /**
     * Coleccion de enemigos.
     */
    private ArrayList<Enemigo> enemigos;
    /**
     * Coleccion de disparos.
     */
    private ArrayList<Disparo> disparos;
    /**
     * Numero de disparos disponibles.
     */
    private int cargador;
    /**
     * Numero maximo de disparos disponibles.
     */
    private int capacidadCargador;
    /**
     * Imagen de la bala.
     */
    private Bitmap imagenBala;

    /**
     * Filtro que oscurece la pantalla.
     */
    private Bitmap filtro;
    /**
     * Color de fondo.
     */
    private int colorFondo;
    /**
     * Fuente que se usa para escribir la puntuacion mientras se juega.
     */
    private Paint paintPuntuacion;
    /**
     * Fuente que se usa para escribir la puntuacion final al perder.
     */
    private Paint paintPuntuacionMayus;

    /**
     * Nombre del jugador, tomado de las preferencias.
     */
    private String nombreJugador;
    /**
     * Puntacion de la partida.
     */
    private int puntuacion;
    /**
     * Temporizador.
     */
    private int contador;
    /**
     * Lo contrario a dificultad, ya que va reduciendose.
     */
    private int facilidad;

    /**
     * Se usa para generar enemigos de forma aleatoria.
     */
    private Random random;

    /**
     * Gestor de sonidos.
     */
    private SoundPool sonido;
    /**
     * Sonido que se reproduce al disparar.
     */
    private int sonidoDisparo;

    /**
     * Dimensiones de los disparos.
     */
    private int sizeBala;
    /**
     * Velocidad de los disparos.
     */
    private int velocidadBala;

    /**
     * Indica si esta activado el modo noche en las preferencias.
     */
    private Boolean modoNoche;
    /**
     * Indica si estan activados los efectos de sonido en las preferencias.
     */
    private Boolean efectoSonido;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     */
    public EscenaJugando(Context context, int anchoPantalla, int altoPantalla) {
        super(context, anchoPantalla, altoPantalla, eEscena.JUGANDO);

        estado = eEstado.INICIO;
        puntuacion = 0;
        contador = 0;
        facilidad = 100;
        dedoVolar = -1;
        colorFondo = Color.parseColor("#add8db");
        random = new Random();
        enemigos = new ArrayList();
        disparos = new ArrayList();
        capacidadCargador = 5;
        cargador = capacidadCargador;

        // Fuentes (pueden cambiar de color)
        paintPuntuacion = new Paint(textoNormal);
        paintPuntuacionMayus = new Paint(textoMayus);


        // Obtiene los datos de las SharedPreferences
        SharedPreferences preferencias = context.getSharedPreferences(
                "Detectibeat", Context.MODE_PRIVATE);
        nombreJugador = preferencias.getString("nombrejugador", "AAAAAA");
        modoNoche = preferencias.getBoolean("modonoche", true);
        efectoSonido = preferencias.getBoolean("efectosonido", true);

        // Los botones volar y disparar son simples Rects (mitad de la pantalla cada uno)
        btnVolar = new Rect(0, 0, anchoPantalla / 2, altoPantalla);
        btnDisparar = new Rect(anchoPantalla / 2, 0, anchoPantalla, altoPantalla);

        // Botones
        btnPausa = new Boton(getImagen(R.drawable.botonmicro), "||",
                getPixels(2.25f), getPixels(3),
                anchoPantalla - getPixels(3), 0, textoNormal);
        btnContinuar = new Boton(getImagen(R.drawable.botongrande), getString(R.string.resume),
                getPixels(4), getPixels(30),
                getPixels(9), getPixels(12), textoNormal);
        btnVolver = new Boton(getImagen(R.drawable.botongrande), getString(R.string.back),
                getPixels(4), getPixels(30),
                getPixels(9), getPixels(17), textoNormal);

        // Personaje
        prota = new Protagonista(getImagen(R.drawable.prota), 2,
                anchoPantalla / 5, altoPantalla * 2 / 5, altoPantalla / 8);
        sizeBala = prota.getAlto() / 4;
        velocidadBala = getPixels(0.4f);

        // Fondos parallax
        parallax = new Fondo[3];
        parallax[0] = new Fondo(getImagen(R.drawable.fondo0), getPixels(0.01f),
                getPixels(5), getPixels(1));
        parallax[1] = new Fondo(getImagen(R.drawable.fondo1),
                getPixels(0.05f) == 1 ? 2 : getPixels(0.05f),
                getPixels(18.75f), getPixels(8.25f));
        parallax[2] = new Fondo(getImagen(R.drawable.fondo2),
                getPixels(0.15f) == 1 ? 3 : getPixels(0.15f),
                getPixels(16.25f), getPixels(10.75f));

        // El icono de bala del cargador
        imagenBala = Bitmap.createScaledBitmap(getImagen(R.drawable.disparo),
                getPixels(1), getPixels(1), false);

        // El filtro para oscurecer cuando está pausado
        filtro = Bitmap.createScaledBitmap(getImagen(R.drawable.filtro),
                anchoPantalla, altoPantalla, false);

        // SoundPool para el sonido de los disparos
        SoundPool.Builder spb = new SoundPool.Builder();
        spb.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
        spb.setMaxStreams(5);
        sonido = spb.build();
        sonidoDisparo = sonido.load(context, R.raw.sonido_disparo, 1);
    }


    /**
     * Recalcula las posiciones y caracteristicas de los elementos en pantalla, genera enemigos, etc
     * si es necesario (si no esta pausado).
     */
    @Override
    public void actualizarFisica() {
        switch (estado) {
            case JUGANDO:
                prota.actualizarFisica();
                generarEnemigos();
                for (Enemigo enemigo : enemigos) {
                    enemigo.actualizarFisica();
                }
                for (Disparo disparo : disparos) {
                    disparo.actualizarFisica();
                    disparo.actualizaFrame();
                }
                detectarColisiones();
                eliminarMuertos();

                // Puntuacion y cargador
                contador++;
                if (contador % 5 == 0) {
                    puntuacion++;
                    if (puntuacion % 15 == 0) facilidad--;
                    if (puntuacion != 0 && puntuacion % 500 == 0) {
                        // Cada 500 puntos se aumenta el tamano del cargador
                        capacidadCargador++;
                    }
                }
                if (contador % 100 == 0 && cargador < capacidadCargador) {
                    // Se recarga una bala cada cierto tiempo
                    cargador++;
                }
            case INICIO:
                // Al inicio sólo se mueve el fondo
                for (Fondo fondo : parallax) {
                    fondo.actualizarFisica();
                }
                break;
        }
        // Si está pausado no actualiza la física
    }

    /**
     * Dibuja en pantalla todos los elementos (fondos, personaje, enemigos, botones, etc).
     *
     * @param canvas Canvas en el que se pinta.
     */
    @Override
    public void dibujar(Canvas canvas) {
        canvas.drawColor(colorFondo);

        // Elementos del juego
        for (Fondo fondo : parallax) {
            fondo.dibujar(canvas);
        }
        for (Enemigo enemigo : enemigos) {
            enemigo.dibujar(canvas);
        }
        for (Disparo disparo : disparos) {
            disparo.dibujar(canvas);
        }
        prota.dibujar(canvas);

        // Cargador
        for (int i = 0; i < cargador; i++) {
            canvas.drawBitmap(imagenBala, getPixels(2), getPixels(2 + i * 2), null);
        }

        // La puntuación
        if (estado != eEstado.FIN)
            canvas.drawText(getString(R.string.score) + ": " + puntuacion,
                    anchoPantalla / 2, getPixels(2), paintPuntuacion);

        // Si está pausado dibuja un filtro semitransparente que oscurece la pantalla
        // para dibujar encima los botones después
        if (estado == eEstado.PAUSA || estado == eEstado.FIN)
            canvas.drawBitmap(filtro, 0, 0, null);

        // Si el juego terminó, la puntuación se muetsra más grande junto al nombre
        if (estado == eEstado.FIN) {
            canvas.drawText(getString(R.string.score) + ":",
                    anchoPantalla / 2, getPixels(3), paintPuntuacion);
            canvas.drawText(puntuacion + "",
                    anchoPantalla / 2, getPixels(6f), paintPuntuacionMayus);
            canvas.drawText(nombreJugador,
                    anchoPantalla / 2, getPixels(8f), paintPuntuacion);
        }

        // Botones y texto
        switch (estado) {
            case INICIO:
                canvas.drawText(getString(R.string.touch),
                        anchoPantalla / 2, altoPantalla * 4 / 5, textoMayus);
                break;
            case JUGANDO:
                btnPausa.dibujar(canvas);
                break;
            case PAUSA:
            case FIN:
                btnVolver.dibujar(canvas);
                btnContinuar.dibujar(canvas);
                break;
        }

    }


    /**
     * Gestiona las pulsaciones en pantalla permitiendo multitouch mientras se juega, pero no en
     * pausa.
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

        // Gestiono la pulsación de forma distinta dependiendo de si el juego está pausado o no
        switch (estado) {
            case INICIO:
            case JUGANDO:
                onTouchEventJugando(action, index, x, y);
                break;
            case PAUSA:
            case FIN:
                onTouchEventPausa(action, index, x, y);
                break;
        }
    }

    /**
     * Gestiona las pulsaciones durante el juego. Crea disparos, vuela/deja de hacerlo o pone el
     * juego en pausa.
     *
     * @param action Accion realizada.
     * @param index  Indice del dedo.
     * @param x      Posicion X.
     * @param y      Posicion Y.
     */
    private void onTouchEventJugando(int action, int index, int x, int y) {
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                // El juego no empieza hasta que tocas la pantalla
                estado = eEstado.JUGANDO;
            case MotionEvent.ACTION_POINTER_DOWN:
                if (btnVolar.contains(x, y) && dedoVolar == -1) {
                    // Si se pulsa volar, se guarda el index del dedo para saber cuando se levanta
                    dedoVolar = index;
                    prota.setVolando(true);
                } else if (btnPausa.contains(x, y)) {
                    estado = eEstado.PAUSA;
                    // Reseteo el dedoVolar si se pausa el juego
                    dedoVolar = -1;
                    prota.setVolando(false);
                } else if (btnDisparar.contains(x, y)) {
                    if (index <= dedoVolar) {
                        // Cuando se levanta un dedo, se resta 1 al index de todos los que se
                        // pulsaron depués de este, cuando vuelve a tocar la pantalla, se le suma
                        // de nuevo.
                        dedoVolar++;
                    }
                    if (cargador > 0) {
                        disparos.add(new Disparo(getImagen(R.drawable.disparo), 1,
                                prota.getPosicionX(), prota.getPosicionY(),
                                sizeBala, velocidadBala));
                        cargador--;
                        if (efectoSonido) {
                            sonido.play(sonidoDisparo, 1, 1, 1, 0, 1);
                        }
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (index == dedoVolar) {
                    prota.setVolando(false);
                    // Cuando se levanta el dedoVolar, lo reseteo.
                    dedoVolar = -1;
                } else if (index < dedoVolar) {
                    // Cuando se levanta un dedo, se resta 1 al index de todos los que se pulsaron
                    // depués de este, cuando vuelve a tocar la pantalla, se le suma de nuevo.
                    dedoVolar--;
                }
                break;
        }
    }

    /**
     * Gestiona las pulsaciones cuando el juego esta pausado. Indica que se debe volver al menu o
     * vuelve al estado normal del juego.
     *
     * @param action Accion realizada.
     * @param index  Indice del dedo.
     * @param x      Posicion X.
     * @param y      Posicion Y.
     */
    private void onTouchEventPausa(int action, int index, int x, int y) {
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                // Cuando se pulsa sobre un botón, lo remarco poniendo su texto en negrita
                if (btnVolver.contains(x, y)) {
                    btnVolver.setBold(true);
                }
                if (btnContinuar.contains(x, y)) {
                    btnContinuar.setBold(true);
                }
                break;
            case MotionEvent.ACTION_UP:
                // Cuando se levanta el dedo Y había un botón resaltado:
                // - Si se levanta sobre este botón, se realiza la acción
                // - Si se levanta fuera de este botón, solo deja de resaltarse
                if (btnVolver.isTxtBold()) {
                    btnVolver.setBold(false);
                    if (btnVolver.contains(x, y)) {
                        tipo = eEscena.MENU;
                    }
                }
                if (btnContinuar.isTxtBold()) {
                    btnContinuar.setBold(false);
                    if (btnContinuar.contains(x, y)) {
                        if (estado == eEstado.PAUSA) {
                            estado = eEstado.JUGANDO;
                        } else if (estado == eEstado.FIN) {
                            reinciar();
                        }
                        btnVolver.setBold(false);
                    }
                }
                break;
        }
    }

    /**
     * Cambia el fondo a uno claro u oscuro para un efecto dia/noche. Solo se hace de noche si el
     * sensor detecta proximidad y si el modo noche esta activado.
     *
     * @param b True si se detecta proximidad, false si no.
     */
    @Override
    public void onProximity(Boolean b) {
        if (b && modoNoche) {
            colorFondo = Color.parseColor("#423663");
            paintPuntuacion.setColor(Color.WHITE);
            paintPuntuacionMayus.setColor(Color.WHITE);
        } else {
            colorFondo = Color.parseColor("#add8db");
            paintPuntuacion.setColor(Color.BLACK);
            paintPuntuacionMayus.setColor(Color.BLACK);
        }
    }

    /**
     * Gestiona la pulsacion en el boton retroceso. Si se esta jugando, pausa el juego, y si ya esta
     * pausado, vuelve al menu.
     */
    @Override
    public void onBackPressed() {
        switch (estado) {
            case INICIO:
            case JUGANDO:
                estado = eEstado.PAUSA;
                break;
            case PAUSA:
            case FIN:
                tipo = eEscena.MENU;
                break;
        }
    }


    /**
     * Elimina enemigos y disparos, resetea el personaje y la puntuación a los valores iniciales
     * y pone el juego en el estado inicial.
     */
    public void reinciar() {
        enemigos.clear();
        disparos.clear();
        prota.setPosicionY(anchoPantalla / 5);
        prota.setVolando(false);
        prota.setVelocidad(0);
        prota.actualizaFrame();
        puntuacion = 0;
        facilidad = 100;
        capacidadCargador = 5;
        cargador = capacidadCargador;
        dedoVolar = -1;
        contador = 0;
        btnContinuar.setTexto(getString(R.string.resume));
        estado = eEstado.INICIO;
    }

    /**
     * Guarda la puntuación en la base de datos.
     */
    public void finDePartida() {
        btnContinuar.setTexto(getString(R.string.again));
        estado = eEstado.FIN;
        BaseDatos bd = new BaseDatos(context, null, 1);
        bd.insertarPuntuacion(nombreJugador, puntuacion);
        bd.close();
    }


    /**
     * Genera enemigos de forma aleatoria.
     */
    private void generarEnemigos() {
        int i = random.nextInt(facilidad);
        if (i == 0) {
            int j = random.nextInt(9);
            int posY = random.nextInt(altoPantalla - getPixels(1)) + getPixels(1);
            int v = getPixels(random.nextFloat() / 3);
            if (j < 5) {
                enemigos.add(new Enemigo(getImagen(R.drawable.silencio_corchea), 1,
                        anchoPantalla, posY, getPixels(3.5f), v, 1, 5));
            } else if (j < 8) {
                enemigos.add(new Enemigo(getImagen(R.drawable.silencio_negra), 2,
                        anchoPantalla, posY, getPixels(4), v, 2, 10));
            } else {
                enemigos.add(new Enemigo(getImagen(R.drawable.silencio_blanca), 2,
                        anchoPantalla, posY, getPixels(3), v, 4, 30));
            }
        }
    }


    /**
     * Comprueba si hay colisiones entre los distintos elementos en pantalla.
     * Indica que se ha perdido si el protagonista colisiona.
     * Resta vida a los enemigos que colisionan con un disparo y elimina el disparo.
     */
    private void detectarColisiones() {
        // Colisiones del protagonista
        if (prota.getHitbox().contains(prota.getPosicionX(), 0) ||
                prota.getHitbox().contains(prota.getPosicionX(), altoPantalla)) {
            finDePartida();
        }
        for (Enemigo enemigo : enemigos) {
            if (Rect.intersects(enemigo.getHitbox(), prota.getHitbox())) {
                finDePartida();
            } else {
                // Colisiones de los disparos
                for (int i = disparos.size() - 1; i >= 0; i--) {
                    Disparo d = disparos.get(i);
                    if (Rect.intersects(enemigo.getHitbox(), d.getHitbox())) {
                        enemigo.restarVida();
                        puntuacion += 5;
                        disparos.remove(d);
                    }
                }
            }
        }
    }


    /**
     * Elimina a los disparos y enemigos que ya no estan en pantalla y a los enemigos a los que no
     * les queda vida.
     */
    private void eliminarMuertos() {
        for (int i = enemigos.size() - 1; i >= 0; i--) {
            Enemigo e = enemigos.get(i);
            if (e.getPosicionX() + e.getAncho() < 0) {
                puntuacion += e.getPuntos();
                enemigos.remove(e);
            } else if (e.getVida() == 0) {
                puntuacion += e.getPuntos() * 2;
                enemigos.remove(e);
            }
        }
        for (int i = disparos.size() - 1; i >= 0; i--) {
            Disparo d = disparos.get(i);
            if (d.getPosicionX() > anchoPantalla) {
                disparos.remove(d);
            }
        }
    }


    /**
     * @return El estado en el que esta el juego.
     */
    public eEstado getEstado() {
        return estado;
    }

    /**
     * Establece el estado al que debe pasar el juego.
     *
     * @param estado Nuevo estado.
     */
    public void setEstado(eEstado estado) {
        this.estado = estado;
    }
}