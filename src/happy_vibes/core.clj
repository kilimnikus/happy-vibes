(ns happy-vibes.core
  (:use [overtone.live]
        [overtone.inst.synth]
        [overtone.inst.piano]))

(definst plink [freq 440 dur 0.3 amp 0.5]
  (let [env (env-gen (perc 0.01 dur) :action FREE)
        snd (+ (* 0.7 (sin-osc freq))
               (* 0.3 (sin-osc (* 2 freq))))]
    (* amp env snd)))

(definst bass [freq 110 dur 0.4 amp 0.3]
  (let [env (env-gen (perc 0.02 dur) :action FREE)
        snd (lpf (saw freq) (* 4 freq))]
    (* amp env snd)))

;; Length of one beat in seconds. Lower = faster tempo.
(def beat 0.20)

(defn at-beats [n] (+ (now) (* n beat 1000)))

(defn play-note [t freq dur amp]
  (at t (plink freq dur amp)))

(defn play-bass [t freq dur amp]
  (at t (bass freq dur amp)))

(defn play-chord [t freqs dur amp]
  (doseq [f freqs]
    (at t (plink f dur amp))))

(def C4  (midi->hz 60))
(def D4  (midi->hz 62))
(def E4  (midi->hz 64))
(def F4  (midi->hz 65))
(def G4  (midi->hz 67))
(def A4  (midi->hz 69))
(def B4  (midi->hz 71))
(def C5  (midi->hz 72))
(def D5  (midi->hz 74))
(def E5  (midi->hz 76))
(def G5  (midi->hz 79))

(def C-maj  [(midi->hz 48) (midi->hz 52) (midi->hz 55)])
(def G-maj  [(midi->hz 43) (midi->hz 47) (midi->hz 50)])
(def A-min  [(midi->hz 45) (midi->hz 48) (midi->hz 52)])
(def F-maj  [(midi->hz 41) (midi->hz 45) (midi->hz 48)])
(def D-min7 [(midi->hz 38) (midi->hz 41) (midi->hz 45) (midi->hz 48)])

(def melody
  ;; [beat-offset, freq, duration, amplitude]
  [[0   E4 0.4 0.5]
   [1   G4 0.4 0.5]
   [2   C5 0.4 0.6]
   [3   E5 0.4 0.6]
   [4   D5 0.4 0.5]
   [5   B4 0.4 0.5]
   [6   G4 0.8 0.5]

   [8   D4 0.4 0.5]
   [9   G4 0.4 0.5]
   [10  B4 0.4 0.5]
   [11  D5 0.4 0.6]
   [12  C5 0.4 0.5]
   [13  A4 0.4 0.5]
   [14  G4 0.8 0.5]

   [16  C4 0.4 0.5]
   [17  E4 0.4 0.5]
   [18  A4 0.4 0.5]
   [19  C5 0.4 0.6]
   [20  B4 0.4 0.5]
   [21  G4 0.4 0.5]
   [22  E4 0.8 0.5]

   [24  F4 0.4 0.5]
   [25  A4 0.4 0.5]
   [26  C5 0.4 0.6]
   [27  E5 0.4 0.6]
   [28  D5 0.4 0.5]
   [29  C5 0.4 0.5]
   [30  G5 0.8 0.6]])

(def chord-progression
  [[0  C-maj]
   [8  G-maj]
   [16 A-min]
   [24 D-min7]])

(def bass-line
  [[0  (midi->hz 36) 0.6 0.3]
   [2  (midi->hz 43) 0.6 0.3]
   [4  (midi->hz 40) 0.6 0.3]
   [6  (midi->hz 43) 0.6 0.3]

   [8  (midi->hz 31) 0.6 0.3]
   [10 (midi->hz 38) 0.6 0.3]
   [12 (midi->hz 35) 0.6 0.3]
   [14 (midi->hz 38) 0.6 0.3]

   [16 (midi->hz 33) 0.6 0.3]
   [18 (midi->hz 40) 0.6 0.3]
   [20 (midi->hz 37) 0.6 0.3]
   [22 (midi->hz 40) 0.6 0.3]

   [24 (midi->hz 29) 0.6 0.3]
   [26 (midi->hz 36) 0.6 0.3]
   [28 (midi->hz 33) 0.6 0.3]
   [30 (midi->hz 36) 0.6 0.3]])

(defn play-song []
  (doseq [[b f d a] melody]
    (play-note (at-beats b) f d a))
  (doseq [[b chord] chord-progression]
    (doseq [offset (range 0 8 1)]
      (play-chord (at-beats (+ b offset))
                  chord
                  0.25
                  0.18)))
  (doseq [[b f d a] bass-line]
    (play-bass (at-beats b) f d a)))

;; Evaluate to start the music:
(when-not (System/getProperty "happy-vibes.no-auto-play")
  (play-song))
