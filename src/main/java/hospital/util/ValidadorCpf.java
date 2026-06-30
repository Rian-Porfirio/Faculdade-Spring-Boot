package hospital.util;

public final class ValidadorCpf {

    private ValidadorCpf() {
    }

    public static boolean isValido(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}") || possuiTodosDigitosIguais(cpf)) {
            return false;
        }
        int primeiroDigito = calcularDigitoVerificador(cpf.substring(0, 9), 10);
        int segundoDigito = calcularDigitoVerificador(cpf.substring(0, 9) + primeiroDigito, 11);
        return cpf.equals(cpf.substring(0, 9) + primeiroDigito + segundoDigito);
    }

    private static boolean possuiTodosDigitosIguais(String cpf) {
        char primeiroCaractere = cpf.charAt(0);
        for (int posicao = 1; posicao < cpf.length(); posicao++) {
            if (cpf.charAt(posicao) != primeiroCaractere) {
                return false;
            }
        }
        return true;
    }

    private static int calcularDigitoVerificador(String base, int pesoInicial) {
        int soma = 0;
        int peso = pesoInicial;
        for (char caractere : base.toCharArray()) {
            soma += Character.getNumericValue(caractere) * peso;
            peso--;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
