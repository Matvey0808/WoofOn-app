package com.woofon.network

import android.content.Context
import android.util.Log
import net.schmizz.sshj.SSHClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.schmizz.sshj.transport.verification.HostKeyVerifier
import org.bouncycastle.jce.provider.BouncyCastleProvider
import java.io.File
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
            ssh.connect(host, port)
            if (privateKey == "None") {
                ssh.authPassword(username, password)
            } else {
                val keyProvider = ssh.loadKeys(privateKey, null, null)
                Log.d("KEY", "${keyProvider.public}")
                ssh.authPublickey(username, keyProvider)
            }
            ssh.startSession().use { session ->
                val command = session.exec("sudo poweroff")
                command.join()
                check(command.exitStatus == 0) {
                    "Remote shutdown command failed with exit code ${command.exitStatus}"
                }
            }
        }
    }
}
