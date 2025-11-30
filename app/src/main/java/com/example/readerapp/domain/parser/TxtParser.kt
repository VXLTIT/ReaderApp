package com.example.readerapp.domain.parser

import java.io.File

class TxtParser {

    public fun getTextFromFile(file: File): String? {
        return file.readText()
    }
}