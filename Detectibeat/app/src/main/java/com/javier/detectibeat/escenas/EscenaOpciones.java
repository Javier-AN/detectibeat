package com.javier.detectibeat.escenas;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;

import com.javier.detectibeat.R;
import com.javier.detectibeat.elementos.Boton;
import com.javier.detectibeat.elementos.BotonLetra;

/**
 * Esta Escena consiste en una serie de botones con los que se pueden cambiar las preferencias.
 *
 * @author Javier AN
 */
public class EscenaOpciones extends Escena {

    private SharedPreferences preferencias;
    private Bitmap botonverde, botonrojo, botonletra, titulo;

    // Array de botones para no repetir codigo
    private Boton btnSonido, btnMusica, btnNoche, btnSalir;
    private Boton[] botones;

    // Indice del boton que se esta presionando dentro del array
    private int seleccionado;

    // Seis botones-letra para elegir el nombre de jugador
    private BotonLetra[] botonesletras;

    // Las preferencias
    private Boolean efectoSonido, musica, modoNoche;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     */
    public EscenaOpciones(Context context, int anchoPantalla, int altoPantalla) {
        super(context, anchoPantalla, altoPantalla, eEscena.OPCIONES);

        preferencias = context.getSharedPreferences("Detectibeat", Context.MODE_PRIVATE);

        // La cabecera con el nombre del juego
        titulo = Bitmap.createScaledBitmap(getImagen(R.drawable.titulo),
                getPixels(24.18f), getPixels(6.96f), false);

        // Las imagenes de los botones
        botonverde = getImagen(R.drawable.botonverde);
        botonrojo = getImagen(R.drawable.botonrojo);
        botonletra = getImagen(R.drawable.botonletra);

        // Posiciones y dimensiones de los botones
        int anchoBoton = getPixels(14);
        int altoBoton = getPixels(4);
        int anchoBotonletra = getPixels(4);
        int altoBotonletra = getPixels(7);
        int posXboton1 = getPixels(2);
        int posXboton2 = getPixels(17);
        int posXboton3 = getPixels(32);
        int posXbotonletra = getPixels(9);
        int posYboton = getPixels(10);
        int posYbotonletra = getPixels(16);

        // Botones
        btnSonido = new Boton(botonverde, getString(R.string.sound), altoBoton, anchoBoton,
                posXboton1, posYboton, textoNormal);
        btnMusica = new Boton(botonverde, getString(R.string.music), altoBoton, anchoBoton,
                posXboton2, posYboton, textoNormal);
        btnNoche = new Boton(botonverde, getString(R.string.night), altoBoton, anchoBoton,
                posXboton3, posYboton, textoNormal);
        btnSalir = new Boton(getImagen(R.drawable.botonmicro), "x",
                getPixels(2.25f), getPixels(3),
                anchoPantalla - getPixels(3), 0, textoNormal);
        botones = new Boton[]{btnSonido, btnMusica, btnNoche, btnSalir};

        // Botones letra para el nombre
        botonesletras = new BotonLetra[6];
        for (int i = 0; i < botonesletras.length; i++) {
            botonesletras[i] = new BotonLetra(botonletra, 'A', altoBotonletra, anchoBotonletra,
                    posXbotonletra + getPixels(5 * i), posYbotonletra, textoNormal);
        }

        // Cargo las preferencias guardadas
        getPrefs();
    }


    /**
     * Dibuja en pantalla todos los elementos (titulo y botones).
     *
     * @param canvas Canvas en el que se pinta.
     */
    @Override
    public void dibujar(Canvas canvas) {
        super.dibujar(canvas);
        canvas.drawBitmap(titulo,
                (anchoPantalla - titulo.getWidth()) / 2, getPixels(1), null);
        for (Boton b : botones) {
            b.dibujar(canvas);
        }
        for (BotonLetra bl : botonesletras) {
            bl.dibujar(canvas);
        }
    }

    /**
     * Gestiona las pulsaciones en pantalla. Se activan / desactivan algunos botones (se cambia un
     * Boolean y cambian de color) y se accionan otros. Guarda las preferencias.
     *
     * @param motionEvent Objeto con informacion acerca de la pulsacion.
     */
    @Override
    public void onTouchEvent(MotionEvent motionEvent) {
        int action = motionEvent.getActionMasked();
        int x = (int) motionEvent.getX();
        int y = (int) motionEvent.getY();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                // Resalto el Boton presionado en negrita y guardo su indice como seleccionado
                for (int i = 0; i < botones.length; i++) {
                    if (botones[i].contains(x, y)) {
                        botones[i].setBold(true);
                        seleccionado = i;
                    }
                }
                // Los botones letra se activan en el ACTION_DOWN
                for (BotonLetra bl : botonesletras) {
                    if (bl.containsSuperior(x, y)) bl.aumentarLetra();
                    else if (bl.containsInferior(x, y)) bl.reducirLetra();
                }
                break;
            case MotionEvent.ACTION_UP:
                if (seleccionado != -1) {
                    botones[seleccionado].setBold(false);
                    if (botones[seleccionado].contains(x, y)) {
                        switch (seleccionado) {
                            case 0:
                                efectoSonido = !efectoSonido;
                                break;
                            case 1:
                                musica = !musica;
                                break;
                            case 2:
                                modoNoche = !modoNoche;
                                break;
                            case 3:
                                tipo = eEscena.MENU;
                                break;
                        }
                    }
                    seleccionado = -1;
                }
                break;
        }
        // Guardo las preferencias
        guardarPrefs();
        // Las cargo de nuevo para mostrar siempre las preferencias guardadas. Asi, en caso de error
        // al guardar, se detecta al instante.
        getPrefs();
    }


    /**
     * Establece los valores de las opciones tal y como estan guardados.
     */
    private void getPrefs() {
        efectoSonido = preferencias.getBoolean("efectosonido", true);
        musica = preferencias.getBoolean("musica", true);
        modoNoche = preferencias.getBoolean("modonoche", true);
        String nombre = preferencias.getString("nombrejugador", "AAAAAA");
        actualizarLetras(nombre);
        actualizarColores();
    }

    /**
     * Sustituye los valores guardados por los actuales.
     */
    private void guardarPrefs() {
        SharedPreferences.Editor editor = preferencias.edit();
        editor.putBoolean("efectosonido", efectoSonido);
        editor.putBoolean("musica", musica);
        editor.putBoolean("modonoche", modoNoche);
        editor.putString("nombrejugador", formarNombre());
        editor.commit();
    }

    /**
     * Cambia los colores de los botones segun sus valores actuales.
     */
    private void actualizarColores() {
        if (efectoSonido) btnSonido.setImagen(botonverde);
        else btnSonido.setImagen(botonrojo);
        if (musica) btnMusica.setImagen(botonverde);
        else btnMusica.setImagen(botonrojo);
        if (modoNoche) btnNoche.setImagen(botonverde);
        else btnNoche.setImagen(botonrojo);
    }

    /**
     * Cambia los caracteres de los BotonLetra.
     *
     * @param nombre Cadena de caracteres de la que se sacaran los caracteres. Debe tener una
     *               longitud, como minimo, igual al numero de BotonLetra.
     */
    private void actualizarLetras(String nombre) {
        for (int i = 0; i < botonesletras.length; i++) {
            botonesletras[i].setLetra(nombre.charAt(i));
        }
    }

    /**
     * Forma una cadena con los caracteres de los BotonLetra.
     *
     * @return La cadena formada.
     */
    private String formarNombre() {
        String nombre = "";
        for (BotonLetra bl : botonesletras) {
            nombre += bl.getLetra();
        }
        return nombre;
    }
}
