/**
 * productList
 */

document.addEventListener("DOMContentLoaded", function() {

    // 商品詳細モーダルを取得
    const modalElement =
        document.getElementById("ingredientDetailModal");

    const detailModal =
        new bootstrap.Modal(modalElement);

    // モーダル内の要素
    const modalImage =
        document.getElementById("modalImage");

    const modalName =
        document.getElementById("modalName");

    const modalComment =
        document.getElementById("modalComment");

    const modalCalories =
        document.getElementById("modalCalories");

    const modalAllergens =
        document.getElementById("modalAllergens");


    // 商品画像のクリックイベント
    document.querySelectorAll(".detail-trigger")
        .forEach(function(button) {

            button.addEventListener("click", function() {

                // クリックした商品の情報を取得
                const name = this.dataset.name;
                const image = this.dataset.image;
                const comment = this.dataset.comment;
                const calories = this.dataset.calories;
                const unit = this.dataset.unit;
                const allergens = this.dataset.allergens;

                // モーダルに商品情報を設定
                modalName.textContent = name;

                modalImage.src = image;
                modalImage.alt = name;

                modalComment.textContent =
                    comment || "";

                // カロリー情報を設定
                modalCalories.textContent =
                    calories ? calories + "kcal / " + unit : "未設定";

                modalAllergens.textContent =
                    allergens || "登録なし";

                // モーダルを表示
                detailModal.show();

            });

        });

});

// 具材の数量変更
document.addEventListener("click", function(event) {

    const minusButton = event.target.closest(".quantity-minus");
    const plusButton = event.target.closest(".quantity-plus");

    if (!minusButton && !plusButton) {
        return;
    }

    const quantityControl = event.target.closest(".quantity-control");
    const quantityInput = quantityControl.querySelector(".ingredient-quantity");

    let quantity = Number(quantityInput.value);

    // マイナスボタン
    if (minusButton && quantity > 0) {
        quantity--;
    }

    // プラスボタン
    if (plusButton) {
        quantity++;
    }

    quantityInput.value = quantity;
});
