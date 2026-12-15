# time

We're using an ESP32C3 to fetch the current time from the internet.

## Running

We've got the `platformio-mode` package in emacs, so we can build the project with `C-c i b`, we can upload it to the teensy with `C-c i u`.

Once the teensy is running uLisp we can interact with the REPL using the platformio device monitor (instead of the Arduino IDE serial monitor) with `C-c i m`.

@NOTE: this doesn't seem to work properly, we see output but can't input. However we can connect from the terminal with `pio device monitor` where we can input our s-expressions to evaluate.

## To Do

- figure out how to connect to wifi
- figure out how to get UTC time
- figure out how to talk to the teensy via a serial connection
- figure out how to accept wifi creds from the teensy
