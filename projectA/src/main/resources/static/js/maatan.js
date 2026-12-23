document.addEventListener("DOMContentLoaded", function () {

    /* ========================================
       おしゃべりまーたん
    ======================================== */

    const message = document.getElementById("maatanMessage");
    const maatanButton = document.getElementById("maatanButton");

    if (message && maatanButton) {

        // 時間帯による挨拶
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
            "黒きくらげのコリコリ食感が大好き！",
            "つまみ食いしてないもん！",
            "会いにきてくれてありがとう♡",
            "自分だけの一杯を作ってね！",
            "お腹すいたなぁ〜",
            "ひよこかまぼこ、かわいいでしょ？",
            "まーたんとお友だちになってくれる？",
            "今日はどんな具材にする？",
            "実はお昼寝も大好きなんだ〜",
            "パンダブンモジャもおすすめだよ！",
            "ぶたまん、かわいくて食べられないよ〜",
            "また遊びにきてね！",
            "だいすき！♡"
        ];

        let lastIndex = -1;

        maatanButton.addEventListener("click", function () {

            let index;

            do {
                index = Math.floor(Math.random() * messages.length);
            } while (index === lastIndex);

            message.textContent = messages[index];
            lastIndex = index;

            // ジャンプアニメーション
            maatanButton.classList.remove("maatan-jump");

            void maatanButton.offsetWidth;

            maatanButton.classList.add("maatan-jump");

        });

    }

    /* ========================================
       まーたんのおみくじ
    ======================================== */

    const omikujiButton = document.getElementById("omikujiButton");
    const result = document.getElementById("omikujiResult");
    const icon = document.getElementById("omikujiIcon");

    if (!omikujiButton || !result || !icon) {
        return;
    }

    // 運勢とメッセージ
    const fortunes = [
        {
            fortune: "超大吉",
            message: "すごい！まーたんもびっくり！最高の一日になりそう♡"
        },
        {
            fortune: "大吉",
            message: "今日はとってもいいことがありそう！"
        },
        {
            fortune: "中吉",
            message: "コツコツ頑張るといいことがあるよ！"
        },
        {
            fortune: "小吉",
            message: "小さな幸せを見つけてみよう♡"
        },
        {
            fortune: "吉",
            message: "新しいことに挑戦してみよう！"
        },
        {
            fortune: "末吉",
            message: "焦らず自分のペースで頑張ろうね！"
        },
        {
            fortune: "凶",
            message: "今日は無理せず、ゆっくり休んでね♡"
        }
    ];

    /* ========================================
       ラッキー具材
    ======================================== */

    const ingredients = [

        // 野菜類
        "白菜",
        "チンゲン菜",
        "豆苗",
        "もやし",
        "れんこん",
        "姫タケノコ",
        "ヤングコーン",
        "パクチー",
        "じゃがいも",
        "ほうれん草",

        // 肉類
        "ラム肉",
        "豚肉",

        // 魚介類
        "イカ",
        "海老",

        // 練り物類
        "カニカマ",
        "ひよこかまぼこ",
        "蟹子包",
        "彩虹巻",

        // その他
        "ブンモジャ",
        "えのき",
        "しいたけ",
        "鴨の血",
        "うずらの卵",
        "目玉焼き",
        "湯葉",
        "揚げパン",
        "ぶたまん",
        "パンダブンモジャ",
        "黒きくらげ",
        "白きくらげ"

    ];

    /* ========================================
       おみくじボタン
    ======================================== */

    omikujiButton.addEventListener("click", function () {

        omikujiButton.disabled = true;
        omikujiButton.textContent = "占い中...";
        result.hidden = true;

        // おみくじを振るアニメーション
        icon.classList.remove("omikuji-shake");

        void icon.offsetWidth;

        icon.classList.add("omikuji-shake");

        setTimeout(function () {

            // 運勢をランダムに選択
            const selectedFortune = fortunes[
                Math.floor(Math.random() * fortunes.length)
            ];

            // ラッキー具材をランダムに選択
            const selectedIngredient = ingredients[
                Math.floor(Math.random() * ingredients.length)
            ];

            // 結果を表示
            document.getElementById("fortuneText")
                .textContent = selectedFortune.fortune;

            document.getElementById("luckyIngredient")
                .textContent = selectedIngredient;

            document.getElementById("fortuneMessage")
                .textContent = selectedFortune.message;

            result.hidden = false;

            omikujiButton.disabled = false;
            omikujiButton.textContent = "もう一度引く！";

        }, 600);

    });

});