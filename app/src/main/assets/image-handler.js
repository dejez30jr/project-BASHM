(function() {
    if (window.__HANZ_IMAGE_HANDLER__) return;
    window.__HANZ_IMAGE_HANDLER__ = true;

    var pendingImages = {};

    function createPlaceholderLogo(img) {
        var svg = 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><rect fill="%231e3a5f" rx="8" height="64" width="64"/><text y="42" x="50%" text-anchor="middle" font-size="18" fill="white" font-weight="bold">HM</text></svg>';
        img.src = svg;
        img.style.display = 'block';
        img.style.visibility = 'visible';
        img.style.opacity = '1';
    }

    window.hanzLoadImage = function(base64, mimeType, originalUrl) {
        var imgs = document.querySelectorAll('img[src="' + originalUrl + '"]');
        if (imgs.length === 0) {
            imgs = document.querySelectorAll('img[src*="hm-logo"]');
        }
        
        imgs.forEach(function(img) {
            img.src = 'data:' + mimeType + ';base64,' + base64;
            img.style.display = 'block';
            img.style.visibility = 'visible';
            img.style.opacity = '1';
        });
        
        delete pendingImages[originalUrl];
    };

    function forceLoadLogo() {
        var logos = document.querySelectorAll('img[src*="hm-logo"], img[alt="Logo"]');
        logos.forEach(function(img) {
            if (!img.src || img.dataset.hanzFixed) return;
            
            var originalSrc = img.src;
            if (pendingImages[originalSrc]) return;
            
            img.dataset.hanzFixed = '1';
            pendingImages[originalSrc] = true;

            if (typeof AndroidBridge !== 'undefined' && AndroidBridge.fetchImageToBase64) {
                AndroidBridge.fetchImageToBase64(originalSrc);
            } else {
                fallbackLoad(img, originalSrc);
            }
        });
    }

    function fallbackLoad(img, originalSrc) {
        var retries = 0;
        var maxRetries = 3;

        function tryLoad() {
            if (img.complete && img.naturalWidth > 0) {
                img.style.display = 'block';
                img.style.visibility = 'visible';
                return;
            }

            if (retries >= maxRetries) {
                createPlaceholderLogo(img);
                return;
            }
            retries++;

            var xhr = new XMLHttpRequest();
            xhr.open('GET', originalSrc, true);
            xhr.responseType = 'blob';

            xhr.onload = function() {
                if (xhr.status === 200 && xhr.response) {
                    var reader = new FileReader();
                    reader.onloadend = function() {
                        img.src = reader.result;
                        img.style.display = 'block';
                        img.style.visibility = 'visible';
                    };
                    reader.readAsDataURL(xhr.response);
                } else if (retries < maxRetries) {
                    setTimeout(tryLoad, 500 * retries);
                } else {
                    createPlaceholderLogo(img);
                }
            };

            xhr.onerror = function() {
                if (retries < maxRetries) {
                    setTimeout(tryLoad, 500 * retries);
                } else {
                    createPlaceholderLogo(img);
                }
            };

            xhr.timeout = 8000;
            xhr.send();
        }

        setTimeout(tryLoad, 200);
    }

    document.addEventListener('DOMContentLoaded', forceLoadLogo);
    
    var observer = new MutationObserver(forceLoadLogo);
    
    if (document.body) {
        observer.observe(document.body, { childList: true, subtree: true });
    }

    setTimeout(forceLoadLogo, 300);
    setTimeout(forceLoadLogo, 1000);
})();
