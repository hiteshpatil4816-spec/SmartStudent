/**
 * Main.java  –  Entry Point
 * --------------------------
 * This is the FIRST class Java runs.
 * It simply starts the UI which handles everything else.

 * HOW TO RUN (after setup):
 *   javac -cp ".;mysql-connector-java.jar" *.java
 *   java  -cp ".;mysql-connector-java.jar" Main
 */
public class Main {

    public static void main(String[] args) {
        // Start the application - shows login screen, then main menu
        UI.start();
    }
}
