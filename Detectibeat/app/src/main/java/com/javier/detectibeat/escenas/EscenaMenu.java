package com.javier.detectibeat.escenas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;

import com.javier.detectibeat.R;
import com.javier.detectibeat.elementos.Boton;

/**
 * En esta Escena se muestra el menu principal, con una serie de botones que sirven para acceder al
 * resto de escenas.
 *
 * @author Javier AN
 */

public class EscenaMenu extends Escena {

    /**
     * Imagenes del titulo y los botones.
     */
    private Bitmap titulo, botonpequeno, botongrande;

    /**
     * Array de los botones del menu.
     */
    private Boton[] botones;

    /**
     * Botones de la confirmacion de salida.
     */
    private Boton btnConfirmar, btnCancelar;

    /**
     * Posiciones finales de los botones, donde quedaran despues de la animacion.
     */
    private int[] posFinalesBotones;

    /**
     * Indice del boton que se esta presionando dentro del array.
     */
    private int seleccionado;

    /**
     * Indica si ya acabo la animacion.
     */
    private Boolean animacion;
    /**
     * Indica si se esta en el menu o en la confirmacion de salida.
     */
    private Boolean confirmacion;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     */
    public EscenaMenu(Context context, int anchoPantalla, int altoPantalla) {
        super(context, anchoPantalla, altoPantalla, eEscena.MENU);

        titulo = Bitmap.createScaledBitmap(getImagen(R.drawable.titulo),
                getPixels(24.18f), getPixels(6.96f), false);
        botongrande = getImagen(R.drawable.botongrande);
        botonpequeno = getImagen(R.drawable.botonpequeno);

        // Establezco las distintas dimensiones y posiciones finales de los botones
        int anchoBtnLargo = getPixels(30);
        int anchoBtnCorto = getPixels(14);
        int altoBoton = getPixels(4);
        int posXboton1 = getPixels(9);
        int posXboton2 = getPixels(25);
        int posYboton1 = getPixels(10);
        int posYboton2 = getPixels(15);
        int posYboton3 = getPixels(20);
        posFinalesBotones = new int[]{posYboton1, posYboton2,
                posYboton2, posYboton3, posYboton3, 0};

        // Inicializo los botones
        // Los coloco 'debajo de la pantalla' para reposicionarlos adecuadamente con una animacion
        Boton btnJugar, btnOpciones, btnRecords, btnAyuda, btnCreditos, btnSalir;
        btnJugar = new Boton(botongrande, getString(R.string.play), altoBoton, anchoBtnLargo,
                posXboton1, altoPantalla, textoNormal);
        btnOpciones = new Boton(botonpequeno, getString(R.string.options), altoBoton, anchoBtnCorto,
                posXboton1, altoPantalla, textoNormal);
        btnRecords = new Boton(botonpequeno, getString(R.string.records), altoBoton, anchoBtnCorto,
                posXboton2, altoPantalla, textoNormal);
        btnAyuda = new Boton(botonpequeno, getString(R.string.help), altoBoton, anchoBtnCorto,
                posXboton1, altoPantalla, textoNormal);
        btnCreditos = new Boton(botonpequeno, getString(R.string.credits), altoBoton, anchoBtnCorto,
                posXboton2, altoPantalla, textoNormal);
        btnSalir = new Boton(getImagen(R.drawable.botonmicro), "x",
                getPixels(2.25f), getPixels(3),
                anchoPantalla - getPixels(3), 0, textoNormal);
        botones = new Boton[]{btnJugar, btnOpciones, btnRecords, btnAyuda, btnCreditos, btnSalir};
        seleccionado = -1;

        // Botones de confirmacion al salir
        btnConfirmar = new Boton(getImagen(R.drawable.botongrande), getString(R.string.confirm),
                getPixels(4), getPixels(30),
                getPixels(9), getPixels(14), textoNormal);
        btnCancelar = new Boton(getImagen(R.drawable.botongrande), getString(R.string.cancel),
                getPixels(4), getPixels(30),
                getPixels(9), getPixels(19), textoNormal);

        confirmacion = false;
        animacion = true;
    }


