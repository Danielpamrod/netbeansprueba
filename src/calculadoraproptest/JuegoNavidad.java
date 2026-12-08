package calculadoraproptest;
//==========================IMPORTS==========================\\
import javax.swing.*; //Permite crear GUI avanzadas, extiende java.awt
import java.awt.*; //Se utiliza para crear interfaces gráficas de usuario (GUI)
import java.awt.event.*; //Permite el manejo de eventos en la GUI
import java.util.ArrayList; //Permite listas dinámicas
import java.util.Random;    //Generador de números aleatorios
import java.io.File;    //Permite buscar archivos en el ordenador
import java.io.IOException; //Ayuda a capturar errores con el try-catch
import javax.imageio.ImageIO; //Permite leer las imágenes y convertirlas en objetos

public class JuegoNavidad extends JFrame {  //Declara la clase principal
//==========================CONSTRUCTOR VENTANA==========================\\
    public JuegoNavidad() {   //Constructor
        setTitle("Salva la Navidad");   //Título
        setSize(800, 600);  //Tamaño de la ventana
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  //Al cerrar el programa con la cruz roja, solo se cierra la ventana no el programa
        setLocationRelativeTo(null);    //Centra la pantalla en el medio de la pantalla
        setResizable(false);    //Evita que el usuario pueda manipular el tamaño de la ventana
        PanelJuego panel = new PanelJuego();    //Crea el panel sobre el que se dibuja el juego
        add(panel); //Mete el panel en la ventana
    }
    //==========================CLASE PANEL==========================\\
    class PanelJuego extends JPanel implements ActionListener, KeyListener { //Clase que genera el panel

        int JUGADORX = 360; //Indica la posicion inicial del jugador (en el axis x)
        final int JUGADORY = 485;  //Indica la posicion inicial del jugador (en el axis y) es final pq nunca varía
        final int JUGADORANCHO = 80;   //Ancho del jugador
        final int JUGADORALTO = 80;    //Alto del jugador
        final int VELOCIDADJUGADOR = 20;   //Cuantos píxeles se mueve el jugador por input

        final int BALAANCHO = 20;  //Ancho de la bala
        final int BALAALTO = 40;   //Alto de la bala

        ArrayList<Point> disparos = new ArrayList<>();  //Lista que guardará las balas que disparemos POINT ES UNA CLASE DE JAVA AWT QUE GUARDA COORDENADAS
//==========================CLASE ENEMIGO==========================\\
        class Enemigo {
            int x, y;   //Variables que indican su posición
            int ancho = 64, alto = 64;  //Ancho y alto de los enemigos
            int velocidad;  //Variable velocidad de caída del enemigo 
            Enemigo(int x, int y, int velocidad) {  //
                this.x = x; //
                this.y = y; //
                this.velocidad = velocidad;//Estas cuatro líneas ayudan a dar los valores para generar nuevos enemigos
            }
        }
        ArrayList<Enemigo> enemigos = new ArrayList<>(); //Lista que guardará a los enemigos
//==========================VARIABLES ESTRUCTURA==========================\\

        Timer timer;    //Timer que permite actualizar el juego por fotogramas
        Random random = new Random();   //Genera números aleatorios que usaremos para generar enemigos
        int puntuacion = 0; //Contador de puntos
        int vidas = 3; //Contador de vidas
        boolean Derrota = false; //Boolean que indica derrota
        boolean Victoria = false; //Boolean que indica victoria
        boolean Pausa = false; //Boolean que indica pausa
        int tick = 0; //Contador que suma cada fotograma, lo uso más adelante
        int nivel = 1;  //Nivel del juego, que aumenta la dificultad

