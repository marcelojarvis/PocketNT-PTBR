<img src="site/static/icon.svg" width="96" height="96" alt="Ícone do PocketNT: o robô do Android com uma janela no corpo">

# PocketNT-PTBR

**Windows no celular, em português do Brasil.**

O **PocketNT-PTBR** é um fork de [PocketNT](https://github.com/everettjf/PocketNT), de [everettjf](https://github.com/everettjf). O PocketNT é um kernel NT em modo usuário: carrega programas Windows e as DLLs da própria Microsoft em processos comuns do Android. Não há máquina virtual. Programas ARM64 rodam direto no processador do aparelho; programas x64 e de 32 bits usam o Prism, o tradutor que o Windows 11 para Arm já traz.

Esta edição deixa o PocketNT pronto para quem usa o aparelho em português do Brasil.

## O que esta edição traz

- **Interface 100% traduzida para Português do Brasil** — menus, instalação, avisos e o seletor de idioma do app, com *Português (Brasil)* disponível e já escolhido quando o celular está em português.
- **Instalação oficial do Windows 11 Pro 26H2 ARM64 em Português do Brasil**, baixada direto dos servidores da Microsoft. O app confere o arquivo (tamanho e SHA-256) antes de instalar.
- **Programas na Área de Trabalho na primeira inicialização:**
  - **WinRAR 7.30 PT-BR**, instalado em `C:\Program Files\WinRAR`, com atalhos na Área de Trabalho e no menu Iniciar. Também está em *Obter programas*.
  - **Grok**, com o ícone oficial, abrindo [https://grok.com](https://grok.com) no Edge em modo aplicativo (`--app=https://grok.com`), com o Chrome como alternativa.
- Continuam o suporte ao **Chrome** e o catálogo *Obter programas* (Chrome, VLC, Notepad++, 7-Zip e WinRAR).

A instalação do WinRAR e os atalhos do Grok acontecem em segundo plano. Sem rede, a Área de Trabalho abre do mesmo jeito; o que faltar é tentado de novo na próxima vez.

## Dispositivo testado e aprovado

**Samsung Galaxy S22 Ultra** (`SM-S908E`), Android 16, One UI 8.0 (`S908EXXSEGZH4`).

Nesse aparelho o Windows 11 ARM em português do Brasil rodou liso, com a unidade **Celular (D:)** montada e com **Chrome**, **Grok** e **WinRAR** funcionando.

O projeto original foi testado num Pixel 10 Pro, com Windows em inglês e em chinês simplificado. Relatos de outros aparelhos ajudam: [problemas do PocketNT original](https://github.com/everettjf/PocketNT/issues).

## Instalar o APK

É preciso um celular ou tablet **arm64** com **Android 10** ou mais recente, cerca de **14 GB** livres e uma licença do Windows 11. Não precisa de computador nem de root.

1. Abra a aba [Releases](https://github.com/marcelojarvis/PocketNT-PTBR/releases) deste repositório e baixe o APK (`PocketNT-ptbr.apk`).
2. Abra o arquivo no celular. O Android pode pedir permissão para instalar apps de fontes desconhecidas.
3. Na primeira tela, o idioma do app e o do Windows já vêm como português quando o aparelho está em português. Aceite os termos da Microsoft.
4. Toque em *Baixar e instalar*. O app não traz arquivos do Windows: ele baixa o Windows 11 Pro 26H2 ARM64 em português do Brasil dos servidores da Microsoft (cerca de 6,4 GB), confere e instala. Prefira Wi-Fi.
5. Na primeira Área de Trabalho, o WinRAR e o Grok são preparados sozinhos.

A primeira inicialização demora um pouco mais, porque o Windows cria a conta do usuário.

## Uso

Um toque é um clique; manter pressionado é o clique direito. Um dedo rola, dois dão zoom. *Mouse* na barra transforma o toque em trackpad. O botão de três linhas na barra de tarefas abre o menu: teclado, programas, arquivos do celular como unidade, registro e o idioma do app.

## Como funciona

O PocketNT mapeia `ntdll.dll` e o programa, prepara o que o Windows prepararia e deixa o carregador da Microsoft fazer o resto. Cada instrução `svc` vira uma chamada de sistema atendida pelo PocketNT. Cada processo Windows é um processo Android. A Área de Trabalho usa o código da Microsoft para ícones e pastas; Iniciar, a barra de tarefas e as notificações são do PocketNT. O Direct3D 11 desenha na GPU do celular via Vulkan.

Detalhes em [docs/architecture.md](docs/architecture.md) (em inglês, como no projeto original).

## Documentação

A documentação técnica segue a do upstream, em inglês:

- [Instalação](docs/install.md) e [uso](docs/use.md)
- [Programas que funcionam](docs/programs.md)
- [A imagem do Windows](docs/windows-image.md)
- [Arquitetura](docs/architecture.md)
- [Desenvolvimento](docs/development.md)
- [Roadmap](docs/roadmap.md)
- [Changelog](CHANGELOG.md)
- [Como contribuir](CONTRIBUTING.md) e [segurança](SECURITY.md)

Sítio do projeto original: [pocketnt.com](https://pocketnt.com).

## Sala limpa

O PocketNT é trabalho original, escrito a partir de documentação pública, layouts públicos e da observação do que os programas pedem em tempo de execução. Não contém código da Microsoft.

## Créditos

- **PocketNT**, de [everettjf](https://github.com/everettjf): [github.com/everettjf/PocketNT](https://github.com/everettjf/PocketNT). Todo o kernel, o shell, os drivers e o app vêm desse trabalho.
- [iDroid](https://github.com/tiann/iDroid), que mostrou que os programas de outro sistema podem rodar de forma nativa no celular.
- Esta edição em português do Brasil: fork [marcelojarvis/PocketNT-PTBR](https://github.com/marcelojarvis/PocketNT-PTBR).

## Licença

[GPL-3.0](LICENSE). Você pode usar, estudar, alterar e compartilhar o PocketNT; o que for distribuído com base nele precisa da mesma licença e do código-fonte. A licença cobre só o PocketNT. O Windows e os programas que você executar têm as licenças deles.

O PocketNT é um projeto independente, sem afiliação nem endosso da Microsoft ou da Google. Windows é marca da Microsoft; Android, da Google.

O robô do Android no ícone é reproduzido ou modificado a partir de trabalho criado e compartilhado pela Google, usado conforme a [licença Creative Commons 3.0 Atribuição](https://creativecommons.org/licenses/by/3.0/).
