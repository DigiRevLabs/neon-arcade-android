/**
 * ArcadeAudio - Lightweight Web Audio API Synthesizer for Retro Games
 * Generates sound effects synthetically without needing external audio files.
 */
class ArcadeAudio {
  constructor() {
    this.ctx = null;
    this.initialized = false;
    this.enabled = true;
  }

  init() {
    if (!this.initialized) {
      try {
        const AudioContext = window.AudioContext || window.webkitAudioContext;
        this.ctx = new AudioContext();
        this.initialized = true;
      } catch (e) {
        console.warn('Web Audio API not supported');
        this.enabled = false;
      }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume();
    }
  }

  playTone(freq, type, duration, vol = 0.1, slide = 0) {
    if (!this.enabled) return;
    this.init();
    if (!this.ctx) return;

    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();

    osc.type = type;
    osc.connect(gain);
    gain.connect(this.ctx.destination);

    const now = this.ctx.currentTime;
    
    osc.frequency.setValueAtTime(freq, now);
    if (slide !== 0) {
      osc.frequency.exponentialRampToValueAtTime(freq + slide, now + duration);
    }

    gain.gain.setValueAtTime(vol, now);
    gain.gain.exponentialRampToValueAtTime(0.01, now + duration);

    osc.start(now);
    osc.stop(now + duration);
  }

  playShoot() {
    // High pitch descending
    this.playTone(800, 'square', 0.15, 0.1, -600);
  }

  playHit() {
    // Short burst noise/square
    this.playTone(200, 'square', 0.1, 0.15, -100);
  }

  playJump() {
    // Quick ascending sweep
    this.playTone(300, 'sine', 0.2, 0.15, 300);
  }

  playScore() {
    // Pleasant harmonic chime
    this.playTone(600, 'sine', 0.1, 0.1, 0);
    setTimeout(() => this.playTone(800, 'sine', 0.2, 0.1, 0), 100);
  }

  playDeath() {
    // Deep descending sawtooth rumble
    this.playTone(150, 'sawtooth', 0.5, 0.2, -100);
  }
}

// Global instance for games to use
window.arcadeAudio = new ArcadeAudio();

// Initialize on first user interaction to comply with browser autoplay policies
const initAudioOnInteract = () => {
  if (window.arcadeAudio) window.arcadeAudio.init();
  ['click', 'touchstart', 'keydown'].forEach(evt => 
    document.removeEventListener(evt, initAudioOnInteract)
  );
};

['click', 'touchstart', 'keydown'].forEach(evt => 
  document.addEventListener(evt, initAudioOnInteract, { once: true, passive: true })
);
