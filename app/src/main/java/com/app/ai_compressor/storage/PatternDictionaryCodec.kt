package com.app.ai_compressor.storage

import com.github.luben.zstd.Zstd
import java.io.ByteArrayOutputStream

class PatternDictionaryCodec {
    data class EncodeResult(val compressed: ByteArray, val originalSize: Int, val compressedSize: Int, val rleEntries: Int, val savingsPct: Float)
    fun encode(data: ByteArray): EncodeResult { val rle = rleCompress(data); val compressed = Zstd.compress(rle); val savings = if (data.isNotEmpty()) 100f*(1f-compressed.size.toFloat()/data.size) else 0f; return EncodeResult(compressed,data.size,compressed.size,0,savings) }
    fun decode(compressed: ByteArray): ByteArray { val out = ByteArray(Zstd.decompressedSize(compressed).toInt()); Zstd.decompress(out,compressed); return rleDecompress(out) }
    fun verify(original: ByteArray, compressed: ByteArray) = original.contentEquals(decode(compressed))
    private fun rleCompress(data: ByteArray): ByteArray { val out=ByteArrayOutputStream(); var i=0; while(i<data.size){ val v=data[i]; var n=1; while(i+n<data.size&&data[i+n]==v&&n<65535)n++; out.write(n and 255); out.write(n ushr 8); out.write(v.toInt()); i+=n }; return out.toByteArray() }
    private fun rleDecompress(data: ByteArray): ByteArray { val out=ByteArrayOutputStream(); var i=0; while(i+2<data.size){ val n=(data[i].toInt() and 255) or ((data[i+1].toInt() and 255) shl 8); repeat(n){out.write(data[i+2].toInt())}; i+=3 }; return out.toByteArray() }
}
