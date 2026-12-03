package com.example.myappl.iot

/**
 * Módulos 3.1.3.8 y 3.1.3.9:
 * Simulación del código de firmware (Arduino / ESP32 C++) que envía y recibe instrucciones mediante comunicación serial.
 */
object MicrocontrollerFirmwareSimulator {

    fun getArduinoFirmwareCode(): String {
        return """
            /*
              ===================================================
              Firmware Microcontrolador ESP32 - SensoCesto IoT
              Indicadores 3.1.3.8 (Envío Serial) y 3.1.3.9 (Recepción Serial)
              ===================================================
            */
            #include <Arduino.h>

            const int TRIGGER_PIN = 5;
            const int ECHO_PIN = 18;
            const int BUZZER_PIN = 23;
            int contadorAperturas = 15;

            void setup() {
              Serial.begin(115200);
              pinMode(TRIGGER_PIN, OUTPUT);
              pinMode(ECHO_PIN, INPUT);
              pinMode(BUZZER_PIN, OUTPUT);
              Serial.println("STATUS:ESP32_READY");
            }

            void loop() {
              // 3.1.3.8: Envío de instrucciones / telemetría por puerto serial
              long duracion, distancia;
              digitalWrite(TRIGGER_PIN, LOW);
              delayMicroseconds(2);
              digitalWrite(TRIGGER_PIN, HIGH);
              delayMicroseconds(10);
              digitalWrite(TRIGGER_PIN, LOW);
              duracion = pulseIn(ECHO_PIN, HIGH);
              distancia = duracion * 0.034 / 2;

              Serial.print("CMD:STATUS|distancia:");
              Serial.print(distancia);
              Serial.print("|aperturas:");
              Serial.println(contadorAperturas);

              // 3.1.3.9: Recepción de instrucciones por comunicación serial
              if (Serial.available() > 0) {
                String inputCommand = Serial.readStringUntil('\n');
                inputCommand.trim();
                
                if (inputCommand == "CMD:OPEN") {
                  contadorAperturas++;
                  Serial.println("ACK:LID_OPENED");
                } else if (inputCommand == "CMD:LOCK") {
                  Serial.println("ACK:CONTAINER_LOCKED");
                } else if (inputCommand == "CMD:BUZZER_ON") {
                  digitalWrite(BUZZER_PIN, HIGH);
                  Serial.println("ACK:BUZZER_ACTIVE");
                }
              }
              delay(1000);
            }
        """.trimIndent()
    }
}
