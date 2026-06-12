document.addEventListener('DOMContentLoaded', () => {
  const autoButtons = document.querySelectorAll('.auto-login-btn');
  const usernameInput = document.querySelector('#username');
  const passwordInput = document.querySelector('#password');

  autoButtons.forEach(button => {
    button.addEventListener('click', () => {
      if (usernameInput) usernameInput.value = button.dataset.user || '';
      if (passwordInput) passwordInput.value = button.dataset.pass || '';
      if (usernameInput) usernameInput.focus();
    });
  });

  const openButtons = document.querySelectorAll('.info-trigger');
  const closeButtons = document.querySelectorAll('.modal-close');

  openButtons.forEach(button => {
    button.addEventListener('click', () => {
      const target = document.getElementById(button.dataset.modalTarget);
      if (target) target.hidden = false;
    });
  });

  closeButtons.forEach(button => {
    button.addEventListener('click', () => {
      const overlay = button.closest('.modal-overlay');
      if (overlay) overlay.hidden = true;
    });
  });

  document.querySelectorAll('.modal-overlay').forEach(overlay => {
    overlay.addEventListener('click', (event) => {
      if (event.target === overlay) overlay.hidden = true;
    });
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') {
      document.querySelectorAll('.modal-overlay').forEach(overlay => overlay.hidden = true);
    }
  });

  const scoreInputs = document.querySelectorAll('.global-score-input');
  const globalPreview = document.querySelector('#puntajeGlobalPreview');

  function updateGlobalPreview() {
    if (!globalPreview || scoreInputs.length === 0) return;

    let total = 0;
    let count = 0;

    scoreInputs.forEach(input => {
      const value = Number(input.value);
      if (!Number.isNaN(value) && input.value !== '') {
        const limitedValue = Math.min(300, Math.max(0, value));
        total += limitedValue;
        count++;
      }
    });

    globalPreview.textContent = count > 0 ? Math.round(total / count) : 'Automático';
  }

  scoreInputs.forEach(input => {
    input.addEventListener('input', updateGlobalPreview);
  });

  updateGlobalPreview();

});
