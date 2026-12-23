
document.addEventListener("DOMContentLoaded", function () {

    /* ========================================
       共通処理
    ======================================== */

    const room = document.getElementById("maatanRoom");
    const message = document.getElementById("maatanMessage");
    const maatanButton = document.getElementById("maatanButton");

    const randomItem = array =>
        array[Math.floor(Math.random() * array.length)];

    let talkTimer;

    /* ========================================
       まーたんのセリフ
    ======================================== */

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

    const idleMessages = [
        "ねえねえ、今日も麻辣湯食べる？",
        "まーたん、お腹すいちゃった…",
        "きくらげのコリコリが大好き！",
        "今日はどんな具材にしようかな？",
        "お部屋に遊びに来てくれてありがとう♡",
        "ちょっとお散歩してくるね！",
        "お鍋はまーたんの宝物だよ！",
        "一緒に麻辣湯食べたいな〜",
        "ふぅ〜、ちょっと休憩！",
        "今日もいいことがありますように♡",
        "まーたんのこと、好き？",
        "また遊びに来てね♡"
    ];

    // 同じセリフが連続しないようにする
    function changeMessage(list) {
        if (!message) return;

        const candidates = list.filter(
            text => text !== message.textContent
        );

        message.textContent = randomItem(candidates);
    }

    /* ========================================
       時間帯による挨拶
    ======================================== */

    function updateGreeting() {
        if (!message) return;

        const hour = new Date().getHours();

        if (hour >= 5 && hour < 11) {
            message.textContent =
                "おはよう！今日も元気にいこうね！";

        } else if (hour >= 11 && hour < 18) {
            message.textContent =
                "こんにちは！まーたんだよ！";

        } else {
            message.textContent =
                "こんばんは！今日もお疲れさま♡";
        }
    }

    /* ========================================
       お部屋の明るさ
    ======================================== */

    function updateRoomTime() {
        if (!room) return;

        const hour = new Date().getHours();

        room.classList.remove(
            "morning", "day", "evening", "night"
        );

        if (hour >= 5 && hour < 10) {
            room.classList.add("morning");

        } else if (hour >= 10 && hour < 16) {
            room.classList.add("day");

        } else if (hour >= 16 && hour < 19) {
            room.classList.add("evening");

        } else {
            room.classList.add("night");
        }
    }

    /* ========================================
       ハートの演出
    ======================================== */

    function createHearts() {

        const colors = [
            "#e84455",
            "#f28aa8",
            "#b62d26",
            "#ffb6c1"
        ];

        const roomRect = room.getBoundingClientRect();
        const buttonRect = maatanButton.getBoundingClientRect();

        for (let i = 0; i < 7; i++) {

            const heart = document.createElement("span");

            heart.className = "maatan-heart";
            heart.textContent = i % 2 === 0 ? "♥" : "♡";
            heart.setAttribute("aria-hidden", "true");

            // まーたんの現在位置からハートを出す
            heart.style.left =
                (buttonRect.left - roomRect.left
                + buttonRect.width / 2
                + Math.random() * 40 - 20) + "px";

            heart.style.top =
                (buttonRect.top - roomRect.top
                + buttonRect.height * 0.3) + "px";

            heart.style.color = randomItem(colors);

            heart.style.fontSize =
                (15 + Math.random() * 15) + "px";

            heart.style.setProperty(
                "--heart-x",
                (Math.random() * 160 - 80) + "px"
            );

            heart.style.setProperty(
                "--heart-rotate",
                (Math.random() * 60 - 30) + "deg"
            );

            heart.style.animationDelay =
                (i * 0.07) + "s";

            heart.style.animationFillMode = "both";

            room.appendChild(heart);

            // アニメーション終了後に削除
            setTimeout(() => heart.remove(), 2100);
        }
    }

    /* ========================================
       まーたんとのおしゃべり
    ======================================== */

    if (room && message && maatanButton) {

        maatanButton.addEventListener("click", function () {

            // お散歩を停止
            room.classList.add("is-talking");

            // セリフを変更
            changeMessage(messages);

            // ハートを表示
            createHearts();

            // 連続クリック時はタイマーをリセット
            clearTimeout(talkTimer);

            // 5秒後にお散歩を再開
            talkTimer = setTimeout(function () {
                room.classList.remove("is-talking");
            }, 5000);

        });

        // 15秒ごとにひとりごと
        setInterval(function () {

            if (!room.classList.contains("is-talking")) {
                changeMessage(idleMessages);
            }

        }, 15000);
    }

    /* ========================================
       初期表示
    ======================================== */

    updateGreeting();
    updateRoomTime();

    // 1分ごとにお部屋の明るさを確認
    if (room) {
        setInterval(updateRoomTime, 60000);
    }

    /* ========================================
       まーたんのおみくじ
    ======================================== */

    const omikujiButton =
        document.getElementById("omikujiButton");

    const result =
        document.getElementById("omikujiResult");

    const icon =
        document.getElementById("omikujiIcon");

    const fortuneText =
        document.getElementById("fortuneText");

    const luckyIngredient =
        document.getElementById("luckyIngredient");

    const fortuneMessage =
        document.getElementById("fortuneMessage");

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

    if (
        omikujiButton && result && icon &&
        fortuneText && luckyIngredient && fortuneMessage
    ) {

        omikujiButton.addEventListener("click", function () {

            omikujiButton.disabled = true;
            omikujiButton.textContent = "占い中...";
            result.hidden = true;

            // おみくじを振る
            icon.classList.remove("omikuji-shake");
            void icon.offsetWidth;
            icon.classList.add("omikuji-shake");

            setTimeout(function () {

                const selectedFortune = randomItem(fortunes);

                fortuneText.textContent =
                    selectedFortune.fortune;

                luckyIngredient.textContent =
                    randomItem(ingredients);

                fortuneMessage.textContent =
                    selectedFortune.message;

                // 結果を表示
                result.hidden = false;

                omikujiButton.disabled = false;
                omikujiButton.textContent = "もう一度引く！";

                icon.classList.remove("omikuji-shake");

            }, 600);

        });
    }

});
