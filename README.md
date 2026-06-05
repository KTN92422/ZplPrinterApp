# ZPL Print Manager

ZPL Print Manager is an Android mobile application designed for managing and printing labels using Zebra printers. This application allows users to select predefined label types and print them via Bluetooth-connected Zebra devices.

## Project Structure

The project is organized as follows:

```
ZplPrinterApp
├── app
│   ├── libs
│   │   └── ZSDK_ANDROID_MULTI.jar              ← Zebra SDK for Bluetooth communication
│   ├── src
│   │   ├── main
│   │   │   ├── java/com/sirket/zplprintmanager
│   │   │   │   ├── data
│   │   │   │   │   ├── db
│   │   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   │   ├── PrinterDao.kt
│   │   │   │   │   │   └── PrintLogDao.kt
│   │   │   │   │   ├── model
│   │   │   │   │   │   ├── Printer.kt
│   │   │   │   │   │   ├── PrintLog.kt
│   │   │   │   │   │   └── LabelTemplate.kt
│   │   │   │   │   └── repository
│   │   │   │   │       ├── PrinterRepository.kt
│   │   │   │   │       ├── PrintLogRepository.kt
│   │   │   │   │       └── LabelRepository.kt
│   │   │   │   ├── bluetooth
│   │   │   │   │   ├── BluetoothHelper.kt
│   │   │   │   │   └── ZebraPrinterService.kt
│   │   │   │   ├── ui
│   │   │   │   │   ├── print
│   │   │   │   │   │   ├── PrintFragment.kt
│   │   │   │   │   │   ├── PrintViewModel.kt
│   │   │   │   │   │   └── LabelAdapter.kt
│   │   │   │   │   ├── printer
│   │   │   │   │   │   ├── PrinterListFragment.kt
│   │   │   │   │   │   ├── AddPrinterFragment.kt
│   │   │   │   │   │   ├── PrinterAdapter.kt
│   │   │   │   │   │   └── PrinterViewModel.kt
│   │   │   │   │   └── history
│   │   │   │   │       ├── HistoryFragment.kt
│   │   │   │   │       ├── HistoryDetailFragment.kt
│   │   │   │   │       ├── HistoryAdapter.kt
│   │   │   │   │       └── HistoryViewModel.kt
│   │   │   │   ├── worker
│   │   │   │   │   └── LogCleanupWorker.kt
│   │   │   │   └── MainActivity.kt
│   │   │   └── res
│   │   │       ├── layout
│   │   │       │   ├── activity_main.xml
│   │   │       │   ├── fragment_print.xml
│   │   │       │   ├── fragment_printer_list.xml
│   │   │       │   ├── fragment_add_printer.xml
│   │   │       │   ├── fragment_history.xml
│   │   │       │   ├── fragment_history_detail.xml
│   │   │       │   ├── item_label.xml
│   │   │       │   ├── item_printer.xml
│   │   │       │   └── item_log.xml
│   │   │       ├── navigation
│   │   │       │   └── nav_graph.xml
│   │   │       └── values
│   │   │           ├── strings.xml
│   │   │           ├── colors.xml
│   │   │           └── themes.xml
│   │   └── test
│   │       └── java/com/sirket/zplprintmanager
│   │           ├── PrinterDaoTest.kt
│   │           ├── PrintLogDaoTest.kt
│   │           └── ZebraPrinterServiceTest.kt
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Features

- **Label Selection and Printing**: Users can select from predefined label types and print them directly to connected Zebra printers.
- **Printer Management**: Users can add, edit, and delete printer records, including setting a default printer.
- **Print History**: The application maintains a log of all print operations, allowing users to view and manage their print history.

## Requirements

- Android 9 (API 28) or higher
- Kotlin programming language
- Zebra Link-OS SDK for Bluetooth communication

## Setup Instructions

1. Clone the repository:
   ```
   git clone <repository-url>
   ```

2. Open the project in Android Studio.

3. Ensure that the Zebra SDK (`ZSDK_ANDROID_MULTI.jar`) is placed in the `app/libs` directory.

4. Sync the project with Gradle files.

5. Run the application on a compatible Zebra device or emulator.

## Usage

- Launch the application and select a label type from the main screen.
- Choose a connected printer or add a new one if necessary.
- Press the print button to send the label to the printer.
- View print history and manage printer settings through the respective screens.

## License

This project is licensed under the MIT License. See the LICENSE file for more details.