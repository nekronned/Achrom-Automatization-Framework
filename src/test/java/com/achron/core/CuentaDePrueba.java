package com.achron.core;

import com.achron.config.Configuracion;
import com.achron.config.Corrida;
import com.achron.pages.AtletaPage;
import com.achron.pages.RegistroPage;
import com.achron.reporting.Log;
import java.util.function.Consumer;
import org.openqa.selenium.WebDriver;

/**
 * Cuentas nuevas (coach o atleta) creadas con el formulario de registro.
 * Se crean una vez por clase (@BeforeAll). El correo y el NIT llevan el numero de corrida para no repetirse.
 */
public final class CuentaDePrueba {

    public final String nombre;
    public final String email;
    public final String clave;
    public final String nit;

    private CuentaDePrueba(String nombre, String email, String clave, String nit) {
        this.nombre = nombre;
        this.email = email;
        this.clave = clave;
        this.nit = nit;
    }

    /**
     * Arma los datos de una cuenta sin crearla: "pruebacorreo" + sufijo + corrida + "@gmail.com" y un NIT unico.
     * @param sufijo     diferencia la cuenta de cada modulo, por ejemplo "perfil" o "sesion"
     * @param desfaseNit numero propio de cada cuenta dentro de la corrida (ver la tabla del README)
     */
    public static CuentaDePrueba datos(String sufijo, int desfaseNit, String nombre) {
        String[] partes = Configuracion.texto("email").split("@");
        String email = partes[0] + sufijo + Corrida.numero() + "@" + partes[1];
        String nit = String.valueOf(Long.parseLong(Configuracion.texto("nit")) + Corrida.numero() * 100L + desfaseNit);
        return new CuentaDePrueba(nombre, email, Configuracion.texto("contrasena"), nit);
    }

    /** Coach con el nombre de datos.properties. */
    public static CuentaDePrueba crearCoach(String sufijo, int desfaseNit) {
        return crearCoach(sufijo, desfaseNit, Configuracion.texto("nombre"));
    }

    /** Coach con un nombre propio (para que un atleta lo encuentre en la lista de coaches). */
    public static CuentaDePrueba crearCoach(String sufijo, int desfaseNit, String nombre) {
        CuentaDePrueba cuenta = datos(sufijo, desfaseNit, nombre);
        WebDriver driver = DriverFactory.crear();
        try {
            cuenta.registrar(new Acciones(driver), true, null);
        } finally {
            driver.quit();
        }
        return cuenta;
    }

    /**
     * Atleta nuevo que elige al coach indicado. El registro deja la sesion abierta, asi que despues
     * se ejecutan las acciones del atleta (registrar un pago, escribir al coach) sin volver a entrar.
     */
    public static CuentaDePrueba crearAtleta(String sufijo, int desfaseNit, String nombre, String nombreCoach,
                                             Consumer<AtletaPage> acciones) {
        CuentaDePrueba cuenta = datos(sufijo, desfaseNit, nombre);
        WebDriver driver = DriverFactory.crear();
        try {
            cuenta.registrar(new Acciones(driver), false, atleta -> {
                atleta.elegirCoach(nombreCoach);
                acciones.accept(atleta);
            });
        } finally {
            driver.quit();
        }
        return cuenta;
    }

    /**
     * Llena el formulario de registro en el navegador que se le pasa y espera el panel.
     * No cierra el navegador: lo usa tambien AbrirCuentaCoach, que lo deja abierto.
     */
    public void registrar(Acciones web, boolean esCoach, Consumer<AtletaPage> despues) {
        RegistroPage registro = new RegistroPage(web);
        registro.abrir();
        registro.llenar(nombre, nit, email, clave);
        if (esCoach) registro.enviarComoCoach(); else registro.enviarComoAtleta();
        String panel = esCoach ? "/dashboard" : "/client-dashboard";
        if (!web.esperarQue("larga", d -> d.getCurrentUrl().contains(panel))) {
            throw new IllegalStateException("No se pudo crear la cuenta " + email);
        }
        if (despues != null) {
            despues.accept(new AtletaPage(web));
        }
        Log.get().info("cuenta de prueba creada ({}): {}", esCoach ? "coach" : "atleta", email);
    }
}
