const slides = [
  ['library.jpg','Music Rack library with song name, artist and BPM columns'],
  ['deck.jpg','SHYDJ deck with waveform, jog wheel and pitch slider'],
  ['loop.jpg','An active four-beat loop highlighted on the waveform']
];
const buttons = Array.from(document.querySelectorAll('.controls button'));
buttons.forEach((button,i) => button.addEventListener('click', () => {
  const screen=document.querySelector('.stage img');
  screen.src=slides[i][0];
  screen.alt=slides[i][1];
  buttons.forEach(b=>b.setAttribute('aria-pressed',String(b===button)));
}));
