// TelemetryDock example for ESP32 / Arduino.
// Sends fake readings in the TelemetryDock Line Protocol v1 (docs/PROTOCOL.md).
// Replace readAltitude() etc. with your real sensors.

unsigned long seq = 0;

float readAltitude() { return 100.0 + random(-50, 50) / 10.0; }
float readAccelZ()   { return 9.81 + random(-10, 10) / 100.0; }
float readTemp()     { return 23.0 + random(-5, 5) / 10.0; }

void sendPacket(const String& body) {
  uint8_t cs = 0;
  for (size_t i = 0; i < body.length(); i++) cs ^= body[i];
  char hex[3];
  snprintf(hex, sizeof(hex), "%02X", cs);
  Serial.println(body + "*" + hex);
}

void setup() {
  Serial.begin(115200);  // must match telemetrydock.serial.baud-rate
  Serial.println("Booting...");  // ignored by TelemetryDock (no TD prefix)
}

void loop() {
  String body = "TD," + String(seq++) +
                ",alt=" + String(readAltitude(), 1) +
                ",az="  + String(readAccelZ(), 3) +
                ",temp=" + String(readTemp(), 1);
  sendPacket(body);
  delay(1000);
}
