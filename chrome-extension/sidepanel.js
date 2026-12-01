const source = document.getElementById("source");
const result = document.getElementById("result");

async function translate(text) {
  if (!text || !text.trim()) return;
  result.textContent = "Translating...";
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
      result.textContent = "Error " + response.status;
      return;
    }
    const data = await response.json();
    result.textContent = data.translation;
  } catch (e) {
    result.textContent = "Server unreachable";
  }
}

chrome.storage.session.get("text", ({ text }) => {
  if (text) {
    source.value = text;
    translate(text);
  }
});

chrome.storage.onChanged.addListener((changes) => {
  if (changes.text) {
    source.value = changes.text.newValue;
    translate(changes.text.newValue);
  }
});

document.getElementById("go").onclick = () => translate(source.value);
document.getElementById("speak").onclick = () => {
  const textToRead = result.textContent;
  if (!textToRead || textToRead === "Translating...") return;
  speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(textToRead);
  utterance.lang = "ar";
  speechSynthesis.speak(utterance);
};