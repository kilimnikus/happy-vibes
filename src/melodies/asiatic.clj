(ns melodies.asiatic
  (:use [overtone.live]))

(definst koto [freq 440 dur 0.6 amp 0.5]
  (let [env   (env-gen (perc 0.003 dur) :action FREE)
        snd   (+ (* 1.0  (sin-osc freq))
                 (* 0.55 (sin-osc (* freq 2)))
                 (* 0.35 (sin-osc (* freq 3)))
                 (* 0.20 (sin-osc (* freq 4)))
                 (* 0.10 (sin-osc (* freq 5))))
        click (* 0.35
                 (env-gen (perc 0.001 0.012))
                 (white-noise))]
    (* amp env (lpf (+ snd click) 5200))))

(definst bell [freq 880 dur 2.5 amp 0.3]
  (let [env (env-gen (perc 0.002 dur) :action FREE)
        snd (+ (* 0.50 (sin-osc freq))
               (* 0.30 (sin-osc (* freq 2.41)))
               (* 0.18 (sin-osc (* freq 3.72)))
               (* 0.10 (sin-osc (* freq 5.43)))
               (* 0.05 (sin-osc (* freq 7.18))))]
    (* amp env snd)))

(definst taiko [freq 80 dur 0.35 amp 0.6]
  (let [env      (env-gen (perc 0.005 dur) :action FREE)
        freq-mod (env-gen (perc 0.001 0.04) :level-scale (* 3 freq))
        body     (sin-osc (+ freq freq-mod))
        click    (* 0.3 (env-gen (perc 0.001 0.018)) (white-noise))]
    (* amp env (+ body click))))

(definst shakuhachi [freq 440 dur 2.0 amp 0.25]
  (let [env    (env-gen
                (envelope [0 1 1 0]
                          [0.18 (max 0.1 (- dur 0.36)) 0.18])
                :action FREE)
        vib    (* 0.006 freq (sin-osc 4.5))
        tone   (sin-osc (+ freq vib))
        harm   (* 0.22 (sin-osc (* 2 (+ freq vib))))
        breath (* 0.06 (bpf (white-noise) (* 1.5 freq) 0.6))]
    (* amp env (+ tone harm breath))))

;; A Hirajoshi scale: A B C E F — melancholic Japanese pentatonic.
(def A3 (midi->hz 57))
(def E4 (midi->hz 64))
(def F4 (midi->hz 65))
(def A4 (midi->hz 69))
(def B4 (midi->hz 71))
(def C5 (midi->hz 72))
(def E5 (midi->hz 76))
(def F5 (midi->hz 77))
(def A5 (midi->hz 81))
(def C6 (midi->hz 84))

(def beat 0.36)

(defn at-beats [n] (+ (now) (* n beat 1000)))

(def koto-melody
  ;; [beat-offset, freq, duration, amplitude]
  [[0     A4 0.55 0.55]
   [1     C5 0.55 0.55]
   [2     E5 0.55 0.60]
   [3     F5 0.30 0.50]
   [3.5   E5 0.55 0.55]
   [4.5   C5 0.55 0.50]
   [5.5   B4 1.10 0.50]

   [7     E5 0.40 0.55]
   [7.5   F5 0.30 0.50]
   [8     E5 0.45 0.55]
   [8.5   C5 0.55 0.50]
   [9.5   A4 0.55 0.55]
   [10.5  B4 0.40 0.50]
   [11    A4 1.10 0.55]

   [13    A3 0.55 0.50]
   [14    E4 0.55 0.50]
   [15    A4 0.55 0.55]
   [16    C5 0.55 0.55]
   [17    E5 0.55 0.60]
   [18    A5 0.80 0.65]
   [19.5  E5 0.55 0.55]
   [20.5  C5 0.55 0.50]

   [22    B4 0.40 0.50]
   [22.5  A4 0.40 0.50]
   [23    E4 0.55 0.50]
   [24    A4 0.55 0.50]
   [25    C5 0.55 0.55]
   [26    B4 0.55 0.50]
   [27    A4 1.60 0.60]])

(def bell-accents
  [[0   A5 2.5 0.25]
   [7   E5 2.5 0.22]
   [13  A4 3.0 0.22]
   [18  A5 3.5 0.28]
   [24  C6 3.0 0.22]
   [27  A5 4.0 0.30]])

(def taiko-pattern
  ;; freq held low for a deep boom; amp shapes the accents.
  [[0     55 0.35 0.70]
   [2     55 0.30 0.45]
   [3     55 0.30 0.40]
   [4     55 0.32 0.60]
   [6     55 0.30 0.45]
   [7     55 0.30 0.40]
   [8     55 0.35 0.70]
   [10    55 0.30 0.45]
   [11    55 0.30 0.40]
   [12    55 0.32 0.60]
   [14    55 0.30 0.45]
   [15    55 0.30 0.40]
   [16    55 0.40 0.75]
   [16.5  55 0.28 0.50]
   [17    55 0.30 0.50]
   [18    55 0.32 0.60]
   [20    55 0.30 0.45]
   [22    55 0.32 0.60]
   [23    55 0.30 0.45]
   [24    55 0.35 0.70]
   [26    55 0.30 0.50]
   [28    55 0.32 0.55]])

(def shakuhachi-line
  [[0   A3 6.0 0.25]
   [7   E4 6.0 0.22]
   [14  A3 7.5 0.27]
   [22  A3 6.5 0.25]])

(defn play-asiatic []
  (doseq [[b f d a] koto-melody]
    (at (at-beats b) (koto f d a)))
  (doseq [[b f d a] bell-accents]
    (at (at-beats b) (bell f d a)))
  (doseq [[b f d a] taiko-pattern]
    (at (at-beats b) (taiko f d a)))
  (doseq [[b f d a] shakuhachi-line]
    (at (at-beats b) (shakuhachi f d a))))

;; Evaluate to start the music:
(when-not (System/getProperty "melodies.no-auto-play")
  (play-asiatic))
