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

    private var currentCharacterId: String = ""

    @SuppressLint("SetJavaScriptEnabled")
    private val webView = WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.userAgentString = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36"

        // 반응형 레이아웃 뷰포트 고정 (390x844)
        layout(0, 0, 390, 844)

        addJavascriptInterface(object {
            @JavascriptInterface
            fun onResult(damage: String, rank: String) {
                Log.d("DundamFetcher", "🚀 SUCCESS -> ID: $currentCharacterId, Damage: ${damage}, Rank: ${rank}")
                _dundamInfo.value = DundamInfo(currentCharacterId, damage, rank)
            }
            @JavascriptInterface
            fun log(msg: String) {
                Log.d("DundamFetcher", "🌐 JS Log: $msg")
            }
        }, "AndroidBridge")

        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (url?.contains("dundam.xyz") == true) {
                    Log.d("DundamFetcher", "✅ Page Loaded. Booting Crash-Free Script...")

                    // 🚨 [중요] 중복 선언 Error를 막기 위해 전역 let/const를 완전히 제거하고
                    // 모든 로직과 변수를 IIFE(즉시 실행 함수) 내부 블록 스코프 안으로 우겨넣었습니다.
                    val script = """
    (function() {
        if (window.isDundamScriptRunning) return;
        window.isDundamScriptRunning = true;

        var retry = 0;
        var maxRetry = 20; // 갱신 팝업 확인을 위해 짧게(약 8초)만 대기
        var initialDamage = "";
        
        function processLoop() {
            var root = document.getElementById('root');
            if (!root) { 
                if (retry++ < maxRetry) { setTimeout(processLoop, 500); }
                else { window.isDundamScriptRunning = false; window.AndroidBridge.onResult("조회 실패", ""); }
                return;
            }

            // 1. 갱신 제한 팝업이 떴는지 확인 (58초 뒤에 다시 시도 등)
            // 브라우저의 alert 창은 스크립트 실행을 멈추므로, DOM 내의 팝업 텍스트를 감지
            var bodyText = root.innerText;
            if (bodyText.includes("초 뒤에 다시")) {
                window.AndroidBridge.log("🛡️ 던담 1분 쿨타임 감지 -> 대기 종료, 현재 데이터 사용");
                finishParsing(lines);
                return;
            }

            var lines = bodyText.split('\n').map(function(l){return l.trim();}).filter(function(l){return l!=="";});
            var allDamages = [];
            for (var y = 0; y < lines.length; y++) {
                if (lines[y] === "총딜" && (y + 1) < lines.length) {
                    var valY = lines[y+1].replace(/,/g, '');
                    if (!isNaN(valY) && valY.length > 0) allDamages.push(parseInt(valY, 10));
                }
            }
            
            var currentRealDamage = allDamages.length > 0 ? allDamages[allDamages.length - 1].toString() : "";
            
            // 초기 데이터 확보
            if (currentRealDamage && !initialDamage) {
                initialDamage = currentRealDamage;
                var targetBtn = document.querySelector('.ref') || document.querySelector('.rfbut');
                if (targetBtn) {
                    targetBtn.click();
                    window.AndroidBridge.log("💥 갱신 버튼 클릭 시도");
                }
            }

            // 2. 0분 전(최신)으로 바뀌었거나, 팝업이 감지되었거나, 타임아웃 시 데이터 전송
            var rSpan = document.querySelector('.ref span');
            var currentTime = rSpan ? rSpan.innerText.trim() : "";
            var isLatest = (currentTime === "0" || currentTime.includes("방금") || currentTime.includes("초"));

            if (initialDamage && (isLatest || retry >= maxRetry)) {
                finishParsing(allDamages);
                return;
            }

            retry++;
            setTimeout(processLoop, 500);
        }

        function finishParsing(allDamages) {
            var finalD = allDamages.length > 0 ? allDamages[allDamages.length - 1] : 0;
            var d = finalD >= 1000000000000 ? Math.floor(finalD / 1000000000000) + "조 " + Math.floor((finalD % 1000000000000) / 100000000).toLocaleString() + "억" 
                    : (finalD >= 100000000 ? Math.floor(finalD / 100000000).toLocaleString() + "억" : finalD.toLocaleString());
            
            window.isDundamScriptRunning = false;
            window.AndroidBridge.onResult(d, "");
        }
        
        processLoop();
    })();
""".trimIndent()
                    view?.evaluateJavascript(script, null)
                }
            }
        }
    }

    fun fetch(serverId: String, characterId: String) {
        this.currentCharacterId = characterId
        val url = "https://dundam.xyz/character?server=$serverId&key=$characterId"
        _dundamInfo.value = DundamInfo(characterId, "조회 중...", "")
        webView.loadUrl(url)
    }
}