(ns plane-calculation.core
  (:gen-class)
  (:require [clunk.core :as c]
            [plane-calculation.scenes.level-01 :as level-01]))

(defn init-scenes
  "Map of scenes in the game"
  [state]
  {:level-01 (level-01/init state)})

;; Configure the game
(def plane-calculation-game
  (c/game {:title "plane-calculation"
           :size [1000 800]
           :init-scenes-fn init-scenes
           :current-scene :level-01
           :assets {}}))

(defn -main
  "Run the game"
  [& args]
  (c/start! plane-calculation-game))
