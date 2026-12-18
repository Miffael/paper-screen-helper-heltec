# Heltec Wireless Paper V1.1 Firmware

Starter PlatformIO project (Arduino framework) for **Heltec Wireless Paper V1.1** (`ESP32-S3FN8`, 2.13" E-Ink `LCMEN2R13EFC1`, LoRa `SX1262`, USB-UART `CP2102`).

## Common Commands

Build the firmware:

```bash
pio run
```

Upload firmware to a connected board:

```bash
pio run -t upload
```

Open the Serial Monitor (`115200` baud):

```bash
pio device monitor
```

## Hardware Notes

- **Manual Bootloader Mode:** if automatic flashing fails, hold `PRG` (`USER`), press and release `RST`, then release `PRG`.
- **LoRa Antenna:** always attach an antenna before enabling LoRa transmissions to avoid damaging the `SX1262` transceiver.
- **Display Power (`Vext`):** the `heltec-eink-modules` library manages display power (`GPIO 45`) automatically.
