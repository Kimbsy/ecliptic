#include <string.h>
#include <WiFi.h>
#include <WiFiClientSecure.h>
#include <HTTPClient.h>

#define URL "https://timeapi.io/api/Time/current/zone?timeZone=UTC"

#define UART_TX 21 // (D6) white wire
#define UART_RX 20 // (D7) yellow wire

const char* root_ca = \
"-----BEGIN CERTIFICATE-----\n" \
"MIIFijCCA3KgAwIBAgIQdY39i658BwD6qSWn4cetFDANBgkqhkiG9w0BAQwFADBf\n" \
"MQswCQYDVQQGEwJHQjEYMBYGA1UEChMPU2VjdGlnbyBMaW1pdGVkMTYwNAYDVQQD\n" \
"Ey1TZWN0aWdvIFB1YmxpYyBTZXJ2ZXIgQXV0aGVudGljYXRpb24gUm9vdCBSNDYw\n" \
"HhcNMjEwMzIyMDAwMDAwWhcNNDYwMzIxMjM1OTU5WjBfMQswCQYDVQQGEwJHQjEY\n" \
"MBYGA1UEChMPU2VjdGlnbyBMaW1pdGVkMTYwNAYDVQQDEy1TZWN0aWdvIFB1Ymxp\n" \
"YyBTZXJ2ZXIgQXV0aGVudGljYXRpb24gUm9vdCBSNDYwggIiMA0GCSqGSIb3DQEB\n" \
"AQUAA4ICDwAwggIKAoICAQCTvtU2UnXYASOgHEdCSe5jtrch/cSV1UgrJnwUUxDa\n" \
"ef0rty2k1Cz66jLdScK5vQ9IPXtamFSvnl0xdE8H/FAh3aTPaE8bEmNtJZlMKpnz\n" \
"SDBh+oF8HqcIStw+KxwfGExxqjWMrfhu6DtK2eWUAtaJhBOqbchPM8xQljeSM9xf\n" \
"iOefVNlI8JhD1mb9nxc4Q8UBUQvX4yMPFF1bFOdLvt30yNoDN9HWOaEhUTCDsG3X\n" \
"ME6WW5HwcCSrv0WBZEMNvSE6Lzzpng3LILVCJ8zab5vuZDCQOc2TZYEhMbUjUDM3\n" \
"IuM47fgxMMxF/mL50V0yeUKH32rMVhlATc6qu/m1dkmU8Sf4kaWD5QazYw6A3OAS\n" \
"VYCmO2a0OYctyPDQ0RTp5A1NDvZdV3LFOxxHVp3i1fuBYYzMTYCQNFu31xR13NgE\n" \
"SJ/AwSiItOkcyqex8Va3e0lMWeUgFaiEAin6OJRpmkkGj80feRQXEgyDet4fsZfu\n" \
"+Zd4KKTIRJLpfSYFplhym3kT2BFfrsU4YjRosoYwjviQYZ4ybPUHNs2iTG7sijbt\n" \
"8uaZFURww3y8nDnAtOFr94MlI1fZEoDlSfB1D++N6xybVCi0ITz8fAr/73trdf+L\n" \
"HaAZBav6+CuBQug4urv7qv094PPK306Xlynt8xhW6aWWrL3DkJiy4Pmi1KZHQ3xt\n" \
"zwIDAQABo0IwQDAdBgNVHQ4EFgQUVnNYZJX5khqwEioEYnmhQBWIIUkwDgYDVR0P\n" \
"AQH/BAQDAgGGMA8GA1UdEwEB/wQFMAMBAf8wDQYJKoZIhvcNAQEMBQADggIBAC9c\n" \
"mTz8Bl6MlC5w6tIyMY208FHVvArzZJ8HXtXBc2hkeqK5Duj5XYUtqDdFqij0lgVQ\n" \
"YKlJfp/imTYpE0RHap1VIDzYm/EDMrraQKFz6oOht0SmDpkBm+S8f74TlH7Kph52\n" \
"gDY9hAaLMyZlbcp+nv4fjFg4exqDsQ+8FxG75gbMY/qB8oFM2gsQa6H61SilzwZA\n" \
"Fv97fRheORKkU55+MkIQpiGRqRxOF3yEvJ+M0ejf5lG5Nkc/kLnHvALcWxxPDkjB\n" \
"JYOcCj+esQMzEhonrPcibCTRAUH4WAP+JWgiH5paPHxsnnVI84HxZmduTILA7rpX\n" \
"DhjvLpr3Etiga+kFpaHpaPi8TD8SHkXoUsCjvxInebnMMTzD9joiFgOgyY9mpFui\n" \
"TdaBJQbpdqQACj7LzTWb4OE4y2BThihCQRxEV+ioratF4yUQvNs+ZUH7G6aXD+u5\n" \
"dHn5HrwdVw1Hr8Mvn4dGp+smWg9WY7ViYG4A++MnESLn/pmPNPW56MORcr3Ywx65\n" \
"LvKRRFHQV80MNNVIIb/bE/FmJUNS0nAiNs2fxBx1IK1jcmMGDw4nztJqDby1ORrp\n" \
"0XZ60Vzk50lJLVU3aPAaOpg+VBeHVOmmJ1CJeyAvP/+/oYtKR5j/K3tJPsMpRmAY\n" \
"QqszKbrAKbkTidOIijlBO8n9pu0f9GBj39ItVQGL\n" \
"-----END CERTIFICATE-----";

