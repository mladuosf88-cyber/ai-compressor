package com.app.ai_compressor.security

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class PostEncryptor {
    data class Package(val nonce: ByteArray, val ciphertext: ByteArray, val authTag: ByteArray, val key: ByteArray)
    fun encrypt(plain: ByteArray): Package {
        val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        val nonce = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val full = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, nonce)) }.doFinal(plain)
        val cut = full.size - 16
        return Package(nonce, full.copyOfRange(0, cut), full.copyOfRange(cut, full.size), key.encoded)
    }
    fun decrypt(p: Package): ByteArray = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE, SecretKeySpec(p.key, "AES"), GCMParameterSpec(128, p.nonce)) }.doFinal(p.ciphertext + p.authTag)
    fun encodeHeader(p: Package): ByteArray = ByteArray(64 + p.ciphertext.size).also { out -> out[0]=0x4B; out[1]=0x46; out[2]=0x41; out[3]=1; System.arraycopy(p.nonce,0,out,4,12); System.arraycopy(p.authTag,0,out,16,16); System.arraycopy(p.key,0,out,32,32); System.arraycopy(p.ciphertext,0,out,64,p.ciphertext.size) }
    fun decodeHeader(b: ByteArray): Package { require(b.size > 64 && b[0] == 0x4B.toByte()); return Package(b.copyOfRange(4,16), b.copyOfRange(64,b.size), b.copyOfRange(16,32), b.copyOfRange(32,64)) }
}
