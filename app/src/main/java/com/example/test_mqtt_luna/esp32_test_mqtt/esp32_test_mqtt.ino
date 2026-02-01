#include <WiFi.h>
#include <WiFiClientSecure.h>
#include <PubSubClient.h>
#include <DHT.h>
#include <ArduinoJson.h>

/* ================= CONFIG ================= */
#define WIFI_SSID       "RAK7268V2"
#define WIFI_PASSWORD   ""

#define MQTT_BROKER     "192.168.230.235"   // IP de la Luna
#define MQTT_PORT       8883

#define MQTT_USER       "Digital"
#define MQTT_PASSWORD   "Fauche06!"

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
WiFiClientSecure espClient;
PubSubClient client(espClient);
String clientId;
unsigned long lastPublish = 0;

static const char CA_CERT[] PROGMEM = R"EOF(
-----BEGIN CERTIFICATE-----
MIIDgTCCAmmgAwIBAgIUKPdJQK5lf2Ud7+6dODihk8/LXtkwDQYJKoZIhvcNAQEL
BQAwTzELMAkGA1UEBhMCRlIxDjAMBgNVBAgMBVBhcmlzMQ4wDAYDVQQHDAVQYXJp
czEPMA0GA1UECgwGamVlZG9tMQ8wDQYDVQQDDAZqZWVkb20wIBcNMjYwMTA5MTE1
NjMzWhgPMjA1MzA1MjYxMTU2MzNaME8xCzAJBgNVBAYTAkZSMQ4wDAYDVQQIDAVQ
YXJpczEOMAwGA1UEBwwFUGFyaXMxDzANBgNVBAoMBmplZWRvbTEPMA0GA1UEAwwG
amVlZG9tMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAuOQkIlNbMZiB
psMp08dNC3yMDUg75mgi4N4b3eBHQbaolqP/k1JlUE+zch5baI1V+aHDQb1AhP43
l6mQCxPSXlrnZGmRoC3cnDODZ49aDi2lzG3sOr2KrxntKUX+vDFxFPILXEHPQYTS
sETVtKtml1jdgj/HTsisFhhJfwzLuPwNWowfc/N3+Rm6yKnQe6LL788iE2/Cmi0Z
r1uXGhc3WAbeBVvHJRHVErROwKwwcvWL/M5gQYl59eJn+19wredm9BykIdmW6mQc
JccMxT3kYwVPFGfqZtojm9tU4Oh8lcIQHyQrtfHmrWKGimFx4II+Zv17mzgtNDnQ
1gYbDidt1QIDAQABo1MwUTAdBgNVHQ4EFgQUh8KUwLsGiuHz650hYQx7RA8DroEw
HwYDVR0jBBgwFoAUh8KUwLsGiuHz650hYQx7RA8DroEwDwYDVR0TAQH/BAUwAwEB
/zANBgkqhkiG9w0BAQsFAAOCAQEABMWWGtnOlaF9iG3qLqOYJ5vaqicx1LMic56O
YpNKDeVMOGfdh32OET8x46fe8SSL5UnxOT7TDltXNFxy9eaBvymgohm6guK6QG9S
6ck6gYNWqcEsgfddsrv/svD6yUyh8iLF4OKV+4AcFlw7FsAj2Mh6/ycuOCihJ54C
h4/0XaRWPYebf8lvLVo7LQ1hTpSYKxQXte9+pqTalj4F5ly+kjnIjA5qav/90PL8
0sYWn8HEt+TmEkqwqfN1XVFd/Jx8eg2ue/fq752DiEc986jlYUgbKebw0YoWvjLD
njEcGOLpRKh1UDCm7tgZeyW95EqXsYokV1KnG4CkRwa5ZNIJ3w==
-----END CERTIFICATE-----
)EOF";

static const char CLIENT_CERT[] PROGMEM = R"EOF(
-----BEGIN CERTIFICATE-----
MIIDMzCCAhsCFBwZZZR6OM5qHUzaaAU8UYfDMYtlMA0GCSqGSIb3DQEBCwUAME8x
CzAJBgNVBAYTAkZSMQ4wDAYDVQQIDAVQYXJpczEOMAwGA1UEBwwFUGFyaXMxDzAN
BgNVBAoMBmplZWRvbTEPMA0GA1UEAwwGamVlZG9tMCAXDTI2MDEyNzA4NDQwMFoY
DzIwNTMwNjEzMDg0NDAwWjBbMQswCQYDVQQGEwJGUjEOMAwGA1UECAwFUGFyaXMx
DjAMBgNVBAcMBVBhcmlzMQ8wDQYDVQQKDAZqZWVkb20xGzAZBgNVBAMMEmplZWRv
bS1jbGllbnQtMjI5MjCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAMj4
Kfzf8Bj2XOEn3Z/jghxJm+zBHpHBvrC51NeooVxz07vncvIzqex708UJq+Iiioar
wI6NV0TS1j8/U9Oyqn1LAwd6XgCQ8VnHMIXvoGvZ257xHrJBGRB/uwVQoqmzcKkL
RaJH4BlzcP7L9Hxj6RgsOea+OME3zqnasct3hn2+2KtBtUrDkwjyw3BuTQF7kaHv
ZT+USHoHM3qiW4YQ+D/k4q7u3oQvzNsl7eJ/F+GNJFhT8XEP4vRmviwtJzKmM3jE
1wzwRoBLLiunaWCzL66bV6Oec/zs3Csfr/l0IT3FWmwpLbHafDqjYdFJKkMmctnI
pHZC5rW9kojSPrz7xVUCAwEAATANBgkqhkiG9w0BAQsFAAOCAQEAM8uf+s6e6XIo
WLcb0azI7TYn97vR2a4lymsT5zxSDK+XhgYeFleP9dn+4lSXkc2ZxeGy9KCnf4oZ
lCdvsWdzzdXVqL4+oTuJzSv5y+PcGrFWngirtCq6DlmcFGUsPLjy6+qvDOI4PhPX
Pt4eNaCndWpZupMkp7HcPBfStzuny5p4ZRK5gbN9HBLj087WCice7YVWk/6wSj3u
6+TiroPv6VIy9Ednwr3k766MFHi2LgD10/TFowxhv4ajg3aZdkGqCWudjAOJddsq
iPi9sXAdzuHrm2xgdYdg627Spg0LpcGuJuqjeeXxaMVl7FEBNcMk4sDcqx9VjW6s
oMCKZNXkOA==
-----END CERTIFICATE-----
)EOF";

