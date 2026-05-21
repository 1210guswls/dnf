package com.lee.dnf.feature.character.dundam

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import com.lee.dnf.domain.model.DundamInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DundamFetcher(context: Context) {
    private val _dundamInfo = MutableStateFlow<DundamInfo?>(null)
    val dundamInfo = _dundamInfo.asStateFlow()

    @SuppressLint("SetJavaScriptEnabled")
    private val webView = WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.userAgentString = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36"
        
        layout(0, 0, 1080, 1920)

        addJavascriptInterface(object {
            @JavascriptInterface
            fun onResult(damage: String, rank: String) {
                Log.d("DundamFetcher", "🚀 SUCCESS -> Damage: ${damage}, Rank: ${rank}")
                _dundamInfo.value = DundamInfo(damage, rank)
            }
        }, "AndroidBridge")

        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (url?.contains("dundam.xyz") == true) {
                    val script = """
                        (function() {
                            setTimeout(function() {
                                const fullText = document.body.innerText;
                                const lines = fullText.split('\n').map(l => l.trim()).filter(l => l !== "");
                                
                                let damage = "미발견";
                                let rank = "미발견";
                                
                                // 1. 랭킹 추출 (첫 번째로 발견되는 유효한 숫자 조합만 사용)
                                for (let i = 0; i < lines.length; i++) {
                                    if (lines[i] === "랭킹") {
                                        let rawRank = lines[i+1] || "";
                                        // 다음 줄이 '총딜' 같은 글자가 아니라 숫자로 시작하는 경우만 처리
                                        if (/^\d+$/.test(rawRank) && rawRank.length >= 5) {
                                            let totalCountPart = rawRank.slice(-5);
                                            let myRankPart = rawRank.slice(0, -5);
                                            rank = myRankPart + " / " + totalCountPart;
                                            break; // 진짜 랭킹을 찾았으므로 루프 종료
                                        }
                                    }
                                }

                                // 2. 랭킹용 '총딜' 추출 (조 단위 포맷팅)
                                let allDamages = [];
                                for (let i = 0; i < lines.length; i++) {
                                    if (lines[i] === "총딜") {
                                        let val = (lines[i+1] || "").replace(/,/g, '');
                                        if (!isNaN(val) && val.length > 0) {
                                            allDamages.push(parseInt(val));
                                        }
                                    }
                                }
                                
                                if (allDamages.length > 0) {
                                    let finalD = allDamages[allDamages.length - 1]; 
                                    if (finalD >= 1000000000000) { // 1조 이상
                                        let jo = Math.floor(finalD / 1000000000000);
                                        let eok = Math.floor((finalD % 1000000000000) / 100000000);
                                        damage = jo + "조 " + eok.toLocaleString() + "억";
                                    } else if (finalD >= 100000000) {
                                        damage = (finalD / 100000000).toFixed(0).toLocaleString() + "억";
                                    } else {
                                        damage = finalD.toLocaleString();
                                    }
                                }
                                
                                window.AndroidBridge.onResult(damage, rank);
                            }, 3000);
                        })();
                    """.trimIndent()
                    view?.evaluateJavascript(script, null)
                }
            }
        }
    }

    fun fetch(serverId: String, characterId: String) {
        val url = "https://dundam.xyz/character?server=$serverId&key=$characterId"
        Log.d("DundamFetcher", "🌐 Fetching: $url")
        _dundamInfo.value = DundamInfo("조회 중...", "")
        webView.loadUrl(url)
    }
}
