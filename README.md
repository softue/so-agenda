# Só Agenda

Para Android 10 ou superior com triagem de chamadas disponível. Instale o APK, toque em Ativar bloqueio, selecione Só Agenda e confirme. Isso substitui o identificador de spam anterior. Para restaurá-lo, use Configurações > Apps > Apps padrão > Identificação de chamadas e spam. Pausar mantém Só Agenda selecionado.

Sem permissão de leitura de contatos, o Android envia ao CallScreeningService somente números fora da agenda. Não adicione READ_CONTACTS, pois o serviço rejeita todas as chamadas recebidas encaminhadas à triagem quando ativo. O sistema pode excluir chamadas restritas ou de emergência. Nenhum dado é enviado à internet.

## Teste no celular

1. Ligue de um número salvo e confirme que toca.
2. Ligue de outro número visível fora da agenda e confirme a recusa.
3. Pause e repita o segundo teste. A chamada deve passar.
4. Reative e confirme o estado ao reabrir o app.

## Compilação

Use JDK 21, Android SDK Platform 35, Build Tools 35.0.0 e zip. Defina ANDROID_HOME, KEYSTORE (caminho do arquivo com chave de assinatura própria) e STOREPASS (senha da chave e do arquivo). Execute bash build.sh. A assinatura local do APK entregue é temporária. Para trocar de assinatura, desinstale a versão anterior.

Para testar a decisão do serviço com simulações, execute

    javac -d /tmp/testes tests/android/telecom/*.java Filtro.java tests/Test.java
    java -ea -cp /tmp/testes Test

Os testes não simulam a consulta de contatos pelo Android.
