#define LED 13
#define STEPS_PER_REV 200

#define UART_TX 14 // yellow wire
#define UART_RX 15 // white wire

struct motor {
    int id;
    int dirPin;
    int stepPin;
};

motor m1 = {1, 6, 7};
motor m2 = {2, 8, 9};

void setupMotor(motor m) {
    Serial.print(m.dirPin);
    Serial.print(", ");
    Serial.println(m.stepPin);
    pinMode(m.dirPin, OUTPUT);
    pinMode(m.stepPin, OUTPUT);    
}

void setupUART() {
    // 14/15 is Serial 3 for Teensy 4.1
    Serial3.begin(115200, SERIAL_8N1);
    while (!Serial3) {delay(100);}
}

void setup() {
    Serial.begin(9600);
    pinMode(LED, OUTPUT);

    setupMotor(m1);
    setupMotor(m2);

    setupUART();

    delay(3000);

}

void blink(int time) {
    digitalWrite(LED, HIGH);
    delay(time);
    digitalWrite(LED, LOW);
    delay(time);
}

void move(motor m, double angle) {

    // @TODO: figure out printf to serial for neater interpolation?
    Serial.print("Moving motor ");
    Serial.print(m.id);
    Serial.print(" ");
    Serial.print(angle);
    Serial.println(" degrees");

    // set the direction and normalise the value
    if (angle < 0) {
        digitalWrite(m.dirPin, LOW); // anticlockwise
        angle *= -1;
    } else {
        digitalWrite(m.dirPin, HIGH); // clockwise
    }

    double steps = (angle / 360.0) * STEPS_PER_REV;

    for (int i = 0; i < steps; i++) {
        digitalWrite(m.stepPin, HIGH);
        delayMicroseconds(1000);
        digitalWrite(m.stepPin, LOW);
        delayMicroseconds(1000);
    }
}

void loop() {

    Serial.println("SENDING!");
    Serial3.println("Hello from teensy!");
    Serial3.flush();

    delay(1000);

    /* delay(1000); */

    /* move(m1, 180); */
    /* move(m1, -180); */
    /* blink(500); */

    /* delay(1000); */

    /* move(m2, 180); */
    /* move(m2, -180); */
    /* blink(250); */
    /* blink(250); */

    /* Serial.print("FOO\n");    */
}
