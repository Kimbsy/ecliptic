#include <SD.h>

#define LED 13
#define STEPS_PER_REV 200

#define UART_TX 14 // yellow wire
#define UART_RX 15 // white wire

const int chip_select = BUILTIN_SDCARD;

struct motor {
    int id;
    int dirPin;
    int stepPin;
};

motor m1 = {1, 6, 7};
motor m2 = {2, 8, 9};

void setupMotor(motor m) {
    pinMode(m.dirPin, OUTPUT);
    pinMode(m.stepPin, OUTPUT);    
}

void setupUART() {
    // 14/15 is Serial 3 for Teensy 4.1
    Serial3.begin(115200, SERIAL_8N1);
    while (!Serial3) {delay(100);}
}

/**
 * Util function, use to save credentials initially.
 */
void writeCreds() {
    SD.remove("credentials.txt");
    File creds_file = SD.open("credentials.txt", FILE_WRITE);

    if (creds_file) {
        creds_file.println("REPLACE WITH SSID");
        creds_file.println("REPLACE WITH PASSWORD");
        creds_file.close();
    }
}

String wifi_ssid;
String wifi_password;

void fetchCreds() {
    if (!SD.begin(chip_select)) {
        Serial.println("Card failed, or not present");
        return;
    }
    Serial.println("Card initialised");

    File creds_file = SD.open("credentials.txt");

    if (creds_file) {
        Serial.println("READING:");
        boolean reading_ssid = true;
        while (creds_file.available()) {
            char c = creds_file.read();
            if (c == '\r') {
                reading_ssid = false;
                // read the additional '\n'
                creds_file.read();
            } else {
                if (reading_ssid) {
                    wifi_ssid += c;
                } else {
                    wifi_password += c;
                }
            }
        }
        creds_file.close();
    }

    Serial.println("Wifi SSID: " + wifi_ssid);
}

// @TODO: does readLine need to block until it gets some data? probably right? might be very easy to get into deadlocks

/**
 * Read a line from the shared UART connection.
 */
String readLine() {
    String out = "";
    while (Serial3.available()) {
        char c = (char) Serial3.read();
        if (c == '\n') {
            return out;
        }
        out += c;
    }
    Serial.println("Read line: " + out);
    return out;
}

/**
 * Write a line to the shared UART connection.
 */
void writeLine(String s) {
    Serial.println("Writing line: " + s);
    // don't use println, this way we control exactly which newline
    // chars we send.
    Serial3.print(s + '\n');
    Serial3.flush();
}

void sendCredsCommand() {
    writeLine("CREDS");
    writeLine(wifi_ssid);
    writeLine(wifi_password);
}

void sendTimeCommand() {
    Serial.println("Sending time command");
    writeLine("TIME");
    String month = readLine();

    // if something failed while getting time ESP will return a single
    // "-1" line.
    if (month == "-1") {
        return;
    }

    String day = readLine();
    String hour = readLine();
    String minute = readLine();
    String second = readLine();

    // @TODO: actually persist, then use this data
    Serial.println("MONTH:  " + String(month));
    Serial.println("DAY:    " + String(day));
    Serial.println("HOUR:   " + String(hour));
    Serial.println("MINUTE: " + String(minute));
    Serial.println("SECOND: " + String(second));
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

void setup() {
    Serial.begin(9600);
    pinMode(LED, OUTPUT);

    // a bit of time to connect serial monitor
    delay(7000);

    setupMotor(m1);
    setupMotor(m2);
    setupUART();
    fetchCreds();
    sendCredsCommand();
}

void loop() {

    sendTimeCommand();

    delay(5000);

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
