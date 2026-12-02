import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class MainTest {
    private final double[] x = {130,650,99,150,128,302,95,945,368,961};
    @Test public void test1() {
        verificar(new double[]{186,699,132,272,291,331,199,1890,788,1601},
            new double[]{0.954496574,0.91106371,1.77517e-5,-22.55253275,1.727932426,644.4293838,230.0017197,874.4311035,414.427664});
    }
    @Test public void test2() {
        verificar(new double[]{15,69.9,6.5,22.4,28.4,65.9,19.4,198.7,38.8,138.2},
            new double[]{0.933306898,0.871061766,7.98203e-5,-4.038881575,0.16812665,60.85800528,27.55764748,88.41565276,33.3003578});
    }
    private void verificar(double[] y, double[] esperado) {
        double[] real = Main.calcular(x,y,386);
        for(int i=0;i<real.length;i++) {
            double tolerancia = i==2 ? 1e-9 : 1e-5;
            assertEquals("Parametro " + i, esperado[i], real[i], tolerancia);
        }
    }
}
