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
(def steel [0.80784315 0.827451 0.83137256])
(def dark-steel [0.6 0.6392157 0.6392157])
(def alu [0.8784314 0.8980392 0.8980392])

;; motor
(def mw 20)
(def mh 20)
(def ml 40)

;; small bearing
(def sbid 4)
(def sbod 8)
(def sbt 3)

;;large bearing
(def lbid 20)
(def lbod 42)
(def lbt 12)

;; floor disc
(def fr 150)
(def fh 20)

;; wheel gear
(def wg-clearance 3)
(def wgt 10)
(def wgshft-l (+ wgt wg-clearance fh))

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
  (let [shaft-r 2
        cpl-r 7
        cpl-l 22
        cpl-dl -2
        wrm-r 5
        wrm-l 20
        worm-dl -40
        sb-dl -90]
    (os/union
     ;; shaft
     (os/rotate {:x 90}
                (os/color steel
                          (os/cylinder {:radius shaft-r :height 100})))

     ;; coupling
     (os/translate {:y cpl-dl}
                   (os/rotate {:x 90}
                              (os/color alu
                                        (os/cylinder {:radius cpl-r :height cpl-l}))))
     
     ;; worm gear
     (os/translate {:y worm-dl}
                   (os/rotate {:x 90}
                              (os/color brass
                                        (os/cylinder {:radius wrm-r :height wrm-l}))))

     ;; bearing
     (os/translate {:y sb-dl}
                   (os/rotate {:x 90 :y 180}
                              (small-bearing))))))

(defn motor
  []
  (os/union (os/translate {:y 1}
                          (os/color black 
                                    (os/cube [mw (dec ml) mh])))
            (os/color alu
                      (os/cube [mw 1 mh]))))

(defn wheel-gear
  []
  (os/color
   cyan 
   (os/union
    (gears/involute-gear 0.1 wgt 20 260)
    (os/translate {:z (- wgt wgshft-l)}
                  (os/cylinder {:radius (/ lbid 2) :height wgshft-l})))))

(defn floor-disc
  []
  (os/difference
   (os/color pink
             (os/cylinder {:radius fr :height fh}))
   (os/translate {:z -1}
                 (os/cylinder {:radius (/ lbod 2) :height (+ fh 2)}))))

(defn base
  []

  (os/union
   ;; floor disc
    (floor-disc)

   ;; large bearing
   (large-bearing)

   ;; motor + worm drive assembly
   (os/translate {:x 100 :z fh :y 50}
                 (os/union (motor)
                           (os/translate {:x (+ (/ mh 2)) :z (+ (/ mw 2))}
                                         (worm-drive))))

   ;; wheel gear
   (os/translate {:z (+ fh wg-clearance)}
                 (wheel-gear))
   ))

(os/write (base))
