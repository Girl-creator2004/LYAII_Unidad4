package com.dixiesystems.compiladorfinal;

import com.dixiesystems.compiladorfinal.compiler.ArithmeticCompiler;
import com.dixiesystems.compiladorfinal.compiler.ArithmeticCompiler.IRInstruction;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


//Controlador del menú de temas y cuadro de entrada.
//Según el tema seleccionado y lo que escriba el usuario,
//se envían mensajes y resultados a la consola.

public class CompilerMenuController {

    @FXML
    private TextArea infoArea;      // Texto de explicación según el tema

    @FXML
    private TextField inputField;   // Donde el usuario ingresa la ecuación / programa

    @FXML
    private Button acceptButton;    // Aceptar (solo funciona si hay texto y tema seleccionado)

    @FXML
    private Button resetButton;     // Comenzar de nuevo

    private Topic currentTopic;

    /**
     * Temas soportados en el menú.
     */
    private enum Topic {
        U1_LF("Unidad 1. Introducción a la teoría de lenguajes formales"),
        U2_ER("Unidad 2. Expresiones regulares"),
        U3_AF("Unidad 3. Autómatas finitos"),
        U4_LEX("Unidad 4. Análisis léxico"),
        U5_GRAM("Unidad 5. Definición y clasificación de gramáticas"),
        U6_MT("Unidad 6. Máquinas de Turing"),
        U1_SEM("Unidad 1. Análisis semántico"),
        U2_IR("Unidad 2. Generación de código intermedio"),
        U3_OPT("Unidad 3. Optimización"),
        U4_OBJ("Unidad 4. Generación de código objeto");

        private final String display;

        Topic(String display) {
            this.display = display;
        }

        public String getDisplay() {
            return display;
        }
    }

    @FXML
    public void initialize() {
        currentTopic = null;
        infoArea.setText(
                "Bienvenido al Compilador didáctico.\n\n" +
                        "1. Selecciona un tema del panel derecho.\n" +
                        "2. Lee las instrucciones que aparecerán aquí.\n" +
                        "3. Escribe la expresión / ecuación / programa en el cuadro de texto.\n" +
                        "4. Presiona ACEPTAR para que el compilador procese la entrada.\n\n" +
                        "Los resultados se mostrarán en la consola de la IDE y se abrirá\n" +
                        "una ventana informando que los resultados están en consola."
        );

        acceptButton.setDisable(true);

        // Habilitar/deshabilitar Aceptar según haya texto y tema elegido
        inputField.textProperty().addListener((obs, oldVal, newVal) -> {
            boolean empty = (newVal == null) || newVal.trim().isEmpty();
            acceptButton.setDisable(empty || currentTopic == null);
        });
    }

    /* =========
     *  MENÚ U1–U6 (Lenguajes y Autómatas I)
     * ========= */

    @FXML
    private void onUnidad1_LF(ActionEvent event) {
        selectTopic(
                Topic.U1_LF,
                "Unidad 1. Introducción a la teoría de lenguajes formales\n\n" +
                        "Para esta unidad puedes ingresar un alfabeto y algunas cadenas.\n" +
                        "Formato sugerido:\n" +
                        "  {a,b} ; aab, abba, bab\n\n" +
                        "Al presionar ACEPTAR, en consola se mostrará el alfabeto y la lista\n" +
                        "de cadenas interpretadas."
        );
    }

    @FXML
    private void onUnidad2_ER(ActionEvent event) {
        selectTopic(
                Topic.U2_ER,
                "Unidad 2. Expresiones regulares\n\n" +
                        "Ingresa una expresión regular y una cadena a probar.\n" +
                        "Formato:\n" +
                        "  ER ; cadena\n\n" +
                        "Ejemplo:\n" +
                        "  (a|b)*abb ; aabb\n\n" +
                        "Al presionar ACEPTAR se validará la cadena contra la ER usando\n" +
                        "expresiones regulares de Java, y el resultado se mostrará en consola."
        );
    }

    @FXML
    private void onUnidad3_AF(ActionEvent event) {
        selectTopic(
                Topic.U3_AF,
                "Unidad 3. Autómatas finitos\n\n" +
                        "Puedes usar una descripción muy simple de un autómata y una cadena.\n" +
                        "Formato sugerido:\n" +
                        "  termina en X ; cadena\n\n" +
                        "Ejemplo:\n" +
                        "  termina en ab ; aaab\n\n" +
                        "El sistema comprobará si la cadena termina en el sufijo indicado\n" +
                        "y mostrará el resultado en la consola."
        );
    }

