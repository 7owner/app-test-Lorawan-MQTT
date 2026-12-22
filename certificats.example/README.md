# Certificats MQTT (non versionnes)

Les certificats et la cle privee ne sont plus dans le depot.

- Application Android : placer `ca_cert.pem`, `client_cert.pem` et `client_key.pem`
  dans `app/src/main/res/raw/`. Sans ces trois fichiers, la compilation echoue
  (`R.raw.ca_cert`, `R.raw.client_cert`, `R.raw.client_key`).
- Sketch `esp32_test_mqtt.ino` : coller le contenu dans `CA_CERT`, `CLIENT_CERT`
  et `CLIENT_KEY`, et renseigner `MQTT_PASSWORD`, sans versionner ces valeurs.
