document.addEventListener("DOMContentLoaded", function () {

    const message = document.getElementById("maatanMessage");
    const button = document.getElementById("maatanButton");

    if (!message || !button) {
        return;
    }

    // 時間帯によって挨拶を変更
    const hour = new Date().getHours();

    if (hour >= 5 && hour < 11) {
        message.textContent = "おはよう！今日も元気にいこうね！";
    } else if (hour >= 11 && hour < 18) {
        message.textContent = "こんにちは！まーたんだよ！";
    } else {
        message.textContent = "こんばんは！今日もお疲れさま♡";
    }

    // まーたんのセリフ
    const messages = [
        "今日も麻辣湯を食べて元気いっぱい！",
        "きくらげのコリコリ食感が大好き！",
        "つまみ食いしてないもん！",
        "会いにきてくれてありがとう♡",
        "自分だけの一杯を作ってね！",
        "お腹すいたなぁ〜",
        "辛いものを食べすぎないでね！",
        "まーたんとお友だちになってくれる？",
        "今日はどんな具材にする？",
        "実はお昼寝も大好きなんだ〜",
        "また遊びにきてね！",
        "だいすき！♡"
    ];

    let lastIndex = -1;

    button.addEventListener("click", function () {

        let index;

        // 同じセリフが連続しないようにする
        do {
            index = Math.floor(Math.random() * messages.length);
        } while (index === lastIndex);

        message.textContent = messages[index];
        lastIndex = index;

        // クリック時のアニメーション
        button.classList.remove("maatan-jump");

        void button.offsetWidth;

        button.classList.add("maatan-jump");

    });

});

/* ========================================
   まーたんのおみくじ
======================================== */

document.addEventListener("DOMContentLoaded", function () {

    const button = document.getElementById("omikujiButton");
    const result = document.getElementById("omikujiResult");
    const icon = document.getElementById("omikujiIcon");

    if (!button || !result || !icon) {
        return;
    }

    // おみくじの内容
    const fortunes = [
        {
            fortune: "大吉",
            ingredient: "えび",
            message: "今日はとってもいいことがありそう！"
        },
        {
            fortune: "中吉",
            ingredient: "きくらげ",
            message: "コツコツ頑張るといいことがあるよ！"
        },
        {
            fortune: "小吉",
            ingredient: "白菜",
            message: "のんびり過ごすのも大切だよ♡"
        },
        {
            fortune: "吉",
            ingredient: "うずらの卵",
            message: "新しいことに挑戦してみよう！"
        },
        {
            fortune: "末吉",
            ingredient: "豆腐",
            message: "自分のペースで頑張ろうね！"
        },
        {
            fortune: "凶",
            ingredient: "もやし",
            message: "今日は無理せず、おいしい麻辣湯を食べよう♡"
        },
        {
            fortune: "超大吉",
            ingredient: "全部の具材",
            message: "すごい！まーたんもびっくり！最高の一日になりそう！"
        }
    ];

    button.addEventListener("click", function () {

        button.disabled = true;
        button.textContent = "占い中...";
        result.hidden = true;

        // おみくじを振る
        icon.classList.remove("omikuji-shake");

        void icon.offsetWidth;

        icon.classList.add("omikuji-shake");

        setTimeout(function () {

            // ランダムで運勢を選ぶ
            const index = Math.floor(
                Math.random() * fortunes.length
            );

            const selected = fortunes[index];

            document.getElementById("fortuneText")
                .textContent = selected.fortune;

            document.getElementById("luckyIngredient")
                .textContent = selected.ingredient;

            document.getElementById("fortuneMessage")
                .textContent = selected.message;

            result.hidden = false;

            button.disabled = false;
            button.textContent = "もう一度引く！";

        }, 600);

    });

});