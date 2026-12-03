# Roteiro de apresentação

**Tempo sugerido** 7 minutos, mais perguntas.

**Equipe** Ana Gomes Souza, Caio Ferreira Almeida, Gabriel Viana Morais, Magno dos Santos Silva e Thallys Viana Lemos.

Consulte o [guia da equipe](Guia-da-Equipe.md) para dividir as falas, ensaiar a demonstração e preparar as respostas às perguntas.

## Antes da apresentação

- Extraia todo o pacote. Abra os slides no PowerPoint e deixe disponíveis os atalhos Windows das duas etapas.
- Conecte o Nano e anote a COM. Feche Monitor Serial, Plotter e diagnóstico. Coloque o módulo em uma referência estável.
- Importe o [arquivo .fig](../Figma/Pato-Interativo.fig), abra o protótipo no Figma e deixe disponível o fluxo da etapa 2.
- Para ensaiar os mesmos fluxos sem internet, abra a [prévia offline](../Figma/Previa-offline.html).
- Ensaie fisicamente o giro para os dois lados e o movimento da asa para cima e para baixo. O gesto corresponde à inclinação do módulo na mão, e seu sentido depende da montagem.

## Ordem da fala

1. **0:00 a 0:45 · Mini mundo.** Apresente a equipe. Mostre o pato fixo no lago e a ideia de controlar diretamente a cabeça e a asa.
2. **0:45 a 1:25 · Integração.** Mostre o módulo e o Nano. Apresente I²C, USB, COM e Java. Explique o registro ANG e por que a interface usa uma referência neutra.
3. **1:25 a 2:20 · Etapa 2.** Abra o atalho da etapa 2, conecte a COM e defina o neutro. Gire a cabeça para os dois lados e mostre que a asa permanece bloqueada. Execute **Olhar para os lados** e feche a janela.
4. **2:20 a 3:35 · Etapa 3.** Abra a etapa 3. Conecte, defina o neutro e demonstre a articulação da asa em ambos os sentidos. Use **Centralizar** e mostre a resposta da interface.
5. **3:35 a 5:40 · Rotinas.** Execute as duas rotinas iniciais. Em **Editar batida**, arraste a asa para cima, capture, centralize, capture e salve. Reproduza a sequência e mostre a interrupção com Esc.
6. **5:40 a 6:25 · Design.** Demonstre a posição fixa do pato e de **Centralizar**, o estado da USB, os indicadores direcionais e os ícones de reprodução, captura e parada. Mostre os fluxos no Figma.
7. **6:25 a 7:00 · Verificação.** Apresente a captura da COM9, os 12 testes automatizados e a separação entre uma articulação na etapa 2 e duas na etapa 3.

## Se a USB ficar indisponível

Feche as outras aplicações que usarem a COM e tente reconectar. O modo manual permite demonstrar os quatro movimentos e gravar as rotinas. Com a USB desconectada, **Iniciar simulação** mostra um movimento sintético identificado na tela. A captura **Hardware-COM9.png** registra a sessão com o sensor físico.
