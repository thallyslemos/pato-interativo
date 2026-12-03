
#include <Wire.h>
#include <math.h>

uint8_t enderecoMPU = 0x68;

const float GRAVIDADE = 9.80665;
const float ESCALA_ACC = 16384.0;
const float ESCALA_GIRO = 131.0;
const float ALPHA = 0.98;

float anguloX = 0.0;
float anguloY = 0.0;
float anguloZ = 0.0;

float offsetGX = 0.0;
float offsetGY = 0.0;
float offsetGZ = 0.0;

unsigned long tempoAnterior = 0;
unsigned long ultimaImpressao = 0;

bool detectarMPU(uint8_t endereco) {
  Wire.beginTransmission(endereco);
  return Wire.endTransmission() == 0;
}

bool escreverRegistrador(uint8_t reg, uint8_t valor) {
  Wire.beginTransmission(enderecoMPU);
  Wire.write(reg);
  Wire.write(valor);
  return Wire.endTransmission() == 0;
}

bool lerMPU(
  int16_t &ax, int16_t &ay, int16_t &az,
  int16_t &temp,
  int16_t &gx, int16_t &gy, int16_t &gz
) {
  Wire.beginTransmission(enderecoMPU);
  Wire.write(0x3B);

  if (Wire.endTransmission(false) != 0)
    return false;

  if (Wire.requestFrom(enderecoMPU, (uint8_t)14) != 14)
    return false;

  ax = (int16_t)((Wire.read() << 8) | Wire.read());
  ay = (int16_t)((Wire.read() << 8) | Wire.read());
  az = (int16_t)((Wire.read() << 8) | Wire.read());

  temp = (int16_t)((Wire.read() << 8) | Wire.read());

  gx = (int16_t)((Wire.read() << 8) | Wire.read());
  gy = (int16_t)((Wire.read() << 8) | Wire.read());
  gz = (int16_t)((Wire.read() << 8) | Wire.read());

  return true;
}

void calibrarGiroscopio() {
  Serial.println("Calibrando giroscopio...");
  Serial.println("Mantenha o sensor parado!");

  const int amostras = 500;
  long somaX = 0, somaY = 0, somaZ = 0;
  int validas = 0;

  for (int i = 0; i < amostras; i++) {
    int16_t ax, ay, az, temp, gx, gy, gz;

    if (lerMPU(ax, ay, az, temp, gx, gy, gz)) {
      somaX += gx;
      somaY += gy;
      somaZ += gz;
      validas++;
    }

    delay(3);
  }

  if (validas > 0) {
    offsetGX = (somaX / (float)validas) / ESCALA_GIRO;
    offsetGY = (somaY / (float)validas) / ESCALA_GIRO;
    offsetGZ = (somaZ / (float)validas) / ESCALA_GIRO;
  }

  Serial.println("Calibracao concluida!");
}

void setup() {
  Serial.begin(115200);
  Wire.begin();

  delay(1000);

  Serial.println("=== MPU6050 ===");

  if (detectarMPU(0x68)) {
    enderecoMPU = 0x68;
  } else if (detectarMPU(0x69)) {
    enderecoMPU = 0x69;
  } else {
    Serial.println("MPU6050 nao encontrado!");
    while (true) delay(1000);
  }

  if (!escreverRegistrador(0x6B, 0x00) ||
      !escreverRegistrador(0x1C, 0x00) ||
      !escreverRegistrador(0x1B, 0x00)) {
    Serial.println("Erro na configuracao!");
    while (true) delay(1000);
  }

  calibrarGiroscopio();

  // Inicializa os angulos pela gravidade
  int16_t ax, ay, az, temp, gx, gy, gz;

  if (lerMPU(ax, ay, az, temp, gx, gy, gz)) {
    anguloX = atan2((float)ay,
                    sqrt((float)ax * ax +
                         (float)az * az)) * 180.0 / PI;

    anguloY = atan2(-(float)ax,
                    sqrt((float)ay * ay +
                         (float)az * az)) * 180.0 / PI;
  }

  tempoAnterior = micros();

  Serial.println("Sensor pronto!");
}

void loop() {
  int16_t ax, ay, az, tempRaw, gx, gy, gz;

  if (!lerMPU(ax, ay, az, tempRaw, gx, gy, gz)) {
    Serial.println("Erro de leitura!");
    return;
  }

  unsigned long agora = micros();
  float dt = (agora - tempoAnterior) / 1000000.0;
  tempoAnterior = agora;

  // Aceleracao em m/s2
  float accX = (ax / ESCALA_ACC) * GRAVIDADE;
  float accY = (ay / ESCALA_ACC) * GRAVIDADE;
  float accZ = (az / ESCALA_ACC) * GRAVIDADE;

  // Velocidade angular em graus/s
  float giroX = gx / ESCALA_GIRO - offsetGX;
  float giroY = gy / ESCALA_GIRO - offsetGY;
  float giroZ = gz / ESCALA_GIRO - offsetGZ;

  // Angulos estimados pelo acelerometro
  float accAnguloX = atan2(
    accY, sqrt(accX * accX + accZ * accZ)
  ) * 180.0 / PI;

  float accAnguloY = atan2(
    -accX, sqrt(accY * accY + accZ * accZ)
  ) * 180.0 / PI;

  // Filtro complementar
  anguloX = ALPHA * (anguloX + giroX * dt)
          + (1.0 - ALPHA) * accAnguloX;

  anguloY = ALPHA * (anguloY + giroY * dt)
          + (1.0 - ALPHA) * accAnguloY;

  // Rotacao Z relativa (sujeita a deriva)
  anguloZ += giroZ * dt;

  float temperatura = tempRaw / 340.0 + 36.53;

  // Exibe a cada 200 ms, sem interromper
  // a integracao do giroscopio
  if (millis() - ultimaImpressao >= 200) {
    ultimaImpressao = millis();
    Serial.println("--------------------------");
    Serial.print("ACE(");
    Serial.print(accX, 4);
    Serial.print(", ");
    Serial.print(accY, 4);
    Serial.print(", ");
    Serial.print(accZ, 4);
    Serial.println(")");

    Serial.print("ANG(");
    Serial.print(anguloX, 2);
    Serial.print(", ");
    Serial.print(anguloY, 2);
    Serial.print(", ");
    Serial.print(anguloZ, 2);
    Serial.println(")");

    Serial.print("VEL(");
    Serial.print(giroX, 2);
    Serial.print(", ");
    Serial.print(giroY, 2);
    Serial.print(", ");
    Serial.print(giroZ, 2);
    Serial.println(")");

    Serial.print("TMP(");
    Serial.print(temperatura, 2);
    Serial.println("ºC)");
    
  }
}
