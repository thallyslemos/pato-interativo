# Protótipo do Pato Interativo no Figma

O [arquivo de design](Pato-Interativo.fig) contém 58 telas editáveis organizadas em dois fluxos. A [prévia offline](Previa-offline.html) permite ensaiar os mesmos estados no navegador.

## Importar e apresentar

1. Entre no Figma pelo navegador ou pelo aplicativo. Na página de arquivos, escolha **Importar** e selecione `Pato-Interativo.fig`.
2. Abra o arquivo importado, clique em **Apresentar** e escolha **Etapa 2** ou **Etapa 3**.
3. Experimente arrastar a cabeça e, na etapa 3, a asa. Use **Editar olhar** ou **Editar batida** para capturar e reproduzir as poses de exemplo. No modo sensor, um clique no lago encena a perda de sinal.
4. Use o link do arquivo Design para a entrega acadêmica, conforme as orientações do professor.

A exportação local foi reaberta e renderizada em um leitor de arquivos `.fig`. A validação no Figma oficial requer uma sessão autenticada. Os gestos do protótipo avançam entre estados representativos. O aplicativo Java demonstra a manipulação contínua, a edição de até doze poses e a comunicação física pela USB.

[Guia oficial de importação](https://help.figma.com/hc/en-us/articles/360041003114-Import-files-to-the-file-browser)

## Regenerar o arquivo no Figma Desktop

Abra um arquivo novo do tipo **Design**. Em **Plugins > Desenvolvimento**, importe o `manifest.json` e execute **Pato Interativo | IFBA**. Mantenha `manifest.json` e `codigo.js` na mesma pasta.

[Importação do gerador no Figma Desktop](https://help.figma.com/hc/en-us/articles/360042786733-Create-a-classic-plugin-for-development)
