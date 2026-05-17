(ns happy-vibes.record
  (:gen-class))

(System/setProperty "happy-vibes.no-auto-play" "true")

(require '[overtone.live :as o]
         '[happy-vibes.core :as hv])

(defn -main
  ([] (-main "happy-vibes.wav"))
  ([out-path]
   (println "Booting SC, starting recording ->" out-path)
   (o/recording-start out-path)
   (Thread/sleep 200)
   (hv/play-song)
   ;; Song = ~32 beats * 0.22s = 7.04s; last note tail + a margin.
   (Thread/sleep 9000)
   (println "Stopping recording")
   (o/recording-stop)
   (Thread/sleep 200)
   (shutdown-agents)
   (System/exit 0)))
