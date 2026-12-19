package br.app.soagenda;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

public class Inicio extends Activity {
    private static final String ROLE = RoleManager.ROLE_CALL_SCREENING;
    private boolean dark;
    private int accent, ink, surface, soft;
    private TextView total;
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
        if ("total".equals(key)) showTotal(prefs);
        if ("ativo".equals(key)) render();
    };

    private void showTotal(SharedPreferences prefs) {
        java.util.Locale locale = getResources().getConfiguration().getLocales().get(0);
        String count = java.text.NumberFormat.getIntegerInstance(locale).format(prefs.getLong("total", 0));
        total.setText(count);
    }

    @Override protected void onPause() {
        getSharedPreferences("config", MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(listener);
        super.onPause();
    }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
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
        dark = (getResources().getConfiguration().uiMode &
            android.content.res.Configuration.UI_MODE_NIGHT_MASK)
            == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        accent = dark ? 0xff9df1cc : 0xff006451;
        ink = dark ? 0xfff2faf7 : 0xff12332e;
        surface = dark ? 0xff192e2b : 0xffffffff;
        soft = dark ? 0xff25443d : 0xffdcf5e9;
        int paper = dark ? 0xff0c1c1b : 0xfff1f6f3;
        getWindow().getDecorView().setSystemUiVisibility(dark ? 0 :
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(paper);
        getWindow().setNavigationBarColor(paper);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(paper);
        LinearLayout panel = box(false);
        panel.setPadding(dp(20),dp(12),dp(20),dp(28));
        scroll.addView(panel,new FrameLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT));
        scroll.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        panel.addOnLayoutChangeListener((v,l,t,r,b,oldL,oldT,oldR,oldB) -> {
            int side = dp(20) + Math.max(0,(r-l-dp(560))/2);
            if (v.getPaddingLeft() != side) v.setPadding(side,dp(12),side,dp(28));
        });

        LinearLayout header = box(true);
        header.addView(icon(R.drawable.escudo,0),dp(34),dp(34));
        TextView name = text(getString(R.string.app_name),22,ink,true);
        name.setPadding(dp(10),0,0,0);
        header.addView(name,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        ImageButton info = new ImageButton(this);
        info.setImageDrawable(symbol(R.drawable.ic_info,accent));
        info.setContentDescription(getString(R.string.about));
        info.setBackground(round(surface,24));
        info.setOnClickListener(v -> about());
        header.addView(info,dp(48),dp(48));
        add(panel,header,0);

        int highlight = active ? 0xffa2f7cc : selected ? 0xffffdc9c : 0xffe0e8f5;
        int deep = active ? 0xff00493e : selected ? 0xff49351e : 0xff23344b;
        int top = active ? 0xff087060 : selected ? 0xff785630 : 0xff435878;
        LinearLayout hero = box(false);
        GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{top,deep});
        gradient.setCornerRadius(dp(28));
        hero.setBackground(gradient);
        hero.setPadding(dp(20),dp(22),dp(20),dp(20));
        hero.addView(icon(!available ? R.drawable.status_none : active ? R.drawable.status_on :
            selected ? R.drawable.status_paused : R.drawable.status_off,0),dp(128),dp(128));
        TextView title = text(getString(!available ? R.string.unavailable : active ? R.string.active :
            selected ? R.string.paused : R.string.inactive),27,0xffffffff,true);
        title.setGravity(Gravity.CENTER);
        title.setAccessibilityHeading(true);
        add(hero,title,10);
        TextView description = text(getString(!available ? R.string.no_support : active ? R.string.on_info :
            selected ? R.string.paused_info : R.string.off_info),16,0xfff1f7f5,false);
        description.setGravity(Gravity.CENTER);
        add(hero,description,6);
        if (available) {
            Button action = new Button(this);
            action.setAllCaps(false);
            action.setText(active ? R.string.pause : selected ? R.string.resume : R.string.enable);
            action.setTextSize(16);
            action.setTypeface(Typeface.DEFAULT_BOLD);
            action.setTextColor(deep);
            action.setMinHeight(dp(54));
            action.setPadding(dp(18),dp(10),dp(18),dp(10));
            action.setCompoundDrawablesRelativeWithIntrinsicBounds(
                symbol(active ? R.drawable.ic_pause : R.drawable.ic_play,deep),null,null,null);
            action.setCompoundDrawablePadding(dp(6));
            action.setBackground(round(highlight,27));
            action.setOnClickListener(v -> {
                prefs.edit().putBoolean("ativo", !selected || state.aoAlternar()).apply();
                if (!selected) startActivityForResult(roles.createRequestRoleIntent(ROLE),1);
            });
            add(hero,action,22);
        }
        add(panel,hero,18);

        LinearLayout stats = row(R.drawable.ic_count,R.string.total);
        stats.setBackground(round(surface,22));
        stats.setMinimumHeight(dp(84));
        total = text("",30,accent,true);
        total.setMaxWidth(dp(136));
        stats.addView(total);
        prefs.registerOnSharedPreferenceChangeListener(listener);
        showTotal(prefs);
        stats.setOnClickListener(v -> message(R.string.total,R.string.counter_info));
        add(panel,stats,16);

        LinearLayout menu = box(false);
        menu.setBackground(round(surface,22));
        if (available) {
            menu.addView(link(R.drawable.ic_tiles,R.string.tile_title,v -> shortcut()));
            View divider = new View(this);
            divider.setBackgroundColor(dark ? 0xff35534c : 0xffe4eee8);
            LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(MATCH_PARENT,dp(1));
            line.setMargins(dp(68),0,dp(18),0);
            menu.addView(divider,line);
        }
        menu.addView(link(R.drawable.ic_help,R.string.help,v ->
            dialog(R.string.help).setMessage(getString(R.string.limits) + "\n\n" +
                getString(R.string.important)).show()));
        add(panel,menu,16);
        setContentView(scroll);
    }

    private LinearLayout box(boolean horizontal) {
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        group.setGravity(horizontal ? Gravity.CENTER_VERTICAL : Gravity.CENTER_HORIZONTAL);
        return group;
    }

    private void add(LinearLayout parent, View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT);
        params.topMargin = dp(gap);
        parent.addView(child,params);
    }

    private GradientDrawable round(int color,int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        return bg;
    }

    private Drawable symbol(int id,int color) {
        Drawable drawable = getDrawable(id).mutate();
        if (color != 0) drawable.setTint(color);
        return drawable;
    }

    private ImageView icon(int id,int color) {
        ImageView image = new ImageView(this);
        image.setImageDrawable(symbol(id,color));
        return image;
    }

    private TextView text(String value,int size,int color,boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        if (bold) label.setTypeface(Typeface.DEFAULT_BOLD);
        return label;
    }

    private LinearLayout row(int id,int title) {
        LinearLayout row = box(true);
        row.setPadding(dp(16),dp(14),dp(16),dp(14));
        ImageView image = icon(id,accent);
        image.setBackground(round(soft,14));
        image.setPadding(dp(9),dp(9),dp(9),dp(9));
        row.addView(image,dp(40),dp(40));
        TextView label = text(getString(title),16,ink,true);
        label.setPadding(dp(12),0,dp(6),0);
        row.addView(label,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        return row;
    }

    private LinearLayout link(int id,int title,View.OnClickListener listener) {
        LinearLayout row = row(id,title);
        row.addView(icon(R.drawable.ic_forward,accent),dp(22),dp(22));
        row.setOnClickListener(listener);
        return row;
    }

    private AlertDialog.Builder dialog(int title) {
        return new AlertDialog.Builder(this, dark ? AlertDialog.THEME_DEVICE_DEFAULT_DARK :
            AlertDialog.THEME_DEVICE_DEFAULT_LIGHT).setTitle(title).setPositiveButton(R.string.close,null);
    }

    private void message(int title,int body) {
        dialog(title).setMessage(body).show();
    }

    private void shortcut() {
        AlertDialog.Builder builder = dialog(R.string.shortcut).setMessage(R.string.manual);
        if (android.os.Build.VERSION.SDK_INT >= 33)
            builder.setNegativeButton(R.string.add_tile,(d,w) -> requestTile());
        builder.show();
    }

    private void about() {
        String version = getString(R.string.app_name);
        try {
            version += " · " + getString(R.string.version,
                getPackageManager().getPackageInfo(getPackageName(),0).versionName);
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}
        String[] items = {getString(R.string.privacy),getString(R.string.terms),"GNU GPLv3",
            getString(R.string.source)};
        int[] docs = {R.raw.privacidade,R.raw.terms,R.raw.gpl};
        AlertDialog.Builder builder = dialog(R.string.about);
        TextView title = text(getString(R.string.about) + "\n" + version + "\n" +
            getString(R.string.author),16,ink,true);
        title.setPadding(dp(24),dp(20),dp(24),dp(12));
        builder.setCustomTitle(title).setItems(items,(d,index) -> {
            String body = "https://github.com/softue/so-agenda";
            if (index < docs.length) {
                try (java.util.Scanner input = new java.util.Scanner(
                        getResources().openRawResource(docs[index]),"UTF-8")) {
                    body = input.useDelimiter("\\A").next();
                }
            }
            AlertDialog detail = dialog(R.string.about).setTitle(items[index]).setMessage(body).show();
            TextView message = detail.findViewById(android.R.id.message);
            if (message != null) message.setTextIsSelectable(true);
        }).show();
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
}
