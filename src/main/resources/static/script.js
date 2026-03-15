function initializeTailwind() {
}

let selectedCard = null;

function selectCard(card) {
  // Remove previous selection
  if (selectedCard && selectedCard !== card) {
    selectedCard.classList.remove("selected");
    const prevDot = selectedCard.querySelector(".selection-dot");
    if (prevDot) prevDot.classList.add("opacity-0", "scale-0");
  }

  // Toggle current
  if (selectedCard === card) {
    card.classList.remove("selected");
    const dot = card.querySelector(".selection-dot");
    if (dot) dot.classList.add("opacity-0", "scale-0");
    selectedCard = null;
  } else {
    card.classList.add("selected");
    const dot = card.querySelector(".selection-dot");
    if (dot) dot.classList.remove("opacity-0", "scale-0");
    selectedCard = card;
  }

  updateSelectionUI();
}

function updateSelectionUI() {
  const proceedBtn = document.getElementById("proceed-btn");
  const selectedNameEl = document.getElementById("selected-name");
  const selectedIconEl = document.getElementById("selected-icon");

  if (selectedCard) {
    const title = selectedCard.getAttribute("data-title");
    selectedNameEl.textContent = title;

    // Update icon based on card
    const icons = [
      "geometry.png",
      "endface.png",
      "edit-endface.png",
      "exfo.png",
    ];
    const index = Array.from(document.querySelectorAll("#cards > div")).indexOf(
      selectedCard,
    );
    selectedIconEl.innerHTML = `<img src=${icons[index]} alt="">`;
    selectedIconEl.classList.add("bg-emerald-500", "text-white");

    proceedBtn.disabled = false;
  } else {
    selectedNameEl.textContent = "None yet...";
    selectedIconEl.innerHTML = "❓";
    selectedIconEl.classList.remove("bg-emerald-500", "text-white");
    proceedBtn.disabled = true;
  }
}

function proceed() {
  if (!selectedCard) return;

  const title = selectedCard.getAttribute("data-title");

  // Beautiful confirmation animation
  const overlay = document.createElement("div");
  overlay.style.cssText = `
                position: fixed; inset: 0; background: rgba(0,0,0,0.9); 
                display: flex; align-items: center; justify-content: center;
                z-index: 9999; opacity: 0; transition: opacity 0.4s;
            `;
  overlay.innerHTML = `
                <div class="text-center">
                    <div class="text-8xl mb-8 animate-bounce">🚀</div>
                    <h2 class="text-5xl font-bold mb-2">You're going with</h2>
                    <p class="text-4xl text-emerald-400 font-semibold">${title}</p>
                    <p class="mt-8 text-zinc-400 text-xl">Redirecting in 2 seconds...</p>
                </div>
            `;
  document.body.appendChild(overlay);

  setTimeout(() => {
    overlay.style.opacity = "1";
  }, 10);

  setTimeout(() => {
    let path = title.toLowerCase();
    window.location.href = path
    overlay.style.opacity = "0";
    setTimeout(() => overlay.remove(), 600);
  }, 2200);
}

// Keyboard support (press 1-4)
document.addEventListener("keydown", (e) => {
  if (e.key >= "1" && e.key <= "4") {
    const cards = document.querySelectorAll("#cards > div");
    const index = parseInt(e.key) - 1;
    if (cards[index]) {
      selectCard(cards[index]);
    }
  }
});





