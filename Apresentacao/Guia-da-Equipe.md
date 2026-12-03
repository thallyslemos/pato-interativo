# Guia da equipe para apresentar o Pato Interativo

Este guia acompanha os [slides](Pato-Interativo.pptx) e o [roteiro de 7 minutos](Roteiro.md). Cada integrante pode usar a fala sugerida como base e apontar na tela o resultado que está descrevendo.

## Divisão sugerida

| Tempo | Integrante | Ponto principal |
| --- | --- | --- |
| 0:00–0:45 | Ana Gomes Souza | Apresentar a equipe, o mini mundo e a tarefa do usuário |
| 0:45–1:25 | Caio Ferreira Almeida | Mostrar o sensor, o Nano, a USB e a calibração |
| 1:25–3:35 | Gabriel Viana Morais | Conduzir o ensaio das etapas 2 e 3 com o sensor |
| 3:35–5:40 | Magno dos Santos Silva | Reproduzir, editar, salvar e interromper uma rotina |
| 5:40–7:00 | Thallys Viana Lemos | Explicar escolhas de interface, mostrar o Figma e encerrar com as evidências |

### 1. Mini mundo

> O usuário controla um pato virtual que permanece no lago. Ele pode olhar para os lados com a cabeça, levantar e baixar a asa e gravar uma sequência desses movimentos. Fizemos duas versões da interação para mostrar primeiro uma articulação e, em seguida, a combinação de duas articulações.

Aponte no slide onde estão a cabeça e a asa. Ao falar de movimento, use as quatro direções que o usuário consegue reconhecer na tela.

### 2. Da inclinação ao movimento

> O MPU6050 combina acelerômetro e giroscópio. O Nano recebe as leituras pelo barramento I²C e o firmware envia os ângulos por USB. No Windows, o Java abre a porta COM e recebe linhas ANG com X, Y e Z. Quando definimos o neutro, a posição atual do módulo vira o zero da interação.

Mostre a placa, o módulo e o cabo. Mantenha essa parte curta e deixe a prova da resposta para o aplicativo.

### 3. O que muda entre as etapas

> A inclinação em X gira a cabeça. Na etapa 2 a asa fica em zero. Na etapa 3, o eixo Y passa a mover a asa e as duas articulações podem mudar na mesma pose. Os indicadores mostram a direção e o ângulo de cada uma.

Na etapa 2, faça um gesto para cada lado, volte ao neutro e execute **Olhar para os lados**. Feche a janela para liberar a COM. Na etapa 3, conecte novamente, defina o neutro e mostre os dois sentidos da asa. Incline nos dois eixos para mostrar cabeça e asa na mesma pose.

### 4. O usuário programa uma rotina

> Uma posição salva o ângulo de cada articulação. O usuário constrói uma rotina capturando posições em ordem. Na reprodução, o pato sai do centro e percorre a sequência. O botão Parar ou a tecla Esc permite interromper na pose atual.

Execute **Olhar para os lados** e **Bater a asa**. Depois, em **Editar batida**, clique em **Centralizar** e capture o centro. Levante a asa com o mouse e capture a segunda posição. Use **Desfazer** para mostrar que **Salvar** volta a ficar desabilitado com uma pose. Capture de novo, centralize, capture mais uma vez e salve. Reproduza a sequência recém-salva. Se for demonstrar o Esc, pressione logo após iniciar, pois três posições duram 2,25 s.

As edições ficam salvas no perfil local do usuário e são independentes em cada etapa. No ensaio final, teste as rotinas instaladas no computador que vai para a apresentação. Se precisar restaurar a batida depois da edição, capture **asa para cima, centro, asa para cima, centro** e salve. A reprodução começa no centro.

### 5. Decisões de IHM e evidências

> O usuário pode arrastar a articulação diretamente e ver a direção e o ângulo ao lado da área de interação. Centralizar permanece no mesmo lugar nas duas etapas. A interface mostra quando a USB está conectada, quando já há dados para definir o neutro e quando o sinal é interrompido. Na edição, a lista de poses dá visibilidade ao que será reproduzido.

Mostre no Figma o mesmo estado que acabou de demonstrar no Java, por exemplo a edição da batida. O protótipo usa transições entre poses representativas. O Java move as articulações continuamente e recebe a telemetria do Nano. Encerre com a [captura real de COM9](../Evidencias/Hardware-COM9.png) e o [registro de validação](../Evidencias/Validacao.md). O ensaio da etapa 3 registrou cabeça à direita (+26,6°), cabeça à esquerda (−5,8°), asa para baixo (−35,1°) e asa para cima (+22,6°). São leituras daquele ensaio.

## Preparar a demonstração

