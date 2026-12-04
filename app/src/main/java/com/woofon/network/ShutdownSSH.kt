package com.woofon.network

import android.util.Log
import net.schmizz.sshj.SSHClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.schmizz.sshj.transport.verification.HostKeyVerifier
import org.bouncycastle.jce.provider.BouncyCastleProvider
import java.security.PublicKey
import java.security.Security

suspend fun shutdownComputer(
    host: String,
    username: String,
    port: Int = 22,
    privateKey: String,
    password: String
) {
    withContext(Dispatchers.IO) {
        Log.d("ONE", "ACTION")
        SSHClient().use { ssh ->
            Security.removeProvider("BC")
            Security.insertProviderAt(BouncyCastleProvider(), 1)
            ssh.addHostKeyVerifier(object : HostKeyVerifier {
                override fun verify(hostname: String?, port: Int, key: PublicKey?): Boolean {
                    return true
                }

                override fun findExistingAlgorithms(hostname: String?, port: Int): List<String?> {
                    return emptyList()
                }
            })
            Log.d("TWO", "ACTION")
            ssh.connect(host, port)
            if (privateKey == "None") {
                ssh.authPassword(username, password)
                Log.d("SELECT", "PASSWORD")
            } else {
                val keyProvider = ssh.loadKeys(privateKey, null, null)
                ssh.authPublickey(username, keyProvider)
                Log.d("SELECT", "KEY")
            }
            ssh.startSession().use { session ->
                val command = session.exec("shutdown /s /t 0")
                command.join()

                check(command.exitStatus == 0) {
                    "Remote shutdown command failed with exit code ${command.exitStatus}"
                }
            }
        }
    }
}
