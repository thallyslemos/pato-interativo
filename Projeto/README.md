# Projeto Java

Os atalhos **Etapa 2** e **Etapa 3** seguem a numeração da entrega. A [tabela no README principal](../README.md#correspondência-com-o-roteiro-de-requisitos) relaciona cada atalho às etapas 1, 2 e 3 do PDF de requisitos.

## Conexão do sensor

O Nano está com o firmware fornecido. O sketch de referência está em `Firmware-fornecido/mpu6050/mpu6050.ino`. Conecte a placa por um cabo USB de dados.

Na montagem de referência para o Nano clássico, GND é comum e o barramento I²C usa SDA/A4 e SCL/A5. Confira a tensão indicada no GY-521 disponível antes de alterar uma ligação existente. O sketch procura o MPU6050 nos endereços 0x68 e 0x69.

| Entrada | Comportamento |
| --- | --- |
| `ANG(X,Y,Z)` | X negativo move a cabeça à esquerda, X positivo à direita. Na etapa 3, Y positivo sobe a asa e Y negativo desce. O diagnóstico preserva a leitura de Z. |
| `ACE / VEL / TMP` | Aceleração, velocidade angular e temperatura estão disponíveis no diagnóstico. |
| USB serial | 115200 baud, 8 bits, nenhuma paridade, 1 stop bit, sem controle de fluxo. |

Exemplo de linha recebida pela COM9:

```text
ANG(12.28, 34.02, -0.00)
```

Ao tentar abrir a COM, o pato retorna ao centro e aguarda uma nova referência, inclusive se a conexão falhar. Mantenha o módulo parado durante a inicialização. Use **Definir posição neutra** quando o botão ficar disponível. O ângulo de cada articulação é relativo à referência. Diferenças de até ±3° mantêm a articulação no centro. A cabeça tem limite de ±42° e a asa de ±55°.

## Controle e rotinas

- **Mouse ou teclado**. Arraste diretamente a cabeça na horizontal ou a asa na vertical. Para usar as setas, focalize a área com Tab ou clique no pato.
- **Centralizar**. Volta a 0° e interrompe simulação ou reprodução. Em uma edição, permite capturar a pose central. Para retomar o sensor, defina a referência.
- **Olhar para os lados**. Centro, esquerda, centro, direita e centro.
- **Bater a asa**. Centro, cima, centro, cima e centro. Disponível na etapa 3.
- **Editar olhar** ou **Editar batida**. Arraste a articulação e use **Capturar posição**. Salve de duas a doze poses. Cada etapa mantém suas rotinas no perfil do usuário. **Cancelar** e Esc preservam a versão anterior.
- **Reprodução**. Cada posição leva 750 ms para ser alcançada. **Parar** ou Esc interrompe na pose atual.

## Diagnóstico

Execute `Diagnostico-Serial.bat` para abrir o monitor de telemetria. Feche o aplicativo principal ou desconecte antes de abrir a mesma COM no diagnóstico e no Arduino IDE.

| Sintoma | Ação |
| --- | --- |
| Porta ausente | Confira o cabo, veja a porta do adaptador no Gerenciador de Dispositivos e clique em Atualizar portas. |
| Porta ocupada | Feche Monitor Serial, Plotter, diagnóstico ou a outra etapa Java. |
| USB aguardando dados | Aguarde a calibração e a tentativa automática de recuperação. Se persistir, confira a porta e o firmware. O Arduino IDE pode inspecionar a saída a 115200 baud. |
| Sinal interrompido | O pato retorna ao centro quando estava sendo controlado pelo sensor. Confira cabo e alimentação, aguarde novas leituras e defina o neutro. |

## Compilar no Windows

O código é Maven e compila para Java 17. Abra a pasta com o `pom.xml` pelo NetBeans ou use um JDK 17+ e Maven 3.9+.

```powershell
mvn clean verify
java -cp target/pato-interativo-1.0.0.jar br.com.mpu6050.DuckApp --fase2
java -cp target/pato-interativo-1.0.0.jar br.com.mpu6050.DuckApp
```

`Compilar.ps1` executa a compilação e os testes e copia o JAR para `dist/pato-interativo.jar`. O script também procura o JDK e o Maven no caminho `%LOCALAPPDATA%\IHM-MPU6050\tools` usado no ambiente original. A primeira compilação precisa baixar dependências. No ZIP, os atalhos BAT usam o runtime incluso. Pelo Git, compile primeiro e mantenha um Java 17 ou superior acessível por `JAVA_HOME` ou pelo `PATH`. O argumento `--porta COM9` pode abrir a porta automaticamente pelo atalho.

O Maven usa jSerialComm 2.11.4 e JUnit 5.11.4. Os avisos e licenças do runtime estão em `runtime/legal` e os de jSerialComm em `dist`.

[API oficial de jSerialComm](https://fazecast.github.io/jSerialComm/javadoc/com/fazecast/jSerialComm/SerialPort.html)
[Pinagem oficial do Arduino Nano](https://docs.arduino.cc/resources/pinouts/A000005-full-pinout.pdf)
[Eclipse Temurin 21.0.13.1+2](https://github.com/adoptium/temurin21-binaries/releases/tag/jdk-21.0.13.1%2B2)
