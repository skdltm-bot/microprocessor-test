# v12 physical output protocol evidence

The source was inspected against cached ARM kernel modules previously pulled from the HBE-SM9-Smart BSP. Disassembly is evidence for the ABI, not a successful physical-device test. A different kernel module may use different commands. No kernel modules are installed or replaced by this app.

## Text LCD: /dev/sm9s5422_textlcd

Inspected module SHA-256: 858DBF26912B724B94CF4FFB111C7B3A99F7A0AE8E5F7C113A973FE6EC1166D4.

Inspected sm9s5422_textlcd_ioctl at .text 0x754 subtracts 0x5631 and dispatches 13 cases.

| ioctl | Inspected target | v12 use |
|---|---|---|
| 0x5631 | setcommand(0x38) | 8-bit, two-line function setup |
| 0x5632 | display_control(0) -> setcommand(0x0c) | display ON |
| 0x5633 | display_control(1) -> setcommand(0x08) | not sent |
| 0x5638 | setcommand(0x06) | increment entry mode |
| 0x563a | setcommand(0x01) | clear once on opening |
| 0x563b | set_ddram_address(0) -> 0x80 | line one |
| 0x563c | set_ddram_address(1) -> 0xc0 | line two |
| 0x563d | writebyte(arg) | one scalar character, NOT a user pointer |

v12 sends exactly 16 printable ASCII characters per line, padding spaces to erase older characters. LCD ioctls run on RescueTextLCD, never the UI thread. The native return value preserves -errno. No unverified 32-byte write protocol is used.

## Piezo: /dev/sm9s5422_piezo

Inspected module SHA-256: 82C1347FDE0EC98A08B5C963595B480839128B9D927DFC46BA7F9847A151604A.

Inspected sm9s5422_piezo_write at .text 0xa0 copies count bytes from the user buffer into a local integer. It then indexes period_table with that integer. The table is 0x60 bytes = 24 uint32 entries (0..23), and the routine performs a fixed approximately 500ms note before setting duty to zero.

- Every call writes exactly sizeof(int32_t) = 4 bytes. Never send an ASCII digit/string, a variable-size buffer, or an arbitrary frequency.
- Validate note index 0..23 before write; current patterns use 0,4,7 only.
- Success return 0 is accepted because this BSP returns 0 after playback.
- Patterns: target complete 7; warning 0,0; final success 0,4,7; failure 7,0.
- Dedicated RescuePiezo thread; at most one pending pattern; warning rate limited. No Android speaker fallback that could be mistaken for physical Piezo output.
- Pausing discards queued notes. A kernel write already in progress can finish its current ~500ms note.

## Other interfaces

- LED: /dev/sm9s5422_led, eight bytes with each byte 0 or 1. BSP may return 0 on success.
- FND: /dev/sm9s5422_segment, six numeric bytes 0..9, repeatedly scanned by RescueFND. Return 0 or 6 accepted, error number retained. Scan success does not prove illumination.
- Motor: prefer existing /dev/sm9s5422_motor ioctl commands 5/6/7 from Week13; otherwise /dev/sm9s5422_step with four single-phase coil bytes, using the physically tested 20 ms dwell (see MOTOR_FIX_103.md). Model assumes 48 steps/revolution. There is no physical position sensor; position is relative and approximate.
- Button: /dev/sm9s5422_interrupt, existing 100-byte ASCII press event ABI, including success-with-zero-byte-count behavior. No release event is available.
- ADC: default /sys/devices/12d10000.adc/iio:device0/in_voltage4_raw. Selected channel/endpoints persist under board_hardware_v12, separately from monster_inventory_v1.

## Thread ownership

Per-device Java locks serialize old and new workers during Activity transitions. FND, LED, motor, LCD and Piezo each have separate workers. Native calls are never made from gameplay UI callbacks. A failed device does not stop other device workers; output opening is retried every two seconds. The app never changes permissions, loads modules, uninstalls apps, or grants itself root.

## Physical verification still required

No ADB board was connected during the v12 build. Match the actually loaded BSP to the inspected module before diagnosing protocol mismatch. Inspect open/write/errno in the dedicated diagnostics screen and verify visible/audible output. Both software result and real response are required for acceptance.

