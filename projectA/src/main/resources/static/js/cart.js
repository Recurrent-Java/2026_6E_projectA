/**
 * カート-+動作
 */

document.addEventListener('click', (e) => {
    const plusBtn = e.target.closest('.cart-plus');
    const minusBtn = e.target.closest('.cart-minus');

    if (!plusBtn && !minusBtn) return;

    // 押されたボタンが属する注文ブロック（.cart-order）を取得
    const orderBlock = e.target.closest('.cart-order');
    const qtySpan = orderBlock.querySelector('.cart-qty-value');
    let qty = parseInt(qtySpan.textContent, 10) || 1;

    if (plusBtn) {
        qty += 1;
    } else if (minusBtn && qty > 1) {
        // 1杯未満にはしない（削除は「注文取消」で行う想定）
        qty -= 1;
    }

    // 1. 画面上の数量を更新（上のボタン横と、下の明細欄の両方）
    qtySpan.textContent = qty;
    const summaryQtySpan = orderBlock.querySelector('.summary-qty-value');
    if (summaryQtySpan) summaryQtySpan.textContent = qty;

    // 2. この注文の「小計」を再計算（1杯あたりの金額 × 数量）
    const unitPrice = parseInt(orderBlock.querySelector('.unit-price').textContent, 10) || 0;
    const newSubtotal = unitPrice * qty;
    orderBlock.querySelector('.subtotal-value').textContent = newSubtotal;

    // 3. カート全体の「支払合計」を再計算
    let grandTotal = 0;
    document.querySelectorAll('.subtotal-value').forEach(sub => {
        grandTotal += parseInt(sub.textContent, 10) || 0;
    });
    const grandTotalSpan = document.querySelector('.grand-total-value');
    if (grandTotalSpan) grandTotalSpan.textContent = grandTotal;
});

document.addEventListener('DOMContentLoaded', () => {
    const confirmBtn = document.getElementById('confirmOrderBtn');
    if (!confirmBtn) return;

    confirmBtn.addEventListener('click', (e) => {
        const status = confirmBtn.getAttribute('data-allergy-status');

        if (status === 'MATCHED') {
            e.preventDefault();
            const matchModal = new bootstrap.Modal(document.getElementById('allergyMatchModal'));
            matchModal.show();
        } else if (status === 'UNREGISTERED') {
            e.preventDefault();
            const unregModal = new bootstrap.Modal(document.getElementById('allergyUnregisteredModal'));
            unregModal.show();
        }
        // status === 'NONE' の場合はそのままリンク先へ遷移します
    });
});