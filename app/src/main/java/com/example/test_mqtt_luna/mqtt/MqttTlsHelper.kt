package com.example.test_mqtt_luna.mqtt

import android.content.Context
import com.example.test_mqtt_luna.R
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo
import org.bouncycastle.cert.X509CertificateHolder
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.bouncycastle.openssl.PEMKeyPair
import org.bouncycastle.openssl.PEMParser
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter
import java.io.InputStreamReader
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Security
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManagerFactory

object MqttTlsHelper {
    private const val KEY_ALIAS = "mqtt-client"

    fun createSocketFactory(context: Context): SSLSocketFactory {
        ensureProvider()

        val caCertificate = readCertificate(context, R.raw.ca_cert)
        val clientCertificate = readCertificate(context, R.raw.client_cert)
        val clientKey = readPrivateKey(context, R.raw.client_key)

        val trustStore = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null)
            setCertificateEntry("ca", caCertificate)
        }
        val trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        trustManagerFactory.init(trustStore)

        val keyStore = KeyStore.getInstance("PKCS12").apply {
            load(null)
            setKeyEntry(KEY_ALIAS, clientKey, null, arrayOf(clientCertificate))
        }
        val keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        keyManagerFactory.init(keyStore, null)

        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(keyManagerFactory.keyManagers, trustManagerFactory.trustManagers, null)
        return sslContext.socketFactory
    }

    private fun readCertificate(context: Context, resId: Int): X509Certificate {
        context.resources.openRawResource(resId).use { inputStream ->
            val parser = PEMParser(InputStreamReader(inputStream))
            val holder = parser.readObject() as X509CertificateHolder
            parser.close()
            return JcaX509CertificateConverter().setProvider("BC").getCertificate(holder)
        }
    }

    private fun readPrivateKey(context: Context, resId: Int): PrivateKey {
        context.resources.openRawResource(resId).use { inputStream ->
            val parser = PEMParser(InputStreamReader(inputStream))
            val converter = JcaPEMKeyConverter().setProvider("BC")
            val objectParsed = parser.readObject()
            parser.close()
            return when (objectParsed) {
                is PEMKeyPair -> converter.getKeyPair(objectParsed).private
                is PrivateKeyInfo -> converter.getPrivateKey(objectParsed)
                else -> throw IllegalArgumentException("Format de clé privée non supporté")
            }
        }
    }

    private fun ensureProvider() {
        if (Security.getProvider("BC") == null) {
            Security.addProvider(BouncyCastleProvider())
        }
    }
}
