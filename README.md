<p align="center"><img src="docs/logo.svg" width="84" alt="Escudo do Só Agenda"></p>
<h1 align="center">Só Agenda</h1>

**Receba ligações dos seus contatos e recuse automaticamente as de números fora da agenda.** O Só Agenda funciona offline no Android 10 ou superior. O próprio Android verifica os contatos, sem compartilhar sua agenda com o aplicativo.

[**Baixar o APK**](https://github.com/softue/so-agenda/releases/latest/download/SoAgenda.apk) · [Histórico de versões e SHA-256](https://github.com/softue/so-agenda/releases)

<p align="center">
  <img src="docs/app.svg" width="30%" alt="Simulação da tela com bloqueio ativo e botão Pausar bloqueio">
  <img src="docs/bloqueios.png" width="47%" alt="Ilustração de uma ligação de contato que toca e outra de fora da agenda que é recusada">
</p>
<p align="center"><em>Simulação da tela do app e exemplo de triagem de chamadas.</em></p>

**Vai receber uma entrega ou aguarda uma ligação importante?** Toque em **Pausar bloqueio** e reative o filtro quando quiser. Números ocultos, chamadas do WhatsApp e ligações que o sistema não encaminha ficam fora da triagem.

## Instalação

Para Android 10 ou superior com triagem de chamadas disponível. Instale o APK, toque em Ativar bloqueio, selecione Só Agenda e confirme. Isso substitui o identificador de spam anterior. Para restaurá-lo, use Configurações > Apps > Apps padrão > Identificação de chamadas e spam. Pausar mantém Só Agenda selecionado.

Sem permissão de leitura de contatos, o Android envia ao CallScreeningService somente números fora da agenda. Não adicione READ_CONTACTS, pois o serviço rejeita todas as chamadas recebidas encaminhadas à triagem quando ativo. O sistema pode excluir chamadas restritas ou de emergência. Nenhum dado é enviado à internet.

## Teste no celular

1. Ligue de um número salvo e confirme que toca.
2. Ligue de outro número visível fora da agenda e confirme a recusa.
3. Pause e repita o segundo teste. A chamada deve passar.
4. Reative e confirme o estado ao reabrir o app.

## Desenvolvimento em Linux

Instale JDK 21, GNU Make, zip, Bash e as [Command-line Tools do Android](https://developer.android.com/studio#command-tools). No Ubuntu, use `sudo apt install openjdk-21-jdk make zip unzip` para os pacotes do sistema. Extraia as ferramentas do Android de modo que exista `$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager`. Também é possível instalá-las pelo SDK Manager do Android Studio.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"  # ajuste ao caminho local
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
sdkmanager --licenses
make deps        # instala platform-tools, SDK 35 e build-tools 35.0.0
make test        # seis cenários simulados, apenas JDK e Make
make build       # cria SoAgenda.apk com chave local de desenvolvimento
make verify      # confere assinatura e mostra o certificado
```

O teste simula o serviço com o filtro ativo, pausado e com a configuração inicial, tanto em chamadas recebidas quanto efetuadas. A consulta à agenda depende do Android e precisa de teste integrado.

## Emulador e aparelho

Use Linux x86_64 com virtualização e acesso a /dev/kvm. O primeiro download da imagem pode ocupar vários GB.

```bash
make emulator-deps  # cria o dispositivo virtual SoAgenda35
make emulator       # mantenha este terminal aberto
```

Após a inicialização, em outro terminal com o mesmo ANDROID_HOME, execute `make run`. Ative o filtro e simule uma ligação com `adb -s emulator-5554 emu gsm call 11987654321`. Para encerrar, use `adb -s emulator-5554 emu gsm cancel 11987654321`. Salve o número no app Contatos e repita. Confira também em aparelho real com `make run SERIAL=identificador` (consulte `adb devices` com depuração USB ativada).

## Releases e integração contínua

O GitHub Actions executa os testes e compila em pull requests e na main. Uma tag v* também inicia a publicação com assinatura e checksum SHA-256. O job exige que a tag corresponda ao versionName e falha se faltarem as credenciais. Nenhuma chave de produção fica no Git.

A versão 1.0 foi assinada com uma chave temporária. Para a próxima versão, crie uma chave permanente e mantenha backup seguro. Ao trocar de assinatura, desinstale a versão antiga antes de instalar a nova. Isso remove as preferências locais.

1. Crie uma chave fora do projeto com `keytool -genkeypair -keystore ~/soagenda.p12 -storetype PKCS12 -alias soagenda -keyalg RSA -keysize 3072 -validity 10000`. Use a mesma senha para chave e arquivo.
2. Em Settings → Environments, crie o ambiente release. Restrinja a tags v* e configure revisão antes da publicação. Proteja a criação dessas tags com regras do repositório.
3. Com GitHub CLI autenticado, na pasta do clone, execute os comandos abaixo. Informe a senha no prompt do segundo comando.

```bash
base64 -w0 ~/soagenda.p12 | gh secret set ANDROID_KEYSTORE_BASE64 --env release
gh secret set ANDROID_STORE_PASSWORD --env release
```

4. Incremente versionCode e versionName no manifesto, revise e envie para main. Para versionName 1.1, use `git tag v1.1 && git push origin v1.1`. Confira o resultado em Actions e Releases. O link de download aponta para a última release estável.
5. Para reproduzir a assinatura localmente, exporte KEYSTORE com o caminho absoluto do arquivo, use `read -rs STOREPASS && export STOREPASS`, depois `make release verify` e `unset STOREPASS`. Cada compilação substitui SoAgenda.apk na raiz.
