package cl.smartvolt.smartvolt_api.security;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Genera contraseñas temporales aleatorias. Garantiza al menos una mayúscula, una minúscula,
 * un dígito y un símbolo (la app Android exige mayúscula y símbolo en el login).
 * Excluye caracteres ambiguos (0/O, 1/l/I) para que se puedan dictar sin errores.
 */
public final class GeneradorPasswordTemporal {

    public static final int LARGO = 12;

    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final String MAYUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITOS = "23456789";
    private static final String SIMBOLOS = "#@!$%&*";
    private static final String TODOS = MAYUSCULAS + MINUSCULAS + DIGITOS + SIMBOLOS;

    private GeneradorPasswordTemporal() {
    }

    public static String generar() {
        List<Character> caracteres = new ArrayList<>(LARGO);
        caracteres.add(elegir(MAYUSCULAS));
        caracteres.add(elegir(MINUSCULAS));
        caracteres.add(elegir(DIGITOS));
        caracteres.add(elegir(SIMBOLOS));
        while (caracteres.size() < LARGO) {
            caracteres.add(elegir(TODOS));
        }
        Collections.shuffle(caracteres, ALEATORIO);

        StringBuilder resultado = new StringBuilder(LARGO);
        caracteres.forEach(resultado::append);
        return resultado.toString();
    }

    private static char elegir(String alfabeto) {
        return alfabeto.charAt(ALEATORIO.nextInt(alfabeto.length()));
    }
}