/**
 * 共通エラーモーダル表示処理
 */
document.addEventListener("DOMContentLoaded", function () {

    // 共通エラーモーダルを取得
    const modalElement =
        document.getElementById("commonErrorModal");

    // エラーが存在しない場合は処理終了
    if (!modalElement) {
        return;
    }

    // Bootstrapモーダルを取得・生成
    const errorModal =
        bootstrap.Modal.getOrCreateInstance(modalElement);

    // エラーモーダルを表示
    errorModal.show();

});