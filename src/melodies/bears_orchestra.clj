(ns melodies.bears-orchestra
  (:require [overtone.midi :as midi]
            [overtone.at-at :as at-at]))

;; Symphonic arrangement of the bear-song theme.
;;
;; Playback layer sends MIDI to an external host (Logic Pro via the
;; macOS IAC virtual MIDI driver). No SuperCollider boot, no inline
;; synths -- Logic renders the audio with its sampled orchestra.
;;
;; --- One-time setup ---------------------------------------------------
;;
;; 1. Audio MIDI Setup -> Window -> Show MIDI Studio
;;    Double-click "IAC Driver" -> tick "Device is online"
;;    Make sure a bus exists (default is "Bus 1").
;;
;; 2. Logic Pro: create six external-instrument (or software-instrument
;;    with MIDI input enabled) tracks. Set each track's MIDI input
;;    channel and assign a Logic instrument:
;;
;;      ch 1  Studio Strings - sustained ensemble
;;      ch 2  Solo Flute or Woodwind ensemble
;;      ch 3  Studio Horns
;;      ch 4  Pizzicato Strings
;;      ch 5  Orchestral Timpani
;;      ch 6  Concert Harp
;;
;;    Enable "All MIDI Inputs" or specifically select the IAC bus as
;;    the input source.
;;
;; --- Run --------------------------------------------------------------
;;
;;   (require 'melodies.bears-orchestra :reload)
;;   (in-ns 'melodies.bears-orchestra)
;;   (connect!)              ; attaches to the IAC bus
;;   (test-midi!)            ; sanity check: middle C on each channel
;;   (play-orchestra!)       ; play the whole arrangement
;;   (panic!)                ; emergency note-off

;; ============ MIDI sink ============

(defonce ^:private pool (at-at/mk-pool))

(defonce sink (atom nil))

(defn list-midi-outs
  "Return the available MIDI output ports as a vector of descriptors."
  []
  (midi/midi-sinks))

(defn connect!
  "Open a MIDI output port and remember it as the active sink.
   Pass a name fragment (default \"IAC\")."
  ([] (connect! "IAC"))
  ([name-pattern]
   (reset! sink (midi/midi-out name-pattern))
   @sink))

(defn- ensure-sink! []
  (when (nil? @sink)
    (throw (ex-info
             "No MIDI sink. Call (connect!) first, or (list-midi-outs) to see options."
             {}))))

;; Voice -> MIDI channel (0-indexed; channel 0 reads as "MIDI 1" in Logic).
(def channels
  {:strings 0
   :flute   1
   :horn    2
   :pizz    3
   :timpani 4
   :harp    5})

;; ============ Tempo / scheduling ============

(def beat 0.5)
(def startup-offset-ms 600)

(defn- now-ms [] (System/currentTimeMillis))
(defn- at-beats [n] (+ (now-ms) startup-offset-ms (long (* n beat 1000))))
(defn- beats-ms [n] (long (* n beat 1000)))

(defn- play-note!
  "Schedule one note-on and matching note-off."
  [voice default-dur [b note vel dur]]
  (let [d     (or dur default-dur)
        start (at-beats b)
        end   (+ start (beats-ms d))
        ch    (channels voice)
        s     @sink]
    (at-at/at start #(midi/midi-note-on  s note vel ch) pool)
    (at-at/at end   #(midi/midi-note-off s note ch)     pool)))

(defn- play-voice!
  ([voice events] (play-voice! voice events nil))
  ([voice events default-dur]
   (doseq [e events] (play-note! voice default-dur e))))

;; ============ Score ============
;; Key: C major. Same verse/chorus shape as melodies.bears.

;; ---- Intro (beats 0-7) ----

(def intro-harp
  ;; [beat, midi-note, vel]
  ;; rolled C major up the harp
  [[0   48 55]
   [0.5 55 50]
   [1   60 50]
   [1.5 64 50]
   [2   67 55]
   [2.5 72 50]
   [3   76 55]
   [4   48 50]
   [4.5 55 50]
   [5   60 50]
   [5.5 64 50]
   [6   67 55]
   [7   72 60]])

(def intro-strings
  ;; [beat, midi-note, vel, dur]
  ;; soft sustained C major chord under the harp
  [[0  48 40 8.0]
   [0  55 35 8.0]
   [0  60 35 8.0]
   [0  64 30 8.0]])

;; ---- Verse 1 (beats 8-39): flute solo with pizz bass and horn pad ----

(def flute-verse-1
  ;; [beat, midi-note, vel, dur]
  [;; line 1
   [8     76 78 0.5]
   [9     76 72 0.45]
   [9.5   77 76 0.4]
   [10    76 76 0.45]
   [11    74 72 0.45]
   [12    72 76 0.45]
   [13    71 72 0.85]

   ;; line 2
   [15    71 72 0.45]
   [16    72 76 0.45]
   [17    74 80 0.4]
   [17.5  72 76 0.4]
   [18    71 72 0.45]
   [19    69 72 0.45]
   [20    67 72 1.1]

   ;; line 3
   [22    76 78 0.5]
   [23    76 72 0.45]
   [23.5  77 76 0.4]
   [24    76 76 0.45]
   [25    74 72 0.45]
   [26    72 76 0.45]
   [27    71 72 0.85]

   ;; line 4
   [29    69 76 0.45]
   [30    67 76 0.45]
   [31    65 76 0.45]
   [32    64 82 1.3]
   [34    60 70 1.6]])

(def horn-pad-verse
  ;; [start-beat, [chord-notes...]] - one sustained triad per bar
  [[8  [48 52 55]]   ; C
   [12 [43 47 50]]   ; G
   [16 [41 45 48]]   ; F
   [20 [48 52 55]]   ; C
   [24 [45 48 52]]   ; Am
   [28 [41 45 48]]   ; F
   [32 [43 47 50]]   ; G
   [36 [48 52 55]]   ; C
   ;; verse 2 reuses the same progression
   [40 [48 52 55]]
   [44 [43 47 50]]
   [48 [41 45 48]]
   [52 [48 52 55]]
   [56 [45 48 52]]
   [60 [41 45 48]]
   [64 [43 47 50]]
   [68 [48 52 55]]])

(defn alberti
  "Bottom-up arpeggio of a triad: root, fifth, third, fifth."
  [start [root third fifth] vel]
  [[(+ start 0) root  (+ vel 5)]
   [(+ start 1) fifth vel]
   [(+ start 2) third vel]
   [(+ start 3) fifth vel]])

(def pizz-bass-verses
  (let [chords [[36 40 43]   ; C2 E2 G2
                [31 35 38]   ; G1 B1 D2
                [29 33 36]   ; F1 A1 C2
                [36 40 43]   ; C
                [33 36 40]   ; A1 C2 E2
                [29 33 36]   ; F
                [31 35 38]   ; G
                [36 40 43]]] ; C
    (vec
     (concat
      (mapcat (fn [i ch] (alberti (+ 8 (* i 4)) ch 55))
              (range) chords)
      (mapcat (fn [i ch] (alberti (+ 40 (* i 4)) ch 62))
              (range) chords)))))

;; ---- Verse 2 (beats 40-71): strings take the melody, flute counter ----

(def strings-verse-2
  [[40    76 70 0.5]
   [41    76 65 0.45]
   [41.5  77 68 0.4]
   [42    76 68 0.45]
   [43    74 65 0.45]
   [44    72 68 0.45]
   [45    71 65 0.85]

   [47    71 65 0.45]
   [48    72 68 0.45]
   [49    74 72 0.4]
   [49.5  72 68 0.4]
   [50    71 65 0.45]
   [51    69 65 0.45]
   [52    67 65 1.1]

   [54    76 70 0.5]
   [55    76 65 0.45]
   [55.5  77 68 0.4]
   [56    76 68 0.45]
   [57    74 65 0.45]
   [58    72 68 0.45]
   [59    71 65 0.85]

   [61    72 72 0.45]
   [62    71 70 0.45]
   [63    69 70 0.45]
   [64    67 75 1.3]
   [66    60 65 1.8]])

(def flute-counter-v2
  ;; sparse high counter-melody above the strings
  [[40    84 50 1.5]
   [44    83 50 1.0]
   [46    81 55 1.5]
   [50    79 55 1.0]
   [52    81 50 2.0]
   [56    83 55 1.5]
   [60    81 55 1.0]
   [62    79 55 1.5]
   [64    76 55 2.0]])

;; ---- Chorus (beats 72-103): full ensemble ----

(def strings-chorus
  [[72    79 80 0.5]
   [73    77 75 0.5]
   [74    76 75 0.5]
   [75    74 72 0.5]
   [76    72 75 0.5]
   [76.5  74 70 0.4]
   [77    76 75 0.5]
   [78    77 75 0.5]
   [79    79 80 0.85]

   [80    79 80 0.5]
   [81    77 75 0.5]
   [82    76 75 0.5]
   [83    74 72 0.5]
   [84    72 70 0.5]
   [85    71 70 0.5]
   [86    69 70 0.5]
   [87    67 72 0.85]

   [88    72 72 0.5]
   [89    74 75 0.5]
   [90    76 78 0.5]
   [91    77 78 0.5]

   ;; climax
   [92    79 88 0.5]
   [93    77 80 0.5]
   [94    76 80 0.5]
   [95    74 78 0.5]
   [96    72 85 1.5]
   [98    60 60 2.0]])

(def flute-chorus-high
  ;; flutes/piccolo double the melody an octave up at key moments
  [[72    91 60 0.5]
   [73    89 55 0.5]
   [74    88 55 0.5]
   [75    86 55 0.5]
   [76    84 55 0.5]
   [78    88 55 0.5]
   [79    91 60 0.85]

   [88    84 55 0.5]
   [89    86 55 0.5]
   [90    88 55 0.5]
   [91    89 55 0.5]
   [92    91 70 0.5]
   [93    89 65 0.5]
   [94    88 65 0.5]
   [95    86 60 0.5]
   [96    84 65 1.5]])

(def horns-chorus
  ;; horns reinforce the harmony with shorter, rhythmic stabs
  [;; C
   [72 48 60 1.8] [72 52 55 1.8] [72 55 55 1.8]
   ;; G
   [76 43 60 1.8] [76 47 55 1.8] [76 50 55 1.8]
   ;; Am
   [80 45 60 1.8] [80 48 55 1.8] [80 52 55 1.8]
   ;; F
   [84 41 60 1.8] [84 45 55 1.8] [84 48 55 1.8]
   ;; C
   [88 48 65 1.8] [88 52 60 1.8] [88 55 60 1.8]
   ;; G7
   [92 43 70 1.8] [92 47 65 1.8] [92 50 65 1.8] [92 53 60 1.8]
   ;; C - hold for resolution
   [96 48 75 3.5] [96 52 70 3.5] [96 55 70 3.5] [96 60 65 3.5]])

(def timpani-chorus
  ;; timpani accents on bar starts and the final cadence
  [[72  36 90  0.7]
   [76  31 85  0.7]
   [80  33 85  0.7]
   [84  29 85  0.7]
   [88  36 95  0.7]
   [92  31 100 0.6]
   [94  31 80  0.4]
   [96  36 110 1.2]])

(def harp-chorus
  ;; harp arpeggios sweeping up under the chorus
  (vec
   (mapcat
    (fn [start root]
      [[(+ start 0)    root         55]
       [(+ start 0.25) (+ root 7)   50]
       [(+ start 0.5)  (+ root 12)  50]
       [(+ start 0.75) (+ root 16)  50]
       [(+ start 1)    (+ root 19)  55]
       [(+ start 1.5)  (+ root 24)  50]
       [(+ start 2)    (+ root 19)  45]
       [(+ start 2.5)  (+ root 12)  45]
       [(+ start 3)    (+ root 7)   45]
       [(+ start 3.5)  root         45]])
    [72 76 80 84 88 92]
    [48 43 45 41 48 43])))

;; ---- Outro (beats 104-115) ----

(def outro-strings
  [[104 48 50 5.0]
   [104 52 45 5.0]
   [104 55 45 5.0]
   [104 60 40 5.0]])

(def outro-harp
  [[104   60 55]
   [104.5 64 50]
   [105   67 50]
   [105.5 72 55]
   [106   76 55]
   [107   60 50]
   [108   48 55]])

;; ============ Playback ============

(defn play-orchestra!
  "Send the whole arrangement to the connected MIDI sink."
  []
  (ensure-sink!)

  ;; Intro
  (play-voice! :harp    intro-harp 1.5)
  (play-voice! :strings intro-strings)

  ;; Verse 1
  (play-voice! :flute   flute-verse-1)
  (play-voice! :pizz    pizz-bass-verses 0.4)
  (doseq [[start chord] horn-pad-verse]
    (doseq [n chord]
      (play-note! :horn nil [start n 50 3.9])))

  ;; Verse 2
  (play-voice! :strings strings-verse-2)
  (play-voice! :flute   flute-counter-v2)

  ;; Chorus
  (play-voice! :strings strings-chorus)
  (play-voice! :flute   flute-chorus-high)
  (play-voice! :horn    horns-chorus)
  (play-voice! :timpani timpani-chorus)
  (play-voice! :harp    harp-chorus 1.5)

  ;; Outro
  (play-voice! :strings outro-strings)
  (play-voice! :harp    outro-harp 2.0))

(defn test-midi!
  "Play one note (middle C) on each configured voice channel in turn."
  []
  (ensure-sink!)
  (doseq [[voice ch] channels]
    (let [t (now-ms)]
      (println "Test:" voice "-> MIDI ch" (inc ch))
      (at-at/at t         #(midi/midi-note-on  @sink 60 80 ch) pool)
      (at-at/at (+ t 600) #(midi/midi-note-off @sink 60 ch)    pool)
      (Thread/sleep 800))))

(defn panic!
  "Force note-off across all configured channels, all 128 pitches."
  []
  (ensure-sink!)
  (doseq [[_ ch] channels
          n      (range 128)]
    (midi/midi-note-off @sink n ch)))

;; Evaluate to start the music (after connecting):
#_(do (connect!) (play-orchestra!))
