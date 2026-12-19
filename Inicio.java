package br.app.soagenda;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;

public class Inicio extends Activity {
    private static final String ROLE = RoleManager.ROLE_CALL_SCREENING;
    private LinearLayout panel;
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private void label(String value, int size, int color, int gap) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setLineSpacing(dp(3),1);
        t.setPadding(0,dp(gap),0,0);
        panel.addView(t);
    }

    @Override protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        RoleManager roles = getSystemService(RoleManager.class);
        boolean available = roles != null && roles.isRoleAvailable(ROLE);
        boolean selected = available && roles.isRoleHeld(ROLE);
        SharedPreferences prefs = getSharedPreferences("config", MODE_PRIVATE);
        boolean active = selected && prefs.getBoolean("ativo", true);
        boolean dark = (getResources().getConfiguration().uiMode &
            android.content.res.Configuration.UI_MODE_NIGHT_MASK)
            == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int green = dark ? 0xff91efc7 : 0xff006451;
        int ink = dark ? 0xffe4f5ed : 0xff102e2a;
        int paper = dark ? 0xff0e201d : 0xfff3f8f5;
        getWindow().getDecorView().setSystemUiVisibility(dark ? 0 :
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
            android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(paper);
        scroll.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(),
                         i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
            return i;
        });
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(26),dp(36),dp(26),dp(36));
        scroll.addView(panel);
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        panel.addView(icon,dp(58),dp(58));
        label("SÓ AGENDA",14,green,18);
        label(!available ? "Triagem indisponível" : active ? "Bloqueio ativo" :
            selected ? "Bloqueio pausado" : "Bloqueio desativado",30,ink,8);
        label(active ? "O app recusa ligações de números fora da agenda. Seus contatos podem ligar normalmente." :
            !available ? "Este aparelho não oferece a função de triagem de chamadas." :
            selected ? "Enquanto estiver pausado, o app permite todas as ligações." :
            "Para recusar ligações de números fora da agenda, escolha Só Agenda como app de identificação de chamadas e spam na próxima tela.",17,ink,14);
        if (available) {
            Button action = new Button(this);
            action.setText(active ? "Pausar bloqueio" : "Ativar bloqueio");
            action.setAllCaps(false);
            action.setTextSize(17);
            action.setTextColor(paper);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(green);
            bg.setCornerRadius(dp(16));
            action.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,dp(60));
            lp.topMargin = dp(28);
            lp.height = LinearLayout.LayoutParams.WRAP_CONTENT;
            action.setMinHeight(dp(60));
            panel.addView(action,lp);
            action.setOnClickListener(v -> {
                prefs.edit().putBoolean("ativo", !active).apply();
                if (!selected) startActivityForResult(roles.createRequestRoleIntent(ROLE),1);
                else render();
            });
        }
        label(active ? "Vai receber uma entrega?" : "Antes de ativar",19,green,34);
        label("Salve os números importantes, como os da escola ou do consultório. Ligações de entregadores também podem ser recusadas.",16,ink,8);
        label("O Android confere a agenda sem compartilhá-la com o app. O filtro só recebe ligações telefônicas encaminhadas pelo sistema. Números ocultos e chamadas do WhatsApp ficam de fora.",16,ink,16);
        Button privacy = new Button(this);
        privacy.setText("Política de privacidade");
        privacy.setAllCaps(false);
        privacy.setTextColor(green);
        privacy.setBackgroundColor(paper);
        privacy.setOnClickListener(v -> {
            try (java.util.Scanner input = new java.util.Scanner(
                    getResources().openRawResource(R.raw.privacidade), "UTF-8")) {
                new android.app.AlertDialog.Builder(this, dark ?
                    android.app.AlertDialog.THEME_DEVICE_DEFAULT_DARK :
                    android.app.AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
                    .setMessage(input.useDelimiter("\\A").next())
                    .setPositiveButton("Fechar", null).show();
            }
        });
        panel.addView(privacy);
        setContentView(scroll);
    }
}
