# Keep WebView JS interface
-keepclassmembers class com.hanz.management.WebViewManager$WebAppInterface {
    public *;
}
-keepattributes JavascriptInterface
