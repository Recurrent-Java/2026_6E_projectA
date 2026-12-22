const loadingScreen = document.getElementById("loading");

// ローディング画面を表示
loadingScreen?.classList.remove("hidden");

// 読み込み完了から0.8秒後に非表示
function hideLoading() {
    setTimeout(() => {
        loadingScreen?.classList.add("hidden");
    }, 800);
}

if (document.readyState === "complete") {
    hideLoading();
} else {
    window.addEventListener("load", hideLoading);
}

// ブラウザの戻る・進むボタン対策
window.addEventListener("pageshow", (event) => {
    if (event.persisted) {
        loadingScreen?.classList.add("hidden");
    }
});

// 読み込みが長引いた場合の対策
setTimeout(() => {
    loadingScreen?.classList.add("hidden");
}, 10000);