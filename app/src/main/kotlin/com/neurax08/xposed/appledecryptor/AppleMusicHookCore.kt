package com.neurax08.xposed.appledecryptor

import java.io.OutputStream

object AppleMusicHookCore {
    private const val MAX_DECRYPT_SAMPLE_LOGS = 3

    const val TARGET_PACKAGE = "com.apple.android.music"
    const val NATIVE_TARGET_LIBRARY = "libandroidappmusic.so"
    const val SESSION_CTRL_INSTANCE_SYMBOL = "_ZN21SVFootHillSessionCtrl8instanceEv"
    const val GET_PERSISTENT_KEY_SYMBOL = "_ZN21SVFootHillSessionCtrl16getPersistentKeyERKNSt6__ndk112basic_stringIcNS0_11char_traitsIcEENS0_9allocatorIcEEEES8_S8_S8_S8_S8_S8_S8_"
    const val DECRYPT_CONTEXT_SYMBOL = "_ZN21SVFootHillSessionCtrl14decryptContextERKNSt6__ndk112basic_stringIcNS0_11char_traitsIcEENS0_9allocatorIcEEEERKN11SVDecryptor15SVDecryptorTypeERKb"
    const val RESET_ALL_CONTEXTS_SYMBOL = "_ZN21SVFootHillSessionCtrl16resetAllContextsEv"
    const val DECRYPT_SAMPLE_SYMBOL = "NfcRKVnxuKZy04KWbdFu71Ou"
    const val PRESHARE_KEY_URI = "skd://itunes.apple.com/P000000000/s1/e1"
    const val KEY_FORMAT = "com.apple.streamingkeydelivery"
    const val KEY_FORMAT_VERSION = "1"
    const val SERVER_URI = "https://play.itunes.apple.com/WebObjects/MZPlay.woa/music/fps"
    const val PROTOCOL_TYPE = "simplified"
    const val FAIRPLAY_CERTIFICATE = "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"

    data class DecryptRequest(
        val adamId: String,
        val uri: String,
        val bytesRead: Int,
    )

    fun isTargetPackage(packageName: String): Boolean = packageName == TARGET_PACKAGE

    fun hlsAssetKinds(): Array<String> = arrayOf("HLS")

    fun describeRequestAssetArgs(args: Array<Any?>): String {
        val id = args.getOrNull(0)
        val adamId = args.getOrNull(1)
        val assetKinds = args.getOrNull(2).describeValue()
        val force = args.getOrNull(3) ?: "<missing>"

        return "id=$id, adamId=$adamId, assetKinds=$assetKinds, force=$force"
    }

    fun describeRequestAssetResult(result: Any?): String {
        if (result == null) {
            return "null"
        }

        val downloadUrl = extractDownloadUrl(result) ?: "<unavailable>"

        return "${result.javaClass.name}, downloadUrl=$downloadUrl"
    }

    fun extractDownloadUrl(result: Any?): String? {
        if (result == null) {
            return null
        }

        val value = runCatching {
            result.javaClass.getDeclaredMethod("getDownloadUrl").apply {
                isAccessible = true
            }.invoke(result)
        }.getOrNull()

        return (value as? String)?.takeIf { it.isNotBlank() }
    }

    fun decodeM3u8AdamId(payload: ByteArray): String? {
        return decodeLengthPrefixedString(payload)
    }

    fun decodeDecryptRequest(payload: ByteArray): DecryptRequest? {
        val adamId = decodeLengthPrefixedString(payload) ?: return null
        val uriOffset = 1 + adamId.encodeToByteArray().size
        val uri = decodeLengthPrefixedString(payload, uriOffset) ?: return null

        return DecryptRequest(
            adamId = adamId,
            uri = uri,
            bytesRead = uriOffset + 1 + uri.encodeToByteArray().size,
        )
    }

    private fun decodeLengthPrefixedString(payload: ByteArray, offset: Int = 0): String? {
        if (payload.size <= offset) {
            return null
        }

        val size = payload[offset].toInt() and 0xff
        if (size == 0 || payload.size < offset + size + 1) {
            return null
        }

        return payload.copyOfRange(offset + 1, offset + size + 1).decodeToString()
    }

    fun decodeDecryptSampleFrame(payload: ByteArray): ByteArray? {
        if (payload.size < 4) {
            return null
        }

        val size = (payload[0].toInt() and 0xff) or
            ((payload[1].toInt() and 0xff) shl 8) or
            ((payload[2].toInt() and 0xff) shl 16) or
            ((payload[3].toInt() and 0xff) shl 24)
        if (size <= 0 || payload.size < 4 + size) {
            return null
        }

        return payload.copyOfRange(4, 4 + size)
    }

