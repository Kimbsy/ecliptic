(ns base-design.gears
  (:require [base-design.open-scad :as os]
            [clunk.util :as u]))

(defn involute-gear
  [module thickness shaft-diameter n-teeth]
  (let [pitch (* module 25.4)
        circumference (* pitch n-teeth)
        base-diameter (/ circumference Math/PI)
        base-size [base-diameter base-diameter]
        base-radius (/ base-diameter 2)
        outer-radius (+ base-radius (/ pitch 2))
        offset [(- base-radius) (- base-radius)]
        pitch-positions (mapv (partial mapv + offset)
                              (u/ellipse-points base-size :num-points n-teeth))
        l-marks (take 6 (reverse pitch-positions))
        l-poly (->> l-marks
                    (map-indexed (fn [i [x y :as m]]
                                   (let [offset (first (u/orthogonals m))
                                         [px py] (mapv - m (map (partial * pitch i) (u/normalize offset)))]
                                     [px py])))
                    (concat [(last l-marks) [0 0]])
                    os/generate-polygon)
        r-marks (take 6 (drop (- n-teeth 2) (cycle pitch-positions)))
        r-poly (->> r-marks
                    (map-indexed (fn [i [x y :as m]]
                                   (let [offset (second (u/orthogonals m))
                                         [px py] (mapv - m (map (partial * pitch i) (u/normalize offset)))]
                                     [px py])))
                    (concat [(last r-marks) [0 0]])
                    os/generate-polygon
                    (os/rotate {:z (/ -180 n-teeth)}))
        tooth (os/intersection l-poly
                               r-poly
                               (os/circle {:radius outer-radius}))
        teeth (map (fn [i]
                     (os/rotate {:z (* i (/ 360 n-teeth))} tooth))
                   (range n-teeth))

        gear (->> teeth
                  (apply os/union)
                  (os/union (os/circle {:radius base-radius})))

        ;; @TODO: cutout some clearance

        shafted (os/difference gear (os/circle {:radius (/ shaft-diameter 2)}))]

    (os/linear-extrude {:height thickness} shafted)))
