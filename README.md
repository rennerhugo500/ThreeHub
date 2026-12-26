# ThreeHub

Interface gráfica para Windows que reúne, em um só lugar, ferramentas de **vídeo**, **PDF** e **imagem**. Por trás, ela usa programas consagrados (FFmpeg, Ghostscript, ImageMagick, 7-Zip, img2pdf e fpdf2), mas você não precisa digitar nenhum comando: escolhe a ferramenta na barra lateral, indica os arquivos (ou arrasta do Explorer) e clica em **Executar**.

![Tela principal do ThreeHub](screenshot.png)

## Sumário

- [Funcionalidades](#funcionalidades)
- [Instalação](#instalação)
- [Programas auxiliares](#programas-auxiliares)
- [Verificador de dependências](#verificador-de-dependências)
- [Como usar](#como-usar)
- [Detalhes de cada ferramenta](#detalhes-de-cada-ferramenta)
- [Problemas comuns](#problemas-comuns)
- [Créditos](#créditos)

## Funcionalidades

| Categoria | Ferramentas |
|---|---|
| **Vídeo** | Comprimir vídeo · Redimensionar vídeo · Extrair frames de vídeo/GIF · Extrair legendas e áudios · Informações do vídeo · Criar GIF a partir de vídeo |
| **PDF** | Comprimir PDF · Juntar PDFs · PDF para imagens · Juntar imagens em PDF · CBZ/CBR para PDF · TXT para PDF |
| **Imagem** | Comprimir imagens · Redimensionar imagens · Criar GIF a partir de imagens |

Outros recursos:
- **Arrastar e soltar** arquivos e pastas do Explorer direto nos campos de entrada e saída.
- **Processamento em lote** em Comprimir PDF, PDF para imagens, CBZ/CBR para PDF e TXT para PDF (vários arquivos), em Juntar imagens em PDF (várias pastas) e em Juntar PDFs (vários grupos).
- **Verificador de dependências**, que mostra quais programas auxiliares estão instalados e como instalar os que faltam.
- Botão **Cancelar** para interromper uma execução em andamento.
- **Tema claro e escuro**, com a escolha salva para a próxima abertura.
- **Log de execução** em tempo real, mostrando o que cada programa está fazendo.

## Instalação

1. Baixe o arquivo `ThreeHub-win.zip` na página de [Releases](https://github.com/rennerhugo500/ThreeHub/releases/latest).
2. Extraia o `.zip` em qualquer pasta (evite deixar dentro de pastas protegidas, como `C:\Program Files`).
3. Instale os [programas auxiliares](#programas-auxiliares) de que for precisar.
4. Abra o `ThreeHub.exe`.

O Java já vem embutido no pacote, então **não é preciso instalar o Java**. Não mova nem apague a pasta `app\scripts`: é ela que contém os scripts que fazem o trabalho.

> **Aviso do Windows:** como o programa não possui assinatura digital, o SmartScreen pode exibir "O Windows protegeu o computador". Clique em **Mais informações** e depois em **Executar assim mesmo**.

## Programas auxiliares

O ThreeHub só orquestra os programas abaixo; eles precisam estar instalados e acessíveis pelo `PATH` do Windows. Você só precisa instalar o que for usar:

| Programa | Usado em | Instalação (PowerShell ou Prompt) |
|---|---|---|
| **FFmpeg** (inclui o FFprobe) | Todas as ferramentas de vídeo, extração de frames de GIF e a preparação das imagens para GIF | `winget install Gyan.FFmpeg` |
| **ImageMagick** | Juntar imagens em PDF, Comprimir imagens, Redimensionar imagens, Criar GIF (de imagens e de vídeo) | `winget install ImageMagick.ImageMagick` |
| **Ghostscript** | Comprimir PDF, Juntar PDFs, PDF para imagens | Baixe o instalador no [site oficial](https://ghostscript.com/releases/gsdnl.html) e [adicione ao PATH](#ghostscript-no-path) |
| **7-Zip** | CBZ/CBR para PDF (extração) | `winget install 7zip.7zip` |
| **Python + img2pdf** | CBZ/CBR para PDF (montagem do PDF) | `winget install Python.Python.3.13` e depois `python -m pip install img2pdf pillow` |
| **Python + fpdf2** | TXT para PDF | `winget install Python.Python.3.13` e depois `python -m pip install fpdf2` |
| **gifsicle** *(opcional)* | Deixa os GIFs criados a partir de vídeo ainda menores | `winget install gifsicle` |

Dicas:
- Depois de instalar, **feche e abra o ThreeHub de novo** para ele enxergar o `PATH` atualizado.
- Para conferir uma instalação, abra um Prompt de Comando e rode `ffmpeg -version`, `magick -version`, `gswin64c -version` ou `7z`.
- Na instalação do ImageMagick e do Python, mantenha marcada a opção de **adicionar ao PATH**.
- O 7-Zip não precisa estar no `PATH` se estiver na pasta padrão (`C:\Program Files\7-Zip`).
- O `pillow` é opcional: ele só é necessário para quadrinhos com imagens WEBP, BMP, GIF ou PNG com transparência.
- Se algum identificador do `winget` não for encontrado, procure com `winget search NOME`.

### Ghostscript no PATH

O instalador do Ghostscript não costuma se adicionar ao `PATH`. Depois de instalar:

1. Localize a pasta `bin`, por exemplo `C:\Program Files\gs\gs10.08.0\bin` (o número muda conforme a versão).
2. No menu Iniciar, procure por **Editar as variáveis de ambiente do sistema** e clique em **Variáveis de Ambiente**.
3. Edite a variável **Path**, clique em **Novo** e cole o caminho da pasta `bin`.
4. Feche e abra o ThreeHub.

## Verificador de dependências

O botão **Dependências**, no canto superior direito, testa cada programa auxiliar e mostra o resultado:

- **OK:** instalado e funcionando.
- **Faltando:** necessário para pelo menos uma ferramenta.
- **Opcional:** não instalado, mas o ThreeHub funciona sem ele (Pillow e gifsicle).

Clique em uma linha para ver o comando ou o link de instalação e use **Copiar**. Depois de instalar algo, feche e abra o ThreeHub.

## Como usar

1. Escolha a ferramenta na **barra lateral** (as categorias abrem e fecham com um clique).
2. Informe a **entrada** (arquivo, pasta ou lista) e, se quiser, a **saída**. Na maioria das ferramentas a saída é opcional: sem ela, o resultado fica ao lado do arquivo de entrada.
3. Ajuste as opções (qualidade, FPS, DPI etc.).
4. Clique em **Executar** e acompanhe o **log**. A barra de progresso mostra quando terminou. Para interromper, clique em **Cancelar**: o restante do lote não é processado, e o arquivo que estava sendo gerado pode ficar incompleto.

Os botões de ajuda (`?` e `!`) no formulário trazem avisos específicos de cada ferramenta.

## Detalhes de cada ferramenta

### Vídeo

#### Comprimir vídeo
Comprime **um vídeo por vez** com o codec H.265 (áudio em AAC 128k). A saída é obrigatória. São aceitas as extensões `.mp4`, `.mkv`, `.mov` e `.avi`; se o nome não terminar em uma delas, o programa acrescenta `.mp4`.

| Opção | Tamanho final (aproximado) | Observações |
|---|---|---|
| Baixa compressão | ~81% do original | Praticamente sem perda visível, é a mais lenta e a que mais usa RAM |
| Compressão média | ~39% do original | Pouquíssima perda, mesmo em cenas detalhadas |
| Boa compressão (padrão) | ~22% do original | Ótimo equilíbrio, a perda quase não se nota durante a reprodução |
| Alta compressão | ~14% do original | A menor e a mais rápida, com perda de qualidade mais visível |

Os percentuais variam conforme o conteúdo do vídeo.

> Se o vídeo tiver mais de uma trilha de áudio ou de legenda, apenas a primeira é mantida. Nesses casos, use antes a ferramenta *Extrair legendas e áudios*.

#### Redimensionar vídeo
Muda a resolução para **2160p (4K, ampliação), 1080p, 720p, 480p, 360p, 240p ou 144p**, mantendo o áudio original. A saída é opcional; sem ela, o arquivo é salvo ao lado do original com o sufixo da resolução (por exemplo `video_720p.mp4`).

| Resolução | O que esperar |
|---|---|
| 2160p (4K) | Ampliação: usa muito processador e RAM e demora bastante em vídeos longos. O arquivo cresce cerca de 350%–500%. Só vale a pena a partir de vídeos 1080p, e a ampliação não cria detalhes novos. Evite usar outros programas ao mesmo tempo |
| 1080p | Qualidade suficiente para a maioria dos usos. Subir de 720p para 1080p aumenta o arquivo em cerca de 90% e leva mais tempo |
| 720p | Reduzir de 1080p para 720p diminui o arquivo em mais de 50% |
| 480p | Reduz mais de 70% a partir de 1080p |
| 360p | Reduz mais de 80% a partir de 1080p |
| 240p | Reduz cerca de 90% a partir de 1080p; processo muito rápido |
| 144p | Qualidade ínfima; só para economizar espaço. Reduz mais de 90% |

> Assim como na compressão, só a primeira trilha de áudio e de legenda é mantida.

#### Extrair frames de vídeo/GIF
Salva os quadros como imagens PNG numeradas (`frame_0001.png`, `frame_0002.png`...) em uma subpasta `<nome>_frames`, criada ao lado do arquivo ou dentro da pasta de saída escolhida.

- **Todos os frames:** em um vídeo de 10 minutos pode passar de 15 mil imagens. Deixe bastante espaço livre no disco.
- **1 frame por segundo:** reduz a quantidade de imagens em 70% a 95%.
- **Taxa personalizada:** você escolhe o FPS da extração.

#### Extrair legendas e áudios
Extrai todas as trilhas do vídeo para a pasta `<nome_do_video>_legendas_audios`.

- **Áudios** são copiados sem recompressão para arquivos `.mka` (`<nome>_audio_<faixa>_<codec>.mka`).
- **Legendas em texto** são salvas como `.srt`, `.ass` (originais ASS/SSA) ou `.vtt` (originais WebVTT): `<nome>_legenda_<faixa>.<extensão>`.
- **Legendas em imagem** (comuns em Blu-ray e DVD) são ignoradas, pois precisariam de OCR para virar texto.

Dica: use *Informações do vídeo* antes para ver quantas trilhas e quais idiomas existem.

#### Informações do vídeo
Mostra na tela, ou salva em um arquivo `.json` ao lado do vídeo (`<nome>_info.json`), os dados técnicos do arquivo:

- **Vídeo:** codec, largura e altura, formato de pixel, taxa média de quadros, taxa de bits, formato do contêiner, duração (s) e tamanho (bytes).
- **Áudio:** codec, taxa de amostragem (Hz), número de canais e taxa de bits.
- **Trilhas:** quantidade de áudios e de legendas, com o idioma de cada uma.

O botão `?` do formulário traz a tradução de cada campo.

#### Criar GIF a partir de vídeo
Gera um GIF de um vídeo (inteiro ou de um trecho).

- **Início** (`hh:mm:ss` ou segundos) e **duração** (segundos): opcionais; deixe em branco para usar o vídeo todo.
- **FPS:** padrão 25, para um movimento natural.
- **Largura:** padrão 360 pixels (a altura é proporcional). Use `0` para manter o tamanho original.
- **Saída:** se vazia, o GIF é salvo ao lado do vídeo, com o mesmo nome. Se o nome escolhido não terminar em `.gif`, a extensão é acrescentada.

Um GIF tem paleta de cores limitada (no máximo 256 por quadro, e o programa usa 128 para manter o arquivo pequeno), então as cores podem ficar levemente diferentes do vídeo. Os quadros em si não perdem resolução. Se o gifsicle estiver instalado, o arquivo ainda passa por uma otimização extra.

### PDF

#### Comprimir PDF
Comprime **um ou vários PDFs** (cada um gera um arquivo novo `<nome>_compactado.pdf`, ao lado do original ou na pasta de saída escolhida).

| Opção | Perfil | Resolução das imagens |
|---|---|---|
| Alta | `prepress`, para impressão profissional, quase sem perda | 300 DPI |
| Média-alta | `printer`, impressão com compressão maior | 300 DPI |
| Média (padrão) | `ebook`, ótimo para telas, com boa compressão | 150 DPI |
| Média-baixa | `screen`, bastante compressão; pode pixelar | 72 DPI |
| Baixa | 72 DPI forçado, redução máxima com perda visível | 72 DPI |

#### Juntar PDFs
Une vários PDFs em um só. Você monta **grupos**: cada grupo tem no mínimo 2 PDFs e gera um PDF final, com o nome que você escolher. É possível criar vários grupos e processá-los todos de uma vez. Soltar PDFs sobre a área da lista cria um grupo automaticamente.

#### PDF para imagens
Transforma cada página em uma imagem, com uma subpasta `<nome>_paginas` por PDF (arquivos `<nome>_0001.png`, `<nome>_0002.png`...). No fim, o programa confere se o número de imagens é igual ao de páginas.

- **Formato:** PNG (padrão, sem perdas, arquivos maiores) ou JPG (qualidade 90, arquivos menores).
- **DPI:** padrão 150, ótimo para telas (aceita de 10 a 1200). Quanto maior, mais nítida e mais pesada fica cada imagem.

A pasta de imagens costuma ficar bem maior do que o PDF original, principalmente por causa do DPI.

#### Juntar imagens em PDF
Cria um PDF para cada **pasta** de imagens (relação 1 pasta : 1 PDF), com o nome `<pasta>_comprimido.pdf`. É possível adicionar várias pastas e ver a lista antes de executar. A saída é opcional: se você escolher uma pasta, ela recebe todos os PDFs; sem ela, cada PDF é salvo dentro da própria pasta de imagens.

- Formatos aceitos: JPG, PNG, BMP, TIFF, GIF e WEBP.
- As páginas seguem a **ordem alfabética** dos nomes dos arquivos. Numere com zeros à esquerda (`01`, `02`... `10`) para que o `10` não venha antes do `2`.
- Limite: Não possui limite de imagens, porém acima de 200, o processamento pode demorar.

| Qualidade | Resultado |
|---|---|
| Alta | Melhor qualidade e densidade; o PDF pode ficar maior que a pasta original |
| Média (padrão) | Equilíbrio entre leitura confortável e tamanho reduzido |
| Baixa | Arquivo mínimo, com perda visível, mas ainda legível |

#### CBZ/CBR para PDF
Converte quadrinhos e mangás (`.cbz`, `.cbr`, `.cb7`, `.zip`, `.rar`, `.7z`) em PDF. Aceita vários arquivos de uma vez, e cada um vira um PDF com o mesmo nome.

- As imagens são extraídas para uma pasta temporária, ordenadas em ordem natural (1, 2, 10...) e montadas **sem recompressão** (JPG e PNG entram no PDF exatamente como estão).
- A saída é opcional; sem ela, o PDF fica ao lado do arquivo original. **Um PDF com o mesmo nome é sobrescrito.**

#### TXT para PDF
Converte arquivos de texto (`.txt`) em PDF no formato A4, com margens de 2 cm. Aceita vários arquivos de uma vez, e cada um vira um PDF com o mesmo nome.

- **Fonte:** proporcional (Arial, padrão) ou monoespaçada (Consolas), indicada para código e tabelas alinhadas com espaços.
- **Tamanho:** padrão 11 (valores fora do intervalo de 6 a 48 são ajustados para o limite).
- Lê arquivos em UTF-8 ou na codificação padrão do Windows (ANSI), preservando os acentos. Cada tabulação vira quatro espaços.
- A saída é opcional; sem ela, o PDF fica ao lado do arquivo original. **Um PDF com o mesmo nome é sobrescrito.**

### Imagem

#### Comprimir imagens
Comprime todas as imagens JPG e PNG de uma pasta, sem alterar os originais. Os arquivos comprimidos vão para a subpasta `imagens_comprimidas` (ou para a pasta de saída escolhida), e o log mostra o tamanho de cada um antes e depois.

| Opção | Redução (aproximada) | Observações |
|---|---|---|
| Alta qualidade | ~10% | Em alguns casos o arquivo pode até crescer |
| Boa qualidade (padrão) | ~25% | Mantém quase todo o detalhe visível |
| Qualidade média | ~40% | Diferença só perceptível com zoom ou em imagens muito detalhadas |
| Compressão forte | ~60% | Diferenças mais visíveis, mas ainda útil em muitos casos |

A qualidade escolhida vale para JPG; arquivos PNG são sempre recomprimidos sem perdas.

#### Redimensionar imagens
Muda a resolução de todas as imagens JPG, PNG e WEBP de uma pasta, sem alterar os originais. O resultado vai para a subpasta `imagens_redimensionadas` ou para a pasta de saída escolhida, que não pode ser a própria pasta de entrada.

- **Largura:** obrigatória, padrão 1280 pixels; a altura é proporcional. Imagens menores que a largura informada são ampliadas.
- **Filtro:** Lanczos (padrão, nítido, bom para fotos), Catrom (parecido, um pouco mais suave), Box (média dos pixels, útil em reduções) ou Point (sem suavização, indicado para *pixel art*).
- **Qualidade:** 95, 90 (padrão), 75 ou 60. Afeta a perda visual em JPG e WEBP; em PNG, que não tem perdas, muda apenas a compressão.
- A rotação indicada pela câmera (EXIF) é aplicada automaticamente.

#### Criar GIF a partir de imagens
Monta um GIF animado com as imagens (PNG, JPG e JPEG) de uma pasta, em ordem alfabética. Para garantir a sequência, use um só formato e nomes numerados com zeros à esquerda.

- **FPS:** número inteiro, padrão 10. Valores maiores deixam a animação mais rápida; menores, mais lenta.
- **Largura (opcional):** redimensiona os quadros. Valores acima de 100 pixels costumam dar um resultado bem visível; vazio mantém o tamanho original.
- **Saída (opcional):** se vazia, o GIF é criado ao lado da pasta de imagens, com o nome da pasta. Se o nome informado não terminar em `.gif`, a extensão é acrescentada.

## Problemas comuns

| Mensagem ou sintoma | O que fazer |
|---|---|
| `Script não encontrado` | A pasta `app\scripts` foi movida ou apagada. Extraia o `.zip` de novo e mantenha a estrutura original |
| `FFmpeg/ImageMagick/Ghostscript não encontrado no PATH` | Instale o programa (veja a [tabela](#programas-auxiliares)) e reabra o ThreeHub |
| Falha em arquivos com nomes estranhos | Nomes com caracteres diferentes de letras e números podem não funcionar bem. Renomeie o arquivo ou a pasta e tente de novo |
| Arquivos do OneDrive "somente online" falham | Marque a pasta como "Sempre manter neste dispositivo" para baixar os arquivos antes de processar |
| O Windows bloqueou o `.exe` | Clique em **Mais informações** e depois em **Executar assim mesmo** |


## Créditos

O ThreeHub é apenas uma interface; o trabalho pesado é feito por projetos de código aberto: [FFmpeg](https://ffmpeg.org), [Ghostscript](https://ghostscript.com), [ImageMagick](https://imagemagick.org), [7-Zip](https://www.7-zip.org), [img2pdf](https://gitlab.mister-muffin.de/josch/img2pdf), [fpdf2](https://github.com/py-pdf/fpdf2), [Pillow](https://python-pillow.org) e [gifsicle](https://www.lcdf.org/gifsicle/). A interface usa o [FlatLaf](https://www.formdev.com/flatlaf/) e os ícones são do [Lucide](https://lucide.dev) (licença ISC).
