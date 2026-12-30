// Pablo Figueroa

import java.util.Scanner;
import java.io.File;

public class Main {
    
    private static Scanner scanner = new Scanner(System.in);
    private static String[] experimentos = new String[100];
    private static String[] predicciones = new String[1000];
    private static String[] csvDocente = new String[100];
    private static int totalExperimentos = 0;
    private static int totalPredicciones = 0;
    private static int totalCsv = 0;
    
    private static double[][] matrizPrincipal = new double[100][4];
    private static int[][] matrizConfusion = new int[100][4];
    
    // funcion principal que ejecuta todo
    public static void main(String[] args) {
        if (!verificarArchivos()) {
            System.out.println("Faltan archivos");
            return;
        }
        
        cargarExperimentos();
        cargarPredicciones();
        cargarCsvDocente();
        calcularMatrices();
        mostrarMenuPrincipal();
        scanner.close();
    }
    
    // revisa si existen los archivos necesarios
    private static boolean verificarArchivos() {
        return new File("experimentos.txt").exists() && 
               new File("metricas.txt").exists() && 
               new File("predicciones.txt").exists();
    }
    
    // carga los experimentos del archivo
    private static void cargarExperimentos() {
        try {
            Scanner archivo = new Scanner(new File("experimentos.txt"));
            while (archivo.hasNextLine() && totalExperimentos < 100) {
                String linea = archivo.nextLine();
                if (linea.length() > 0) {
                    experimentos[totalExperimentos] = linea;
                    totalExperimentos++;
                }
            }
            archivo.close();
        } catch (Exception e) {
            System.out.println("ERROR");
        }
    }
    
    // carga las predicciones del archivo
    private static void cargarPredicciones() {
        try {
            Scanner archivo = new Scanner(new File("predicciones.txt"));
            while (archivo.hasNextLine() && totalPredicciones < 1000) {
                String lineaActual = archivo.nextLine();
                if (!lineaActual.trim().isEmpty()) {
                    predicciones[totalPredicciones] = lineaActual;
                    totalPredicciones++;
                }
            }
            archivo.close();
        } catch (Exception e) {
            System.out.println("ERROR");
        }
    }
    
    // carga el archivo csv del profe
    private static void cargarCsvDocente() {
        try {
            Scanner archivo = new Scanner(new File("verificacion_docente_confusiones.csv"));
            if (archivo.hasNextLine()) {
                archivo.nextLine();
            }
            while (archivo.hasNextLine() && totalCsv < 100) {
                String lineaActual = archivo.nextLine();
                if (!lineaActual.trim().isEmpty()) {
                    csvDocente[totalCsv] = lineaActual;
                    totalCsv++;
                }
            }
            archivo.close();
        } catch (Exception e) {
            System.out.println("ERROR");
        }
    }
    
    // calcula todas las matrices
    private static void calcularMatrices() {
        for (int i = 0; i < totalExperimentos; i++) {
            String[] partes = experimentos[i].split(";");
            if (partes.length >= 1) {
                String idExperimento = partes[0].trim();
                calcularMatrizConfusion(i, idExperimento);
                calcularMetricas(i);
            }
        }
    }
    
    // calcula la matriz de confusion para un experimento
    private static void calcularMatrizConfusion(int indiceExperimento, String idExperimento) {
        int truePositives = 0;
        int falsePositives = 0;
        int trueNegatives = 0;
        int falseNegatives = 0;
        
        for (int i = 0; i < totalPredicciones; i++) {
            String[] partes = predicciones[i].split(";");
            if (partes.length >= 3) {
                String idPred = partes[0].trim();
                if (idPred.equals(idExperimento)) {
                    try {
                        int real = Integer.parseInt(partes[1].trim());
                        int predicho = Integer.parseInt(partes[2].trim());
                        
                        if (real == 1 && predicho == 1) {
                            truePositives++;
                        } else if (real == 0 && predicho == 1) {
                            falsePositives++;
                        } else if (real == 0 && predicho == 0) {
                            trueNegatives++;
                        } else if (real == 1 && predicho == 0) {
                            falseNegatives++;
                        }
                    } catch (Exception e) {
                        System.out.println("ERROR");
                    }
                }
            }
        }
        
        matrizConfusion[indiceExperimento][0] = truePositives;
        matrizConfusion[indiceExperimento][1] = falsePositives;
        matrizConfusion[indiceExperimento][2] = trueNegatives;
        matrizConfusion[indiceExperimento][3] = falseNegatives;
    }
    
