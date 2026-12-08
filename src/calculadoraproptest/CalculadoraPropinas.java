package calculadoraproptest; //Originalmente era para testear pero lo evolucioné y le cambie el nombre, el package tiene que quedar como el original
//==========================IMPORTS==========================\\
import javax.swing.*; //Permite crear GUI avanzadas, extiende java.awt
import java.awt.*; //Se utiliza para crear interfaces gráficas de usuario (GUI)
 //Estos dos últimos permiten el manejo de eventos en la GUI LOS PUEDO QUITAR PORQUE USO LAMBDAS

public class CalculadoraPropinas extends JFrame { //Declara la clase principal e identifica que es una ventana con "extends JFrame"
//==========================VARIABLES GLOBALES==========================\\
    private JTextField campoCosto; //Declara el campo de texto donde va el coste de la comida
    private JTextField campoPropinaCustom; //Declara el campo de texto en donde va la propina personalizada
    private JButton btnCalcular; //Declara el botón para calcular el costo total
    private ButtonGroup grupoPropinas; //Declara el grupo de botones de la propina, para que solo se pueda escoger una opción
    private JRadioButton rb5, rb10, rb15, rbCustom; //Declara las opciones de propina
    private JTextArea areaRecibo; //Declara una zona de texto donde se va a mostrar el recibo
//==========================CONSTRUCTOR VENTANA==========================\\
    public CalculadoraPropinas() { 
        setTitle("Calculadora de Propinas"); //Título
        setSize(450, 500); //Define el tamaño de la ventana
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //Al cerrar la ventana, se cierra el programa
        setLocationRelativeTo(null); //Centra la ventana en mitad de la pantalla al abrir el progama
        setLayout(new BorderLayout(10, 10)); //MIRAR DE QUITAR
//==========================PANEL SUPERIOR(COSTO)==========================\\
        JPanel panelCosto = new JPanel(new FlowLayout()); //Crea un panel y le dice que organize los elementos en fila
        panelCosto.add(new JLabel("Costo de la comida: ")); //Añade el texto al panel
        campoCosto = new JTextField(10); //Crea una caja de texto con límite de 10 caracteres
        panelCosto.add(campoCosto); //Añade la caja al panel
        panelCosto.add(new JLabel("€"));        //ERROR QUE TUVE QUE ARREGLAR, EL EURO SE ME PONIA DELANRTE EN LA LINEA 30
        add(panelCosto, BorderLayout.NORTH); //Coloca el panel en la parte superior de la ventana
//==========================PANEL CENTRAL(PROPINAS)==========================\\
        JPanel panelPropinas = new JPanel(); //Crea un panel
        panelPropinas.setLayout(new BoxLayout(panelPropinas, BoxLayout.Y_AXIS)); //Organiza los elementos del panel en columna
        panelPropinas.setBorder(BorderFactory.createTitledBorder("¿Cuánta propina quieres dejar?")); //Pone el texto en un borde estético
        
        grupoPropinas = new ButtonGroup(); //Crea el grupo de botones de la propina (son tipo radio, excluyentes)
        rb5 = new JRadioButton("5%"); //Botón del 5%
        rb10 = new JRadioButton("10%"); //Botón del 10%
        rb15 = new JRadioButton("15%"); //Botón del 15%
        rbCustom = new JRadioButton("Personalizada: "); //Botón personalizada
        grupoPropinas.add(rb5); //
        grupoPropinas.add(rb10); //
        grupoPropinas.add(rb15); //
        grupoPropinas.add(rbCustom); //Estas 4 líneas añaden los botones al grupo que creé
        

        campoPropinaCustom = new JTextField(8); //Crea la caja de texto para la propina p.
        campoPropinaCustom.setEnabled(false); //Hace que empiece desactivada, la default es el 10%

        rb10.setSelected(true); //Marca el botón 10% por defecto
        
//==========================FUNCIONES LAMBDA EXPLICAR EN DOCUMENTO
        rbCustom.addActionListener(e -> campoPropinaCustom.setEnabled(true)); //Cuando se hace click en la propina custom, se desbloquea la caja de texto
        rb5.addActionListener(e -> campoPropinaCustom.setEnabled(false)); //
        rb10.addActionListener(e -> campoPropinaCustom.setEnabled(false)); //
        rb15.addActionListener(e -> campoPropinaCustom.setEnabled(false)); //Cuando se hace click en cualquiera otra opción, se bloquea la propina custom

        JPanel panelCustom = new JPanel(new FlowLayout(FlowLayout.LEFT)); //Crea una fila para el custom que agrupa el botón,
        panelCustom.add(rbCustom); //                                     //  el texto y la caja de texto en una línea a la izquierda del panel
        panelCustom.add(campoPropinaCustom); //
        panelCustom.add(new JLabel(" €")); //Añade el botón, caja y texto a la fila  //ERROR QUE TUVE QUE ARREGLAR, EL EURO SE ME PONIA DELANRTE EN LA LINEA 45

        panelPropinas.add(rb5); //
        panelPropinas.add(rb10); //
        panelPropinas.add(rb15); //
        panelPropinas.add(panelCustom); //Añade todos los botones al panel

        add(panelPropinas, BorderLayout.CENTER); //Coloca el panel en la mitad de la ventana

//==========================PANEL INFERIOR(BOTÓN Y RECIBO)==========================\\
        JPanel panelInferior = new JPanel(new BorderLayout(5, 5)); //Crea el panel inferior con su propio diseño para el borde

        btnCalcular = new JButton("Calcular Total"); //Crea el botón que calcula la propina
//==========================FUNCIONES LAMBDA EXPLICAR EN DOCUMENTO
        btnCalcular.addActionListener(e -> calcularPropina()); //Llama al método que calcula la propina

        areaRecibo = new JTextArea(8, 30); //Crea la caja de texto donde imprimo el recibo  
        areaRecibo.setEditable(false); //Evita que el usuario escriba sobre el recibo
        areaRecibo.setFont(new Font("Monospaced", Font.PLAIN, 13)); //Cambia el tipo de letra, queda más limpio con esta
        areaRecibo.setBorder(BorderFactory.createTitledBorder("Recibo")); //Borde con título

        panelInferior.add(btnCalcular, BorderLayout.NORTH); //Pone el botón en la parte superior del panel
        panelInferior.add(new JScrollPane(areaRecibo), BorderLayout.CENTER); //Pone el recibo debajo del botón, con JScrollPane permite scrollear si el recibo es muy largo

        add(panelInferior, BorderLayout.SOUTH); //Coloca el panel inferior en la parte baja de la ventana
    }
//==========================MÉTODO CALCULAR PROPINA==========================\\
      private void calcularPropina() { //Método para calcular las propinas
        try {       //Inicio de un try-catch 
            String textoCosto = campoCosto.getText().trim().replace(",", "."); //Le quita al número que puso el usuario los espacios y cambia las comas por puntos, para evitar errores de java
            if (textoCosto.isEmpty()) { //Si la caja de costo esta vacia
                JOptionPane.showMessageDialog(this, "Introduce el costo de la comida.", //Genera un mensaje de error
                        "Error", JOptionPane.ERROR_MESSAGE); //El error aparece en una nueva ventana (popup)
                return; //Sale del método
            }
            double costo = Double.parseDouble(textoCosto); //Convierte el número del usuario en un double para trabajar con el
            if (costo <= 0) { //Si el número es igual o menor que 0
                JOptionPane.showMessageDialog(this, "El costo debe ser mayor que 0.", //Mensaje de error
                        "Error", JOptionPane.ERROR_MESSAGE); //Popup del error
                return; //Sale del método
            }

            double propina; //Declara la variable "propina"
            String textoEtiqueta; //Declara la variable que guarda el texto al lado del número de la propina (si es 5%, 10%, personalizada....)

            if (rbCustom.isSelected()) { //Si el usuario escoje la opción personalizada
                String textoPropina = campoPropinaCustom.getText().trim(); //Coje el valor que haya en la caja quitandole los espacios de los extremos

//==========================EASTER EGG==========================\\
                if (textoPropina.equals("2004")) { //Si el usuario escribe 2004 en la opcion custom
                    int opcion = JOptionPane.showConfirmDialog(this, //Sale un popup 
                            "¡Has desbloqueado el juego secreto! ¿Quieres salvar la Navidad?", //Con este texto
                            "Easter Egg", JOptionPane.YES_NO_OPTION);
                    if (opcion == JOptionPane.YES_OPTION) { //Si se clicka en "Si"
                        abrirJuego();   //Se abre el juego
                    }
                    return; //Si se clicka que no, detiene la ejecución ESTO ES UN PROBLEMA, SI TENGO TIEMPO MIRAR
                }
//==========================EASTER EGG==========================\\

                if (textoPropina.isEmpty()) { //Si la custom esta seleccionada pero sin valores
                    JOptionPane.showMessageDialog(this, "Introduce la propina personalizada.", //Mensaje de error
                            "Error", JOptionPane.ERROR_MESSAGE);    //Popup
                    return; //Devuelve el método
                }
                propina = Double.parseDouble(textoPropina.replace(",", ".")); //Linea 92  //Le quita al número que puso el usuario los espacios y cambia las comas por puntos, para evitar errores de java
                if (propina < 0) {  //Si la propina es menor que 0
                    JOptionPane.showMessageDialog(this, "La propina no puede ser negativa.", //Mensaje de error
                            "Error", JOptionPane.ERROR_MESSAGE);    //Con popup
                    return; //Devuelve el método
                }
                
                textoEtiqueta = "Personalizada"; //Si la opción es custom, aparece este texto en el recibo (en vez de 10% etc)
                
            } else if (rb5.isSelected()) { //Si escoges la propina 5%
                propina = costo * 0.05; //Fórmula para la propina 5%
                textoEtiqueta = "5%"; //Texto del recibo 5%
            } else if (rb10.isSelected()) { //Si escoges la propina 10%
                propina = costo * 0.10; //Fórmula para la propina 10%
                textoEtiqueta = "10%"; //Texto del recibo 10%
            } else {                    //Si escoges la propina 15%
                propina = costo * 0.15; //Fórmula para la propina 15%
                textoEtiqueta = "15%"; //Texto del recibo 15%
            }
            double totalConPropina = costo + propina; //Coste total final, propina incluída
            
            StringBuilder recibo = new StringBuilder(); //Crea el string con el que se dibuja el recibo
            recibo.append("========================================\n");  //El \n al final indica salto de línea
            recibo.append("          RECIBO DE PAGO\n");                  //
            recibo.append("========================================\n");  //
            recibo.append(String.format(" Precio comida:      %,.2f €\n", costo)); //Es demasiado texto para el comentario
            recibo.append(String.format(" Propina (%s):       %,.2f €\n", textoEtiqueta, propina)); //Lo explico con detalle en el pdf
            recibo.append("----------------------------------------\n");
            recibo.append(String.format(" TOTAL A PAGAR:      %,.2f €\n", totalConPropina)); //Lo mismo (me estoy durmiendo sobre el teclado)
            recibo.append("========================================\n"); //El \n al final indica salto de línea
            recibo.append("      ¡Gracias por su visita!\n");           //El \n al final indica salto de línea

            areaRecibo.setText(recibo.toString()); //Convierte el string en texto y lo coloca en la zona que le indicamos previamente (Línea 84)

        } catch (NumberFormatException ex) {        //El catch por si el usuario introduce algo no válido (Letras, símbolos...)
            JOptionPane.showMessageDialog(this, "Introduce un número válido.",  //Mensaje de error
                    "Error", JOptionPane.ERROR_MESSAGE);    //Pop up
        }
    }
//==========================MÉTODOS FINALES(JUEGO Y MAIN)==========================\\
    private void abrirJuego() { //Método que ejecuta el easter egg
        SwingUtilities.invokeLater(() -> {  //Abre el juego de forma segura dentro del hilo gráfico de java (esto esta parafraseado)
            JuegoNavidad juego = new JuegoNavidad(); //Crea una instancia del juego
            juego.setVisible(true); //Hace que la nueva ventana sea visible
        });
    }

    public static void main(String[] args) {    //Main, permíte que se ejecute el programa
        SwingUtilities.invokeLater(() -> { //Abre el juego de forma segura dentro del hilo gráfico de java (esto esta parafraseado)
            CalculadoraPropinas ventana = new CalculadoraPropinas(); //Crea una instancia de la calculadora
            ventana.setVisible(true);   //Hace que la ventana sea visible
        });
    }
}



