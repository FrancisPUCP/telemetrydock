# TelemetryDock Line Protocol v1

Your board sends **one packet per line** over serial (USB or a radio module).

```
TD,<seq>,<key>=<value>[,<key>=<value>...][*<checksum>]
```

Example:

```
TD,42,ax=0.021,ay=-0.013,az=9.812,alt=152.3,temp=23.1*71
```

| Part | Rules |
|------|-------|
| `TD` | Fixed prefix. Lines without it are **ignored**, so `Serial.println("debug...")` never breaks anything. |
| `<seq>` | Packet counter, integer ≥ 0. Lets the ground station detect lost packets. |
| `<key>` | Lowercase letter, then lowercase letters, digits or `_`. Max 32 chars. No duplicates. |
| `<value>` | A finite number: `9.81`, `-3`, `1.5e3`. |
| Fields | 1 to 32 per packet. Any names you want: `alt`, `ax`, `batt_v`, `gps_lat`... |
| `*<checksum>` | **Optional.** Two hex digits: XOR of every character before the `*`. Recommended over radio links. |
| Line end | `\n` or `\r\n` (what `Serial.println` sends). |

## Computing the checksum

```cpp
uint8_t cs = 0;
for (size_t i = 0; i < body.length(); i++) cs ^= body[i];
// then send: body + "*" + two hex digits of cs
```

A full ESP32 example is in [`examples/esp32`](../examples/esp32).
