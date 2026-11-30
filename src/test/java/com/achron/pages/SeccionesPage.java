package com.achron.pages;

import com.achron.core.Acciones;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

/** Partes comunes de Asesorados, Cartera, Coaches, Objetivos, Chat, Asistente IA y Precios. */
public class SeccionesPage {

    public static final By BUSCADOR = By.cssSelector("main input[placeholder^='Buscar']");
    public static final By OPCIONES = By.cssSelector("[role='option']");
    private static final By FILAS_TABLA = By.cssSelector("main table tbody tr");
    private static final By TABLA = By.cssSelector("main table");
    private static final By CAMPOS = By.cssSelector("main input:not([type='file']), main textarea");
    private static final By BOTON_GUARDAR = By.xpath("//main//button[starts-with(normalize-space(), 'Guardar')]");
    private static final By TELEFONO = By.id("phone");

    private final Acciones web;

    public SeccionesPage(Acciones web) {
        this.web = web;
    }

    public void abrir(String ruta) {
        web.irA(ruta);
        web.esperarUrl("/" + ruta);
        web.encontrar(Acciones.MAIN);
    }

    public void buscar(String texto) {
        web.escribir(BUSCADOR, texto);
    }

    public void abrirFiltro(String textoActual) {
        web.clicVisible(By.xpath("//main//*[@role='combobox'][normalize-space()='" + textoActual + "']"));
        web.aparece(OPCIONES);
    }

    public void boton(String texto) {
        web.clicVisible(By.xpath("//main//button[contains(normalize-space(), '" + texto + "')] | //main//a[contains(normalize-space(), '" + texto + "')]"));
    }

    public int filasTabla() {
        return web.todos(FILAS_TABLA).size();
    }

    /** Abre el menu de acciones (...) de una fila de la tabla de coaches y elige una opcion. */
    public void accionDeFila(int fila, String opcion) {
        web.clic(By.xpath("(//main//table/tbody/tr)[" + fila + "]//button"));
        web.clic(Acciones.opcionDeMenu(opcion));
    }

    public String filaTexto(int fila) {
        return web.texto(By.xpath("(//main//table/tbody/tr)[" + fila + "]"));
    }

    public String textoTabla() {
        return web.texto(TABLA);
    }

    /** Cuantos campos se pueden editar en la pagina (sin contar los de subir archivos). */
    public long camposEditables() {
        return web.todos(CAMPOS).stream().filter(WebElement::isEnabled).count();
    }

    public boolean hayBotonGuardar() {
        return web.existe(BOTON_GUARDAR);
    }

    /** Telefono que muestra la pagina ("" si no hay campo de telefono). */
    public String telefono() {
        return web.existe(TELEFONO) ? web.valor(TELEFONO) : "";
    }

    /** Clic en el elemento de main cuyo texto es exactamente ese (por ejemplo una guia). */
    public void clicEnTexto(String texto) {
        web.clic(By.xpath("//main//*[normalize-space(text())='" + texto + "']"));
    }

    public double scrollVertical() {
        return ((Number) ((JavascriptExecutor) web.driver()).executeScript("return window.scrollY;")).doubleValue();
    }
}
