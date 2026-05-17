# happy-vibes

Music sketches in Clojure + Overtone. A small collection of arrangements
that play either directly via SuperCollider (built-in synths, sampled
piano) or via MIDI out to an external host such as Logic Pro.

## Project layout

```
src/
  happy_vibes/core.clj          plink/bass demo (synthesized)
  melodies/asiatic.clj          Japanese hirajoshi piece (synthesized)
  melodies/bears.clj            piano arrangement (sampled piano)
  melodies/bears_orchestra.clj  full orchestral arrangement (MIDI -> Logic Pro)
lyrics/
  bears_en.md                   original English poem
  osos_es.md                    original Spanish poem
```

## Prerequisites

- **Java** (any LTS) and **Clojure CLI** (`brew install clojure/tools/clojure`).
- **SuperCollider** for the synth-based namespaces (`brew install --cask supercollider`).
  Overtone boots a `scsynth` process when `overtone.live` is loaded.
- **Logic Pro** for `melodies.bears-orchestra` (App Store).
- macOS for the IAC virtual MIDI route (other platforms have equivalents:
  ALSA virtual MIDI on Linux, loopMIDI on Windows).

`deps.edn` already pulls Overtone:

```clojure
{:deps {overtone/overtone {:mvn/version "0.16.3331"}}}
```

## Running a synth-only piece

These boot SuperCollider via `(:use [overtone.live])` and render audio
locally. No DAW needed.

```bash
clj -e "(require 'melodies.bears) (melodies.bears/play-bears)"
```

First run downloads ~148 piano samples from Freesound (cached to
`~/.overtone/assets`). You may be prompted to authorize Freesound
once.

Other synth-only pieces:

```clojure
(require 'melodies.asiatic) (melodies.asiatic/play-asiatic)
(require 'happy-vibes.core) (happy-vibes.core/play-song)
```

## Running the orchestral arrangement (MIDI -> Logic Pro)

`melodies.bears-orchestra` does not boot SuperCollider. It sends MIDI
events to a virtual port; Logic renders the audio with its sampled
orchestra.

### 1. Enable the IAC virtual MIDI driver (one-time)

1. Open **Audio MIDI Setup** (Spotlight: "Audio MIDI Setup").
2. Menu: **Window -> Show MIDI Studio**.
3. Double-click the **IAC Driver** icon.
4. Tick **"Device is online"**.
5. Ensure at least one port is listed under "Ports" (default: `Bus 1`).
6. Click **Apply**, close the window.

### 2. Configure Logic Pro (one-time per project)

Create six software-instrument tracks. For each track:

1. Set the MIDI input channel via the track inspector.
2. Assign a Logic instrument from the library.

| MIDI channel | Voice    | Suggested Logic instrument         |
|--------------|----------|------------------------------------|
| 1            | strings  | Studio Strings, sustained ensemble |
| 2            | flute    | Solo Flute or Woodwind Ensemble    |
| 3            | horn     | Studio Horns                       |
| 4            | pizz     | Pizzicato Strings                  |
| 5            | timpani  | Orchestral Timpani                 |
| 6            | harp     | Concert Harp                       |

In each track header, click the **record-enable (R)** button so it
listens for incoming MIDI. Logic routes all enabled IAC input to the
record-armed tracks.

Tip: in **Logic > Settings > MIDI > Inputs**, confirm "IAC Driver Bus 1"
is enabled.

### 3. Play

```bash
clj
```

```clojure
(require 'melodies.bears-orchestra :reload)
(in-ns 'melodies.bears-orchestra)

(list-midi-outs)        ; sanity check: shows available MIDI ports
(connect!)              ; attaches to the first port whose name contains "IAC"
;; or, if your bus is named differently:
;; (connect! "Bus 1")

(test-midi!)            ; sends middle C on each channel in turn -
                        ;  verify each Logic track lights up.

(play-orchestra!)       ; play the full arrangement
(panic!)                ; emergency all-notes-off
```

### Adjusting the arrangement

All score data (`flute-verse-1`, `strings-chorus`, etc.) lives in
`bears_orchestra.clj` as plain Clojure vectors of
`[beat note velocity duration]` tuples. Edit and re-eval the relevant
defs, then call `(play-orchestra!)` again.

To change tempo, edit `(def beat 0.5)` - that is seconds per quarter
note (0.5 = 120 BPM).

To re-route a voice to a different MIDI channel, edit the `channels`
map.

## Troubleshooting

- **`(connect!)` throws "no such port"**: run `(list-midi-outs)` and
  call `(connect! "name-fragment")` with a string that matches one of
  the listed descriptions.
- **No sound in Logic**: confirm the track has its MIDI input set to
  the right channel and the track is record-enabled. The `R` button
  needs to be lit for incoming IAC MIDI to reach the channel strip.
- **Notes hang after a crashed eval**: call `(panic!)` from the REPL.
- **`overtone.inst.piano` SynthDef not found**: that namespace needs
  `sc3-plugins` installed; we use `overtone.inst.sampled-piano`
  instead in `melodies.bears`.

## Why MIDI to Logic instead of in-process synthesis?

Logic's sampled orchestra (Studio Strings, Studio Horns, Concert Harp,
Orchestral Timpani) is substantially higher-fidelity than what we can
synthesize inline with Overtone's UGens, and avoids the curation cost
of assembling a custom Freesound or SoundFont sample bank. Overtone
handles the composition and scheduling; Logic handles the audio
rendering.