static const char CLIENT_KEY[] PROGMEM = R"EOF(
-----BEGIN RSA PRIVATE KEY-----
MIIEpgIBAAKCAQEAyPgp/N/wGPZc4Sfdn+OCHEmb7MEekcG+sLnU16ihXHPTu+dy
8jOp7HvTxQmr4iKKhqvAjo1XRNLWPz9T07KqfUsDB3peAJDxWccwhe+ga9nbnvEe
skEZEH+7BVCiqbNwqQtFokfgGXNw/sv0fGPpGCw55r44wTfOqdqxy3eGfb7Yq0G1
SsOTCPLDcG5NAXuRoe9lP5RIegczeqJbhhD4P+Tiru7ehC/M2yXt4n8X4Y0kWFPx
cQ/i9Ga+LC0nMqYzeMTXDPBGgEsuK6dpYLMvrptXo55z/OzcKx+v+XQhPcVabCkt
sdp8OqNh0UkqQyZy2cikdkLmtb2SiNI+vPvFVQIDAQABAoIBAQDHTeVGFUflWZ3u
5TxTbqsAJrft6e/JGV1lokXEwkWUjIH1HanPLRFdp8fy5o6Bq0O6HubN+LoNVRKI
kuMtVUjjDNsqNV64LQZNxM8IZQaxLtMxI2sP2KNky2fL85X9uikGXFlogONsGiJ7
bgU+v07RXDrn7MoYRKI9rNcaM6U7WaAmsgc4BkhgejCS6nX/w5c1sn0VoeLIfl8Z
CfxAF8UADJit4Y8qq5BEaMzqqjuKDuNUIQnLJUOShfJapmmVf8wsty1fOPmQNS3C
xdNCjtarVzCvwxwJx9ZDnEasGXFDCRfHW3xnNX4DsjF0kIuJBTOx8MtH3OIBia6M
nNm8aNKBAoGBAPQjm4vkxnv15mnT4kH0tbqvzuf3aP9q+VmatSt6e2SGPJSjqsJh
WxzcDIFklpDir9fUugzLONxRlef63FNGHPr02+yvQISIESfL5CLgKg9fSxfGFhof
SNs8vxzlocjeYFrP1wwMNtXndmxLH6HWvallvl/Xt2bKUN3w43dGnZPFAoGBANK7
phNNJwFqbsr7d/mltAhFRNFqLE7O2MHfs6DkbKX6e/VtKyY9/3mmD9jj8WeWEwLY
nYRl4IwTi/2ODmkSZgBGUy1A5ncCVrEZRG/t3H2UmxhM0CgXXllqRFUABEzGXKUc
Q79vAhcMpW1tQs/YDfRt4r+6iJflxQuJt0ecbDRRAoGBALePSjVdlmq/kTWCjPyg
PD8YTo4UdIqOaNqZOpxtI/eKAmSTxiEOSA4j2Pc0pQxclG/HzvctmRv176sS77Ng
5Qs/LVgA0JaVI6jzYR1jw9v4/yHp2tZbLVFBlEPq18CKipHc8UhqqpQbyutTdH4f
UkzaZc/0Bj4v4attoekdW/8tAoGBAJDP+rRQ1HkYlsJORIf94tW8JCp0d7ZAVpwE
CgCKeE8m7oAdYQWKnUEPaNx257FzY+UUzknpaIFZ/V1kfWqfBhEyQn5alwU5SjGx
V2JDZr21nU75miGyzVdMu2Bd/pZzyb58yeGHezwzqIqmBr+ljRFnYea3XJ5lex8O
qDBBwenBAoGBAOzLOnlR6KK5ID4D/SuvtcxQDtMmo2VOKyekdmuXmq3XbPh5p7F7
zepPDtv679r+4qgGR0D2NB6K9W1iBplxHaJYEnpwqJNmSbIDCHRPQHLs8Zcm9ZKN
AUIBkPzWXnDNQjafES7hfDeqnGzh1cGSv8tjyH7+grfxNVY2Qk3zebH5
-----END RSA PRIVATE KEY-----
)EOF";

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
      Serial.println("\n❌ WiFi timeout – retry");
      WiFi.disconnect(true);
      delay(500);
      WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
      start = millis();
    }
  }
  Serial.println("\n✅ WiFi connecté");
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
  espClient.setCACert(CA_CERT);
  espClient.setCertificate(CLIENT_CERT);
  espClient.setPrivateKey(CLIENT_KEY);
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
