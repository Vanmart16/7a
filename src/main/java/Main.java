import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    // Densidad t de Student: constante calculada por recurrencia.
    static double densidad(double x, int dof) {
        double c = dof % 2 == 0 ? 0.5 : 1.0 / Math.PI;
        for (int k = dof % 2 == 0 ? 2 : 1; k < dof; k += 2)
            c *= (k + 1.0) / k;
        return c / Math.sqrt(dof) * Math.pow(1 + x*x/dof, -(dof+1.0)/2);
    }

    // Integracion numerica por Simpson.
    static double simpson(double a, double b, int dof) {
        int segmentos = 1024;
        double h = (b-a)/segmentos;
        double suma = densidad(a,dof)+densidad(b,dof);
        for (int i=1; i<segmentos; i++)
            suma += (i%2==0 ? 2 : 4)*densidad(a+i*h,dof);
        return suma*h/3;
    }

    // Area bilateral, mediante cambio de variable para evitar cancelacion.
    static double cola(double t, int dof) {
        if (Double.isInfinite(t)) return 0;
        // t = sqrt(dof)*tan(theta); integral restante en angulos.
        double a = Math.atan2(Math.sqrt(dof), t);
        int segmentos = 1024;
        double h = a/segmentos;
        double suma = Math.pow(Math.sin(a),dof-1);
        if (dof == 1) suma += 1;
        for (int i=1;i<segmentos;i++)
            suma += (i%2==0?2:4)*Math.pow(Math.sin(i*h),dof-1);
        return 2*densidad(0,dof)*Math.sqrt(dof)*suma*h/3;
    }

    static double buscarT(double p, int dof) {
        double inferior=0, superior=1;
        while (simpson(0,superior,dof)<p) superior*=2;
        for (int i=0;i<60;i++) {
            double medio=(inferior+superior)/2;
            if (simpson(0,medio,dof)<p) inferior=medio;
            else superior=medio;
        }
        return (inferior+superior)/2;
    }

    static double[] calcular(double[] x, double[] y, double xk) {
        int n=x.length;
        if(n<3 || n!=y.length || !Double.isFinite(xk))
            throw new IllegalArgumentException("Se requieren al menos tres pares y una estimacion valida.");
        double sx=0,sy=0;
        for(int i=0;i<n;i++) {
            if(!Double.isFinite(x[i]) || !Double.isFinite(y[i]))
                throw new IllegalArgumentException("Datos no finitos.");
            sx+=x[i]; sy+=y[i];
        }
        double mx=sx/n,my=sy/n, sxx=0,syy=0,sxy=0;
        for(int i=0;i<n;i++) {
            double dx=x[i]-mx,dy=y[i]-my;
            sxx+=dx*dx; syy+=dy*dy; sxy+=dx*dy;
        }
        if(sxx==0 || syy==0) throw new IllegalArgumentException("Los datos deben tener variacion.");
        double r=Math.max(-1,Math.min(1,sxy/Math.sqrt(sxx*syy)));
        double r2=r*r;
        double b1=sxy/sxx,b0=my-b1*mx,yk=b0+b1*xk;
        int dof=n-2;
        double t=Math.abs(r)*Math.sqrt(dof/(1-r2));
        double tail=cola(t,dof);
        double error=0;
        for(int i=0;i<n;i++) error+=Math.pow(y[i]-b0-b1*x[i],2);
        double sigma=Math.sqrt(error/dof);
        double range=buscarT(0.35,dof)*sigma*Math.sqrt(1+1.0/n+Math.pow(xk-mx,2)/sxx);
        return new double[]{r,r2,tail,b0,b1,yk,range,yk+range,yk-range};
    }

    static String mostrar(String nombre,double[] x,double[] y,double xk) {
        String[] etiquetas={"rxy","r^2","Tail Area","Beta 0","Beta 1","yk","Range","UPI (70%)","LPI (70%)"};
        double[] resultados=calcular(x,y,xk);
        StringBuilder s=new StringBuilder(nombre+" | xk = "+xk+"\n");
        for(int i=0;i<resultados.length;i++)
            s.append(String.format(Locale.US,"%-12s %.10f%n",etiquetas[i],resultados[i]));
        return s.append("\n").toString();
    }

    public static void main(String[] args) throws Exception {
        double[] x={130,650,99,150,128,302,95,945,368,961};
        double[] loc={186,699,132,272,291,331,199,1890,788,1601};
        double[] horas={15,69.9,6.5,22.4,28.4,65.9,19.4,198.7,38.8,138.2};
        String resultado=mostrar("Test 1 - LOC",x,loc,386)+mostrar("Test 2 - Horas",x,horas,386);
        if(args.length==2) {
            double xk=Double.parseDouble(args[1]);
            var filas=Files.readAllLines(Path.of(args[0]));
            if(filas.size()!=5) throw new IllegalArgumentException("CSV: encabezado y cuatro filas (programas 3-6).");
            double[] xp=new double[4],lp=new double[4],hp=new double[4];
            for(int i=0;i<4;i++) {
                String[] p=filas.get(i+1).split(",");
                xp[i]=Double.parseDouble(p[0]); lp[i]=Double.parseDouble(p[1]); hp[i]=Double.parseDouble(p[2]);
            }
            resultado+=mostrar("Test 3 - LOC propios",xp,lp,xk)+mostrar("Test 4 - Horas propias",xp,hp,xk);
        } else if(args.length==0) resultado+="Tests 3 y 4 pendientes: se requieren datos propios de programas 3-6 y proxy de 7A.\n";
        else throw new IllegalArgumentException("Uso: java Main [historico.csv proxy7]");
        System.out.print(resultado);
        Files.writeString(Path.of("resultado.txt"),resultado);
    }
}
