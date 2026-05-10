(ns base-design.scenes.scratch
  (:require [clunk.core :as c]
            [clunk.input :as i]
            [clunk.palette :as p]
            [clunk.shape :as shape]
            [clunk.util :as u]))

(def coral-pink (p/hex->rgba "#FF9B85"))
(def transp-red [1 0 0 0.4])

(defn sprites
  "The initial list of sprites for this scene"
  [{:keys [window] :as state}]
  [])

(defn draw-1
  [{:keys [window] :as state}]
  (let [lpos (u/window-pos window [0.25 0.5])
        rpos (u/window-pos window [0.75 0.5])

        ;; floor disc
        fr 150
        fd (* fr 2)
        floor-size [fd fd]

        ;; wheel gear
        wr 75
        wd (* wr 2)
        wheel-size [wd wd]
        
        ;; motor
        mw 20
        mh 20
        ml 40
        wrm-radius (- (/ mw 2) 2) ;; guess?
        wrm-depth (* wrm-radius 6)
        wrm-d (* wrm-radius 2)
        wrm-size [wrm-d wrm-d]
        top-wor-pos (fn [mpos]
                      (mapv - mpos [(/ (- wrm-d mw) 2) wrm-depth]))
        front-worm-pos (fn [mpos]
                         (mapv - (map + (map #(/ % 2) [mw mh])  mpos) (map #(/ % 2) wrm-size)))

        ;; top assembly
        tr 200
        td (* tr 2)
        tt 20]

    ;;;; top view
    (let [floor-pos (mapv - lpos (map #(/ % 2) floor-size))
          wheel-pos (mapv - lpos (map #(/ % 2) wheel-size))
          motor-pos (mapv + lpos [(+ wr (/ (- wrm-d mw) 2)) (/ wrm-depth 2)])
          top-pos (mapv - lpos [tr (/ tt 2)])]
      ;; draw floor disc
      (shape/draw-ellipse! state floor-pos floor-size p/black :line-width 3)
      ;; draw wheel gear
      (shape/draw-ellipse! state wheel-pos wheel-size p/cyan :line-width 3)
      ;; motor
      (shape/fill-rect! state motor-pos [mw ml] p/black)
      (shape/fill-rect! state (top-wor-pos motor-pos) [wrm-d wrm-depth] p/white)
      ;; top assembly
      (shape/fill-rect! state top-pos [td tt] transp-red))

    ;;;; side view
    (let [fh 20
          wh wrm-d
          floor-pos (mapv + [0 (+ fr mh)] (mapv - rpos (map #(/ % 2) floor-size)))
          wheel-pos (mapv - rpos (map #(/ % 2) [wd 0]))
          motor-pos (mapv + rpos [(+ wr (/ (- wrm-d mw) 2)) 0])
          ud (- fd 30)
          uh 10
          ug 15
          under-pos (mapv + [0 (+ wh fh ug)] (mapv - rpos (map #(/ % 2) [ud 0])))
          axle-w 20
          bt 20
          bd (+ axle-w (* bt 2))
          bh fh
          bearing-pos (mapv + rpos [(- (/ bd 2)) bh])
          top-pos (mapv - rpos [tr (+ td 5)])]
      ;; draw floor disc
      (shape/draw-rect! state floor-pos [fd fh] p/black :line-width 3)
      ;; motor
      (shape/fill-rect! state motor-pos [mw mh] p/black)
      (shape/fill-ellipse! state (front-worm-pos motor-pos) wrm-size p/white)
      ;; draw wheel gear
      (shape/draw-rect! state wheel-pos [wd wh] p/cyan :line-width 3)
      ;; draw bearing
      (shape/fill-rect! state bearing-pos [bd bh] [0.7 0.7 0.7 0.9])
      ;; draw under-base
      (shape/draw-rect! state under-pos [ud uh] p/cyan :line-width 3)
      ;; draw under-base axle
      (shape/draw-rect! state (mapv + rpos [(- (/ axle-w 2)) wh]) [axle-w (+ fh ug)] p/cyan :line-width 3)
      ;; top assembly
      (shape/fill-ellipse! state top-pos [td td] transp-red)
      (shape/fill-rect! state (mapv + rpos [(- 10 fr) -60]) [10 80] transp-red)
      (shape/fill-rect! state (mapv + rpos [(- fr 20) -60]) [10 80] transp-red))))

(defn draw-2
  [{:keys [window] :as state}]
  (let [lpos (u/window-pos window [0.25 0.5])
        rpos (u/window-pos window [0.75 0.5])

        ;; floor disc
        fr 150
        fd (* fr 2)
        floor-size [fd fd]

        ;; wheel gear
        wr 110
        wd (* wr 2)
        wheel-size [wd wd]
        
        ;; motor
        mw 20
        mh 20
        ml 40
        wrm-radius (- (/ mw 2) 2) ;; guess?
        wrm-depth (* wrm-radius 6)
        wrm-d (* wrm-radius 2)
        wrm-size [wrm-d wrm-d]
        top-wor-pos (fn [mpos]
                      (mapv - mpos [(/ (- wrm-d mw) 2) wrm-depth]))
        front-worm-pos (fn [mpos]
                         (mapv - (map + (map #(/ % 2) [mw mh])  mpos) (map #(/ % 2) wrm-size)))

        ;; top assembly
        tr 150
        td (* tr 2)
        tt 20]

    ;;;; top view
    (let [floor-pos (mapv - lpos (map #(/ % 2) floor-size))
          wheel-pos (mapv - lpos (map #(/ % 2) wheel-size))
          motor-pos (mapv + lpos [(+ wr (/ (- wrm-d mw) 2)) (/ wrm-depth 2)])
          top-pos (mapv - lpos [tr (/ tt 2)])]
      ;; draw floor disc
      (shape/draw-ellipse! state floor-pos floor-size p/black :line-width 3)
      ;; draw wheel gear
      (shape/draw-ellipse! state wheel-pos wheel-size p/cyan :line-width 3)
      ;; motor
      (shape/fill-rect! state motor-pos [mw ml] p/black)
      (shape/fill-rect! state (top-wor-pos motor-pos) [wrm-d wrm-depth] p/white)
      ;; top assembly
      (shape/fill-rect! state top-pos [td tt] transp-red))

    ;;;; side view
    (let [fh 20
          wh wrm-d
          floor-pos (mapv + [0 (+ fr mh)] (mapv - rpos (map #(/ % 2) floor-size)))
          wheel-pos (mapv - rpos (map #(/ % 2) [wd 0]))
          motor-pos (mapv + rpos [(+ wr (/ (- wrm-d mw) 2)) 0])
          axle-w 20
          bt 20
          bd (+ axle-w (* bt 2))
          bh fh
          bearing-pos (mapv + rpos [(- (/ bd 2)) bh])
          top-pos (mapv - rpos [tr (+ td 5)])]
      ;; draw floor disc
      (shape/draw-rect! state floor-pos [fd fh] p/black :line-width 3)
      ;; motor
      (shape/fill-rect! state motor-pos [mw mh] p/black)
      (shape/fill-ellipse! state (front-worm-pos motor-pos) wrm-size p/white)
      ;; draw wheel gear
      (shape/draw-rect! state wheel-pos [wd wh] p/cyan :line-width 3)
      ;; draw bearing
      (shape/fill-rect! state bearing-pos [bd bh] [0.7 0.7 0.7 0.9])
      ;; draw whee-gear axle
      (shape/draw-rect! state (mapv + rpos [(- (/ axle-w 2)) wh]) [axle-w bh] p/cyan :line-width 3)
      ;; top assembly
      (shape/fill-ellipse! state top-pos [td td] transp-red)
      (shape/fill-rect! state (mapv + rpos [(- 45 fr) -45]) [10 45] transp-red)
      (shape/fill-rect! state (mapv + rpos [(- fr 55) -45]) [10 45] transp-red))))

(defn draw-level-01!
  "Called each frame, draws the current scene to the screen"
  [{:keys [window current-scene] :as state}]
  (c/draw-background! coral-pink)
  (let [{:keys [designs current-design]} (get-in state [:scenes current-scene])
        {:keys [title draw-fn]} (nth designs current-design)]
    (draw-fn state)))

(defn update-level-01
  "Called each frame, update the sprites in the current scene"
  [state]
  (Thread/sleep 200)
  state)

(defn k
  [{:keys [current-scene] :as state} e]
  (let [{:keys [designs current-design]} (get-in state [:scenes current-scene])]
    (cond
      (i/is e :key i/K_LEFT)
      (assoc-in state [:scenes current-scene :current-design] (mod (dec current-design) (count designs)))

      (i/is e :key i/K_RIGHT)
      (assoc-in state [:scenes current-scene :current-design] (mod (inc current-design) (count designs)))

      :else
      state)))

(defn init
  "Initialise this scene"
  [state]
  {:sprites (sprites state)
   :draw-fn draw-level-01!
   :update-fn update-level-01
   :key-fns [k]
   :current-design 0
   :designs [{:title ""
              :draw-fn #'draw-1}
             {:title ""
              :draw-fn #'draw-2}]})