        Image imgFondoJuego; //
        Image imgJugador; //
        Image imgEnemigo; //
        Image imgBala; //
        Image imgFondoVictoria; //
        Image imgFondoDerrota; //
        Image imgPausa; //Imágenes
//==========================CONSTRUCTOR PANEL==========================\\
        PanelJuego() {
            setBackground(Color.BLACK); //Pinta el fondo de negro por defecto (por si falla la imagen)
            setFocusable(true); //Si responde a los inputs del jugador
            addKeyListener(this); //Escucha los inputs

            try {
                //Intenta cargar las imágenes
                imgFondoJuego = ImageIO.read(new File("src/calculadoraproptest/imagenes/fondo.png"));
                imgJugador = ImageIO.read(new File("src/calculadoraproptest/imagenes/meimeifinal.png"));
                imgEnemigo = ImageIO.read(new File("src/calculadoraproptest/imagenes/santafinal.png"));
                imgBala = ImageIO.read(new File("src/calculadoraproptest/imagenes/bolafinal.png"));
                imgFondoVictoria = new ImageIcon("src/calculadoraproptest/imagenes/victoria.gif").getImage(); //Esta línea es distintas porque carga un gif
                imgFondoDerrota = ImageIO.read(new File("src/calculadoraproptest/imagenes/derrota.png"));
                imgPausa = ImageIO.read(new File("src/calculadoraproptest/imagenes/pausa.png"));
                
            } catch (IOException e) { //Si no cargan da mensaje de error en la consola y usa los dibujos default
                System.out.println("⚠️ ERROR: No se pudo cargar una o más imágenes.");
                System.out.println("Revisa que las rutas y los nombres de los archivos sean exactos.");
                e.printStackTrace();
            }

            timer = new Timer(30, this);    //Timer del juego, avanza un tick cada 30 milisegundos
            timer.start();  //Comienza el timer al empezar el juego
        }
//==========================BUCLE DEL JUEGO==========================\\
        @Override
        public void actionPerformed(ActionEvent e) {    //Cada tick se ejecuta este método
            if (Derrota || Victoria) {  //Si el usuario a perdido o ganado
                repaint();  //Redibuja la pantalla
                return; //Y detiene el juego
            }
            tick++; //Suma un tick si no es el caso

            for (int i = disparos.size() - 1; i >= 0; i--) { //Contador de los disparos, de atrás hacia delante
                Point d = disparos.get(i); //Genera un disparo
                d.y -= 15;  //Mueve el disparo 15 píxeles hacia arriba
                if (d.y < 0) {  //Si el disparo se sale de la ventana
                    disparos.remove(i); //Lo borra
                }
            }

            for (int i = enemigos.size() - 1; i >= 0; i--) { //Contador de enemigos, de atrás hacia delante
                Enemigo ene = enemigos.get(i);  //Genera un enemigo
                ene.y += ene.velocidad; //Mueve al enemigo hacia abajo con su propia velocidad

                if (ene.y + ene.alto >= JUGADORY && //Si el enemigo esta en la misma y que el jugador
                        ene.x + ene.ancho >= JUGADORX && //Si el enemigo esta en la misma x que el jugador
                        ene.x <= JUGADORX + JUGADORANCHO) { //Si el enemigo colisiona con el jugador
                    enemigos.remove(i); //Se borra al enemigo
                    vidas--;    //Quita una vida
                    if (vidas <= 0) {   //Si las vidas son iguales o menores a 0
                        Derrota = true; //Pantalla de derrota
                    }
                    continue; //Salta al siguiente enemigo
                }

                if (ene.y > getHeight()) {  //Si el enemigo se ha salido de la pantalla por abajo
                    enemigos.remove(i); //Borra al enemigo
                }
            }

            for (int i = disparos.size() - 1; i >= 0; i--) {    //Contador de disparos, igual que antes, de atrás hacia delante
                Point d = disparos.get(i);  //Genera un disparo
                boolean impacto = false;   //Preparo un boolean por si la bala golpea a un enemigo
                for (int j = enemigos.size() - 1; j >= 0; j--) {  //Contador de enemigos, de atrás hacia delante
                    Enemigo ene = enemigos.get(j);  //Genera un enemigo
                    if (d.x >= ene.x && d.x <= ene.x + ene.ancho &&//
                            d.y >= ene.y && d.y <= ene.y + ene.alto) {  //Estas líneas comprueban las colisiones entre balas y enemigos
                        enemigos.remove(j); //Borra enemigo
                        disparos.remove(i); //Borra bala
                        puntuacion += 10;   //Suma 10 puntos
                        impacto = true;     //La bala impacta
                        
                        if (puntuacion >= 200) {    //Si el usuario tiene 200 o más puntos
                            Victoria = true;    //Pantalla victoria
                        }
                        break;  //Como se borró el disparo, ya no nos interesa
                    }
                }
                if (impacto) continue; //Si el disparo dió, se repite con el siguiente disparo
            }

            int frecuencia = Math.max(20, 60 - nivel * 5);  //Calcula cada cuantos ticks se genera un enemigo, el tiempo se reduce por cada nivel
            if (tick % frecuencia == 0) {   //Si el contador coincide con el tick
                int x = random.nextInt(Math.max(1, getWidth() - 80));   //Se escoge una posición de x aleatoria
                int vel = 1 + random.nextInt(2) + nivel / 3;    //Elige una velocidad aleatoria
                enemigos.add(new Enemigo(x, -70, vel)); //Crea un nuevo enemigo y lo añade al array de enemigos
            }

            if (puntuacion == 50 || puntuacion == 100 || puntuacion == 150) {  //Si la puntuación llega a 50/100/150
                nivel = puntuacion / 50 + 1;   //Sube de nivel
            }

            repaint(); //Se vuelve a pintar con las nuevas posiciones
        }
//==========================DIBUJO==========================\\
        @Override
        public void paintComponent(Graphics g) { //Se ejecuta cada vez que se llama a repaint
            super.paintComponent(g);    //Borra todo antes de nada, para evitar resquicios
            
            if (imgFondoJuego != null) {    //Si hay imagen de fondo, la estira para ocupar la ventana
                g.drawImage(imgFondoJuego, 0, 0, getWidth(), getHeight(), this);
            }

            g.setColor(Color.WHITE);    //Dibuja el efecto de nieve
            for (int i = 0; i < 50; i++) {  //50 copos de nieve 
                int sx = (i * 97 + tick / 2) % getWidth();
                int sy = (i * 61) % getHeight();//EXPLICAR ESTAS FORMULAS EN EL DOCUMENTO
                g.fillRect(sx, sy, 2, 2);
            }
            
            if (imgJugador != null) {   //Si existe la imagen del jugador 
                g.drawImage(imgJugador, JUGADORX, JUGADORY, JUGADORANCHO, JUGADORALTO, this);   //La dibuja
            } else {//Si no
                g.setColor(Color.CYAN); //Crea un triángulo cian como placeholder
                int[] xPts = {JUGADORX, JUGADORX + JUGADORANCHO / 2, JUGADORX + JUGADORANCHO};  //Medidas del jugador
                int[] yPts = {JUGADORY + JUGADORALTO, JUGADORY, JUGADORY + JUGADORALTO};    //Medidas del jugador
                g.fillPolygon(xPts, yPts, 3);
            }

            for (Enemigo ene : enemigos) {
                if (imgEnemigo != null) {   //Más de lo mismo, imagen del enemigo, si no, placeholder
                    g.drawImage(imgEnemigo, ene.x, ene.y, ene.ancho, ene.alto, this);
                } else {
                    g.setColor(new Color(255, 80, 80)); //Óvalo rojo
                    g.fillOval(ene.x, ene.y, ene.ancho, ene.alto);
                }
            }

            for (Point d : disparos) {  //Lo mismo, imagen, si no placeholder
                if (imgBala != null) {
                    g.drawImage(imgBala, d.x - (BALAANCHO / 2), d.y, BALAANCHO, BALAALTO, this);
                } else {
                    g.setColor(Color.YELLOW);   //Rectángulo amarillo
                    g.fillRect(d.x, d.y, BALAANCHO, BALAALTO);
                }
            }

            g.setColor(Color.WHITE);    //El HUD, color
            g.setFont(new Font("Arial", Font.BOLD, 16)); //Fuente de la letra
            g.drawString("Puntuación: " + puntuacion + " / 200", 15, 30); //Puntuación y coordenadas
            g.drawString("Nivel: " + nivel, 15, 55);    //Nivel y coordenadas
            g.drawString("Vidas: " + vidas, 15, 80);    //Vidas y coordenadas

            g.setColor(Color.BLACK); //HUD controles, color
            g.setFont(new Font("Arial", Font.PLAIN, 14)); //Fuente
            g.drawString("← → mover   |   ESPACIO disparar | P pausa", 15, getHeight() - 15); //Leyenda, esquina izquierda
             
            if (Derrota || Victoria) {  //Si el juego ha terminado (por victoria o derrota)
                g.setColor(new Color(0, 0, 0, 200));    //Fondo negro
                g.fillRect(0, 0, getWidth(), getHeight());  //LLena la ventana

                if (Victoria && imgFondoVictoria != null) { //Si hay fondo de victoria lo dibuja
                    g.drawImage(imgFondoVictoria, 0, 0, getWidth(), getHeight(), this); //Llena la ventana con la imagen
                } else if (!Victoria && imgFondoDerrota != null) { //Si hay fondo de derrota lo dibuja
                    g.drawImage(imgFondoDerrota, 0, 0, getWidth(), getHeight(), this); //Llena la ventana con la imagen
                }

                FontMetrics fm; //Clase de java que mide las letras (para centrarlas)
                String msg, msg3; //Variables para los textos de victoria, derrota y pulsa r

                if (Victoria) { //Si se gana
                    g.setColor(new Color(255, 215, 0)); //Color amarillo
                    g.setFont(new Font("Arial", Font.BOLD, 60)); //Fuente de la letra
                    msg = "¡Has salvado la Navidad!";   //Texto
                    fm = g.getFontMetrics();    //Centrar el texto
                    int x = (getWidth() - fm.stringWidth(msg)) / 2; //Centra el texto
                    int y = getHeight() / 2 - 40; //Centra el texto
                    
                    g.setColor(Color.BLACK); //
                    g.drawString(msg, x + 2, y + 2); //
                    g.setColor(new Color(255, 215, 0)); //
                    g.drawString(msg, x, y); //Dibuja todo el texto en el centro
                } else {
                    g.setColor(Color.RED); //Color rojo
                    g.setFont(new Font("Arial", Font.BOLD, 60)); //Fuente de la letra
                    msg = "Han Destruido la Navidad"; //Texto
                    fm = g.getFontMetrics();    //Centra el texto
                    int x = (getWidth() - fm.stringWidth(msg)) / 2; //Centra el texto
                    int y = getHeight() / 2 - 40; //Centra el texto
                    
                    g.setColor(Color.BLACK); //
                    g.drawString(msg, x + 2, y + 2); //
                    g.setColor(Color.RED); //
                    g.drawString(msg, x, y); //Dibuja todo el texto en el centro
                }

                g.setColor(Color.WHITE); //
                g.setFont(new Font("Arial", Font.BOLD, 20)); //
                msg3 = "Pulsa R para volver a jugar";  //
                fm = g.getFontMetrics();  //
                int x3 = (getWidth() - fm.stringWidth(msg3)) / 2; //
                int y3 = getHeight() / 2 + 80; //
                
                g.setColor(Color.BLACK); //
                g.drawString(msg3, x3 + 2, y3 + 2); //
                g.setColor(Color.WHITE); //
                g.drawString(msg3, x3, y3); //Todas estas líneas son más de lo mismo, pero para el mensaje de volver a jugar
            }
            
            if (Pausa) {    //Si se pausa
                g.setColor(new Color(0, 0, 0, 150)); //Fondo de color negro translúcido
                g.fillRect(0, 0, getWidth(), getHeight());  //Ocupa toda la ventana


                int anchoGato = 250; 
                int altoGato = 250; //Tamaño de los gatos en el menú de pausa
                
                int yGato = (getHeight() / 2) - 80;  //Altura a la que estan los gatos

                if (imgPausa != null) { //Si se detecta imagen del gato
                    int xGatoIzq = (getWidth() / 2) - 350; //Coordenada x del gato de la izquierda
                    g.drawImage(imgPausa, xGatoIzq, yGato, anchoGato, altoGato, this); //Dibuja el gato de la izquierda

                    int xGatoDer = (getWidth() / 2) + 100;  //Coordenada x del gato de la derecha
                    g.drawImage(imgPausa, xGatoDer + anchoGato, yGato, -anchoGato, altoGato, this); //Dibuja el gato de la derecha (ancho negativo para darle efecto espejo
                }

                g.setColor(Color.GREEN); //Color del texto
                g.setFont(new Font("Arial", Font.BOLD, 60)); //Fuente del texto
                String msgPausa = "PAUSA"; //Texto
                FontMetrics fmP = g.getFontMetrics(); //Centra el texto
                int xP = (getWidth() - fmP.stringWidth(msgPausa)) / 2; //Fuente del texto
                int yP = (getHeight() / 2) + 20; //Centra el texto
                g.drawString(msgPausa, xP, yP); //Dibuja el texto
                
                g.setFont(new Font("Arial", Font.PLAIN, 20)); //Color del texto
                String msgPausa2 = "Pulsa P para continuar"; //Texto
                FontMetrics fmP2 = g.getFontMetrics(); //Centra el texto
                int xP2 = (getWidth() - fmP2.stringWidth(msgPausa2)) / 2; //Centra el texto
                g.drawString(msgPausa2, xP2, yP + 50); //Dibuja el texto
            }
        }
//==========================CONTROLES==========================\\
        @Override 
        public void keyPressed(KeyEvent e) { //Método que se ejecuta cuando el usuario presiona una tecla
            int key = e.getKeyCode(); //Guarda el valor de la tecla que se pulse

            if (Derrota || Victoria) { //Si el usuario ganó o perdió
                if (key == KeyEvent.VK_R) { //Si se presiona "R"
                    reiniciar(); //Se reinicia el juego
                }
                return; //Si se esta en pantalla de victoria o derrota, solo responde a la "R"
            }

            if (key == KeyEvent.VK_P) { //Si se presiona la "P"
                Pausa = !Pausa; //Se cambia el estado de pausa
                if (Pausa) { //Si no esta pausado
                    timer.stop(); //Pausa el juego
                } else { //Si esta pausado
                    timer.start(); //Lo despausa
                }
                repaint(); //Re dibuja la ventana
                return; 
            }

            if (Pausa) { //Si se esta en pausa
                return;  //No procesa inputs (solo la "P" estipulada antes)
            }

            switch (key) {  //Inicio de switch
                case KeyEvent.VK_LEFT: //Si flecha izquierda
                    JUGADORX -= VELOCIDADJUGADOR; //Resta velocidad al jugador (se mueve a la izquierda)
                    if (JUGADORX < 0) JUGADORX = 0; //Si se pasa del borde, lo detiene en 0 (el borde izquierda)
                    break;
                case KeyEvent.VK_RIGHT: //Si flecha derecha
                    JUGADORX += VELOCIDADJUGADOR; //Suma velocidad al jugador (se mueve a la derecha)
                    if (JUGADORX > getWidth() - JUGADORANCHO) { //Si el jugador fuese a pasarse del borde
                        JUGADORX = getWidth() - JUGADORANCHO; //Lo detiene al límite (para que la hitbox del jugador no se salga de la ventana)
                    }
                    break;
                case KeyEvent.VK_SPACE: //Si "espacio"
                    disparos.add(new Point(JUGADORX + JUGADORANCHO / 2 - (BALAANCHO / 2), JUGADORY - BALAALTO)); //Se crea un disparo justo encima del jugador
                    break;
//==========================CHEATS DEL PROGRAMADOR==========================\\
                case KeyEvent.VK_Z: //Si "Z"
                    Victoria = true; //Ganas
                    break;
                case KeyEvent.VK_X: //Si "X"
                    vidas = 0; //Bajan las vidas a 0
                    Derrota = true; //Pierdes
                    break;
            }
        }
//==========================REINICIO Y MÉTODOS VACIOS==========================\\

        private void reiniciar() { //Reinicia el juego
            disparos.clear(); //Borra disparos
            enemigos.clear(); //Borra enemigos
            puntuacion = 0; //Pone la puntuación a 0
            vidas = 3; //Pone las vidas a 3
            nivel = 1; //Pone el nivel a 1
            tick = 0; //Pone los ticks a 0
            Derrota = false; //Quita la pantalla de derrota
            Victoria = false; //Quita la pantalla de victoria
            Pausa = false; //Quita la pausa
            JUGADORX = getWidth() / 2 - JUGADORANCHO / 2; //Centra al jugador
            timer.start(); //Enciende el timer
        }

        @Override public void keyReleased(KeyEvent e) {} //
        @Override public void keyTyped(KeyEvent e) {} //Método obligatorio por java, aunque no se use
    }
}