    fun encodeDecryptSampleFrame(sample: ByteArray): ByteArray = sample

    data class DecryptSessionStats(
        val adamId: String,
        var samples: Int = 0,
        var bytes: Long = 0,
        var failures: Int = 0,
        var loggedSamples: Int = 0,
    ) {
        fun recordSample(size: Int) {
            samples += 1
            bytes += size.toLong()
        }

        fun recordFailure() {
            failures += 1
        }

        fun shouldLogSample(): Boolean = loggedSamples < MAX_DECRYPT_SAMPLE_LOGS

        fun recordLoggedSample() {
            loggedSamples += 1
        }

        fun describeSample(sampleSize: Int, returnValue: Long): String {
            return "[decrypt] sample adamId=$adamId n=$samples size=$sampleSize ret=$returnValue"
        }

        fun describeSummary(): String {
            return "[decrypt] summary adamId=$adamId samples=$samples bytes=$bytes failures=$failures"
        }
    }

    fun hexPreview(bytes: ByteArray, limit: Int = 24): String {
        val size = minOf(bytes.size, limit.coerceAtLeast(0))
        return buildString {
            for (index in 0 until size) {
                if (index > 0) {
                    append(' ')
                }
                append((bytes[index].toInt() and 0xff).toString(16).padStart(2, '0'))
            }
        }
    }

    fun shouldLog(priority: Int, debug: Boolean): Boolean = debug || priority >= android.util.Log.WARN

    fun parseNativeLogEntry(entry: String): Pair<Int, String> {
        return when {
            entry.startsWith("ERROR: ") -> android.util.Log.ERROR to entry.removePrefix("ERROR: ")
            entry.startsWith("WARN: ") -> android.util.Log.WARN to entry.removePrefix("WARN: ")
            entry.startsWith("INFO: ") -> android.util.Log.INFO to entry.removePrefix("INFO: ")
            entry.startsWith("DEBUG: ") -> android.util.Log.DEBUG to entry.removePrefix("DEBUG: ")
            else -> android.util.Log.INFO to entry
        }
    }

    fun shouldRefreshPlaybackLease(adamId: String): Boolean = adamId.isNotBlank() && adamId != "0"

    fun describeLeaseProbeState(
        proxyClassFound: Boolean,
        requestAssetOverloads: Int,
        cachedProxy: Boolean,
        methodAvailable: Boolean,
        classLoaderAvailable: Boolean,
    ): String {
        return "proxyClass=$proxyClassFound requestAssetOverloads=$requestAssetOverloads cachedProxy=$cachedProxy method=$methodAvailable classLoader=$classLoaderAvailable"
    }

    fun findStaticInstance(holderClass: Class<*>, expectedType: Class<*>): Any? {
        return holderClass.declaredFields.firstNotNullOfOrNull { field ->
            runCatching {
                if (!java.lang.reflect.Modifier.isStatic(field.modifiers)) {
                    return@runCatching null
                }

                field.isAccessible = true
                field.get(null)?.takeIf { expectedType.isInstance(it) }
            }.getOrNull()
        }
    }

    fun summarizeUri(uri: String): String {
        if (uri.isEmpty()) {
            return "len=0 prefix=<empty>"
        }

        val prefix = if (uri.length > 30) "${uri.take(30)}..." else uri
        return "len=${uri.length} prefix=$prefix"
    }

    fun nativeResolverStatus(
        nativeLoaded: Boolean,
        targetLibraryLoaded: Boolean,
        hasSessionCtrlInstance: Boolean,
        hasGetPersistentKey: Boolean,
        hasDecryptContext: Boolean,
        hasResetAllContexts: Boolean,
        hasDecryptSample: Boolean,
    ): String = when {
        !nativeLoaded -> "unavailable"
        !targetLibraryLoaded -> "library_missing"
        !hasSessionCtrlInstance || !hasGetPersistentKey || !hasDecryptContext || !hasResetAllContexts || !hasDecryptSample -> "symbol_missing"
        else -> "ready"
    }

    fun encodeM3u8Response(url: String?): ByteArray = "${url.orEmpty()}\n".encodeToByteArray()

    fun writeM3u8Response(output: OutputStream, url: String?) {
        output.write(encodeM3u8Response(url))
        output.flush()
    }

    fun writeDecryptResponse(output: OutputStream, sample: ByteArray?) {
        output.write(sample ?: byteArrayOf())
        output.flush()
    }

    private fun Any?.describeValue(): String = when (this) {
        is Array<*> -> joinToString(prefix = "[", postfix = "]")
        else -> toString()
    }
}