1. Abra os slides, as [evidências](../Evidencias/Validacao.md) e os atalhos das duas etapas. Em uma cópia do Git, [compile antes do ensaio](../README.md#pelo-git). No ZIP, extraia todos os arquivos para a mesma pasta.
2. Conecte o Nano pelo cabo USB de dados. Confira a porta no Gerenciador de Dispositivos e feche Monitor Serial, Plotter Serial e diagnóstico. COM9 foi a porta do ensaio original.
3. Na primeira execução, espere **USB recebendo dados do sensor** antes de definir o neutro. Observe na tela quais inclinações produzem as quatro direções com o módulo na mão. Entre as etapas, feche o aplicativo anterior para liberar a porta.
4. Em uma sessão autenticada, importe o [.fig](../Figma/Pato-Interativo.fig) e abra cada fluxo em **Apresentar**. O registro disponível verifica a reabertura do arquivo em leitor local e a prévia no Edge. A [importação oficial](../Figma/LEIA-ME.md) depende da sessão no Figma. Deixe também a [prévia offline](../Figma/Previa-offline.html) aberta.

### Se a demonstração mudar de plano

| Situação | Como continuar ao vivo |
| --- | --- |
| COM ausente ou ocupada | Confira o cabo, feche os outros programas e use **Atualizar portas**. Passe para **Controle manual** se a porta ainda estiver indisponível. |
| USB conectada, neutro indisponível | Apoie o módulo e dê alguns segundos para o firmware iniciar. Se o problema continuar, siga com mouse ou teclas. |
| O sensor para de enviar dados | A interface centraliza quando estava no modo sensor. Ao receber novas leituras, defina novamente o neutro. |
| A apresentação do Figma ficar indisponível | Abra o HTML local e percorra o fluxo com o mouse. |
| For preciso mostrar a resposta sem o hardware | Mostre os quatro movimentos e a gravação com o mouse. Se usar **Iniciar simulação** com a USB desconectada, informe que as posições são geradas pelo Java. Use a captura da COM9 ao falar do sensor físico. |

## Referência técnica para perguntas

| Componente | Responsabilidade |
| --- | --- |
| [Firmware do Arduino](../Projeto/Firmware-fornecido/mpu6050/mpu6050.ino) | Inicializa o sensor, lê seus dados e publica as amostras na serial. |
| [`SerialSession`](../Projeto/src/main/java/br/com/mpu6050/SerialSession.java) e [`Protocol`](../Projeto/src/main/java/br/com/mpu6050/Protocol.java) | Abrem a COM a 115200 baud, 8N1, sem controle de fluxo. Montam linhas que chegam em fragmentos e aceitam apenas valores numéricos finitos. A leitura ocorre em uma tarefa em segundo plano. |
| [`DuckApp`](../Projeto/src/main/java/br/com/mpu6050/DuckApp.java) | Coordena mouse, teclado, sensor, simulação, editor, rotinas e mensagens de estado na interface Swing. |
| [`DuckModel`](../Projeto/src/main/java/br/com/mpu6050/DuckModel.java) e [`DuckView`](../Projeto/src/main/java/br/com/mpu6050/DuckView.java) | O modelo calcula pose, limites e reprodução suave. A vista desenha as articulações e oferece manipulação direta. |

**Por que existe a posição neutra?** A orientação do módulo quando o usuário o apoia pode variar. O modelo calcula a diferença entre a nova leitura e a amostra usada como referência. Uma faixa de ±3° mantém a articulação no centro para pequenas oscilações. Os movimentos são limitados a ±42° na cabeça e ±55° na asa.

**O que acontece com Z e as outras leituras?** O controle do pato usa X e Y de `ANG`. O modo diagnóstico exibe também Z, aceleração (`ACE`), velocidade angular (`VEL`) e temperatura (`TMP`). Ele usa a mesma porta física, então deve ser aberto com o aplicativo desconectado.

**Por que o pato continua respondendo durante a leitura?** A tarefa da serial recebe os bytes fora da interface. A interface aplica a amostra mais recente durante suas atualizações. Isso permite que os botões, o desenho e os gestos sejam processados enquanto a serial fica aguardando dados.

**Como uma rotina ganha movimento suave?** Cada pose é um par de ângulos. O modelo leva 750 ms por posição e interpola entre o ponto de partida e o destino, desacelerando perto do destino. A rotina editável tem entre 2 e 12 poses.

**O que foi verificado?** O ensaio físico verificou conexão, calibração e movimento nos quatro sentidos. Os testes JUnit cobrem leitura do protocolo, modelo de movimento, cálculo do diagnóstico e desenho. As capturas registram a interface nas duas etapas, o editor e a conexão física. Consulte o [relatório acadêmico](../Documentacao/Relatorio-Pato-Interativo.pdf) para localizar os requisitos e o [registro de validação](../Evidencias/Validacao.md) para conferir os resultados.
