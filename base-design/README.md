# base-design

Using clunk to plan the design of the base unit.

## Running locally

Run the clunk game to see sketches of the design:

``` bash
lein run
```

To generate the stls, start openscad:

``` bash
openscad CAD/base.scad
```

and evaluate the `base-design.base.clj` namespace to see the model, then run:

``` bash
openscad -o CAD/base.stl CAD/base.scad
```

or press `f6` to render and `f7` to export as stl in openscd
