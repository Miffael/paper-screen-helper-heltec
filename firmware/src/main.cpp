#include <Arduino.h>
#include <heltec-eink-modules.h>

EInkDisplay_WirelessPaperV1_1 display;

void setup() {
  Serial.begin(115200);
  delay(500);
  Serial.println("Heltec Wireless Paper V1.1 starting...");

  display.landscape();
  display.clearMemory();
  display.setCursor(10, 20);
  display.println("Heltec Wireless Paper V1.1");
  display.setCursor(10, 40);
  display.println("PlatformIO ready");
  display.update();

  Serial.println("Display updated.");
}

void loop() {
}
