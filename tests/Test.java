import android.telecom.Call;
import br.app.soagenda.Filtro;
public class Test {
    public static void main(String[] args) {
        for (Boolean enabled : new Boolean[]{null, true, false}) {
            Filtro f = new Filtro();
            f.enabled = enabled;
            Call.Details call = new Call.Details();
            call.direction = 1;
            f.onScreenCall(call);
            assert f.result == null;
            call.direction = Call.Details.DIRECTION_INCOMING;
            f.onScreenCall(call);
            boolean expected = !Boolean.FALSE.equals(enabled);
            assert f.result.blocked == expected && f.result.rejected == expected && f.result.hidden == expected;
        }
        System.out.println("6 casos passaram");
    }
}
