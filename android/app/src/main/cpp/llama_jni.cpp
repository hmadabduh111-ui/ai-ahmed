#include <jni.h>
#include <android/log.h>
#include <atomic>
#include <algorithm>
#include <cstddef>
#include <cstdint>
#include <cstring>
#include <mutex>
#include <string>
#include <vector>

#include "llama.h"

#define TAG "ElectroMindLlama"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

namespace {

struct EngineState {
    llama_model * model = nullptr;
    llama_context * ctx = nullptr;
    const llama_vocab * vocab = nullptr;
    int32_t n_ctx = 1536;
    std::atomic<bool> cancel_requested{false};
    std::mutex mutex;
};

EngineState g_engine;
std::once_flag g_backend_once;

void free_engine_locked() {
    if (g_engine.ctx != nullptr) {
        llama_free(g_engine.ctx);
        g_engine.ctx = nullptr;
    }
    if (g_engine.model != nullptr) {
        llama_model_free(g_engine.model);
        g_engine.model = nullptr;
    }
    g_engine.vocab = nullptr;
}

// Returns number of leading bytes in `buf` that form complete UTF-8 codepoints.
size_t valid_utf8_prefix_len(const std::string & buf) {
    size_t i = 0;
    const size_t n = buf.size();
    while (i < n) {
        uint8_t c = static_cast<uint8_t>(buf[i]);
        size_t char_len = 0;
        if ((c & 0x80) == 0x00) {
            char_len = 1;
        } else if ((c & 0xE0) == 0xC0) {
            char_len = 2;
        } else if ((c & 0xF0) == 0xE0) {
            char_len = 3;
        } else if ((c & 0xF8) == 0xF0) {
            char_len = 4;
        } else {
            // Invalid leading byte: advance past it to avoid stalling
            i += 1;
            continue;
        }
        if (i + char_len > n) {
            break; // Incomplete trailing UTF-8 character; wait for next token
        }
        i += char_len;
    }
    return i;
}

void emit_bytes_to_kotlin(JNIEnv * env, jobject callback, jmethodID on_token_method, const std::string & bytes) {
    if (bytes.empty()) return;
    jbyteArray arr = env->NewByteArray(static_cast<jsize>(bytes.size()));
    if (!arr) return;
    env->SetByteArrayRegion(arr, 0, static_cast<jsize>(bytes.size()),
                            reinterpret_cast<const jbyte *>(bytes.data()));
    env->CallVoidMethod(callback, on_token_method, arr);
    env->DeleteLocalRef(arr);
}

} // namespace

