(function() {
    if (window.__HANZ_DOWNLOAD_INJECTED__) return;
    window.__HANZ_DOWNLOAD_INJECTED__ = true;

    document.addEventListener('click', function(e) {
        var link = e.target.closest('a');
        if (link && link.download) {
            var href = link.href;
            if (href && href.startsWith('blob:')) {
                e.preventDefault();
                fetch(href)
                    .then(function(r) { return r.blob(); })
                    .then(function(blob) {
                        var reader = new FileReader();
                        reader.onloadend = function() {
                            AndroidBridge.saveBlob(reader.result, link.download);
                        };
                        reader.readAsDataURL(blob);
                    })
                    .catch(function() {
                        AndroidBridge.downloadFailed();
                    });
            }
        }
    }, true);
})();
