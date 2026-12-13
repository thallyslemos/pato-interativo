# Pato Interativo

Projeto de Interface Homem-Máquina do IFBA, campus Vitória da Conquista, período 2026.2. O usuário inclina um MPU6050 ligado a um Arduino Nano para controlar a cabeça e a asa de um pato virtual. O pato fica no lago enquanto as articulações mudam de pose. O aplicativo também aceita mouse e teclado e permite gravar e reproduzir sequências de posições.

**Equipe** Ana Gomes Souza, Caio Ferreira Almeida, Gabriel Viana Morais, Magno dos Santos Silva e Thallys Viana Lemos.

![Etapa 3 do Pato Interativo com indicadores de direção e controles de rotina](Evidencias/Etapa-3.png)

| Recurso | Etapa 2 | Etapa 3 |
| --- | --- | --- |
| Cabeça para a esquerda e direita | Mouse, teclas ← e → ou eixo X do sensor | Mouse, teclas ← e → ou eixo X do sensor |
| Asa para cima e para baixo | Fixa em 0° | Mouse, teclas ↑ e ↓ ou eixo Y do sensor |
| Rotinas editáveis | **Olhar para os lados** | **Olhar para os lados** e **Bater a asa** |

### Correspondência com o roteiro de requisitos

Os nomes dos atalhos seguem a numeração usada na entrega da disciplina. O PDF de requisitos usa outra numeração para a evolução funcional:

| Roteiro de requisitos | Atalho do aplicativo | O que demonstrar |
| --- | --- | --- |
| Etapa 1: dois movimentos da cabeça | `Iniciar-Etapa-2.bat` | Cabeça à esquerda e à direita; asa bloqueada |
| Etapa 2: acrescentar o movimento vertical da asa | `Iniciar-Etapa-3.bat` | Cabeça nos dois sentidos e asa para cima e para baixo |
| Etapa 3: quatro movimentos e duas automações | `Iniciar-Etapa-3.bat` | Quatro movimentos, **Olhar para os lados** e **Bater a asa** |

Assim, as etapas 2 e 3 exibidas no programa são as duas versões executáveis da entrega. O documento de requisitos também menciona Python no mini mundo, mas especifica Java nos requisitos e no resultado final; esta implementação é Java.

## Rodar no Windows

### Pelo Git

Com acesso ao repositório, instale Git, um JDK 17 ou superior e Maven 3.9 ou superior no Windows. No PowerShell, clone o projeto e execute o script de compilação. A primeira compilação baixa as dependências. O script executa os testes e prepara o JAR usado pelos atalhos.

~~~powershell
git clone https://github.com/thallyslemos/pato-interativo.git
Set-Location pato-interativo\Projeto
.\Compilar.ps1
.\Iniciar-Etapa-2.bat
~~~

Se já tiver baixado os arquivos pelo GitHub, abra a pasta Projeto no PowerShell e comece em Compilar.ps1. Feche a etapa 2 antes de abrir [Iniciar-Etapa-3.bat](Projeto/Iniciar-Etapa-3.bat). Se o Windows bloquear o script PowerShell, compile e inicie diretamente, com o JDK e o Maven configurados no ambiente.

~~~powershell
mvn clean verify
java -cp target/pato-interativo-1.0.0.jar br.com.mpu6050.DuckApp --fase2
java -cp target/pato-interativo-1.0.0.jar br.com.mpu6050.DuckApp
~~~

### Pelo pacote portátil

Se você recebeu o ZIP Windows da entrega, extraia a pasta inteira e abra um dos atalhos Iniciar-Etapa dentro de Projeto. O ZIP inclui Java para Windows x64 e o JAR compilado. O [guia do pacote](LEIA-PRIMEIRO.md) descreve esse caminho.

## Experimentar

1. **Com mouse ou teclado.** Em **Controle manual**, arraste a cabeça na horizontal. Na etapa 3, arraste a asa na vertical. As setas funcionam com a área do pato em foco.
2. **Com o sensor.** Conecte o Nano com cabo USB de dados. Feche o Monitor Serial e o Plotter do Arduino IDE, selecione a COM e clique em **Conectar USB**. Apoie o módulo e, quando houver dados, clique em **Definir posição neutra**. Incline o sensor para ver a resposta.
3. **Com uma rotina.** Clique em **Olhar para os lados** ou, na etapa 3, em **Bater a asa**. Para montar uma sequência, use **Editar olhar** ou **Editar batida**, mova as articulações, capture de 2 a 12 posições e salve.
4. **Com a simulação.** Com a USB desconectada, use **Iniciar simulação** para mostrar movimentos automáticos gerados pelo aplicativo. **Centralizar** retorna ambas as articulações a 0°.

## Como os dados chegam à tela

~~~mermaid
flowchart LR
    M[MPU6050] -->|I²C| N[Arduino Nano]
    N -->|USB serial 115200 baud| S[SerialSession]
    S -->|Linha ANG| P[Protocol]
    P -->|Amostra X e Y| A[DuckApp]
    A -->|Amostra e neutro| D[DuckModel]
    D -->|Pose da cabeça e da asa| V[DuckView]
~~~

O firmware envia ângulos em graus no formato ANG(X,Y,Z). O aplicativo usa a posição neutra como referência, mantém cada articulação no centro dentro de ±3° e aplica os limites de ±42° na cabeça e ±55° na asa. DuckApp organiza os modos de controle. DuckModel mantém a pose e interpola as rotinas. DuckView desenha o pato em Java2D. A leitura da COM roda em segundo plano para preservar a resposta da interface Swing.

## Materiais da equipe

| Material | Uso |
| --- | --- |
| [Guia da equipe](Apresentacao/Guia-da-Equipe.md) | Divisão de falas, sequência de demonstração, arquitetura e perguntas da banca |
| [Slides](Apresentacao/Pato-Interativo.pptx) e [roteiro de 7 minutos](Apresentacao/Roteiro.md) | Apresentação e consulta rápida durante o ensaio |
| [Relatório acadêmico](Documentacao/Relatorio-Pato-Interativo.pdf) | Mini mundo, requisitos funcionais RF001 a RF012, diretrizes e evidências |
| [Projeto Java e instruções técnicas](Projeto/README.md) | Compilação, protocolo serial, conexão e diagnóstico |
| [Firmware do Nano](Projeto/Firmware-fornecido/mpu6050/mpu6050.ino) | Sketch fornecido com o projeto |
| [Arquivo Figma](Figma/Pato-Interativo.fig), [instruções](Figma/LEIA-ME.md) e [prévia offline](Figma/Previa-offline.html) | Fluxos interativos das duas etapas. Baixe o HTML para abrir no navegador local |
| [Validação e capturas](Evidencias/Validacao.md) | Ensaios da interface, dos atalhos do ZIP e do hardware físico na COM9 |
