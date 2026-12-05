(function (Bellasprak, native) {
  'use strict';
  if (!native) return;

  var voices = [];
  var current;
  var nextId = 0;
  var events = new EventTarget();

  Bellasprak.android = {
    Utterance: function (text) { this.text = text; },
    getVoices: function () { return voices; },
    discoverVoices: function () { native.discoverVoices(); },
    addEventListener: events.addEventListener.bind(events),
    setVoices: function (list) {
      voices = list;
      events.dispatchEvent(new Event('voiceschanged'));
    },
    speak: function (utterance) {
      var id = String(++nextId);
      current = { id: id, utterance: utterance };
      native.speak(id, utterance.text, utterance.lang, utterance.voice ? utterance.voice.voiceURI : '', utterance.rate);
    },
    cancel: function () {
      current = null;
      native.cancelSpeech();
    },
    receive: function (id, event) {
      if (!current || current.id !== id) return;
      var utterance = current.utterance;
      if (event === 'start') { utterance.onstart(); return; }
      current = null;
      if (event === 'end') utterance.onend();
      else utterance.onerror({ error: event });
    },
    pause: function () { events.dispatchEvent(new Event('pause')); },
    saveBackup: function (filename, json) { native.saveBackup(filename, json); }
  };
}(window.Bellasprak = window.Bellasprak || {}, window.BellasprakNative));
