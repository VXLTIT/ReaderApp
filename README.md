# ReaderAppD
## What's it?
**ReaderAppD** - An Android-app for organizing personal library and reading books.
![img.png](screenshots/ReaderAppD_banner.jpg)
## Features
- Reading e-books.
- Organizing books into collections.
- Customizing text display.
- Viewing reading time statistics.
- Using OPDS catalogs.
- Summarizing text using AI.
- Convenient book-sharing options.
- Dark and light themes.
- Support for English and Russian languages.
- Support for .pdf, .epub, .fb2, .txt files.
- *Some features may be incomplete or subject to change*
## Technology Stack
- Kotlin
- Android SDK
- XML Views
- Room
- Hilt
- OkHttp
- epubLib, AndroidPdfViewer
- Glide
## Architecture
The separation of responsibilities between the UI, the ViewModel, and the data layer was taken into account. The main approach is MVVM.
## Requirements
- Android 8.0 or higher.
## Getting Started
1. Clone the repository:
``git clone https://github.com/VXLTIT/ReaderApp.git``
2. Open the project in Android Studio.
3. Wait for Gradle Synchronization.
4. Add Gemini Api Key to the `local.properties` file:
``GEMINI_API_KEY=your_api_key``
If you don't have a key, you can leave the line above as is
5. Run the application

## More Screenshots
![img.png](screenshots/book_screen.png)
![img.png](screenshots/statistics_screen.png)
![img.png](screenshots/export_screen.png)
![img.png](screenshots/reading_screen.png)
![img.png](screenshots/text_display_options_dialog.png)
![img.png](screenshots/memory_usage_screen.png)
![img.png](screenshots/collections_dialog.png)