    // calcula las metricas de un experimento
    private static void calcularMetricas(int indiceExperimento) {
        int truePositives = matrizConfusion[indiceExperimento][0]; 
        int falsePositives = matrizConfusion[indiceExperimento][1];
        int trueNegatives = matrizConfusion[indiceExperimento][2];
        int falseNegatives = matrizConfusion[indiceExperimento][3]; 
        
        int numeradorAccuracy = truePositives + trueNegatives;
        int denominadorAccuracy = truePositives + falsePositives + trueNegatives + falseNegatives;
        double accuracy = 0.0;
        if (denominadorAccuracy != 0) {
            accuracy = (double)numeradorAccuracy / (double)denominadorAccuracy;
        }
        
        int denominadorPrecision = truePositives + falsePositives;
        double precision = 0.0;
        if (denominadorPrecision != 0) {
            precision = (double)truePositives / (double)denominadorPrecision;
        }
        
        int denominadorRecall = truePositives + falseNegatives;
        double recall = 0.0;
        if (denominadorRecall != 0) {
            recall = (double)truePositives / (double)denominadorRecall;
        }
        
        double f1Score = 0.0;
        double sumaPrecisionRecall = precision + recall;
        if (sumaPrecisionRecall != 0.0) {
            f1Score = 2.0 * (precision * recall) / sumaPrecisionRecall;
        }
        
        matrizPrincipal[indiceExperimento][0] = accuracy;  
        matrizPrincipal[indiceExperimento][1] = precision; 
        matrizPrincipal[indiceExperimento][2] = recall;    
        matrizPrincipal[indiceExperimento][3] = f1Score;    
    }
    
    // muestra el menu principal
    private static void mostrarMenuPrincipal() {
        while (true) {
            System.out.println("1. Usuario");
            System.out.println("2. Admin");
            System.out.println("3. Salir");
            
            try {
                System.out.print("Opcion: ");
                String opcion = scanner.nextLine().trim();
                
                if (opcion.equals("1")) {
                    menuUsuario();
                } else if (opcion.equals("2")) {
                    menuAdmin();
                } else if (opcion.equals("3")) {
                    break;
                } else {
                    System.out.println("Opcion invalida");
                }
            } catch (Exception e) {
                System.out.println("ERROR");
            }
        }
    }
    
    // menu del usuario normal
    private static void menuUsuario() {
        while (true) {
            System.out.println();
            System.out.println("MENU USUARIO");
            System.out.println("1. Lista experimentos");
            System.out.println("2. Matriz confusion");
            System.out.println("3. Metricas experimento");
            System.out.println("4. Promedio Accuracy");
            System.out.println("5. Salir");
            
            try {
                System.out.print("Opcion: ");
                String opcion = scanner.nextLine().trim();
                
                if (opcion.equals("1")) {
                    mostrarListaExperimentos();
                } else if (opcion.equals("2")) {
                    mostrarMatrizConfusion();
                } else if (opcion.equals("3")) {
                    mostrarMetricasExperimento();
                } else if (opcion.equals("4")) {
                    mostrarPromedioAccuracy();
                } else if (opcion.equals("5")) {
                    break;
                } else {
                    System.out.println("Opcion invalida");
                }
                
                System.out.print("Enter para continuar");
                scanner.nextLine();
                
            } catch (Exception e) {
                System.out.println("Error");
            }
        }
    }
    
    // menu del admin
    private static void menuAdmin() {
        while (true) {
            System.out.println();
            System.out.println("MENU ADMIN");
            System.out.println("1. Ver matriz completa");
            System.out.println("2. Mejor F1-Score");
            System.out.println("3. Promedio global");
            System.out.println("4. Comparar experimentos");
            System.out.println("5. Comparar con CSV");
            System.out.println("6. Salir");
            
            try {
                System.out.print("Opcion: ");
                String opcion = scanner.nextLine().trim();
                
                if (opcion.equals("1")) {
                    mostrarMatrizCompletaMetricas();
                } else if (opcion.equals("2")) {
                    mostrarMejorF1Score();
                } else if (opcion.equals("3")) {
                    mostrarPromedioGlobal();
                } else if (opcion.equals("4")) {
                    compararExperimentos();
                } else if (opcion.equals("5")) {
                    verificarConCsvDocente();
                } else if (opcion.equals("6")) {
                    break;
                } else {
                    System.out.println("Opcion invalida");
                }
                
                System.out.print("Enter para continuar...");
                scanner.nextLine();
                
            } catch (Exception e) {
                System.out.println("Error");
            }
        }
    }
    
