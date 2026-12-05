package cl.duoc.api_milsabores.common.validation;

/** RUN chileno: normalización y dígito verificador (módulo 11). */
public final class RunUtils {

    private RunUtils() {
    }

    /** "19.011.022-k" → "19011022K". */
    public static String normalizar(String run) {
        if (run == null) {
            return null;
        }
        return run.replaceAll("[.\\-\\s]", "").toUpperCase();
    }

    public static boolean esValido(String runOriginal) {
        String run = normalizar(runOriginal);
        if (run == null || run.length() < 7 || run.length() > 9 || !run.matches("\\d+[0-9K]")) {
            return false;
        }
        String cuerpo = run.substring(0, run.length() - 1);
        char digito = run.charAt(run.length() - 1);

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }

        int resultado = 11 - (suma % 11);
        char esperado = resultado == 11 ? '0' : resultado == 10 ? 'K' : (char) ('0' + resultado);
        return digito == esperado;
    }
}
