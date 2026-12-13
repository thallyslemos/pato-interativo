# Pato Interativo

Projeto de Interface Homem-Máquina do IFBA Vitória da Conquista, período 2026.2. Aplicação Java que recebe os dados de um MPU6050 ligado ao Arduino Nano e controla a cabeça e a asa de um pato virtual.

**Equipe** Ana Gomes Souza, Caio Ferreira Almeida, Gabriel Viana Morais, Magno dos Santos Silva e Thallys Viana Lemos.

**Numeração das etapas:** os atalhos seguem a entrega da disciplina. No PDF de requisitos, a etapa 1 (só cabeça) corresponde ao atalho **Etapa 2**; as etapas 2 e 3 (cabeça, asa e automações) são demonstradas no atalho **Etapa 3**. Consulte a [tabela de correspondência](README.md#correspondência-com-o-roteiro-de-requisitos).

## Abrir no Windows

1. Extraia o ZIP inteiro e abra [Iniciar-Etapa-2.bat](Projeto/Iniciar-Etapa-2.bat) para testar a cabeça. Feche a janela e abra [Iniciar-Etapa-3.bat](Projeto/Iniciar-Etapa-3.bat) para testar cabeça e asa.
2. Para usar o sensor, feche o **Monitor Serial** e o **Plotter Serial** do Arduino IDE, selecione a COM do Nano e clique em **Conectar USB**.
3. Apoie o módulo, espere **USB recebendo dados do sensor** e clique em **Definir posição neutra**. Incline o módulo em relação a esse ponto. No computador testado, a porta foi **COM9**.
4. Para usar o mouse, volte ao **Controle manual**. Arraste a cabeça na horizontal e, na etapa 3, a asa na vertical. Clique em **Centralizar** para voltar à pose inicial.
5. Na etapa 3, execute **Olhar para os lados** e **Bater a asa**. Para programar uma sequência, abra a edição, mova a articulação e capture as poses desejadas.

O pacote inclui Java 21 Temurin para Windows x64. Os atalhos funcionam sem instalação global, Maven ou WSL.

Se você abriu o projeto pelo Git, siga as [instruções de compilação](README.md#pelo-git) antes de abrir os atalhos.

## Materiais

- [Relatório](Documentacao/Relatorio-Pato-Interativo.pdf) com mini mundo em uma lauda, RF001 a RF012, diretrizes, análise da proposta e evidências.
- [PowerPoint](Apresentacao/Pato-Interativo.pptx), [roteiro de demonstração](Apresentacao/Roteiro.md) e [guia de apresentação da equipe](Apresentacao/Guia-da-Equipe.md).
- [Projeto Java](Projeto/README.md), com código, executável, firmware de referência e instruções de compilação.
- [Protótipo editável para Figma](Figma/Pato-Interativo.fig), [prévia offline](Figma/Previa-offline.html) e [instruções de importação](Figma/LEIA-ME.md).
- [Validação](Evidencias/Validacao.md), com capturas dos movimentos, do editor e da conexão física.

O projeto segue a [proposta da equipe](https://docs.google.com/document/d/1spbNcbDZ890NcpXffFE1swgNrDXPGkUfSnk3yTUm3rI) quanto ao objeto, aos eixos e às duas rotinas. A implementação em Java e a numeração das etapas seguem o enunciado do professor.