    @FXML
    private void onUnidad4_LEX(ActionEvent event) {
        selectTopic(
                Topic.U4_LEX,
                "Unidad 4. Análisis léxico\n\n" +
                        "Ingresa un fragmento de código. Se intentará tokenizar de forma\n" +
                        "simple (identificadores, números, símbolos) y se mostrarán los tokens\n" +
                        "en la consola.\n\n" +
                        "Ejemplo:\n" +
                        "  int x = 10 + 20;"
        );
    }

    @FXML
    private void onUnidad5_GRAM(ActionEvent event) {
        selectTopic(
                Topic.U5_GRAM,
                "Unidad 5. Definición y clasificación de gramáticas\n\n" +
                        "Puedes escribir una o varias producciones de una gramática.\n" +
                        "Ejemplo:\n" +
                        "  S -> aS | b\n\n" +
                        "En consola se mostrará la gramática ingresada y algunas pistas\n" +
                        "sobre su forma (muy sencillo)."
        );
    }

    @FXML
    private void onUnidad6_MT(ActionEvent event) {
        selectTopic(
                Topic.U6_MT,
                "Unidad 6. Máquinas de Turing\n\n" +
                        "Escribe una descripción textual básica de una máquina de Turing\n" +
                        "y la entrada sobre la que trabajará.\n\n" +
                        "Ejemplo:\n" +
                        "  suma un 1 a número unario ; 111\n\n" +
                        "En consola se imprimirá una simulación textual simple."
        );
    }

    /* =========
     *  MENÚ Unidad 1–4 (Lenguajes y Autómatas II)
     * ========= */

    @FXML
    private void onUnidad1_SEM(ActionEvent event) {
        selectTopic(
                Topic.U1_SEM,
                "Lenguajes y Autómatas II - Unidad 1. Análisis semántico\n\n" +
                        "Ingresa una expresión aritmética entera.\n" +
                        "Ejemplo:\n" +
                        "  1 + 2 * 3\n\n" +
                        "El compilador construirá un árbol de expresiones y verificará que la\n" +
                        "expresión sea válida (tipo int). En consola se indicará si es correcta."
        );
    }

    @FXML
    private void onUnidad2_IR(ActionEvent event) {
        selectTopic(
                Topic.U2_IR,
                "Lenguajes y Autómatas II - Unidad 2. Generación de código intermedio\n\n" +
                        "Ingresa una expresión aritmética con +, -, *, / y paréntesis.\n" +
                        "Ejemplo:\n" +
                        "  2 + 3 * (4 - 1)\n\n" +
                        "En consola se generará un IR (instrucciones de tres direcciones)\n" +
                        "para esa expresión."
        );
    }

    @FXML
    private void onUnidad3_OPT(ActionEvent event) {
        selectTopic(
                Topic.U3_OPT,
                "Lenguajes y Autómatas II - Unidad 3. Optimización\n\n" +
                        "Para realizar esta opción ingresa una ecuación o expresión. Lo ideal\n" +
                        "es una expresión aritmética con constantes para apreciar el 'constant\n" +
                        "folding'.\n\n" +
                        "Ejemplo:\n" +
                        "  1 + 2 * 3\n\n" +
                        "Al presionar ACEPTAR, en consola se mostrará:\n" +
                        "  • IR original\n" +
                        "  • IR optimizado (constant folding)\n" +
                        "  • Código objeto para una máquina virtual ficticia."
        );
    }

    @FXML
    private void onUnidad4_OBJ(ActionEvent event) {
        selectTopic(
                Topic.U4_OBJ,
                "Lenguajes y Autómatas II - Unidad 4. Generación de código objeto\n\n" +
                        "Ingresa una expresión aritmética.\n" +
                        "Ejemplo:\n" +
                        "  2 + 3 * 4\n\n" +
                        "En consola se generará únicamente el código objeto (instrucciones\n" +
                        "con direcciones) para esa expresión."
        );
    }

    /* =========
     *  BOTONES ACEPTAR / COMENZAR DE NUEVO
     * ========= */