    // muestra todos los experimentos
    private static void mostrarListaExperimentos() {
        System.out.println("Lista de Experimentos:");
        for (int i = 0; i < totalExperimentos; i++) {
            String[] partes = experimentos[i].split(";");
            if (partes.length >= 2) {
                System.out.println(partes[0] + ": " + partes[1]);
            }
        }
    }
    
    // muestra matriz de confusion de un experimento
    private static void mostrarMatrizConfusion() {
        System.out.print("ID experimento: ");
        String expId = scanner.nextLine().trim();
        
        int fila = buscarFilaExperimento(expId);
        if (fila == -1) {
            System.out.println("ERROR: El experimento " + expId + " no existe");
            return;
        }
        
        System.out.println();
        System.out.println("Matriz de confusion para " + expId);
        System.out.println("Verdaderos Positivos: " + matrizConfusion[fila][0]);
        System.out.println("Falsos Positivos: " + matrizConfusion[fila][1]);
        System.out.println("Verdaderos Negativos: " + matrizConfusion[fila][2]);
        System.out.println("Falsos Negativos: " + matrizConfusion[fila][3]);
    }
    
    // muestra metricas de un experimento
    private static void mostrarMetricasExperimento() {
        System.out.print("ID experimento: ");
        String expId = scanner.nextLine().trim();
        
        int fila = buscarFilaExperimento(expId);
        if (fila == -1) {
            System.out.println("El experimento " + expId + " no existe");
            return;
        }
        
        System.out.println("Metricas del Experimento " + expId + ":");
        String[] partes = experimentos[fila].split(";");
        if (partes.length >= 2) {
            System.out.println("Descripcion: " + partes[1]);
        }
        
        String[] nombresEspañol = {"Precision", "Exactitud", "Recall", "F1"};
        for (int j = 0; j < 4; j++) {
            System.out.println(nombresEspañol[j] + ": " + matrizPrincipal[fila][j]);
        }
    }
    
    // muestra promedio de accuracy
    private static void mostrarPromedioAccuracy() {
        if (totalExperimentos == 0) {
            System.out.println("No hay datos");
            return;
        }
        
        double suma = 0;
        for (int i = 0; i < totalExperimentos; i++) {
            suma += matrizPrincipal[i][0];
        }
        
        double promedio = suma / totalExperimentos;
        System.out.println();
        System.out.println("PROMEDIO:");
        System.out.println(promedio);
        
        double enCien = promedio * 100;
        System.out.println("De 100: " + enCien);
    }
    
    // muestra matriz completa de metricas
    private static void mostrarMatrizCompletaMetricas() {
        System.out.println("Matriz completa de metricas");
        
        String titulo = "Experimento ";
        String[] nombresEspanol = {"Precision", "Exactitud", "Recall", "F1"};
        for (int j = 0; j < 4; j++) {
            titulo += nombresEspanol[j] + "    ";
        }
        System.out.println(titulo);
        
        for (int i = 0; i < totalExperimentos; i++) {
            String[] partes = experimentos[i].split(";");
            String id = partes[0].trim();
            String fila = id + "     ";
            for (int j = 0; j < 4; j++) {
                fila += String.format("%.4f", matrizPrincipal[i][j]) + "    ";
            }
            System.out.println(fila);
        }
    }
    
    // muestra el mejor f1 score
    private static void mostrarMejorF1Score() {
        if (totalExperimentos == 0) {
            System.out.println("No hay experimentos");
            return;
        }
        
        int mejorFila = 0;
        double mejorF1 = matrizPrincipal[0][3];
        
        for (int i = 1; i < totalExperimentos; i++) {
            if (matrizPrincipal[i][3] > mejorF1) {
                mejorF1 = matrizPrincipal[i][3];
                mejorFila = i;
            }
        }
        
        String[] partes = experimentos[mejorFila].split(";");
        String mejorExp = partes[0].trim();
        
        System.out.println();
        System.out.println("MEJOR F1:");
        System.out.println("Experimento: " + mejorExp);
        System.out.println("F1: " + mejorF1);
    }
    
