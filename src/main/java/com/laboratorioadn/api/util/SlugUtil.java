package com.laboratorioadn.api.util;

import java.text.Normalizer;
import java.util.regex.Pattern;

public class SlugUtil {

    private static final Pattern ACENTOS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NO_ALFANUMERICO = Pattern.compile("[^a-z0-9\\s-]");
    private static final Pattern ESPACIOS = Pattern.compile("[\\s]+");

    private SlugUtil() {}

    // "Prueba de Embarazo" -> "prueba-de-embarazo"
    // "Perfil Tiroideo"    -> "perfil-tiroideo"
    public static String generar(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD);
        sinAcentos = ACENTOS.matcher(sinAcentos).replaceAll("");
        String normalizado = sinAcentos.toLowerCase().trim();
        normalizado = NO_ALFANUMERICO.matcher(normalizado).replaceAll("");
        normalizado = ESPACIOS.matcher(normalizado).replaceAll("-");
        return normalizado;
    }
}