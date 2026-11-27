package handsOn7;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.*;

public class EstocasticoAgent extends Agent {
    @Override protected void setup() {
        System.out.println("[estocastico] Listo (Transformada Inversa: distribución uniforme).");
        addBehaviour(new CyclicBehaviour() {
            @Override public void action() {
                ACLMessage msg=receive(); if(msg==null){block();return;} if(msg.getPerformative()!=ACLMessage.REQUEST)return;
                String result;try{result=simulate(msg.getContent());}catch(RuntimeException e){result="Error en los datos estocásticos: "+e.getMessage();}
                ACLMessage reply=msg.createReply();reply.setPerformative(ACLMessage.INFORM);reply.setContent(result);send(reply);
            }
        });
    }
    private String simulate(String raw){
        Map<String,Double> p=new HashMap<>();for(String part:raw.replace('|',';').split(";")){String[] kv=part.split("=",2);if(kv.length==2)p.put(kv[0].trim().toLowerCase(Locale.ROOT),Double.parseDouble(kv[1].trim()));}
        int n=p.getOrDefault("n",200.0).intValue();double a=p.getOrDefault("a",2.0),b=p.getOrDefault("b",8.0),limit=p.getOrDefault("t_max",6.0);
        if(n<=0)throw new IllegalArgumentException("N debe ser positivo.");if(!(b>a))throw new IllegalArgumentException("b debe ser mayor que a.");
        Random random=new Random();int failures=0;for(int i=0;i<n;i++){double u=random.nextDouble();double sample=a+u*(b-a);if(sample>limit)failures++;}
        double percent=100.0*failures/n;double theoretical=100.0*Math.max(0,Math.min(1,(b-Math.max(a,limit))/(b-a)));
        return String.format(Locale.US,"Método: Transformada Inversa, T ~ Uniforme(a,b)\nParámetros: N=%d, a=%.3f, b=%.3f, T_max=%.3f\nMuestras que exceden T_max: %d de %d\nProbabilidad estimada de falla: P_falla = %.2f %%\nReferencia teórica para la uniforme: %.2f %%",n,a,b,limit,failures,n,percent,theoretical);
    }
}
