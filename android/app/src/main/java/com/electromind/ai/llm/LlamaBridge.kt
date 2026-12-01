package com.electromind.ai.llm

interface LlamaStreamCallback {
    fun onTokenBytes(bytes: ByteArray)
}

object LlamaBridge {
    private var nativeLibLoaded = false
    var nativeLoadError: String? = null
        private set

    init {
        try {
            System.loadLibrary("electromind_llama")
            nativeLibLoaded = true
        } catch (t: UnsatisfiedLinkError) {
            nativeLibLoaded = false
            nativeLoadError = t.message ?: "Native library electromind_llama not available"
        }
    }

    fun isNativeReady(): Boolean = nativeLibLoaded

    external fun nativeLoadModel(modelPath: String, nCtx: Int, nThreads: Int): Int
    external fun nativeUnloadModel()
    external fun nativeCancelGeneration()
    external fun nativeIsLoaded(): Boolean
    external fun nativeGenerate(
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        callback: LlamaStreamCallback
    ): Int
}
