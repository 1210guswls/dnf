package com.lee.dnf.feature.character.dundam

import android.annotation.SuppressLint
import android.util.Log
import android.view.ViewGroup
import android.webkit.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DundamScreen(
    serverId: String,
    characterId: String,
    onBack: () -> Unit
) {
    val dundamUrl = remember(serverId, characterId) {
        "https://dundam.xyz/character?server=$serverId&key=$characterId"
    }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("던담 상세 조회") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            userAgentString = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36"
                        }

                        // 분석을 위한 Bridge 추가
                        addJavascriptInterface(object {
                            @JavascriptInterface
                            fun logData(tag: String, msg: String) {
                                Log.d("DundamInspector", "[$tag] $msg")
                            }
                        }, "Inspector")

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                isLoading = true
                                errorMessage = null
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                Log.d("DundamScreen", "✅ Page Finished. Injecting Inspector...")
                                
                                val script = """
                                    (function() {
                                        // 1. 모든 텍스트 로그
                                        window.Inspector.logData("FULL_TEXT", document.body.innerText.substring(0, 1000) + "...");
                                        
                                        // 2. 모든 버튼 및 클릭 가능한 요소 분석
                                        const clickables = document.querySelectorAll('button, a, [role="button"], svg');
                                        clickables.forEach((el, index) => {
                                            const info = {
                                                tag: el.tagName,
                                                text: el.innerText?.trim() || "NO_TEXT",
                                                id: el.id || "NO_ID",
                                                className: el.className || "NO_CLASS"
                                            };
                                            window.Inspector.logData("CLICKABLE_" + index, JSON.stringify(info));
                                        });

                                        // 3. '업데이트' 글자가 포함된 요소 정밀 분석
                                        const nodes = document.querySelectorAll('*');
                                        nodes.forEach(node => {
                                            if (node.children.length === 0 && node.innerText && node.innerText.includes('업데이트')) {
                                                window.Inspector.logData("TARGET_CANDIDATE", "Found '업데이트' in " + node.tagName + " (Text: " + node.innerText + ")");
                                                let p = node.parentElement;
                                                let depth = 0;
                                                while(p && depth < 4) {
                                                    window.Inspector.logData("TARGET_PARENT_" + depth, "Tag: " + p.tagName + ", Class: " + p.className);
                                                    p = p.parentElement;
                                                    depth++;
                                                }
                                            }
                                        });
                                    })();
                                """.trimIndent()
                                view?.evaluateJavascript(script, null)
                            }

                            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                if (request?.isForMainFrame == true) {
                                    errorMessage = "페이지를 열 수 없습니다: ${error?.description}"
                                    isLoading = false
                                }
                            }
                        }
                        
                        webChromeClient = WebChromeClient()
                    }
                },
                update = { webView ->
                    if (webView.url != dundamUrl) {
                        webView.loadUrl(dundamUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
            }

            errorMessage?.let {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
