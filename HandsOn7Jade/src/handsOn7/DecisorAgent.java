package handsOn7;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Properties;
import java.util.TreeMap;

public class
DecisorAgent extends Agent {
    @Override protected void setup() {
        System.out.println("[decisor] Listo.");
        addBehaviour(new OneShotBehaviour() {
            @Override public void action() {
                String data = readInput();
                if (data == null || data.trim().isEmpty()) { System.out.println("[decisor] Sin datos de entrada."); doDelete(); return; }
                String destination = destination(data);
                if (destination == null) { System.out.println("[decisor] Entrada no reconocida. Use X/Y o N y parámetros estocásticos."); doDelete(); return; }
                ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
                request.addReceiver(new AID(destination, AID.ISLOCALNAME));
                request.setContent(data);
                request.setConversationId("hands-on-7");
                System.out.println("[decisor] Enviando solicitud a " + destination + ".");
                send(request);
            }
        });
        addBehaviour(new CyclicBehaviour() {
            @Override public void action() {
                ACLMessage reply = receive();
                if (reply == null) { block(); return; }
                if (reply.getPerformative() == ACLMessage.INFORM) {
                    System.out.println("\n=== RESULTADO FINAL ===\n" + reply.getContent());
                    doDelete();
                }
            }
        });
    }

    private String readInput() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("datos.properties")) {
            p.load(in);
            TreeMap<String,String> sorted = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            for (String key : p.stringPropertyNames()) sorted.put(key.trim(), p.getProperty(key).trim());
            StringBuilder s = new StringBuilder();
            sorted.forEach((k,v) -> { if (s.length() > 0) s.append(';'); s.append(k).append('=').append(v); });
            if (s.length() > 0) return s.toString();
        } catch (IOException ignored) { }
        if (GraphicsEnvironment.isHeadless()) return null;
        return JOptionPane.showInputDialog(null, "Pares clave=valor separados por punto y coma", "Hands-On 7", JOptionPane.QUESTION_MESSAGE);
    }

    private String destination(String data) {
        boolean x = false, y = false, n = false;
        for (String pair : data.replace('|',';').split(";")) {
            String[] kv = pair.split("=", 2); if (kv.length != 2) continue;
            String key = kv[0].trim().toLowerCase(Locale.ROOT);
            if (key.equals("y")) y = true;
            if (key.equals("x") || key.matches("x\\d+")) x = true;
            if (key.equals("n")) n = true;
        }
        if (x && y) return "predictivo";
        if (n && !y) return "estocastico";
        return null;
    }
}
