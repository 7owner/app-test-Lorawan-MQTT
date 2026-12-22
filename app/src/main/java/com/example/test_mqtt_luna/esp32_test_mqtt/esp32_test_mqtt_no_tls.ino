#include <WiFi.h>
#include <PubSubClient.h>
#include <DHT.h>
#include <ArduinoJson.h>

/* ================= CONFIG ================= */
#define WIFI_SSID       "TON_WIFI"
#define WIFI_PASSWORD   "TON_MDP"

#define MQTT_BROKER     "192.168.230.235"   // IP de la Luna
#define MQTT_PORT       1883

#define MQTT_USER       "Digital"
#define MQTT_PASSWORD   "VOTRE_MOT_DE_PASSE"

#define TOPIC_SENSORS   "maison/luna/salon/sensors"
#define TOPIC_STATUS    "maison/luna/salon/status"

#define CLIENT_ID       "ESP32_SALON"

/* ================ DHT11 ================== */
#define DHTPIN 4
#define DHTTYPE DHT11
DHT dht(DHTPIN, DHTTYPE);

/* ================ PMS7003 ================ */
HardwareSerial pmsSerial(2); // RX2=16, TX2=17
uint8_t pmsBuffer[32];

/* ================ MQTT =================== */
WiFiClient espClient;
PubSubClient client(espClient);
String clientId;
unsigned long lastPublish = 0;

/* ======================================== */
void setup_wifi() {
  if (WiFi.status() == WL_CONNECTED) return;

  Serial.print("Connexion WiFi : ");
  Serial.println(WIFI_SSID);

  WiFi.mode(WIFI_STA);
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  unsigned long start = millis();
  while (WiFi.status() != WL_CONNECTED) {
    delay(300);
    Serial.print(".");
    if (millis() - start > 15000) {
      Serial.println("\n\xE2\x9D\x8C WiFi timeout  retry");
      WiFi.disconnect(true);
      delay(500);
      WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
      start = millis();
    }
  }
  Serial.println("\n\xE2\x9C\x85 WiFi connecte");
  Serial.print("IP ESP32 : ");
  Serial.println(WiFi.localIP());
}

void reconnect_mqtt() {
  while (!client.connected()) {
    Serial.print("Connexion MQTT...");
    if (client.connect(clientId.c_str(), MQTT_USER, MQTT_PASSWORD)) {
      Serial.println("OK");
      client.publish(TOPIC_STATUS, "ESP32 connecté", true);
    } else {
      Serial.print("ECHEC, state=");
      Serial.println(client.state());
      delay(2000);
    }
  }
}

/* ===== Lecture PMS7003 ===== */
bool readPMS7003(int &pm1, int &pm25, int &pm10) {
  while (pmsSerial.available() >= 32) {
    pmsSerial.readBytes(pmsBuffer, 32);
    if (pmsBuffer[0] == 0x42 && pmsBuffer[1] == 0x4D) {
      pm1  = (pmsBuffer[10] << 8) | pmsBuffer[11];
      pm25 = (pmsBuffer[12] << 8) | pmsBuffer[13];
      pm10 = (pmsBuffer[14] << 8) | pmsBuffer[15];
      return true;
    }
  }
  while (pmsSerial.available()) pmsSerial.read();
  return false;
}

/* ======================================== */
void setup() {
  Serial.begin(115200);
  delay(200);

  dht.begin();
  pmsSerial.begin(9600, SERIAL_8N1, 16, 17);

  setup_wifi();
  clientId = "ESP32_SALON_" + String((uint32_t)ESP.getEfuseMac(), HEX);
  client.setServer(MQTT_BROKER, MQTT_PORT);
  Serial.print("MQTT broker : ");
  Serial.print(MQTT_BROKER);
  Serial.print(":");
  Serial.println(MQTT_PORT);
}

/* ======================================== */
void loop() {
  if (!client.connected()) {
    reconnect_mqtt();
  }
  client.loop();

  if (millis() - lastPublish >= 5000) {
    lastPublish = millis();
    float temperature = dht.readTemperature();
    float humidity    = dht.readHumidity();

    int pm1 = -1, pm25 = -1, pm10 = -1;
    bool pmOk = readPMS7003(pm1, pm25, pm10);

    StaticJsonDocument<256> doc;
    if (!isnan(temperature)) doc["temperature"] = temperature;
    if (!isnan(humidity))    doc["humidity"] = humidity;
    if (pmOk) {
      doc["pm1"] = pm1;
      doc["pm25"] = pm25;
      doc["pm10"] = pm10;
    }

    char buffer[256];
    serializeJson(doc, buffer);
    client.publish(TOPIC_SENSORS, buffer, true);
    Serial.print("JSON envoyé -> ");
    Serial.println(buffer);
  }
}
