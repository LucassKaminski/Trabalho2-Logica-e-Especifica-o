public class ExecutarTableau {

    public static void main(String[] args) {

        // A fórmula que você quer testar SEM terminal
        String formula = "(P -> Q) & P";

        // Chamando o main ORIGINAL de TableauMain com parâmetros simulados
        TableauMain.main(new String[]{ formula });
    }
}
