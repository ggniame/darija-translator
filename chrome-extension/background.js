chrome.runtime.onInstalled.addListener(() => {
  chrome.contextMenus.create({
    id: "translate-darija",
    title: "Translate to Darija",
    contexts: ["selection"]
  });
});

chrome.contextMenus.onClicked.addListener((info, tab) => {
  if (info.menuItemId !== "translate-darija") return;
  chrome.sidePanel.open({ tabId: tab.id });
  chrome.storage.session.set({ text: info.selectionText });
});