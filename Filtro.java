package br.app.soagenda;
import android.telecom.Call;
import android.telecom.CallScreeningService;

public class Filtro extends CallScreeningService {
    @Override public void onScreenCall(Call.Details call) {
        if (call.getCallDirection() != Call.Details.DIRECTION_INCOMING) return;
        // Sem READ_CONTACTS, o Android exclui os contatos antes da triagem.
        boolean block = getSharedPreferences("config", MODE_PRIVATE).getBoolean("ativo", true);
        respondToCall(call, new CallResponse.Builder()
            .setDisallowCall(block).setRejectCall(block).setSkipNotification(block).build());
    }
}
