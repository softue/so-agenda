package br.app.soagenda;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;

public class Inicio extends Activity {
    private static final String ROLE = RoleManager.ROLE_CALL_SCREENING;
    private LinearLayout panel;
    private TextView total;
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
        if ("total".equals(key)) showTotal(prefs);
        if ("ativo".equals(key)) render();
    };

    private void showTotal(SharedPreferences prefs) {
        java.util.Locale locale = getResources().getConfiguration().getLocales().get(0);
        String count = java.text.NumberFormat.getIntegerInstance(locale).format(prefs.getLong("total", 0));
        total.setText(getString(R.string.total) + " · " + count);
    }

    @Override protected void onPause() {
        getSharedPreferences("config", MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(listener);
        super.onPause();
    }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private TextView label(String value, int size, int color, int gap) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setLineSpacing(dp(3),1);
        t.setPadding(0,dp(gap),0,0);
        panel.addView(t);
        return t;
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
        Estado state = Estado.atual(available, selected, prefs.getBoolean("ativo", true));
        boolean active = state == Estado.ATIVO;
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
        label(getString(R.string.app_name),14,green,18);
        label(getString(!available ? R.string.unavailable : active ? R.string.active :
            selected ? R.string.paused : R.string.inactive),30,ink,8);
        total = label("",17,green,10);
        prefs.registerOnSharedPreferenceChangeListener(listener);
        showTotal(prefs);
        label(getString(!available ? R.string.no_support : active ? R.string.on_info :
            selected ? R.string.paused_info : R.string.off_info),17,ink,14);
        if (available) {
            Button action = new Button(this);
            action.setText(active ? R.string.pause : R.string.enable);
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
                prefs.edit().putBoolean("ativo", !selected || state.aoAlternar()).apply();
                if (!selected) startActivityForResult(roles.createRequestRoleIntent(ROLE),1);
            });
        }
        label(getString(active ? R.string.delivery : R.string.before),19,green,34);
        label(getString(R.string.important),16,ink,8);
        label(getString(R.string.limits),16,ink,16);
        if (available) {
            label(getString(R.string.shortcut),19,green,28);
            label(getString(R.string.manual),16,ink,8);
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                Button add = textButton(getString(R.string.add_tile),green,paper);
                add.setOnClickListener(v -> requestTile());
            }
        }
        TextView heading = label(getString(R.string.about),21,green,28);
        heading.setAccessibilityHeading(true);
        try {
            String version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            label(getString(R.string.app_name) + " · " + getString(R.string.version, version),16,ink,8);
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {
            label(getString(R.string.app_name),16,ink,8);
        }
        label(getString(R.string.author),16,ink,4);
        document(getString(R.string.privacy), R.raw.privacidade, green, paper, dark);
        document(getString(R.string.terms), R.raw.terms, green, paper, dark);
        document("GNU GPLv3", R.raw.gpl, green, paper, dark);
        label(getString(R.string.source) + " · github.com/softue/so-agenda",14,ink,8);
        setContentView(scroll);
    }

    @android.annotation.TargetApi(33)
    private void requestTile() {
        android.app.StatusBarManager bar = getSystemService(android.app.StatusBarManager.class);
        if (bar == null) {
            Toast.makeText(this, R.string.manual, Toast.LENGTH_LONG).show();
            return;
        }
        bar.requestAddTileService(new android.content.ComponentName(this, Atalho.class),
            getString(R.string.app_name),
            android.graphics.drawable.Icon.createWithResource(this, R.drawable.atalho),
            getMainExecutor(), result -> {
                int message = R.string.manual;
                if (result == android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED)
                    message = R.string.success;
                else if (result == android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED)
                    message = R.string.added;
                else if (result == android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED)
                    return;
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            });
    }

    private Button textButton(String title, int color, int background) {
        Button button = new Button(this);
        button.setText(title);
        button.setAllCaps(false);
        button.setTextColor(color);
        button.setBackgroundColor(background);
        panel.addView(button);
        return button;
    }

    private void document(String title, int resource, int green, int paper, boolean dark) {
        textButton(title, green, paper).setOnClickListener(v -> {
            try (java.util.Scanner input = new java.util.Scanner(
                    getResources().openRawResource(resource), "UTF-8")) {
                new android.app.AlertDialog.Builder(this, dark ?
                    android.app.AlertDialog.THEME_DEVICE_DEFAULT_DARK :
                    android.app.AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
                    .setMessage(input.useDelimiter("\\A").next())
                    .setPositiveButton(R.string.close, null).show();
            }
        });
    }
}
