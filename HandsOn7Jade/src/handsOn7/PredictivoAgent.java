package handsOn7;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.*;

public class PredictivoAgent extends Agent {
    @Override protected void setup() {
        System.out.println("[predictivo] Listo.");
        addBehaviour(new CyclicBehaviour() {
            @Override public void action() {
                ACLMessage msg = receive();
                if (msg == null) { block(); return; }
                if (msg.getPerformative() != ACLMessage.REQUEST) return;
                String result;
                try { result = calculate(msg.getContent()); }
                catch (RuntimeException ex) { result = "Error en los datos predictivos: " + ex.getMessage(); }
                ACLMessage reply = msg.createReply(); reply.setPerformative(ACLMessage.INFORM); reply.setContent(result); send(reply);
            }
        });
    }

    private String calculate(String raw) {
        Map<String,String> values = parse(raw);
        double[] y = vector(required(values,"y"));
        int degree = Integer.parseInt(values.getOrDefault("grado", "1"));
        List<String> xkeys = new ArrayList<>();
        for (String key : values.keySet()) if (key.equals("x") || key.matches("x\\d+")) xkeys.add(key);
        xkeys.sort(Comparator.comparingInt(k -> k.equals("x") ? 0 : Integer.parseInt(k.substring(1))));
        if (xkeys.isEmpty()) throw new IllegalArgumentException("Falta X o X1.");
        if (xkeys.contains("x") && degree > 1) return polynomial(vector(values.get("x")), y, degree);
        if (xkeys.size() == 1 && xkeys.get(0).equals("x")) return simple(vector(values.get("x")), y);
        return multiple(xkeys, values, y);
    }

    private String simple(double[] x, double[] y) {
        sameLength(x,y); double[][] design = new double[x.length][2];
        for (int i=0;i<x.length;i++) { design[i][0]=1; design[i][1]=x[i]; }
        double[] b = fit(design,y); StringBuilder out = new StringBuilder("Modelo: Regresión Lineal Simple (SLR)\nEcuación: y = ").append(fmt(b[0])).append(b[1] >= 0 ? " + " : " - ").append(fmt(Math.abs(b[1]))).append("*x\nPredicciones (5 puntos posteriores):\n");
        double step = step(x);
        for(int k=1;k<=5;k++){ double xv=x[x.length-1]+k*step; out.append(String.format(Locale.US,"%d) x=%.3f -> y=%.4f%n",k,xv,b[0]+b[1]*xv)); }
        return out.toString();
    }

    private String polynomial(double[] x,double[] y,int degree) {
        sameLength(x,y); if(degree<1 || degree>=x.length) throw new IllegalArgumentException("grado debe estar entre 1 y el número de observaciones menos uno.");
        double[][] design=new double[x.length][degree+1];
        for(int i=0;i<x.length;i++) for(int j=0;j<=degree;j++) design[i][j]=Math.pow(x[i],j);
        double[] b=fit(design,y); StringBuilder eq=new StringBuilder("y = ");
        for(int j=0;j<b.length;j++){ if(j>0) eq.append(b[j]>=0?" + ":" - "); else if(b[j]<0) eq.append("-"); eq.append(fmt(Math.abs(b[j]))); if(j==1)eq.append("*x"); else if(j>1)eq.append("*x^").append(j); }
        StringBuilder out=new StringBuilder("Modelo: Regresión Polinomial (grado ").append(degree).append(")\nEcuación: ").append(eq).append("\nPredicciones (5 puntos posteriores):\n");
        double step=step(x); for(int k=1;k<=5;k++){double xv=x[x.length-1]+k*step, pred=0;for(int j=0;j<b.length;j++)pred+=b[j]*Math.pow(xv,j);out.append(String.format(Locale.US,"%d) x=%.3f -> y=%.4f%n",k,xv,pred));} return out.toString();
    }

