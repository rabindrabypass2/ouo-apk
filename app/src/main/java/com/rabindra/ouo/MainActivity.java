package com.rabindra.ouo;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private Button btnAirplane;
    private Button btnReload;
    private TextView tvStatus;
    private TextView tvIp;
    private ProgressBar progressBar;
    private PowerManager.WakeLock wakeLock;

    private static final String TARGET_URL = "https://ouo.io/i0znlK";
    private static final Random RANDOM = new Random();

    // 30 Paired Per-Cycle Device Profiles (UA + CPU + RAM + GPU + Screen)
    private static class DeviceProfile {
        final String ua;
        final int cores;
        final int memGb;
        final String gpuVendor;
        final String gpuRenderer;
        final int screenW;
        final int screenH;

        DeviceProfile(String ua, int cores, int memGb, String gpuVendor, String gpuRenderer, int screenW, int screenH) {
            this.ua = ua;
            this.cores = cores;
            this.memGb = memGb;
            this.gpuVendor = gpuVendor;
            this.gpuRenderer = gpuRenderer;
            this.screenW = screenW;
            this.screenH = screenH;
        }
    }

    private static final DeviceProfile[] DEVICE_PROFILES = new DeviceProfile[]{
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 9, 12, "ARM", "Mali-G715", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 750", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2581) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 16, "Qualcomm", "Adreno (TM) 750", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G710 MC10", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; SM-G998B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G78 MP14", 384, 854),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; NE2215) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 730", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; 2211133G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2449) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 16, "Qualcomm", "Adreno (TM) 740", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A556B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Samsung", "Samsung Xclipse 530", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A546E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MP5", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-M346B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G68 MP4", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; SM-M146B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G68 MP2", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-E546B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MP5", 384, 832),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A156E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G57 MC2", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23090RA98G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G615 MC6", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2311DRK48I) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G615 MC6", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23049PCD8I) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 725", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; 2201116PI) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 619", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23076RN4BI) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 613", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2319) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; I2219) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 644", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2250) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC6", 393, 873),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3840) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 735", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3771) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MC4", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2613) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 732", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; CPH2493) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 642L", 390, 844),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; A065) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 730", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; motorola edge 50 pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 720", 412, 915),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Infinix X6850) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2", 360, 800),
        new DeviceProfile("Mozilla/5.0 (Linux; Android 13; TECNO CK7n) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2", 360, 800)
    };

    private int lastProfileIdx = -1;
    private volatile DeviceProfile activeProfile = DEVICE_PROFILES[0];
    private volatile String currentSpoofJs = "";

    private void rotateDeviceProfile() {
        int nextIdx = RANDOM.nextInt(DEVICE_PROFILES.length);
        if (DEVICE_PROFILES.length > 1 && nextIdx == lastProfileIdx) {
            nextIdx = (nextIdx + 1 + RANDOM.nextInt(DEVICE_PROFILES.length - 1)) % DEVICE_PROFILES.length;
        }
        lastProfileIdx = nextIdx;
        DeviceProfile p = DEVICE_PROFILES[nextIdx];
        activeProfile = p;
        int canvasXor = 1 + RANDOM.nextInt(250);
        int canvasCh = RANDOM.nextInt(3);
        double audioDelta = (1 + RANDOM.nextInt(95)) * 1e-7;
        int touchPts = RANDOM.nextBoolean() ? 5 : 10;
        String safeVendor = p.gpuVendor.replace("'", "");
        String safeRenderer = p.gpuRenderer.replace("'", "");

        String androidVer = "14";
        String deviceModel = "Pixel 8 Pro";
        String chromeFull = "131.0.6778.135";
        String chromeMajor = "131";
        Matcher mVer = Pattern.compile("Android (\\d+); ([^)]+)\\)").matcher(p.ua);
        if (mVer.find()) {
            androidVer = mVer.group(1).replace("'", "");
            deviceModel = mVer.group(2).replace("'", "");
        }
        Matcher mChr = Pattern.compile("Chrome/(\\d+)\\.([\\d.]+)").matcher(p.ua);
        if (mChr.find()) {
            chromeMajor = mChr.group(1);
            chromeFull = chromeMajor + "." + mChr.group(2);
        }
        String dpr = (p.screenW >= 412) ? "2.625" : (p.screenW >= 390 ? "3.0" : "2.0");

        currentSpoofJs =
            "(function(){" +
            "try{" +
            "var _sf=Symbol.for('_ouo_fp');" +
            "if(window[_sf])return;" +
            "window[_sf]=1;" +
            "var _nm=new WeakMap();" +
            "var _ots=Function.prototype.toString;" +
            "var _nts=function toString(){if(typeof this==='function'&&_nm.has(this)){return 'function '+_nm.get(this)+'() { [native code] }';}return _ots.call(this);};" +
            "_nm.set(_nts,'toString');" +
            "try{Object.defineProperty(Function.prototype,'toString',{value:_nts,writable:true,configurable:true});}catch(e){}" +
            "function _mk(fn,n){try{_nm.set(fn,n);}catch(e){}return fn;}" +
            "function _def(obj,prop,fn,gName){try{_mk(fn,'get '+gName);Object.defineProperty(obj,prop,{get:fn,enumerable:true,configurable:true});}catch(e){}}" +
            "var _np=typeof Navigator!=='undefined'?Navigator.prototype:navigator;" +
            "_def(_np,'webdriver',function(){return false;},'webdriver');" +
            "_def(_np,'hardwareConcurrency',function(){return " + p.cores + ";},'hardwareConcurrency');" +
            "_def(_np,'deviceMemory',function(){return " + p.memGb + ";},'deviceMemory');" +
            "_def(_np,'maxTouchPoints',function(){return " + touchPts + ";},'maxTouchPoints');" +
            "_def(_np,'language',function(){return 'en-IN';},'language');" +
            "_def(_np,'languages',function(){return['en-IN','en-US','en'];},'languages');" +
            "var _conn={effectiveType:'4g',rtt:50,downlink:10,saveData:false,onchange:null};" +
            "_def(_np,'connection',function(){return _conn;},'connection');" +
            "var _uadBrands=[{brand:'Chromium',version:'" + chromeMajor + "'},{brand:'Google Chrome',version:'" + chromeMajor + "'},{brand:'Not-A.Brand',version:'24'}];" +
            "var _uadFull=[{brand:'Chromium',version:'" + chromeFull + "'},{brand:'Google Chrome',version:'" + chromeFull + "'},{brand:'Not-A.Brand',version:'24.0.0.0'}];" +
            "var _uad={brands:_uadBrands,mobile:true,platform:'Android'," +
            "getHighEntropyValues:_mk(function(hints){return Promise.resolve({architecture:'',bitness:'',brands:_uadBrands,fullVersionList:_uadFull,mobile:true,model:'" + deviceModel + "',platform:'Android',platformVersion:'" + androidVer + ".0.0',uaFullVersion:'" + chromeFull + "',wow64:false});},'getHighEntropyValues')," +
            "toJSON:_mk(function(){return{brands:_uadBrands,mobile:true,platform:'Android'};},'toJSON')};" +
            "_def(_np,'userAgentData',function(){return _uad;},'userAgentData');" +
            "var _sp=typeof Screen!=='undefined'?Screen.prototype:screen;" +
            "_def(_sp,'width',function(){return " + p.screenW + ";},'width');" +
            "_def(_sp,'height',function(){return " + p.screenH + ";},'height');" +
            "_def(_sp,'availWidth',function(){return " + p.screenW + ";},'availWidth');" +
            "_def(_sp,'availHeight',function(){return " + (p.screenH - 48) + ";},'availHeight');" +
            "_def(_sp,'colorDepth',function(){return 24;},'colorDepth');" +
            "_def(_sp,'pixelDepth',function(){return 24;},'pixelDepth');" +
            "_def(window,'devicePixelRatio',function(){return " + dpr + ";},'devicePixelRatio');" +
            "if(!window.chrome){" +
            "window.chrome={" +
            "runtime:{id:undefined,connect:_mk(function(){},'connect'),sendMessage:_mk(function(){},'sendMessage'),onMessage:{addListener:_mk(function(){},'addListener')}}," +
            "loadTimes:_mk(function(){return{requestTime:0,startLoadTime:0,commitLoadTime:0,finishDocumentLoadTime:0,finishLoadTime:0,firstPaintTime:0,navigationType:'Other',wasFetchedViaSpdy:false,wasNpnNegotiated:false,npnNegotiatedProtocol:'',wasAlternateProtocolAvailable:false,connectionInfo:'http/1.1'};},'loadTimes')," +
            "csi:_mk(function(){return{startE:Date.now(),onloadT:Date.now(),pageT:0,tran:15};},'csi')," +
            "app:{isInstalled:false,getDetails:_mk(function(){},'getDetails'),getIsInstalled:_mk(function(){},'getIsInstalled'),installState:_mk(function(){},'installState'),runningState:_mk(function(){return 'cannot_run';},'runningState')},tabs:{}" +
            "};}" +
            "_def(_np,'plugins',function(){var a=[{name:'Chrome PDF Plugin',filename:'internal-pdf-viewer',description:'Portable Document Format'},{name:'Chrome PDF Viewer',filename:'mhjfbmdgcfjbbpaeojofohoefgiehjai',description:''}];a.refresh=function(){};return a;},'plugins');" +
            "try{" +
            "var _gp1=WebGLRenderingContext.prototype.getParameter;" +
            "WebGLRenderingContext.prototype.getParameter=_mk(function(param){if(param===0x9245)return '" + safeVendor + "';if(param===0x9246)return '" + safeRenderer + "';return _gp1.apply(this,arguments);},'getParameter');" +
            "if(window.WebGL2RenderingContext){var _gp2=WebGL2RenderingContext.prototype.getParameter;WebGL2RenderingContext.prototype.getParameter=_mk(function(param){if(param===0x9245)return '" + safeVendor + "';if(param===0x9246)return '" + safeRenderer + "';return _gp2.apply(this,arguments);},'getParameter');}" +
            "}catch(e){}" +
            "try{" +
            "var _td=HTMLCanvasElement.prototype.toDataURL;" +
            "HTMLCanvasElement.prototype.toDataURL=_mk(function(){try{if(this.width>0&&this.height>0){var tmp=document.createElement('canvas');tmp.width=this.width;tmp.height=this.height;var tc=tmp.getContext('2d');if(tc){tc.drawImage(this,0,0);var d=tc.getImageData(0,0,Math.min(8,tmp.width),Math.min(8,tmp.height));if(d&&d.data.length>4){d.data[" + canvasCh + "]=(d.data[" + canvasCh + "]^" + canvasXor + ");tc.putImageData(d,0,0);return _td.apply(tmp,arguments);}}}}catch(e){}return _td.apply(this,arguments);},'toDataURL');" +
            "}catch(e){}" +
            "try{" +
            "var _dp=typeof Document!=='undefined'?Document.prototype:document;" +
            "_def(_dp,'hidden',function(){return false;},'hidden');" +
            "_def(_dp,'webkitHidden',function(){return false;},'webkitHidden');" +
            "_def(_dp,'visibilityState',function(){return 'visible';},'visibilityState');" +
            "document.hasFocus=_mk(function(){return true;},'hasFocus');" +
            "var _wal=window.addEventListener;window.addEventListener=_mk(function(t,l,o){if(t==='visibilitychange'||t==='webkitvisibilitychange'||t==='pagehide')return;return _wal.call(this,t,l,o);},'addEventListener');" +
            "var _dal=document.addEventListener;document.addEventListener=_mk(function(t,l,o){if(t==='visibilitychange'||t==='webkitvisibilitychange'||t==='pagehide')return;return _dal.call(this,t,l,o);},'addEventListener');" +
            "}catch(e){}" +
            "try{" +
            "if(window.AudioBuffer&&AudioBuffer.prototype.getChannelData){var _acd=AudioBuffer.prototype.getChannelData;AudioBuffer.prototype.getChannelData=_mk(function(){var r=_acd.apply(this,arguments);try{if(r&&r.length>0&&!r.__fp){Object.defineProperty(r,'__fp',{value:1,configurable:true});r[0]=r[0]+" + audioDelta + ";}}catch(e){}return r;},'getChannelData');}" +
            "}catch(e){}" +
            "}catch(ex){}" +
            "})();";
    }

    // Early anti-popup / focus-lock shield
    private static final String SCRIPT_EARLY_SHIELD =
        "(function(){\n" +
        "    var _es = Symbol.for('_ouo_es');\n" +
        "    if (window[_es]) return;\n" +
        "    window[_es] = 1;\n" +
        "    try {\n" +
        "        window.open = function() { return { closed: true, location: { href: 'about:blank' }, focus: function(){}, blur: function(){}, close: function(){} }; };\n" +
        "        var _origReplace = window.location.replace;\n" +
        "        window.location.replace = function(u) {\n" +
        "            if (!u) return;\n" +
        "            var s = (u + '').toLowerCase();\n" +
        "            if ((s.indexOf('/') === 0 && s.indexOf('//') !== 0) || s.indexOf('ouo.io') !== -1 || s.indexOf('ouo.press') !== -1 || s.indexOf('cloudflare.com') !== -1) {\n" +
        "                if (_origReplace) _origReplace.call(window.location, u);\n" +
        "                else window.location.href = u;\n" +
        "            }\n" +
        "        };\n" +
        "        window.addEventListener('click', function(e) {\n" +
        "            var t = e.target;\n" +
        "            while (t && t !== document) {\n" +
        "                if (t.tagName === 'A' && t.href) {\n" +
        "                    var h = (t.href + '').toLowerCase();\n" +
        "                    var allowA = (h.indexOf('ouo.io') !== -1 || h.indexOf('ouo.press') !== -1) && h.indexOf('/auth/') === -1 && h.indexOf('/rates') === -1;\n" +
        "                    if (!allowA && !(t.closest && (t.closest('#form-go') || t.closest('#form-captcha')))) {\n" +
        "                        e.preventDefault();\n" +
        "                        e.stopPropagation();\n" +
        "                        return false;\n" +
        "                    }\n" +
        "                }\n" +
        "                t = t.parentNode;\n" +
        "            }\n" +
        "        }, true);\n" +
        "        window.blurred = false;\n" +
        "        window.onblur = null;\n" +
        "    } catch(e){}\n" +
        "})();";

    // Zero-leak OUO script matching authentic OUO view-counting timing:
    // Page 1 (#form-captcha): wait for Adscore v-token + 2.5s timer unlock + Turnstile token -> submit naturally to /go/
    // Page 2 (#form-go): wait for genuine 3s countdown unlock -> mark STEP2 -> submit naturally to /xreallcygo/ -> destination
    private static final String SCRIPT_OUO =
        "(function(){\n" +
        "    var _oi = Symbol.for('_ouo_sc');\n" +
        "    if (window[_oi]) return;\n" +
        "    window[_oi] = 1;\n" +
        "\n" +
        "    var _emit = (function(){\n" +
        "        var _cd = console.debug.bind(console);\n" +
        "        return function(tag, val) {\n" +
        "            try { _cd('__OUO_BR__:' + tag + (val !== undefined ? ':' + val : '')); } catch(e){}\n" +
        "        };\n" +
        "    })();\n" +
        "\n" +
        "    var q = function(s, r) { return (r || document).querySelector(s); },\n" +
        "        D = function(id, r) { return (r || document).getElementById(id); },\n" +
        "        V = function(n, r) { var e = q('input[name=\"' + n + '\"]', r); return e ? e.value : ''; };\n" +
        "\n" +
        "    function isChallengePage() {\n" +
        "        try {\n" +
        "            var h = (location.hostname || '').toLowerCase();\n" +
        "            var p = (location.pathname || '').toLowerCase();\n" +
        "            var t = (document.title || '').toLowerCase();\n" +
        "            if (h.indexOf('cloudflare.com') !== -1 || p.indexOf('/cdn-cgi/') !== -1) return true;\n" +
        "            if (t.indexOf('just a moment') !== -1 || t.indexOf('attention required') !== -1) return true;\n" +
        "            if (q('#challenge-form, #turnstile-wrapper, script[src*=\"/cdn-cgi/challenge-platform/\"]')) return true;\n" +
        "            if (q('.g-recaptcha, .h-captcha')) return true;\n" +
        "        } catch(e){}\n" +
        "        return false;\n" +
        "    }\n" +
        "\n" +
        "    function stripAds() {\n" +
        "        try {\n" +
        "            document.querySelectorAll('iframe[src*=\"pubadx\"],iframe[src*=\"runative\"],iframe[src*=\"weedsyearday\"],iframe[src*=\"srvqk\"],iframe[src*=\"ads\"],iframe[src*=\"pop\"],ins.adsbygoogle,[id^=\"bg-ssp-\"],[id^=\"rn_ad_\"],.ads-overlay,.pop-overlay').forEach(function(e){ try { e.remove(); } catch(ex){} });\n" +
        "            document.querySelectorAll('div,section,aside').forEach(function(e){\n" +
        "                try {\n" +
        "                    var s = getComputedStyle(e);\n" +
        "                    if (s.position === 'fixed' && (s.zIndex === 'auto' ? 0 : +s.zIndex) >= 9990 && e.offsetWidth > innerWidth * 0.5 && e.offsetHeight > innerHeight * 0.4) {\n" +
        "                        e.remove();\n" +
        "                    }\n" +
        "                } catch(ex){}\n" +
        "            });\n" +
        "            document.documentElement.style.overflow = '';\n" +
        "            if (document.body) document.body.style.overflow = '';\n" +
        "        } catch(e){}\n" +
        "    }\n" +
        "\n" +
        "    try { window.blurred = false; window.onblur = null; setInterval(function(){ window.blurred = false; }, 300); } catch(e){}\n" +
        "\n" +
        "    var pageStartMs = Date.now();\n" +
        "    var destSent = false, step1Sent = false, step2Sent = false, pollTimer = null, waitCapLogged = false, waitAdscoreLogged = false, waitStep2Logged = false;\n" +
        "\n" +
        "    function checkDestination() {\n" +
        "        if (destSent) return true;\n" +
        "        var h = (location.href || '').toLowerCase();\n" +
        "        if (h && h !== 'about:blank' && h.indexOf('ouo.io') === -1 && h.indexOf('ouo.press') === -1 && h.indexOf('cloudflare') === -1 && h.indexOf('google.') === -1 && h.indexOf('recaptcha') === -1 && h.indexOf('hcaptcha') === -1) {\n" +
        "            destSent = true;\n" +
        "            if (pollTimer) { clearInterval(pollTimer); pollTimer = null; }\n" +
        "            _emit('DEST', location.href);\n" +
        "            return true;\n" +
        "        }\n" +
        "        return false;\n" +
        "    }\n" +
        "\n" +
        "    function clickButtonAndSubmit(btn, form) {\n" +
        "        try { btn.focus(); } catch(e){}\n" +
        "        try { btn.dispatchEvent(new MouseEvent('mouseover', {bubbles: true, cancelable: true, view: window})); } catch(e){}\n" +
        "        try { btn.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window})); } catch(e){}\n" +
        "        try { btn.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window})); } catch(e){}\n" +
        "        try { btn.click(); } catch(e){\n" +
        "            try { HTMLFormElement.prototype.submit.call(form); } catch(ex){}\n" +
        "        }\n" +
        "    }\n" +
        "\n" +
        "    function pollFlow() {\n" +
        "        try {\n" +
        "            if (checkDestination()) return;\n" +
        "            stripAds();\n" +
        "            if (isChallengePage()) {\n" +
        "                if (!waitCapLogged) { waitCapLogged = true; _emit('STATUS', 'Challenge/Captcha: complete manually'); }\n" +
        "                return;\n" +
        "            }\n" +
        "\n" +
        "            // Step 2 Page (/go/<slug> -> 3s countdown -> Get Link)\n" +
        "            var f2 = D('form-go');\n" +
        "            if (f2 && !step2Sent) {\n" +
        "                var b2 = D('btn-main', f2) || D('btn-main');\n" +
        "                var tmr = D('timer');\n" +
        "                var ready2 = b2 && !b2.disabled && !b2.classList.contains('disabled') && (!tmr || tmr.textContent.trim() === '0' || (Date.now() - pageStartMs) >= 3200);\n" +
        "                if (!ready2) {\n" +
        "                    if (!waitStep2Logged) { waitStep2Logged = true; _emit('STATUS', 'OUO Step 2: Waiting 3s timer...'); }\n" +
        "                    return;\n" +
        "                }\n" +
        "                step2Sent = true;\n" +
        "                if (pollTimer) { clearInterval(pollTimer); pollTimer = null; }\n" +
        "                _emit('STATUS', 'OUO Step 2: Clicking Get Link...');\n" +
        "                _emit('STEP2');\n" +
        "                setTimeout(function(){\n" +
        "                    clickButtonAndSubmit(b2, f2);\n" +
        "                }, 350 + Math.floor(Math.random() * 350));\n" +
        "                return;\n" +
        "            }\n" +
        "\n" +
        "            // Step 1 Page (/<slug> -> Adscore + 2.5s timer + Turnstile -> /go/<slug>)\n" +
        "            var f1 = D('form-captcha');\n" +
        "            if (!f1 || step1Sent) return;\n" +
        "            var b1 = D('btn-main', f1) || D('btn-main');\n" +
        "            var vtok = V('v-token', f1);\n" +
        "            var elapsed = Date.now() - pageStartMs;\n" +
        "            if ((!vtok || vtok === 'vm') && elapsed < 6500) {\n" +
        "                if (!waitAdscoreLogged) { waitAdscoreLogged = true; _emit('STATUS', 'OUO Step 1: Verifying Adscore...'); }\n" +
        "                return;\n" +
        "            }\n" +
        "            if (b1 && (b1.disabled || b1.classList.contains('disabled')) && elapsed < 4000) {\n" +
        "                return;\n" +
        "            }\n" +
        "            var hasTsWidget = !!q('.cf-turnstile, input[name=\"cf-turnstile-response\"], #x-token', f1);\n" +
        "            var xEl = D('x-token');\n" +
        "            var tsVal = V('cf-turnstile-response', f1) || '';\n" +
        "            var tok = (xEl && xEl.value) || tsVal || '';\n" +
        "            if (hasTsWidget && (!tok || tok.length < 10)) {\n" +
        "                if (!waitCapLogged) { waitCapLogged = true; _emit('STATUS', 'OUO Step 1: Waiting Turnstile...'); }\n" +
        "                return;\n" +
        "            }\n" +
        "            if (xEl && !xEl.value && tsVal) { xEl.value = tsVal; }\n" +
        "            if (b1) { b1.classList.remove('disabled'); b1.disabled = false; }\n" +
        "            step1Sent = true;\n" +
        "            if (pollTimer) { clearInterval(pollTimer); pollTimer = null; }\n" +
        "            _emit('STATUS', 'OUO Step 1: Clicking Continue...');\n" +
        "            setTimeout(function(){\n" +
        "                clickButtonAndSubmit(b1, f1);\n" +
        "            }, 300 + Math.floor(Math.random() * 350));\n" +
        "        } catch(e){}\n" +
        "    }\n" +
        "\n" +
        "    pollFlow();\n" +
        "    pollTimer = setInterval(pollFlow, 350);\n" +
        "})();";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isRotating = false;
    private boolean isDestinationTriggering = false;
    private boolean isAutoReloading = false;
    private boolean isResetting = false;
    private boolean isHandlingError = false;
    private volatile boolean isStep2Submitted = false;
    private volatile long ignoreDestUntilMs = 0L;
    private String currentIp = "...";
    private String previousIp = "";

    // 120-second Watchdog Timer
    private final Runnable watchdogRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isRotating && !isDestinationTriggering && !isResetting) {
                mainHandler.post(() -> {
                    tvStatus.setTextColor(Color.parseColor("#FF5722"));
                    tvStatus.setText("Watchdog: timeout! Rotating IP...");
                    triggerRogueRedirectReset("timeout_120s");
                });
            }
        }
    };

    private void armWatchdog() {
        mainHandler.removeCallbacks(watchdogRunnable);
        mainHandler.postDelayed(watchdogRunnable, 120000);
    }

    private void disarmWatchdog() {
        mainHandler.removeCallbacks(watchdogRunnable);
    }

    private void handleJsBridgeEvent(String payload) {
        if (payload == null) return;
        if (payload.startsWith("DEST:")) {
            checkAndHandleDestination(payload.substring("DEST:".length()));
        } else if (payload.equals("STEP2")) {
            isStep2Submitted = true;
            mainHandler.post(() -> {
                if (!isRotating && !isDestinationTriggering && !isResetting) {
                    armWatchdog();
                    tvStatus.setTextColor(Color.parseColor("#00E676"));
                    tvStatus.setText("Step 2 Submitted -> Awaiting Destination...");
                }
            });
        } else if (payload.startsWith("STATUS:")) {
            String msg = payload.substring("STATUS:".length());
            mainHandler.post(() -> {
                if (!isRotating && !isDestinationTriggering && !isResetting) {
                    armWatchdog();
                    tvStatus.setTextColor(Color.parseColor("#00E676"));
                    tvStatus.setText(msg);
                }
            });
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnAirplane = findViewById(R.id.btn_airplane);
        btnReload = findViewById(R.id.btn_reload);
        tvStatus = findViewById(R.id.tv_status);
        tvIp = findViewById(R.id.tv_ip);
        progressBar = findViewById(R.id.progress_bar);
        webView = findViewById(R.id.webview);

        webView.setBackgroundColor(Color.WHITE);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        try {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "OUO:WakeLock");
                wakeLock.acquire();
            }
        } catch (Exception ignored) {}

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccess(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);

        if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
            WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, Collections.emptySet());
        }

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @SuppressLint("WebViewClientOnReceivedSslError")
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.proceed();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                boolean isMain = request != null && request.isForMainFrame();
                String u = request != null && request.getUrl() != null ? request.getUrl().toString() : "";
                return handleUrl(u, isMain);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url, true);
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                if (request == null || request.getUrl() == null) return super.shouldInterceptRequest(view, request);
                String u = request.getUrl().toString();
                String lower = u.toLowerCase();
                String host = request.getUrl().getHost();
                if (host == null) return super.shouldInterceptRequest(view, request);
                host = host.toLowerCase();
                boolean isOuoPhase = !isStep2Submitted;
                boolean blockHere = isInterceptAdHost(host, lower) || (isOuoPhase && !isAllowedOuoSubresourceHost(host));
                if (blockHere) {
                    Map<String, String> hdrs = new HashMap<>();
                    hdrs.put("Access-Control-Allow-Origin", "*");
                    String accept = "";
                    try {
                        Map<String, String> rh = request.getRequestHeaders();
                        if (rh != null && rh.get("Accept") != null) accept = rh.get("Accept").toLowerCase();
                    } catch (Exception ignored) {}
                    if (accept.contains("text/html")) {
                        return new WebResourceResponse("text/html", "UTF-8", 200, "OK", hdrs, new ByteArrayInputStream(new byte[0]));
                    }
                    if (lower.endsWith(".css") || accept.contains("text/css")) {
                        return new WebResourceResponse("text/css", "UTF-8", 200, "OK", hdrs, new ByteArrayInputStream(new byte[0]));
                    }
                    byte[] okJs = (host.contains("googlesyndication.com"))
                        ? "(function(){window.adsbygoogle=window.adsbygoogle||[];})();".getBytes(StandardCharsets.UTF_8)
                        : "/* ok */".getBytes(StandardCharsets.UTF_8);
                    return new WebResourceResponse("application/javascript", "UTF-8", 200, "OK", hdrs, new ByteArrayInputStream(okJs));
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
                if (url == null || url.equals("about:blank")) return;

                view.evaluateJavascript(currentSpoofJs, null);
                String lower = url.toLowerCase();
                if (lower.contains("/cdn-cgi/") || lower.contains("challenges.cloudflare.com")) {
                    tvStatus.setTextColor(Color.parseColor("#FFA500"));
                    tvStatus.setText("Cloudflare Check (complete manually)");
                    armWatchdog();
                    return;
                }
                if (lower.contains("google.com/search") || lower.contains("google.co.in/search") || lower.contains("koekke.net")) {
                    triggerSearchGateReload();
                    return;
                }
                if (lower.contains("ouo.io") || lower.contains("ouo.press")) {
                    // Only reset Step 2 flag on fresh slug entry, never mid-POST on /xreallcygo/ or /go/
                    if (!lower.contains("/xreallcygo/") && !lower.contains("/go/")) {
                        isStep2Submitted = false;
                    }
                    view.evaluateJavascript(SCRIPT_EARLY_SHIELD, null);
                    view.evaluateJavascript(SCRIPT_OUO, null);
                } else if (isStep2Submitted && isDestinationUrl(url)) {
                    tvStatus.setTextColor(Color.parseColor("#00E676"));
                    tvStatus.setText("Opening Destination...");
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                if (url == null || url.equals("about:blank")) return;

                view.evaluateJavascript(currentSpoofJs, null);
                String lower = url.toLowerCase();
                if (lower.contains("/cdn-cgi/") || lower.contains("challenges.cloudflare.com")) {
                    tvStatus.setTextColor(Color.parseColor("#FFA500"));
                    tvStatus.setText("Cloudflare Check (complete manually)");
                    return;
                }
                if (isStep2Submitted && checkAndHandleDestination(url)) return;
                if (isKnownRogueAdUrl(url)) return;

                if (lower.contains("ouo.io") || lower.contains("ouo.press")) {
                    view.evaluateJavascript(SCRIPT_EARLY_SHIELD, null);
                    view.evaluateJavascript(SCRIPT_OUO, null);
                }
                armWatchdog();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame()) {
                    handleConnectionError();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                try {
                    WebView.HitTestResult hr = view.getHitTestResult();
                    if (hr != null && hr.getExtra() != null && isStep2Submitted && isDestinationUrl(hr.getExtra())) {
                        checkAndHandleDestination(hr.getExtra());
                    }
                } catch (Exception ignored) {}
                return false;
            }

            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                if (consoleMessage != null && consoleMessage.message() != null) {
                    String msg = consoleMessage.message();
                    if (msg.startsWith("__OUO_BR__:")) {
                        handleJsBridgeEvent(msg.substring("__OUO_BR__:".length()));
                        return true;
                    }
                }
                return super.onConsoleMessage(consoleMessage);
            }

            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                progressBar.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
                String curUrl = view.getUrl();
                if (newProgress >= 15 && curUrl != null && !curUrl.equals("about:blank")) {
                    view.evaluateJavascript(currentSpoofJs, null);
                    String lower = curUrl.toLowerCase();
                    if ((lower.contains("ouo.io") || lower.contains("ouo.press")) &&
                        !lower.contains("/cdn-cgi/") && !lower.contains("challenges.cloudflare.com")) {
                        view.evaluateJavascript(SCRIPT_EARLY_SHIELD, null);
                        view.evaluateJavascript(SCRIPT_OUO, null);
                    }
                }
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                result.confirm();
                return true;
            }
        });

        btnAirplane.setOnClickListener(v -> startAirplaneReset());
        btnReload.setOnClickListener(v -> refreshIpAndLoad(true));

        checkRootAccess();
        startKeepAliveService();
        refreshIpAndLoad(true);
    }

    private void startKeepAliveService() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                }
            }
            ContextCompat.startForegroundService(this, new Intent(this, KeepAliveService.class));
        } catch (Exception ignored) {}
    }

    private void checkRootAccess() {
        new Thread(() -> {
            try {
                String pkg = getPackageName();
                runRootCommand("dumpsys deviceidle whitelist +" + pkg + "; cmd appops set " + pkg + " RUN_IN_BACKGROUND allow; cmd appops set " + pkg + " RUN_ANY_IN_BACKGROUND allow");
            } catch (Exception ignored) {}
        }).start();
    }

    private boolean isHostOrSubdomain(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    private boolean isAllowedOuoSubresourceHost(String host) {
        if (host == null || host.isEmpty()) return false;
        return isHostOrSubdomain(host, "ouo.io") ||
               isHostOrSubdomain(host, "ouo.press") ||
               isHostOrSubdomain(host, "adsco.re") ||
               isHostOrSubdomain(host, "adscore.com") ||
               isHostOrSubdomain(host, "cloudflare.com") ||
               isHostOrSubdomain(host, "cloudflareinsights.com") ||
               isHostOrSubdomain(host, "fonts.googleapis.com") ||
               isHostOrSubdomain(host, "fonts.gstatic.com") ||
               isHostOrSubdomain(host, "googletagmanager.com") ||
               isHostOrSubdomain(host, "google-analytics.com") ||
               isHostOrSubdomain(host, "analytics.google.com") ||
               isHostOrSubdomain(host, "recaptcha.net") ||
               isHostOrSubdomain(host, "hcaptcha.com") ||
               host.equals("www.google.com") ||
               host.equals("www.gstatic.com") ||
               isHostOrSubdomain(host, "gstatic.com");
    }

    private boolean isInterceptAdHost(String host, String lowerUrl) {
        if (host == null || host.isEmpty()) return false;
        if (isHostOrSubdomain(host, "weedsyearday.com") ||
            isHostOrSubdomain(host, "pubadx.one") ||
            isHostOrSubdomain(host, "srvqk.com") ||
            isHostOrSubdomain(host, "displayvertising.com") ||
            isHostOrSubdomain(host, "hifrqtlxje.com") ||
            isHostOrSubdomain(host, "xyowqtdc.com") ||
            isHostOrSubdomain(host, "runative-syndicate.com") ||
            isHostOrSubdomain(host, "googlesyndication.com") ||
            isHostOrSubdomain(host, "omg10.com") ||
            isHostOrSubdomain(host, "popads.net") ||
            isHostOrSubdomain(host, "adsterra.com") ||
            isHostOrSubdomain(host, "monetag.com") ||
            isHostOrSubdomain(host, "propellerads.com") ||
            isHostOrSubdomain(host, "hilltopads.net") ||
            isHostOrSubdomain(host, "clickadu.com") ||
            isHostOrSubdomain(host, "exoclick.com") ||
            isHostOrSubdomain(host, "adtrue.com") ||
            isHostOrSubdomain(host, "doubleclick.net") ||
            isHostOrSubdomain(host, "dd133.com") ||
            isHostOrSubdomain(host, "fedoq.com") ||
            isHostOrSubdomain(host, "adsboosters.xyz") ||
            isHostOrSubdomain(host, "diapsidbuchloe.com") ||
            isHostOrSubdomain(host, "emperydefogs.com") ||
            isHostOrSubdomain(host, "llvpn.com") ||
            isHostOrSubdomain(host, "luugy.com") ||
            isHostOrSubdomain(host, "hai8g.com")) {
            return true;
        }
        return host.endsWith("cloudfront.net") && (lowerUrl.contains("mfjgd=") || lowerUrl.contains("uwechat") || lowerUrl.contains("rwechat") || host.startsWith("d34gjfm75zhp78.") || host.startsWith("d3mzokty951c5w."));
    }

    private boolean isKnownRogueAdUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        if (lower.contains("ouo.io") || lower.contains("ouo.press") ||
            lower.contains("adsco.re") || lower.contains("adscore.com") ||
            lower.contains("cloudflare.com") || lower.contains("/cdn-cgi/")) {
            return false;
        }
        return lower.contains("weedsyearday.com") ||
               lower.contains("pubadx.one") ||
               lower.contains("srvqk.com") ||
               lower.contains("displayvertising.com") ||
               lower.contains("hifrqtlxje.com") ||
               lower.contains("xyowqtdc.com") ||
               lower.contains("runative-syndicate.com") ||
               lower.contains("d3mzokty951c5w.cloudfront.net") ||
               lower.contains("omg10.com") ||
               lower.contains("popads") ||
               lower.contains("adsterra") ||
               lower.contains("monetag") ||
               lower.contains("propellerads") ||
               lower.contains("hilltopads") ||
               lower.contains("clickadu") ||
               lower.contains("exoclick") ||
               lower.contains("adtrue") ||
               lower.contains("doubleclick") ||
               lower.contains("bet365") ||
               lower.contains("1xbet") ||
               lower.contains("trafficjunky") ||
               lower.contains("dd133.com") ||
               lower.contains("fedoq.com") ||
               lower.contains("adsboosters.xyz") ||
               lower.contains("diapsidbuchloe") ||
               lower.contains("emperydefogs") ||
               lower.contains("llvpn.com") ||
               lower.contains("luugy.com") ||
               lower.contains("hai8g.com");
    }

    private boolean isDestinationUrl(String url) {
        if (url == null || url.isEmpty() || url.equals("about:blank")) return false;
        String lower = url.toLowerCase();
        if (lower.contains("ouo.io") || lower.contains("ouo.press")) return false;
        if (lower.contains("challenges.cloudflare.com") || lower.contains("cloudflare.com") || lower.contains("/cdn-cgi/")) return false;
        if (lower.contains("recaptcha.net") || lower.contains("hcaptcha.com")) return false;
        if (isKnownRogueAdUrl(url)) return false;
        if (lower.contains("google.com/search") || lower.contains("google.co.in/search") || lower.contains("koekke.net")) return false;
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private boolean handleUrl(String url, boolean isMainFrame) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        if (lower.startsWith("about:") || lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("blob:")) {
            return false;
        }
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return true;
        }

        String host = "";
        try {
            String h = Uri.parse(url).getHost();
            if (h != null) host = h.toLowerCase();
        } catch (Exception ignored) {}

        if (isHostOrSubdomain(host, "ouo.io") || isHostOrSubdomain(host, "ouo.press") ||
            isHostOrSubdomain(host, "cloudflare.com") || isHostOrSubdomain(host, "hcaptcha.com") ||
            isHostOrSubdomain(host, "recaptcha.net") || isHostOrSubdomain(host, "gstatic.com")) {
            return false;
        }

        if (lower.contains("google.com/search") || lower.contains("google.co.in/search") || lower.contains("koekke.net")) {
            triggerSearchGateReload();
            return true;
        }

        if (isKnownRogueAdUrl(url)) {
            return true;
        }

        // Before Step 2 submission, any external domain navigation is an ad hijack -> block!
        if (!isStep2Submitted) {
            return true;
        }

        if (isMainFrame && isDestinationUrl(url)) {
            checkAndHandleDestination(url);
            return false;
        }

        return !isMainFrame;
    }

    private synchronized void triggerSearchGateReload() {
        if (isRotating || isAutoReloading || isResetting || isDestinationTriggering) return;
        isAutoReloading = true;

        mainHandler.post(() -> {
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Search Gate! Auto Refreshing...");
            Toast.makeText(MainActivity.this, "Search Gate Detected! Auto Refreshing...", Toast.LENGTH_SHORT).show();
            refreshIpAndLoad(true);
            mainHandler.postDelayed(() -> isAutoReloading = false, 3000);
        });
    }

    private synchronized void triggerRogueRedirectReset(String reason) {
        if (isRotating || isDestinationTriggering || isResetting) return;
        isResetting = true;
        disarmWatchdog();

        mainHandler.post(() -> {
            try {
                if (webView != null) {
                    webView.stopLoading();
                    webView.loadUrl("about:blank");
                }
            } catch (Exception ignored) {}
            wipeSession();
            tvStatus.setTextColor(Color.parseColor("#FF5252"));
            tvStatus.setText("Resetting & Rotating IP...");
            mainHandler.postDelayed(() -> {
                isResetting = false;
                startAirplaneReset();
            }, 1200);
        });
    }

    private synchronized boolean checkAndHandleDestination(String url) {
        if (!isDestinationUrl(url)) return false;
        if (isRotating || isDestinationTriggering || isResetting ||
            SystemClock.elapsedRealtime() < ignoreDestUntilMs) {
            return true;
        }
        isDestinationTriggering = true;
        disarmWatchdog();

        mainHandler.post(() -> {
            tvStatus.setTextColor(Color.parseColor("#00E676"));
            tvStatus.setText("Destination Reached! (Dwell 4s)");
            Toast.makeText(MainActivity.this, "Destination Reached! Rotating IP...", Toast.LENGTH_SHORT).show();

            mainHandler.postDelayed(() -> {
                if (webView != null) {
                    webView.stopLoading();
                    webView.loadUrl("about:blank");
                }
                isDestinationTriggering = false;
                wipeSession();
                startAirplaneReset();
            }, 4000);
        });
        return true;
    }

    private void handleConnectionError() {
        if (isHandlingError || isRotating || isResetting || isDestinationTriggering) return;
        isHandlingError = true;

        mainHandler.post(() -> {
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Waiting for 4G/5G Data...");
        });

        new Thread(() -> {
            for (int i = 0; i < 40; i++) {
                try { Thread.sleep(700); } catch (InterruptedException ignored) {}
                if (isInternetAvailable()) break;
            }
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            mainHandler.post(() -> {
                isHandlingError = false;
                if (!isRotating && !isResetting && !isDestinationTriggering && webView != null) {
                    webView.reload();
                }
            });
        }).start();
    }

    private void wipeSession() {
        try {
            CookieManager.getInstance().removeAllCookies(null);
            CookieManager.getInstance().flush();
            WebStorage.getInstance().deleteAllData();
            if (webView != null) {
                webView.stopLoading();
                webView.clearHistory();
                webView.clearCache(true);
                webView.clearFormData();
                webView.clearSslPreferences();
            }
        } catch (Exception ignored) {}
    }

    private void refreshIpAndLoad(boolean reloadWeb) {
        isStep2Submitted = false;
        ignoreDestUntilMs = SystemClock.elapsedRealtime() + 3000L;
        wipeSession();
        armWatchdog();
        rotateDeviceProfile();

        try {
            if (webView != null) {
                webView.getSettings().setUserAgentString(activeProfile.ua);
            }
        } catch (Exception ignored) {}

        if (reloadWeb && webView != null) {
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#29B6F6"));
            tvStatus.setText("Loading OUO...");
            webView.loadUrl(TARGET_URL);
        }

        new Thread(() -> {
            String ip = fetchPublicIp();
            mainHandler.post(() -> {
                currentIp = ip;
                tvIp.setText("IP: " + ip);
            });
        }).start();
    }

    private void startAirplaneReset() {
        if (isRotating) return;
        isRotating = true;
        isDestinationTriggering = false;
        isAutoReloading = false;
        isResetting = false;
        isHandlingError = false;
        disarmWatchdog();

        mainHandler.post(() -> {
            setButtonsEnabled(false);
            if (webView != null) {
                webView.stopLoading();
                webView.loadUrl("about:blank");
            }
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Airplane ON...");
        });

        new Thread(() -> {
            runRootCommand("cmd connectivity airplane-mode enable || settings put global airplane_mode_on 1");
            runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state true");

            try {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 16; i++) sb.append(Integer.toHexString(RANDOM.nextInt(16)));
                String newAid = sb.toString();
                runRootCommand("settings put secure android_id " + newAid + "; content call --uri content://settings/secure --method PUT_secure --arg android_id --extra value:s:" + newAid + "; rm -f /data/data/com.google.android.gms/shared_prefs/adid_settings.xml");
            } catch (Exception ignored) {}

            try { Thread.sleep(2500); } catch (InterruptedException ignored) {}

            mainHandler.post(() -> tvStatus.setText("Airplane OFF..."));
            runRootCommand("cmd connectivity airplane-mode disable || settings put global airplane_mode_on 0");
            runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state false");

            mainHandler.post(() -> tvStatus.setText("Connecting 4G/5G..."));
            boolean connected = false;
            for (int i = 0; i < 45; i++) {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                if (isInternetAvailable()) { connected = true; break; }
            }

            if (!connected) {
                mainHandler.post(() -> tvStatus.setText("Awaiting 4G/5G..."));
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            } else {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }

            String freshIp = fetchPublicIp();
            for (int ipRetry = 1; ipRetry <= 3; ipRetry++) {
                if (previousIp.isEmpty() || previousIp.equals("...") || previousIp.equals("Unknown") || !freshIp.equals(previousIp)) {
                    break;
                }
                final int retryNum = ipRetry;
                mainHandler.post(() -> tvStatus.setText("Same IP! Re-toggling Airplane (" + retryNum + "/3)..."));
                runRootCommand("cmd connectivity airplane-mode enable || settings put global airplane_mode_on 1");
                runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state true");
                try { Thread.sleep(2500); } catch (InterruptedException ignored) {}
                runRootCommand("cmd connectivity airplane-mode disable || settings put global airplane_mode_on 0");
                runRootCommand("am broadcast -a android.intent.action.AIRPLANE_MODE --ez state false");
                for (int i = 0; i < 40; i++) {
                    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                    if (isInternetAvailable()) break;
                }
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                freshIp = fetchPublicIp();
            }

            previousIp = freshIp;
            final String displayIp = freshIp;

            mainHandler.post(() -> {
                currentIp = displayIp;
                tvIp.setText("IP: " + displayIp);
                tvStatus.setText("Ready");
                setButtonsEnabled(true);
                isRotating = false;
                refreshIpAndLoad(true);
            });
        }).start();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnAirplane.setEnabled(enabled);
        btnReload.setEnabled(enabled);
    }

    private boolean isInternetAvailable() {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL("https://connectivitycheck.gstatic.com/generate_204").openConnection();
            conn.setRequestProperty("User-Agent", "Android");
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.connect();
            return conn.getResponseCode() == 204;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean runRootCommand(String command) {
        try {
            Process p = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(p.getOutputStream());
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            return (p.waitFor() == 0);
        } catch (Exception ignored) {
            return false;
        }
    }

    private String fetchPublicIp() {
        String[] endpoints = {
            "https://api.ipify.org",
            "https://icanhazip.com",
            "https://checkip.amazonaws.com"
        };
        for (String ep : endpoints) {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(ep).openConnection();
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                if (conn.getResponseCode() == 200) {
                    BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String ip = r.readLine();
                    r.close();
                    if (ip != null && !ip.trim().isEmpty()) return ip.trim();
                }
            } catch (Exception ignored) {}
        }
        return "Unknown";
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) webView.resumeTimers();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (webView != null) webView.resumeTimers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.resumeTimers();
    }

    @Override
    protected void onDestroy() {
        disarmWatchdog();
        if (isFinishing()) {
            try { stopService(new Intent(this, KeepAliveService.class)); } catch (Exception ignored) {}
        }
        try {
            if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            moveTaskToBack(true);
        }
    }
}
