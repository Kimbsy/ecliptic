const int LED = 10;

boolean on = false;

void setup() {
    pinMode(LED, OUTPUT);
}

void loop() {
    digitalWrite(LED, LOW);
    delay(300);
}
