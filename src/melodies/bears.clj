(ns melodies.bears
  (:use [overtone.live]
        [overtone.inst.sampled-piano]))

;; «Песенка о медведях» (Где-то на белом свете)
;; Music: Alexander Zatsepin, 1967.
;; Piano arrangement in C major.
;;
;; Uses overtone.inst.sampled-piano: ~148 Salamander/MISStereoPiano
;; samples from Freesound, downloaded once and cached in ~/.overtone/assets.
;; First load may take a while and may show a Freesound OAuth dialog.

(def beat 0.45)

;; Head start so the sampler is fully ready before the first note fires.
(def startup-offset-ms 1500)

(defn at-beats [n] (+ (now) startup-offset-ms (* n beat 1000)))

(defn p [t note vel]
  (at t (sampled-piano :note note :level (/ vel 127.0))))

;; ---- Right hand: melody ----

(def melody
  ;; [beat-offset, midi-note, velocity]

  ;; Intro pickup
  [[6     72 60]
   [7     74 65]

   ;; Verse 1, line 1: "Где-то на белом свете,"
   [8     76 78]   ; E5  Где
   [9     76 75]   ; E5  то
   [9.5   77 78]   ; F5  на
   [10    76 78]   ; E5  бе
   [11    74 75]   ; D5  лом
   [12    72 78]   ; C5  све
   [13    71 75]   ; B4  те

   ;; line 2: "Там, где всегда мороз,"
   [15    71 75]   ; B4  Там
   [16    72 78]   ; C5  где
   [17    74 80]   ; D5  все
   [17.5  72 78]   ; C5  гда
   [18    71 75]   ; B4  мо
   [19    69 75]   ; A4  роз
   [20    67 75]   ; G4

   ;; line 3: "Трутся спиной медведи"
   [22    76 78]   ; E5  Тру
   [23    76 75]   ; E5  тся
   [23.5  77 78]   ; F5  спи
   [24    76 78]   ; E5  ной
   [25    74 75]   ; D5  мед
   [26    72 78]   ; C5  ве
   [27    71 75]   ; B4  ди

   ;; line 4: "О земную ось."
   [29    69 78]   ; A4  О
   [30    67 78]   ; G4  зем
   [31    65 78]   ; F4  ную
   [32    64 82]   ; E4  ось
   [34    60 70]   ; C4

   ;; Verse 2, line 1: "Мимо плывут столетья,"
   [40    76 78]
   [41    76 75]
   [41.5  77 78]
   [42    76 78]
   [43    74 75]
   [44    72 78]
   [45    71 75]

   ;; line 2: "Спят подо льдом моря,"
   [47    71 75]
   [48    72 78]
   [49    74 80]
   [49.5  72 78]
   [50    71 75]
   [51    69 75]
   [52    67 75]

   ;; line 3: "Трутся об ось медведи,"
   [54    76 78]
   [55    76 75]
   [55.5  77 78]
   [56    76 78]
   [57    74 75]
   [58    72 78]
   [59    71 75]

   ;; line 4: "Вертится Земля."
   [61    72 80]
   [62    71 78]
   [63    69 78]
   [64    67 85]
   [66    60 70]

   ;; Chorus: "Ла-ла-ла-ла-ла-ла..."
   [72    79 85]   ; G5
   [73    77 80]   ; F5
   [74    76 80]   ; E5
   [75    74 78]   ; D5
   [76    72 80]   ; C5
   [76.5  74 75]
   [77    76 80]
   [78    77 80]
   [79    79 85]

   [80    79 85]
   [81    77 80]
   [82    76 80]
   [83    74 78]
   [84    72 75]
   [85    71 75]
   [86    69 75]
   [87    67 78]

   [88    72 78]
   [89    74 80]
   [90    76 82]
   [91    77 82]

   ;; "Вертится быстрей Земля!"
   [92    79 88]
   [93    77 82]
   [94    76 82]
   [95    74 80]
   [96    72 85]
   [98    60 70]

   ;; Outro echo of the opening phrase
   [104   76 70]
   [105   74 65]
   [106   72 65]
   [107   71 60]
   [108   72 75]])

;; ---- Left hand: bass + chord support ----
;; Progression per verse: C - G - F - C - Am - F - G - C

(defn alberti
  "Bottom-up arpeggio of a triad: root - fifth - third - fifth."
  [start [root third fifth]]
  [[(+ start 0)   root  62]
   [(+ start 1)   fifth 52]
   [(+ start 2)   third 52]
   [(+ start 3)   fifth 52]])

(def C-maj  [48 52 55])  ; C3 E3 G3
(def G-maj  [43 47 50])  ; G2 B2 D3
(def F-maj  [41 45 48])  ; F2 A2 C3
(def Am-min [45 48 52])  ; A2 C3 E3

(def verse-bars
  [C-maj G-maj F-maj C-maj
   Am-min F-maj G-maj C-maj])

(defn verse-accompaniment [start-beat]
  (mapcat (fn [i chord] (alberti (+ start-beat (* i 4)) chord))
          (range)
          verse-bars))

(def left-hand
  (concat
    ;; Intro (beats 0-7): rolled C major
   [[0   36 58]   ; C2
    [0.5 48 50]
    [1   52 48]
    [2   55 48]
    [3   60 50]
    [4   36 55]
    [4.5 48 48]
    [5   52 48]
    [6   55 48]
    [7   60 50]]

    ;; Verses 1 and 2
   (verse-accompaniment 8)
   (verse-accompaniment 40)

    ;; Chorus (beats 72-103): block chords, two per bar
   (mapcat
    (fn [[b root third fifth]]
      [[b       root  70]
       [b       (+ third 12) 60]
       [b       (+ fifth 12) 60]
       [(+ b 2) root  60]
       [(+ b 2) (+ third 12) 55]
       [(+ b 2) (+ fifth 12) 55]])
    [[72 48 52 55]   ; C
     [76 43 47 50]   ; G
     [80 45 48 52]   ; Am
     [84 41 45 48]   ; F
     [88 48 52 55]   ; C
     [92 43 47 50]   ; G7
     [96 48 52 55]]) ; C

    ;; Outro
   [[100 36 55]
    [100 48 50]
    [104 41 55]
    [104 48 50]
    [108 36 60]
    [108 48 55]
    [108 52 50]
    [108 55 50]
    [108 60 55]]))

(defn play-bears []
  (doseq [[b n v] melody]
    (p (at-beats b) n v))
  (doseq [[b n v] left-hand]
    (p (at-beats b) n v)))

;; Evaluate to start the music:
(when-not (System/getProperty "melodies.no-auto-play")
  (play-bears))
