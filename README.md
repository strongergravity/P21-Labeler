# P21 Labeler

An open-source, MIT-licensed Android app built with Kotlin and Jetpack Compose for designing and printing **14 × 40 mm** thermal labels to the **Nelko P21** Bluetooth label printer.

## Features

- **Bluetooth Printer Connection**: Connects to paired or newly discovered Nelko P21 printers via Bluetooth Classic (SPP/RFCOMM) with BLE GATT (`ff00`/`ff02`/`ff01`) fallback, displays real-time connection status and battery level (`BATTERY?`), and lets you save a preferred default printer.
- **14 × 40 mm Label Printing & Alignment**: Renders crisp 1-bit monochrome thermal bitmaps (203 DPI), aligns the label roll (`GAP` / `HOME` / `FORMFEED`), and automatically advances the roll ready for the next label after printing.
- **Live Label Editor**:
  - Accurate 40 × 14 mm preview pane alongside a multi-line text input box.
  - 6-way alignment bar directly beneath the preview pane (X-axis: Left, Center, Right; Y-axis: Top, Center, Bottom).
  - Multiple bundled open-source fonts (Roboto, Plus Jakarta Sans, Space Grotesk, JetBrains Mono, Playfair Display, Pacifico, Oswald), font size control, and toggleable word-wrapping.
- **Categorized Clip Art Library**: Over 70 monochromatic vector icons organized by category (Home & Storage, Office & Tech, Tools & Workshop, Food & Pantry, Symbols & Arrows, Shipping & Retail) with instant keyword search.
- **Local Label Library**: Save, reopen, duplicate, and manage labels locally using Room database—no cloud account or internet connection required.

## License

Released under the [MIT License](LICENSE).
