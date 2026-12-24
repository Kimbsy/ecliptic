(ns plane-calculation.scenes.level-01
  (:require [clunk.core :as c]
            [clunk.palette :as p]
            [clunk.sprite :as sprite]
            [clunk.tween :as tween]
            [clunk.util :as u]
            [clunk.shape :as shape]))

(def space-black (p/hex->rgba "#1B1F50"))
(def gold (p/hex->rgba "#ffcf08"))

(def axis-tilt 23.5)
(def latitude 51.445339)
(def longitude -2.551514)

(defn stars
  [window]
  (let [[w h] (u/window-size window)]
    (mapv (fn [[x y s a]]
            (sprite/geometry-sprite
             :stars
             [x y]
             [[0 0]
              [0 s]
              [s s]
              [s 0]]
             :color [1 1 1 a]
             :fill? true))
          (take 80 (repeatedly #(vector (rand-int w)
                                        (rand-int h)
                                        (inc (rand-int 3))
                                        (rand-nth [0.5 0.7 0.8 1])))))))

(defn draw-earth!
  [state {:keys [pos radius year-progress day-progress] :as e}]
  (sprite/draw-geometry-sprite! state e)

  (let [relative-zenith [0 (- radius)]
        relative-axis (u/rotate-vector relative-zenith (- axis-tilt))
        north-pole (mapv + pos relative-axis)
        south-pole (mapv - pos relative-axis)]

    ;; earth's axis @TODO: change with year-progress
    (shape/draw-line! state north-pole south-pole p/cyan)


    ;; location
    (let [relative-location (u/rotate-vector relative-axis latitude)
          midday (mapv + pos relative-location)
          midnight (mapv + pos (u/rotate-vector relative-axis (- latitude)))
          delta (mapv - midnight midday)]

      ;; fixed location
      (shape/draw-line! state pos midday p/white)

      ;; horizon
      (shape/draw-line! state
                        (mapv + midday (first (u/orthogonals relative-location)))
                        (mapv - midday (first (u/orthogonals relative-location)))
                        p/white)

      ;; day-progress location
      (let [current-location (mapv + midday (mapv (partial * day-progress) delta))]
        (shape/draw-line! state pos current-location p/magenta)

        ;; location ecliptic zenith
        (let [tip (mapv + current-location relative-zenith)]
          (shape/draw-line! state current-location tip gold :line-width 3)
          (shape/draw-line! state tip (mapv + [10 10] tip) gold :line-width 3)
          (shape/draw-line! state tip (mapv + [-10 10] tip) gold :line-width 3))))))

(defn earth
  [window]
  (let [[w h] (u/window-size window)
        r (/ w 6)
        d (/ w 3)]
    (-> (sprite/geometry-sprite
         :earth
         (u/center window)
         (u/ellipse-points [d d])
         :size [d d]
         :color p/green
         :draw-fn draw-earth!
         :extra {:year-progress 0
                 :day-progress 0
                 :radius r})
        (tween/add-tween
         (tween/tween :day-progress
                      1
                      :easing-fn tween/ease-in-out-sine
                      :yoyo? true
                      :repeat-times ##Inf)))))

(defn sprites
  "The initial list of sprites for this scene"
  [{:keys [window] :as state}]
  (let [[w h] (u/window-size window)]
    (into (stars window)
          [(sprite/sprite
            :bg
            (u/center window)
            :size [(/ w 2) (/ h 2)]
            :color space-black)
           (earth window)])))

(defn draw-level-01!
  "Called each frame, draws the current scene to the screen"
  [state]
  (c/draw-background! space-black)
  (sprite/draw-scene-sprites! state))

(defn update-level-01
  "Called each frame, update the sprites in the current scene"
  [state]
  (-> state
      sprite/update-state
      tween/update-state))

(defn init
  "Initialise this scene"
  [state]
  {:sprites (sprites state)
   :draw-fn draw-level-01!
   :update-fn update-level-01})