    // muestra promedios globales
    private static void mostrarPromedioGlobal() {
        if (totalExperimentos == 0) {
            System.out.println("No hay datos");
            return;
        }
        
        double sumaAccuracy = 0.0;
        double sumaPrecision = 0.0;
        double sumaRecall = 0.0;
        double sumaF1 = 0.0;
        
        for (int i = 0; i < totalExperimentos; i++) {
            sumaAccuracy += matrizPrincipal[i][0];
            sumaPrecision += matrizPrincipal[i][1];
            sumaRecall += matrizPrincipal[i][2];
            sumaF1 += matrizPrincipal[i][3];
        }
        
        System.out.println();
        System.out.println("PROMEDIOS:");
        String[] nombres = {"Precision", "Exactitud", "Recall", "F1"};
        double[] promedios = {sumaAccuracy/totalExperimentos, sumaPrecision/totalExperimentos, sumaRecall/totalExperimentos, sumaF1/totalExperimentos};
        
        for (int i = 0; i < 4; i++) {
            System.out.println(nombres[i] + ": " + promedios[i]);
        }
    }
    
    // compara dos experimentos
    private static void compararExperimentos() {
        System.out.println();
        mostrarListaExperimentos();
        
        System.out.print("Primer experimento: ");
        String exp1 = scanner.nextLine().trim();
        
        System.out.print("Segundo experimento: ");
        String exp2 = scanner.nextLine().trim();
        
        if (exp1.equals(exp2)) {
            System.out.println("No puedes comparar el mismo");
            return;
        }
        
        int fila1 = buscarFilaExperimento(exp1);
        int fila2 = buscarFilaExperimento(exp2);
        
        if (fila1 == -1 || fila2 == -1) {
            System.out.println("no existen");
            return;
        }
        
        System.out.println("Comparacion: " + exp1 + " vs " + exp2);
        
        String[] nombresEspañol = {"Precision", "Exactitud", "Recall", "F1"};
        for (int j = 0; j < 4; j++) {
            double valor1 = matrizPrincipal[fila1][j];
            double valor2 = matrizPrincipal[fila2][j];
            String ganador = valor1 > valor2 ? exp1 : (valor2 > valor1 ? exp2 : "Empate");
            
            System.out.println(nombresEspañol[j] + valor1 + valor2 + ganador);
        }
        
        System.out.println("Analisis General:");
        double f1_1 = matrizPrincipal[fila1][3];
        double f1_2 = matrizPrincipal[fila2][3];
        
        if (f1_1 > f1_2) {
            System.out.println(exp1 + " es mejor (F1 mas alto: " + f1_1 + ")");
        } else if (f1_2 > f1_1) {
            System.out.println(exp2 + " es mejor (F1 mas alto: " + f1_2 + ")");
        } else {
            System.out.println("Los dos son iguales");
        }
    }
    
    // verifica con el csv del profe
    private static void verificarConCsvDocente() {
        int coincidencias = 0;
        int totalComparaciones = 0;
        
        for (int c = 0; c < totalCsv; c++) {
            String[] partes = csvDocente[c].split(",");
            if (partes.length == 5) {
                String expId = partes[0];
                
                try {
                    int csvTp = Integer.parseInt(partes[1].trim());
                    int csvFp = Integer.parseInt(partes[2].trim());
                    int csvTn = Integer.parseInt(partes[3].trim());
                    int csvFn = Integer.parseInt(partes[4].trim());
                    
                    int fila = buscarFilaExperimento(expId);
                    if (fila != -1) {
                        totalComparaciones++;
                        
                        if (matrizConfusion[fila][0] == csvTp && 
                            matrizConfusion[fila][1] == csvFp && 
                            matrizConfusion[fila][2] == csvTn && 
                            matrizConfusion[fila][3] == csvFn) {
                            System.out.println(expId + ": COINCIDE");
                            coincidencias++;
                        } else {
                            System.out.println(expId + ": NO COINCIDE");
                        }
                    }
                } catch (Exception e) {
                    System.out.println("ERROR");
                }
            }
        }
        
        if (totalComparaciones > 0) {
            double porcentaje = (double)coincidencias / totalComparaciones * 100;
            System.out.println();
            System.out.println("RESULTADO: " + coincidencias + "/" + totalComparaciones + 
                             " coincidencias (" + String.format("%.1f", porcentaje) + "%)");
        }
    }
    
    // busca en que fila esta un experimento
    private static int buscarFilaExperimento(String expId) {
        for (int fila = 0; fila < totalExperimentos; fila++) {
            String[] partes = experimentos[fila].split(";");
            if (partes.length >= 1 && partes[0].trim().equals(expId)) {
                return fila;
            }
        }
        return -1;
    }
}