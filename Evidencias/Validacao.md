# Verificação no Windows

Testes realizados em 22/11/2026 com Arduino Nano, adaptador USB CH340, MPU6050 e COM9.

| Verificação | Resultado observado |
| --- | --- |
| Compilação Maven com JDK 21 e alvo Java 17 | `clean verify` concluiu com sucesso. 12 testes executados, zero falhas, zero erros e zero ignorados. |
| Etapa 2 | Arraste da cabeça à esquerda e à direita. Asa em 0° e batida desabilitada. A rotina de olhar movimentou a cabeça. |
| Etapa 3 | Arraste da cabeça nos dois sentidos e da asa para cima e para baixo. A interface mostrava direção e ângulo. |
| Rotinas | O teste de modelo confirmou as duas sequências iniciais da proposta, a interpolação, a parada e os limites. O teste da interface confirmou que duas poses habilitam Salvar, que Desfazer volta a desabilitar, e que a rotina salva foi reproduzida. |
| Centralização | Cabeça e asa voltaram a 0°. A ação durante uma edição manteve o rascunho disponível. |
| Hardware | As duas etapas abriram COM9, receberam ANG real, habilitaram e definiram a posição neutra e liberaram a porta após desconectar. |
| Atalhos do ZIP | Os dois atalhos foram abertos a partir da cópia extraída. Ambos receberam dados reais na COM9 e entraram no modo sensor. |
| Protótipo | O arquivo `.fig` foi reaberto em leitor local. Foram verificadas 58 telas em dois fluxos e 378 interações, e foram renderizadas telas das duas etapas. A prévia offline foi testada no Edge, incluindo arraste, captura, execução e conexão ilustrativa. A importação no Figma oficial depende de sessão autenticada. |

Depois de definir o neutro com o módulo apoiado, o ensaio com inclinações físicas pela COM9 confirmou os quatro movimentos na etapa 3. A interface mostrou cabeça à direita (+26,6°) e à esquerda (−5,8°), e asa para baixo (−35,1°) e para cima (+22,6°).

## Capturas

- [Etapa 2](Etapa-2.png), cabeça à direita e asa bloqueada.
- [Etapa 3](Etapa-3.png), cabeça à direita e asa levantada.
- [Editor de rotina](Editor-rotina.png), duas posições no editor da batida.
- [COM9](Hardware-COM9.png), recepção do Nano físico e referência neutra definida.
- [Protótipo da etapa 2](Figma-Etapa-2.png) e [protótipo da etapa 3](Figma-Etapa-3.png), renderizações do arquivo `.fig` em leitor local.