    @FXML
    private void onAccept(ActionEvent event) {
        if (currentTopic == null) {
            showAlert(Alert.AlertType.WARNING, "Sin tema seleccionado",
                    "Primero selecciona un tema en el menú de la derecha.");
            return;
        }

        String input = (inputField.getText() == null) ? "" : inputField.getText().trim();
        if (input.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Entrada vacía",
                    "Ingresa una expresión, ecuación o programa antes de presionar ACEPTAR.");
            return;
        }

        System.out.println("==========================================");
        System.out.println("Tema seleccionado: " + currentTopic.getDisplay());
        System.out.println("Entrada del usuario: " + input);
        System.out.println("------------------------------------------");

        try {
            processInputForTopic(currentTopic, input);
        } catch (Exception ex) {
            System.out.println("[ERROR] " + ex.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error durante el procesamiento",
                    "Ocurrió un error al procesar la entrada:\n" + ex.getMessage());
            return;
        }

        System.out.println("==========================================\n");

        showAlert(Alert.AlertType.INFORMATION, "Resultados en consola",
                "Los resultados del tema:\n\n" +
                        "   " + currentTopic.getDisplay() + "\n\n" +
                        "se han mostrado en la consola de la IDE.");
    }

    @FXML
    private void onReset(ActionEvent event) {
        inputField.clear();
        currentTopic = null;
        acceptButton.setDisable(true);
        infoArea.setText(
                "Se ha limpiado la entrada.\n\n" +
                        "Vuelve a seleccionar un tema en el menú de la derecha para continuar."
        );
    }

    /* =========
     *  LÓGICA POR TEMA
     * ========= */

    private void processInputForTopic(Topic topic, String input) {
        switch (topic) {
            case U1_LF:
                System.out.println(">> Interpretando alfabeto y cadenas (Unidad 1 - Teoría de lenguajes formales)...");
                String[] partsLF = input.split(";", 2);
                if (partsLF.length == 2) {
                    String alphabet = partsLF[0].trim();
                    String strings = partsLF[1].trim();
                    System.out.println("   Alfabeto ingresado: " + alphabet);
                    System.out.println("   Cadenas ingresadas: " + strings);
                } else {
                    System.out.println("   Formato sugerido: {a,b} ; aab, abba, bab");
                }
                break;

            case U2_ER:
                System.out.println(">> Validación con expresiones regulares...");
                String[] partsER = input.split(";", 2);
                if (partsER.length == 2) {
                    String regex = partsER[0].trim();
                    String text = partsER[1].trim();
                    try {
                        boolean matches = Pattern.matches(regex, text);
                        System.out.println("   ER:    " + regex);
                        System.out.println("   Texto: " + text);
                        System.out.println("   Resultado: " + (matches ? "ACEPTADA" : "RECHAZADA"));
                    } catch (Exception e) {
                        System.out.println("   Error en la expresión regular: " + e.getMessage());
                    }
                } else {
                    System.out.println("   Formato esperado: ER ; cadena");
                }
                break;

            case U3_AF:
                System.out.println(">> Simulación simple de autómata finito (termina en sufijo)...");
                String[] partsAF = input.split(";", 2);
                if (partsAF.length == 2) {
                    String desc = partsAF[0].trim().toLowerCase();
                    String word = partsAF[1].trim();
                    String suffix = "";

                    int idx = desc.indexOf("termina en");
                    if (idx != -1) {
                        suffix = desc.substring(idx + "termina en".length()).trim();
                    }

                    if (!suffix.isEmpty()) {
                        boolean accepted = word.endsWith(suffix);
                        System.out.println("   Descripción: " + desc);
                        System.out.println("   Cadena:      " + word);
                        System.out.println("   Sufijo:      " + suffix);
                        System.out.println("   Resultado:   " + (accepted ? "ACEPTADA" : "RECHAZADA"));
                    } else {
                        System.out.println("   No se encontró un sufijo en la descripción. Usa algo como:");
                        System.out.println("   termina en ab ; aaab");
                    }
                } else {
                    System.out.println("   Formato esperado: termina en sufijo ; cadena");
                }
                break;

            case U4_LEX:
                System.out.println(">> Análisis léxico simple. Tokens encontrados:");
                Pattern tokenPattern = Pattern.compile(
                        "[a-zA-Z_][a-zA-Z0-9_]*" +   // identificadores
                                "|[0-9]+" +                  // números
                                "|[+\\-*/=;()]" +            // símbolos
                                "|\\S"                       // cualquier otro símbolo suelto
                );
                Matcher m = tokenPattern.matcher(input);
                while (m.find()) {
                    String tok = m.group();
                    System.out.println("   TOKEN: [" + tok + "]");
                }
                break;

            case U5_GRAM:
                System.out.println(">> Gramática recibida:");
                System.out.println("   " + input);
                if (input.contains("->")) {
                    System.out.println("   Parece una producción del tipo: A -> α");
                    System.out.println("   (Aquí podrías clasificar la gramática: tipo 0, 1, 2 o 3).");
                } else {
                    System.out.println("   No se detectó el símbolo '->'.");
                }
                break;

            case U6_MT:
                System.out.println(">> Descripción de Máquina de Turing recibida:");
                String[] partsMT = input.split(";", 2);
                if (partsMT.length == 2) {
                    String desc = partsMT[0].trim();
                    String tape = partsMT[1].trim();
                    System.out.println("   Descripción: " + desc);
                    System.out.println("   Cinta inicial: " + tape);
                    System.out.println("   (Aquí podrías simular paso a paso la MT sobre la cinta).");
                } else {
                    System.out.println("   Formato sugerido: descripcion ; cinta");
                }
                break;

            case U1_SEM:
                System.out.println(">> Simulación de análisis semántico (expresiones aritméticas)...");
                try {
                    ArithmeticCompiler.CompileResult semRes =
                            ArithmeticCompiler.compile(input);
                    System.out.println("   * La expresión es sintácticamente correcta.");
                    System.out.println("   * Tipo inferido: int.");
                    System.out.println("   * IR generado con " + semRes.ir.size() + " instrucciones.");
                } catch (RuntimeException ex) {
                    System.out.println("   [ERROR semántico/sintáctico] " + ex.getMessage());
                }
                break;

            case U2_IR:
                System.out.println(">> Generando código intermedio (IR) para la expresión...");
                try {
                    ArithmeticCompiler.CompileResult irRes =
                            ArithmeticCompiler.compile(input);
                    System.out.println("   === IR ORIGINAL ===");
                    for (IRInstruction inst : irRes.ir) {
                        System.out.println("   " + inst);
                    }
                } catch (RuntimeException ex) {
                    System.out.println("   [ERROR] " + ex.getMessage());
                }
                break;

            case U3_OPT:
                System.out.println(">> Optimización de la expresión ingresada...");
                try {
                    ArithmeticCompiler.CompileResult optRes =
                            ArithmeticCompiler.compile(input);

                    System.out.println("   === IR ORIGINAL ===");
                    for (IRInstruction inst : optRes.ir) {
                        System.out.println("   " + inst);
                    }

                    System.out.println("   === IR OPTIMIZADO (constant folding) ===");
                    for (IRInstruction inst : optRes.optimized) {
                        System.out.println("   " + inst);
                    }

                    System.out.println("   === CÓDIGO OBJETO ===");
                    for (String line : optRes.objectCode) {
                        System.out.println("   " + line);
                    }

                } catch (RuntimeException ex) {
                    System.out.println("   [ERROR] " + ex.getMessage());
                }
                break;

            case U4_OBJ:
                System.out.println(">> Generación de código objeto para máquina virtual ficticia...");
                try {
                    ArithmeticCompiler.CompileResult objRes =
                            ArithmeticCompiler.compile(input);

                    System.out.println("   === CÓDIGO OBJETO ===");
                    for (String line : objRes.objectCode) {
                        System.out.println("   " + line);
                    }
                } catch (RuntimeException ex) {
                    System.out.println("   [ERROR] " + ex.getMessage());
                }
                break;

            default:
                System.out.println(">> Tema no implementado aún.");
        }
    }

    /* =========
     *  UTILIDADES
     * ========= */

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void selectTopic(Topic topic, String description) {
        this.currentTopic = topic;
        infoArea.setText(description);
        String input = inputField.getText();
        boolean empty = (input == null) || input.trim().isEmpty();
        acceptButton.setDisable(empty);
    }
}
