package usecase

import kotlinx.browser.window
import kotlinx.coroutines.await
import org.w3c.fetch.Response
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsString


class ReadFileUseCase {
    private val cache = mutableMapOf<String, String>()

    @OptIn(ExperimentalWasmJsInterop::class)
    suspend operator fun invoke(path: String): String {
        return cache.getOrPut(path) {
            window.fetch(path).await<Response>().text().await<JsString>().toString()
        }
    }
}