extern "C" {

JNIEXPORT jint JNICALL
Java_com_electromind_ai_llm_LlamaBridge_nativeLoadModel(
        JNIEnv * env,
        jobject /* thiz */,
        jstring model_path_jstr,
        jint n_ctx,
        jint n_threads) {
    std::lock_guard<std::mutex> lock(g_engine.mutex);

    std::call_once(g_backend_once, []() {
        llama_backend_init();
    });

    free_engine_locked();

    const char * model_path = env->GetStringUTFChars(model_path_jstr, nullptr);
    if (!model_path) {
        return -1;
    }

    llama_model_params model_params = llama_model_default_params();
    model_params.load_mode = LLAMA_LOAD_MODE_MMAP;
    model_params.n_gpu_layers = 0; // CPU-safe for mid-range mobile devices (LT S40)

    llama_model * model = llama_model_load_from_file(model_path, model_params);
    env->ReleaseStringUTFChars(model_path_jstr, model_path);

    if (!model) {
        LOGE("Failed to load GGUF model");
        return -2;
    }

    int32_t safe_ctx = std::clamp(static_cast<int32_t>(n_ctx), 512, 4096);
    int32_t safe_threads = std::clamp(static_cast<int32_t>(n_threads), 1, 8);

    llama_context_params ctx_params = llama_context_default_params();
    ctx_params.n_ctx = static_cast<uint32_t>(safe_ctx);
    ctx_params.n_batch = static_cast<uint32_t>(std::min(256, safe_ctx));
    ctx_params.n_threads = safe_threads;
    ctx_params.n_threads_batch = safe_threads;

    llama_context * ctx = llama_init_from_model(model, ctx_params);
    if (!ctx) {
        LOGE("Failed to create llama_context");
        llama_model_free(model);
        return -3;
    }

    g_engine.model = model;
    g_engine.ctx = ctx;
    g_engine.vocab = llama_model_get_vocab(model);
    g_engine.n_ctx = safe_ctx;
    g_engine.cancel_requested.store(false);

    LOGI("GGUF model loaded successfully (n_ctx=%d, threads=%d)", safe_ctx, safe_threads);
    return 0;
}

JNIEXPORT void JNICALL
Java_com_electromind_ai_llm_LlamaBridge_nativeUnloadModel(
        JNIEnv * /* env */,
        jobject /* thiz */) {
    std::lock_guard<std::mutex> lock(g_engine.mutex);
    free_engine_locked();
    LOGI("GGUF model unloaded");
}

JNIEXPORT void JNICALL
Java_com_electromind_ai_llm_LlamaBridge_nativeCancelGeneration(
        JNIEnv * /* env */,
        jobject /* thiz */) {
    g_engine.cancel_requested.store(true);
}

JNIEXPORT jboolean JNICALL
Java_com_electromind_ai_llm_LlamaBridge_nativeIsLoaded(
        JNIEnv * /* env */,
        jobject /* thiz */) {
    std::lock_guard<std::mutex> lock(g_engine.mutex);
    return (g_engine.model != nullptr && g_engine.ctx != nullptr) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jint JNICALL
Java_com_electromind_ai_llm_LlamaBridge_nativeGenerate(
        JNIEnv * env,
        jobject /* thiz */,
        jstring prompt_jstr,
        jint max_tokens,
        jfloat temperature,
        jobject callback) {
    std::lock_guard<std::mutex> lock(g_engine.mutex);

    if (!g_engine.model || !g_engine.ctx || !g_engine.vocab) {
        return -10; // Model not loaded
    }

    g_engine.cancel_requested.store(false);

    const char * prompt_cstr = env->GetStringUTFChars(prompt_jstr, nullptr);
    if (!prompt_cstr) {
        return -11;
    }
    std::string prompt(prompt_cstr);
    env->ReleaseStringUTFChars(prompt_jstr, prompt_cstr);

    jclass cb_cls = env->GetObjectClass(callback);
    jmethodID on_token_method = env->GetMethodID(cb_cls, "onTokenBytes", "([B)V");
    env->DeleteLocalRef(cb_cls);
    if (!on_token_method) {
        return -12;
    }

    // Clear KV / memory state before evaluating new full prompt
    llama_memory_clear(llama_get_memory(g_engine.ctx), true);

    // Tokenize prompt
    int32_t n_prompt = -llama_tokenize(
        g_engine.vocab,
        prompt.c_str(),
        static_cast<int32_t>(prompt.size()),
        nullptr,
        0,
        true,
        true
    );
    if (n_prompt <= 0) {
        return -13;
    }

    std::vector<llama_token> prompt_tokens(static_cast<size_t>(n_prompt));
    int32_t tokenized = llama_tokenize(
        g_engine.vocab,
        prompt.c_str(),
        static_cast<int32_t>(prompt.size()),
        prompt_tokens.data(),
        static_cast<int32_t>(prompt_tokens.size()),
        true,
        true
    );
    if (tokenized < 0) {
        return -14;
    }

    // Ensure prompt fits inside context window leaving room for generation
    int32_t max_prompt_tokens = std::max(64, g_engine.n_ctx - 128);
    if (static_cast<int32_t>(prompt_tokens.size()) > max_prompt_tokens) {
        size_t trim = prompt_tokens.size() - static_cast<size_t>(max_prompt_tokens);
        prompt_tokens.erase(prompt_tokens.begin(), prompt_tokens.begin() + static_cast<std::ptrdiff_t>(trim));
    }

    // Evaluate prompt in chunks matching n_batch (256)
    const int32_t chunk_size = std::min(256, g_engine.n_ctx);
    for (size_t offset = 0; offset < prompt_tokens.size(); offset += static_cast<size_t>(chunk_size)) {
        if (g_engine.cancel_requested.load()) {
            return 1; // Cancelled
        }
        int32_t count = static_cast<int32_t>(
            std::min(static_cast<size_t>(chunk_size), prompt_tokens.size() - offset)
        );
        llama_batch batch = llama_batch_get_one(prompt_tokens.data() + offset, count);
        if (llama_decode(g_engine.ctx, batch) != 0) {
            LOGE("llama_decode failed during prompt evaluation");
            return -15;
        }
    }

    // Configure sampler chain
    auto sparams = llama_sampler_chain_default_params();
    llama_sampler * sampler = llama_sampler_chain_init(sparams);
    float safe_temp = std::clamp(static_cast<float>(temperature), 0.05f, 1.5f);
    llama_sampler_chain_add(sampler, llama_sampler_init_top_k(40));
    llama_sampler_chain_add(sampler, llama_sampler_init_top_p(0.92f, 1));
    llama_sampler_chain_add(sampler, llama_sampler_init_min_p(0.05f, 1));
    llama_sampler_chain_add(sampler, llama_sampler_init_temp(safe_temp));
    llama_sampler_chain_add(sampler, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));

    int32_t remaining_ctx = g_engine.n_ctx - static_cast<int32_t>(prompt_tokens.size()) - 2;
    int32_t limit = std::min(static_cast<int32_t>(max_tokens), std::max(16, remaining_ctx));

    std::string pending_utf8;
    std::string tail_guard;

    for (int32_t i = 0; i < limit; ++i) {
        if (g_engine.cancel_requested.load()) {
            break;
        }

        llama_token next_token = llama_sampler_sample(sampler, g_engine.ctx, -1);
        if (llama_vocab_is_eog(g_engine.vocab, next_token)) {
            break;
        }

        char buf[256];
        int32_t piece_len = llama_token_to_piece(
            g_engine.vocab,
            next_token,
            buf,
            static_cast<int32_t>(sizeof(buf)),
            0,
            false
        );

        std::string piece;
        if (piece_len < 0) {
            std::vector<char> large_buf(static_cast<size_t>(-piece_len) + 4);
            piece_len = llama_token_to_piece(
                g_engine.vocab,
                next_token,
                large_buf.data(),
                static_cast<int32_t>(large_buf.size()),
                0,
                false
            );
            if (piece_len > 0) {
                piece.assign(large_buf.data(), static_cast<size_t>(piece_len));
            }
        } else if (piece_len > 0) {
            piece.assign(buf, static_cast<size_t>(piece_len));
        }

        tail_guard += piece;
        if (tail_guard.size() > 64) {
            tail_guard = tail_guard.substr(tail_guard.size() - 64);
        }
        if (tail_guard.find("<|im_end|>") != std::string::npos) {
            break;
        }

        pending_utf8 += piece;
        size_t valid_len = valid_utf8_prefix_len(pending_utf8);
        if (valid_len > 0) {
            emit_bytes_to_kotlin(env, callback, on_token_method, pending_utf8.substr(0, valid_len));
            pending_utf8.erase(0, valid_len);
        }

        if (env->ExceptionCheck()) {
            env->ExceptionClear();
            break;
        }

        llama_batch next_batch = llama_batch_get_one(&next_token, 1);
        if (llama_decode(g_engine.ctx, next_batch) != 0) {
            LOGE("llama_decode failed during token generation");
            llama_sampler_free(sampler);
            return -16;
        }
    }

    llama_sampler_free(sampler);
    return g_engine.cancel_requested.load() ? 1 : 0;
}

} // extern "C"