    /**
     * Recalcula las posiciones de los botones para realizar una animacion al inicio.
     */
    @Override
    public void actualizarFisica() {
        if (animacion) {
            animacion = false;
            for (int i = 0; i < botones.length; i++) {
                if (botones[i].getPosY() > posFinalesBotones[i]) {
                    botones[i].setPosY(botones[i].getPosY() - getPixels(1));
                    botones[i].actualizarFisica();
                    animacion = true;
                } else if (botones[i].getPosY() < posFinalesBotones[i]) {
                    botones[i].setPosY(posFinalesBotones[i]);
                    botones[i].actualizarFisica();
                }
            }
        }
    }

    /**
     * Dibuja en pantalla todos los elementos (titulo y botones).
     *
     * @param canvas Canvas en el que se pinta.
     */
    @Override
    public void dibujar(Canvas canvas) {
        super.dibujar(canvas);
        if (confirmacion) {
            // Mensaje y botones de confirmacion de salida
            canvas.drawText(getString(R.string.rusure), anchoPantalla / 2, getPixels(9), textoMayus);
            btnConfirmar.dibujar(canvas);
            btnCancelar.dibujar(canvas);
        } else {
            // Titulo de la app y botones del menu
            canvas.drawBitmap(titulo,
                    (anchoPantalla - titulo.getWidth()) / 2, getPixels(1), null);
            for (Boton b : botones) {
                b.dibujar(canvas);
            }
        }
    }


    /**
     * Gestiona las pulsaciones en pantalla. Indica que se debe cambiar a otra escena distinta
     * dependiendo del Boton que se pulse.
     *
     * @param motionEvent Objeto con informacion acerca de la pulsacion.
     */
    @Override
    public void onTouchEvent(MotionEvent motionEvent) {
        // Guardo los datos que me interesan
        int action = motionEvent.getActionMasked();
        int x = (int) motionEvent.getX();
        int y = (int) motionEvent.getY();

        // Gestiono la pulsacion de forma distinta si esta en el menu o en el mensaje de
        // confirmacion de salida
        if (confirmacion) {
            onTouchEventConfirmar(action, x, y);
        } else {
            onTouchEventNormal(action, x, y);
        }
    }

    /**
     * Gestiona las pulsaciones en los botones del menu principal.
     *
     * @param action Accion realizada
     * @param x      Coordenada X
     * @param y      Coordenada Y
     */
    private void onTouchEventNormal(int action, int x, int y) {
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                // Resalto el Boton presionado en negrita y guardo su indice como seleccionado
                for (int i = 0; i < botones.length; i++) {
                    if (botones[i].contains(x, y)) {
                        botones[i].setBold(true);
                        seleccionado = i;
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                // Si hay algun Boton seleccionado y se levanta el dedo sobre este, se acciona
                if (seleccionado != -1) {
                    botones[seleccionado].setBold(false);
                    if (botones[seleccionado].contains(x, y)) {
                        switch (seleccionado) {
                            case 0:
                                tipo = eEscena.JUGANDO;
                                break;
                            case 1:
                                tipo = eEscena.OPCIONES;
                                break;
                            case 2:
                                tipo = eEscena.RECORDS;
                                break;
                            case 3:
                                tipo = eEscena.AYUDA;
                                break;
                            case 4:
                                tipo = eEscena.CREDITOS;
                                break;
                            case 5:
                                confirmacion = true;
                                break;
                        }
                    }
                    seleccionado = -1;
                }
                break;
        }
    }

    /**
     * Gestiona las pulsaciones en los botones de la confirmacion de salida.
     *
     * @param action Accion realizada
     * @param x      Coordenada X
     * @param y      Coordenada Y
     */
    private void onTouchEventConfirmar(int action, int x, int y) {
        // Funciona de forma similar al metodo onTouchEventNormal pero sin uso de array
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (btnConfirmar.contains(x, y)) {
                    btnConfirmar.setBold(true);
                }
                if (btnCancelar.contains(x, y)) {
                    btnCancelar.setBold(true);
                }
                break;
            case MotionEvent.ACTION_UP:
                if (btnConfirmar.isTxtBold()) {
                    btnConfirmar.setBold(false);
                    if (btnConfirmar.contains(x, y)) {
                        System.exit(0);
                    }
                }
                if (btnCancelar.isTxtBold()) {
                    btnCancelar.setBold(false);
                    if (btnCancelar.contains(x, y)) {
                        confirmacion = false;
                        btnConfirmar.setBold(false);
                    }
                }
                break;
        }
    }

    /**
     * Muestra la confirmacion de salida o la cancela si esta activa.
     */
    @Override
    public void onBackPressed() {
        confirmacion = !confirmacion;
    }
}
