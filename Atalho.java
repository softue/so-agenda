package br.app.soagenda;

import android.app.PendingIntent;
import android.app.role.RoleManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** O Android mantém a conexão enquanto o painel está visível. */
public final class Atalho extends TileService {
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
        if ("ativo".equals(key)) update();
    };

    private SharedPreferences prefs() {
        return getSharedPreferences("config", MODE_PRIVATE);
    }

    private Estado estado() {
        RoleManager roles = getSystemService(RoleManager.class);
        boolean available = roles != null && roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING);
        return Estado.atual(available, available && roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING),
            prefs().getBoolean("ativo", true));
    }

    @Override public void onStartListening() {
        super.onStartListening();
        prefs().registerOnSharedPreferenceChangeListener(listener);
        update();
    }

    @Override public void onStopListening() {
        prefs().unregisterOnSharedPreferenceChangeListener(listener);
        super.onStopListening();
    }

    private void update() {
        Tile tile = getQsTile();
        if (tile == null) return;
        Estado state = estado();
        boolean held = state.podeAlternar();
        boolean active = state == Estado.ATIVO;
        String status = getString(!held ? R.string.setup : active ? R.string.active : R.string.paused);
        tile.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.app_name));
        tile.setSubtitle(status);
        tile.setContentDescription(getString(R.string.app_name) + ", " + status);
        tile.updateTile();
    }

    @Override public void onClick() {
        super.onClick();
        if (isLocked()) unlockAndRun(this::toggle);
        else toggle();
    }

    private void toggle() {
        Estado state = estado();
        if (!state.podeAlternar()) {
            Intent intent = new Intent(this, Inicio.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            if (Build.VERSION.SDK_INT >= 34) {
                startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_IMMUTABLE));
            } else {
                startActivityAndCollapse(intent);
            }
            return;
        }
        SharedPreferences config = prefs();
        config.edit().putBoolean("ativo", state.aoAlternar()).apply();
        update();
    }
}