    private String multiple(List<String> keys,Map<String,String> values,double[] y) {
        double[][] xs=new double[keys.size()][];for(int j=0;j<keys.size();j++){xs[j]=vector(values.get(keys.get(j)));sameLength(xs[j],y);}
        double[][] design=new double[y.length][keys.size()+1]; for(int i=0;i<y.length;i++){design[i][0]=1;for(int j=0;j<keys.size();j++)design[i][j+1]=xs[j][i];}
        double[] b=fit(design,y);StringBuilder eq=new StringBuilder("y = ").append(fmt(b[0]));for(int j=0;j<keys.size();j++)eq.append(b[j+1]>=0?" + ":" - ").append(fmt(Math.abs(b[j+1]))).append('*').append(keys.get(j));
        StringBuilder out=new StringBuilder("Modelo: Regresión Lineal Múltiple (MLR)\nEcuación: ").append(eq).append("\nPredicciones (5 puntos posteriores):\n");
        for(int k=1;k<=5;k++){double pred=b[0];StringJoiner inputs=new StringJoiner(", ");for(int j=0;j<keys.size();j++){double xv=xs[j][xs[j].length-1]+k*step(xs[j]);pred+=b[j+1]*xv;inputs.add(keys.get(j)+"="+String.format(Locale.US,"%.3f",xv));}out.append(String.format(Locale.US,"%d) (%s) -> y=%.4f%n",k,inputs,pred));}return out.toString();
    }

    private double[] fit(double[][] x,double[] y) {
        int n=x.length,p=x[0].length; if(n<p) throw new IllegalArgumentException("Hay menos observaciones que coeficientes.");
        double[][] a=new double[p][p+1]; for(int r=0;r<p;r++){for(int c=0;c<p;c++)for(int i=0;i<n;i++)a[r][c]+=x[i][r]*x[i][c];for(int i=0;i<n;i++)a[r][p]+=x[i][r]*y[i];}
        for(int c=0;c<p;c++){int pivot=c;for(int r=c+1;r<p;r++)if(Math.abs(a[r][c])>Math.abs(a[pivot][c]))pivot=r;if(Math.abs(a[pivot][c])<1e-12)throw new IllegalArgumentException("Variables dependientes: no se puede ajustar el modelo.");double[] t=a[c];a[c]=a[pivot];a[pivot]=t;double d=a[c][c];for(int j=c;j<=p;j++)a[c][j]/=d;for(int r=0;r<p;r++)if(r!=c){double f=a[r][c];for(int j=c;j<=p;j++)a[r][j]-=f*a[c][j];}}
        double[] b=new double[p];for(int i=0;i<p;i++)b[i]=a[i][p];return b;
    }
    private Map<String,String> parse(String raw){Map<String,String> m=new TreeMap<>();for(String part:raw.replace('|',';').split(";")){String[] kv=part.split("=",2);if(kv.length==2)m.put(kv[0].trim().toLowerCase(Locale.ROOT),kv[1].trim());}return m;}
    private String required(Map<String,String> m,String k){String v=m.get(k);if(v==null)throw new IllegalArgumentException("Falta "+k.toUpperCase(Locale.ROOT)+".");return v;}
    private double[] vector(String s){if(s==null)throw new IllegalArgumentException("Falta vector.");String[] parts=s.split(",");double[] a=new double[parts.length];for(int i=0;i<a.length;i++)a[i]=Double.parseDouble(parts[i].trim());if(a.length<2)throw new IllegalArgumentException("Se requieren al menos dos valores.");return a;}
    private void sameLength(double[] a,double[] b){if(a.length!=b.length)throw new IllegalArgumentException("X e Y deben tener la misma cantidad de valores.");}
    private double step(double[] x){return x.length>1&&x[x.length-1]!=x[x.length-2]?x[x.length-1]-x[x.length-2]:1;}
    private String fmt(double v){return String.format(Locale.US,"%.4f",v);}
}
