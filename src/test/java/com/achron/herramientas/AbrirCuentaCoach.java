package com.achron.herramientas;

import com.achron.config.Configuracion;
import com.achron.core.Acciones;
import com.achron.core.CuentaDePrueba;
import com.achron.core.DriverFactory;
import com.achron.pages.PerfilPage;

/**
 * Crea un coach nuevo y deja el navegador abierto en su perfil, para revisar el sitio a mano.
 * No es una prueba: no genera reportes. Si suma 1 al contador de corridas de lee_me.txt,
 * porque el correo y el NIT llevan ese numero para no repetirse.
 *
 * Se corre con: mvn test-compile exec:java (ver README, "Abrir una cuenta para revisar a mano").
 */
public final class AbrirCuentaCoach {

    /** Desfase del NIT: las pruebas usan del 1 al 14; este queda aparte para no chocar con ninguna. */
    private static final int DESFASE_NIT = 99;

    private AbrirCuentaCoach() {
    }

    public static void main(String[] args) {
        System.setProperty("navegador.dejarAbierto", "true");
        System.setProperty("navegador.headless", "false");

        CuentaDePrueba cuenta = CuentaDePrueba.datos("manual", DESFASE_NIT, Configuracion.texto("nombre"));
        Acciones web = new Acciones(DriverFactory.crear());
        cuenta.registrar(web, true, null);
        new PerfilPage(web).abrirDesdeMenu();

        System.out.println();
        System.out.println("Cuenta de coach abierta en el navegador");
        System.out.println("  Correo: " + cuenta.email);
        System.out.println("  Clave:  la de 'contrasena' en datos.properties");
        System.out.println("  NIT:    " + cuenta.nit);
        System.exit(0);
    }
}
