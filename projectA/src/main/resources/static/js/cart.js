/**
 * 
 */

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