const sourceEl = document.getElementById("source-text");
const outputEl = document.getElementById("output-text");
const translateBtn = document.getElementById("translate-btn");
const clearBtn = document.getElementById("clear-btn");
const copyBtn = document.getElementById("copy-btn");
const speakBtn = document.getElementById("speak-btn");
const charCountEl = document.getElementById("char-count");
const statusBadge = document.getElementById("status-badge");

function updateCharCount() {
  charCountEl.textContent = `${sourceEl.value.length} chars`;
}

sourceEl.addEventListener("input", updateCharCount);

clearBtn.addEventListener("click", () => {
  sourceEl.value = "";
  updateCharCount();
  outputEl.textContent = "Your translation will appear here.";
  outputEl.classList.add("empty");
});

copyBtn.addEventListener("click", async () => {
  if (outputEl.classList.contains("empty")) return;
  await navigator.clipboard.writeText(outputEl.textContent);
  copyBtn.textContent = "Copied!";
  setTimeout(() => (copyBtn.textContent = "Copy"), 1500);
});

speakBtn.addEventListener("click", () => {
  if (outputEl.classList.contains("empty")) return;
  const textToRead = outputEl.textContent;
  if (!textToRead || textToRead === "Translating...") return;
  speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(textToRead);
  utterance.lang = "ar";
  speechSynthesis.speak(utterance);
});

async function translate(text) {
  if (!text || !text.trim()) return;

  translateBtn.disabled = true;
  statusBadge.textContent = "Translating...";
  outputEl.textContent = "Translating...";
  outputEl.classList.remove("empty");

  try {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Authorization": "Basic " + btoa(USERNAME + ":" + PASSWORD)
      },
      body: JSON.stringify({ text })
    });

    if (!response.ok) {
      outputEl.textContent = "Error " + response.status;
      return;
    }

    const data = await response.json();
    outputEl.textContent = data.translation;
  } catch (e) {
    outputEl.textContent = "Server unreachable";
  } finally {
    translateBtn.disabled = false;
    statusBadge.textContent = "Ready";
  }
}

chrome.storage.session.get("text", ({ text }) => {
  if (text) {
    sourceEl.value = text;
    updateCharCount();
    translate(text);
  }
});

chrome.storage.onChanged.addListener((changes) => {
  if (changes.text) {
    sourceEl.value = changes.text.newValue;
    updateCharCount();
    translate(changes.text.newValue);
  }
});

translateBtn.addEventListener("click", () => translate(sourceEl.value));