WiFiClientSecure* client;
HTTPClient https;

String wifi_ssid;
String wifi_password;

void setupUART() {
    Serial1.begin(115200, SERIAL_8N1, UART_RX, UART_TX);
    while (!Serial1) {delay(100);}
}

void setupWiFi() {
    Serial.println();

    if (WiFi.status() == WL_CONNECTED) {
        Serial.println("WiFi connected");
        Serial.print("IP address: ");
        Serial.println(WiFi.localIP());
        return;
    }

    Serial.print("Connecting to ");
    Serial.println(wifi_ssid);

    Serial.println(wifi_ssid);
    Serial.println(wifi_ssid.length());
    Serial.println(wifi_password);
    Serial.println(wifi_password.length());

    WiFi.mode(WIFI_STA);
    WiFi.begin(wifi_ssid, wifi_password);

    while (WiFi.status() != WL_CONNECTED) {
        delay(500);
        Serial.print(".");
    }
    Serial.println("");

    Serial.println("WiFi connected");
    Serial.print("IP address: ");
    Serial.println(WiFi.localIP());

    client = new WiFiClientSecure;
    client->setCACert(root_ca);
}

/**
 * Read a line from the shared UART connection.
 */
String readLine() {
    String out = "";
    while (Serial1.available()) {
        char c = (char) Serial1.read();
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
    Serial1.print(s + '\n');
    Serial1.flush();
}

// {"year":2026,"month":12,"day":18,"hour":20,"minute":44,"seconds":19,"milliSeconds":306,"dateTime":"2026-12-18T20:44:19.3068773","date":"12/18/2026","time":"20:44","timeZone":"UTC","dayOfWeek":"Friday","dstActive":false}

int parseKey(String json, const char* key) {
    int p = 0;
    String search = "\"" + String(key) + "\"";
    int l = search.length();
    String val = "";
    while (val.length() == 0 && p < json.length()) {
        if (search.equals(json.substring(p, p + l))) {
            val = json.substring(p + l + 1, p + l + 3);
        }
        p++;
    }

    // handle single digits, turn "4," into "04"
    if (val[1] == ',') {
        val[1] = val[0];
        val[0] = '0';
    }

    // convert to int
    int out = 0;
    out += 10 * (val[0] - 48);
    out += val[1] - 48;

    return out;
}

void handleCredsCommand() {
    Serial.println("> Handling CREDS command");
    wifi_ssid = readLine();
    wifi_password = readLine();
    setupWiFi();
}

// @TODO: if we get a non-200 response, we should double check wifi is still connected and reconnect if not.

void handleTimeCommand() {
    Serial.println("> Handling TIME command");

    // begin the connection
    if (https.begin(*client, URL)) {
        // send the http request
        int http_code = https.GET();
        // code is negative on error
        if (http_code > 0) {
            Serial.println(http_code);
            if (http_code == HTTP_CODE_OK) {
                String body = https.getString();
                Serial.println(body);

                //extract the values we care about from the json.
                int month = parseKey(body, "month");
                int day = parseKey(body, "day");
                int hour = parseKey(body, "hour");
                int minute = parseKey(body, "minute");
                int second = parseKey(body, "seconds");

                writeLine(String(month));
                writeLine(String(day));
                writeLine(String(hour));
                writeLine(String(minute));
                writeLine(String(second));
            }
        } else {
            Serial.printf("request failed: %s\n", https.errorToString(http_code).c_str());
            // send error value, need to send something
            writeLine("-1");
        }
        // close connection
        https.end();
    } else {
        Serial.println("unable to connect to host");
        // send error value, need to send something
        writeLine("-1");
    }
}

void handleCommands() {
    if (Serial1.available()) {
        String command = readLine();
        Serial.println(command);
        Serial.println(command.length());
        if (command == String("CREDS")) {
            handleCredsCommand();
        } else if (command == String("TIME")) {
            Serial.println("AHHHHH");
            handleTimeCommand();
        }
    }
}

void setup() {
    Serial.begin(9600);
    while (!Serial) {delay(100);}

    setupUART();

    delay(3000);

    Serial.println("STARTING!!!!!");
}

void loop() {
    handleCommands();
}
