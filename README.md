[English](README.en.md) · [Español](README.es.md)

<p align="center"><img src="docs/logo.svg" width="84" alt="Escudo do Só Agenda"></p>
<h1 align="center">Só Agenda</h1>

**Receba ligações dos seus contatos e recuse automaticamente as de números fora da agenda.** O Só Agenda funciona offline no Android 10 ou superior. O próprio Android verifica os contatos, sem compartilhar sua agenda com o aplicativo.

[**Página do app e guia de instalação**](https://softue.github.io/so-agenda/) · [**Baixar o APK**](https://github.com/softue/so-agenda/releases/latest/download/SoAgenda.apk) · [Histórico de versões e SHA-256](https://github.com/softue/so-agenda/releases)

**Onde baixar**

O APK do GitHub é gratuito, com instalação e atualizações manuais. Na Google Play, planejamos oferecer as mesmas funções por R$ 9,90 no Brasil, em pagamento único e sem assinatura. A versão da loja ainda não está disponível.

<p align="center">
  <img src="docs/app.svg" width="40%" alt="Simulação da tela com bloqueio ativo e botão Pausar bloqueio">
  <img src="docs/recentes.png" width="38.7%" alt="Histórico simulado com ligações recebidas de Amor, Mãe e Pai e quatro bloqueios de números não cadastrados">
</p>
<p align="center"><em>Simulações do Só Agenda (à esquerda) e do histórico do app Telefone (à direita). O círculo cortado indica uma chamada bloqueada. Os dados são fictícios.</em></p>

**Vai receber uma entrega ou aguarda uma ligação importante?** Toque em **Pausar bloqueio** e reative o filtro quando quiser. Números ocultos, chamadas do WhatsApp e ligações que o sistema não encaminha ficam fora da triagem.

## Total de bloqueios

A partir da versão 1.2.0, o total começa em zero e aumenta a cada pedido de recusa enviado ao Android. O app não recebe confirmação da operadora. Pausar preserva o total. Limpar os dados ou desinstalar o app apaga o contador. Nenhum número, nome ou data é armazenado. Não há telemetria.

## Idiomas

O Android seleciona Só Agenda (português), Contacts Only (inglês) ou Solo Contactos (espanhol). O inglês é o idioma padrão para os demais idiomas. Em aparelhos compatíveis com Android 13 ou superior, você pode escolher o idioma nas configurações do aplicativo.

## Instalação

> A versão 1.1.1 usa uma nova assinatura. Se você usa a 1.0 ou a 1.1.0, desinstale a versão anterior antes de instalar a versão atual. A partir da 1.1.1, atualize diretamente. Depois, abra o Só Agenda e reative o bloqueio.

Requer Android 10 ou superior com triagem de chamadas disponível.

1. [Baixe SoAgenda.apk](https://github.com/softue/so-agenda/releases/latest/download/SoAgenda.apk) pelo navegador do celular e abra o arquivo em **Downloads**.
2. Se o Android bloquear a instalação, toque em **Configurações → Permitir desta fonte** apenas para o app que abriu o arquivo (como Chrome ou Meus Arquivos). Se necessário, procure **Instalar apps desconhecidos** nas configurações do aparelho e escolha esse app.
3. Volte, abra o APK novamente se necessário e toque em **Instalar**. Depois desative **Permitir desta fonte** no mesmo menu. Mantenha o Play Protect ativo. Se houver alerta de risco, pare e confira a [origem e o SHA-256](https://github.com/softue/so-agenda/releases/latest).
4. Abra **Só Agenda → Ativar bloqueio** e selecione **Só Agenda** como app de identificação de chamadas e spam. Confirme.

Os nomes dos menus variam conforme o fabricante. A escolha substitui o identificador de spam anterior. Para restaurá-lo, use **Configurações → Apps → Apps padrão → Identificação de chamadas e spam**. Pausar mantém Só Agenda selecionado.

Sem permissão de leitura de contatos, o Android envia ao CallScreeningService somente números fora da agenda. Não adicione READ_CONTACTS, pois o serviço rejeita todas as chamadas recebidas encaminhadas à triagem quando ativo. O sistema pode excluir chamadas restritas ou de emergência. Nenhum dado é enviado à internet.

## Configurações rápidas e Sobre

No Android 13 ou superior, toque em **Atalho no painel → Adicionar atalho** no app e confirme. Para adicionar manualmente, deslize duas vezes de cima para baixo, toque em **Editar** e arraste **Só Agenda** para o painel. Toque no botão para pausar ou retomar o filtro. Sem autorização, ele abre o app para configuração. Toque no ícone de informações no topo para abrir **Sobre** e conferir a versão instalada, autoria, privacidade, termos e licença.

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
make deps        # instala platform-tools, SDK 36 e build-tools 35.0.0
make test        # seis cenários simulados, apenas JDK e Make
make build       # cria SoAgenda.apk com chave local de desenvolvimento
make bundle      # gera também SoAgenda.aab de desenvolvimento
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

O GitHub Actions testa e compila cada pull request e push na `main`. Após o push, o analisador do Semantic Release examina os commits desde a última tag. Use Conventional Commits também no título de um squash merge.

| Exemplo | Próxima versão a partir da v1.0 |
| --- | --- |
| `fix: corrige a pausa` | 1.0.1 |
| `feat: adiciona exceções` | 1.1.0 |
| `feat!: muda a regra de triagem` ou rodapé `BREAKING CHANGE:` | 2.0.0 |
| `docs: melhora exemplos` | Sem publicação |

Prevalece a maior mudança. O job de publicação incrementa versionCode, grava versionName, testa e assina o APK e o AAB antes de enviar o manifesto e a tag juntos. Depois publica o APK, o AAB, os respectivos arquivos SHA-256 e a lista de commits. O token do Actions precisa poder gravar na main e criar tags. Se faltarem segredos, a assinatura falha antes do envio. Após configurar, rode Android em Actions → Run workflow na main. Se a tag já tiver sido enviada mas o upload falhar, recupere a publicação a partir da tag com a mesma chave.

Para testar o cálculo, use Node 24 e execute `npm ci --prefix ci --ignore-scripts`, `node ci/version.mjs --test` e `node ci/version.mjs` na raiz. Uma saída vazia indica que não há versão a publicar.

Mantenha um backup seguro da chave de assinatura. Quem mantém a distribuição existente deve reutilizar a chave da 1.1.1 nas próximas versões. Para uma distribuição independente, siga estes passos.

1. Crie uma chave fora do projeto com `keytool -genkeypair -keystore ~/soagenda.p12 -storetype PKCS12 -alias soagenda -keyalg RSA -keysize 3072 -validity 10000`. Use a mesma senha para chave e arquivo.
2. Em Settings → Environments, crie o ambiente release. Restrinja à branch main e configure revisão antes da publicação. Proteja a criação dessas tags com regras do repositório.
3. Com GitHub CLI autenticado, na pasta do clone, execute os comandos abaixo. Informe a senha no prompt do segundo comando.

```bash
base64 -w0 ~/soagenda.p12 | gh secret set ANDROID_KEYSTORE_BASE64 --env release
gh secret set ANDROID_STORE_PASSWORD --env release
```

4. Envie a mudança à main por merge e acompanhe Actions e Releases. O link de download aponta para a última release estável.
5. Para reproduzir a assinatura localmente, exporte KEYSTORE com o caminho absoluto do arquivo, use `read -rs STOREPASS && export STOREPASS`, depois `make release verify` e `unset STOREPASS`. Cada compilação substitui SoAgenda.apk na raiz.

## Android e Google Play

A versão 1.1.0 acompanha o tema do Android e inclui a [política de privacidade](https://softue.github.io/so-agenda/privacidade/) offline. A assinatura da versão 1.0 é temporária. Desinstale-a antes de trocar de assinatura e reative a triagem na nova instalação.

O comando `make bundle` requer também curl, unzip e sha256sum, baixa o Bundletool com hash fixado e valida o pacote. Para produção, use `make release` com a chave permanente (alias soagenda, ou defina KEY_ALIAS). O APK é instalável e o AAB é destinado à loja. A publicação na Play Store é separada. Veja os [materiais e roteiro de testes](store/README.md).


## Licença e termos

O Só Agenda é software livre sob a [GNU GPL versão 3](LICENSE) (GPL-3.0-only), sem garantia nos limites da legislação aplicável. Consulte os [termos de uso](https://softue.github.io/so-agenda/termos/). O código-fonte correspondente a cada distribuição licenciada está disponível na tag da versão, junto aos pacotes em Releases.
