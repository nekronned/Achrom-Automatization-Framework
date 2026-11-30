package com.achron.pages;

import com.achron.core.Acciones;
import org.openqa.selenium.By;

/** Chat entre el coach y el atleta (/chat). Lo usan los dos roles. */
public class ChatPage {

    private static final By MENSAJE = By.cssSelector("input[placeholder='Escribe un mensaje aquí...']");
    private static final By ENVIAR = By.cssSelector("main button:has(svg.lucide-send)");

    private final Acciones web;

    public ChatPage(Acciones web) {
        this.web = web;
    }

    /** Abre el chat. El atleta cae directo en la conversacion con su coach. */
    public void abrir() {
        web.irA("chat");
    }

    /** Abre el chat y espera el campo para escribir (vista del atleta). */
    public void abrirConversacionConCoach() {
        abrir();
        web.encontrar(MENSAJE);
    }

    /** Vista del coach: abre el chat y elige la conversacion del asesorado. */
    public void abrirConversacionCon(String asesorado) {
        abrir();
        elegirConversacion(asesorado);
    }

    /** Vista del coach: clic en la conversacion del asesorado (por ejemplo despues de recargar). */
    public void elegirConversacion(String asesorado) {
        web.clic(Acciones.textoEnMain(asesorado));
    }

    public void escribir(String mensaje) {
        web.escribir(MENSAJE, mensaje);
    }

    public boolean enviarHabilitado() {
        return web.encontrar(ENVIAR).isEnabled();
    }

    public void enviar() {
        web.clic(ENVIAR);
    }

    /** Escribe, envia y espera a que el mensaje aparezca. Devuelve true si aparecio. */
    public boolean enviarMensaje(String mensaje) {
        escribir(mensaje);
        enviar();
        return web.esperarTexto(mensaje);
    }

    /**
     * Intenta enviar un mensaje con solo espacios.
     * @return "boton deshabilitado", "aparecio un mensaje nuevo" o "no cambio"
     */
    public String intentarMensajeVacio() {
        int antes = web.textoMain().length();
        escribir("   ");
        if (!enviarHabilitado()) {
            return "boton deshabilitado";
        }
        enviar();
        return web.esperarQueCrezcaMain(antes) ? "aparecio un mensaje nuevo" : "no cambio";
    }
}
