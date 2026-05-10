(ns base-design.base
  (:require [base-design.open-scad :as os]
            [clunk.util :as u]
            [clunk.palette :as p]
            [base-design.gears :as gears]))

;; colours
(def black [0 0 0])
(def white [1 1 1])
(def cyan [0 1 1])
(def pink [0.9647059 0.50980395 0.54901963])
(def brass [0.70980394 0.6509804 0.25882354])
(def steel [0.80784315 0.827451 0.83137256])
(def dark-steel [0.6 0.6392157 0.6392157])
(def alu [0.8784314 0.8980392 0.8980392])

;;;; unchangeable dimensions

;; small bearing
(def sbid 4)
(def sbod 8)
(def sbt 3)
;; large bearing
(def lbid 20)
(def lbod 42)
(def lbt 12)
;; worm gear
(def wrm-r 5)
(def wrm-l 20)
;; shaft
(def shaft-r 2)
;; coupling
(def cpl-r 7)
(def cpl-l 22)
;; motor
(def mw 20)
(def mh 20)
(def ml 40)

;;;; parameters

;; floor disc, things should scale with this
(def fr 75)
(def ft (- lbt 2))

;; shaft
(def shaft-l 100)

;; motor
(def moff-x (* 36/75 fr))
(def moff-y (/ shaft-l 2))
(def moff-z (- lbt (dec (- (/ mh 2) cpl-r))))

;; worm drive
(def wdoff-x (* 46/75 fr))
(def wdoff-z (+ moff-z (/ mh 2)))

;; wheel gear
(def wg-clearance 6)
(def wgt 8)
(def wg-module 0.1)
(def wg-teeth (* 20/15 fr))
(def wgshft-l (+ wgt wg-clearance ft))

(defn small-bearing
  []
  (let [padding 4]  
    (os/union
     (os/color pink
               (os/difference
                (os/translate {:z -1}
                              (os/union
                               (os/cylinder {:radius (+ padding (/ sbod 2)) :height (+ sbt 2)})
                               (os/translate {:x (- (/ (+ (* padding 2) sbod) 2))}
                                             (os/cube [(+ (* padding 2) sbod) 10 (+ sbt 2)]))))
                (os/translate {:z -2}
                              (os/cylinder {:radius (/ sbod 2) :height (+ sbt 4)}))))
     (os/color dark-steel
               (os/difference (os/cylinder {:radius (/ sbod 2) :height sbt})
                              (os/translate {:z -1}
                                            (os/cylinder {:radius (/ sbid 2) :height (+ sbt 2)})))))))

(defn large-bearing
  []
  (os/color dark-steel
            (os/difference (os/cylinder {:radius (/ lbod 2) :height lbt})
                           (os/translate {:z -1}
                                         (os/cylinder {:radius (/ lbid 2) :height (+ lbt 2)})))))

(defn worm-drive
  []
  (let [cpl-dl 48
        sb-dl -45]
    (os/union
     ;; worm gear
     (os/rotate {:x 90}
                (os/color brass
                          (os/cylinder {:radius wrm-r :height wrm-l :center? true})))
     
     ;; shaft
     (os/rotate {:x 90}
                (os/color steel
                          (os/cylinder {:radius shaft-r :height shaft-l :center? true})))

     ;; coupling
     (os/translate {:y cpl-dl}
                   (os/rotate {:x 90}
                              (os/color alu
                                        (os/cylinder {:radius cpl-r :height cpl-l}))))
     
     

     ;; bearing
     (os/translate {:y sb-dl}
                   (os/rotate {:x 90 :y 180}
                              (small-bearing))))))

(defn motor-base
  []
  (let [padding 5
        length (+ padding moff-y ml)
        width (+ padding padding mw)
        thickness moff-z]
    (os/translate {:x (- padding) :y (- moff-y) :z (- thickness)}
                  (os/color pink
                            (os/cube [width length thickness])))))

(defn motor
  []
  (os/union (os/translate {:y 1}
                          (os/color black 
                                    (os/cube [mw (dec ml) mh])))
            (os/color alu
                      (os/cube [mw 1 mh]))
            (motor-base)))

(defn wheel-gear
  []
  (os/color
   cyan 
   (os/union
    (gears/involute-gear wg-module wgt 0 wg-teeth)
    (os/translate {:z (- wgt wgshft-l)}
                  (os/cylinder {:radius (/ lbid 2) :height wgshft-l})))))

(defn floor-disc
  []
  (os/difference
   (os/color pink
             (os/cylinder {:radius fr :height ft}))
   (os/translate {:z -1}
                 (os/cylinder {:radius (/ lbod 2) :height (+ ft 2)}))))

(defn base
  []

  (os/union
   ;; floor disc
    (floor-disc)

   ;; large bearing
   (large-bearing)

   ;; motor
   (os/translate {:x moff-x :y moff-y :z moff-z}
                 (motor))

   ;; worm drive assembly
   (os/translate {:x wdoff-x :z wdoff-z}
                 (worm-drive))

   ;; wheel gear
   (os/translate {:z (+ ft wg-clearance)}
                 (wheel-gear))))

(os/write (base))
