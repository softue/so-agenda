package br.app.soagenda;

public class EstadoTest {
    public static void main(String[] args) {
        for (boolean enabled : new boolean[]{true, false}) {
            Estado missing = Estado.atual(false, false, enabled);
            assert missing == Estado.INDISPONIVEL && !missing.podeAlternar();
            Estado setup = Estado.atual(true, false, enabled);
            assert setup == Estado.CONFIGURAR && !setup.podeAlternar();
            Estado ready = Estado.atual(true, true, enabled);
            assert ready.podeAlternar();
            assert ready == (enabled ? Estado.ATIVO : Estado.PAUSADO);
            assert ready.aoAlternar() == !enabled;
            assert Estado.atual(true, true, ready.aoAlternar()).aoAlternar() == enabled;
        }
        System.out.println("Estados do atalho e da tela verificados");
    }
}
