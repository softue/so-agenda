package br.app.soagenda;

/** A preferência só tem efeito quando o Android delega a triagem ao app. */
enum Estado {
    INDISPONIVEL, CONFIGURAR, ATIVO, PAUSADO;

    static Estado atual(boolean available, boolean selected, boolean enabled) {
        if (!available) return INDISPONIVEL;
        if (!selected) return CONFIGURAR;
        return enabled ? ATIVO : PAUSADO;
    }

    boolean podeAlternar() {
        return this == ATIVO || this == PAUSADO;
    }

    boolean aoAlternar() {
        if (!podeAlternar()) throw new IllegalStateException();
        return this == PAUSADO;
    }
}
