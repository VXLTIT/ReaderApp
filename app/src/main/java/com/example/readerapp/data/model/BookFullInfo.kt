package com.example.readerapp.data.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class BookWithAuthors(
    @Embedded val book: Book,
    @Relation(
        parentColumn = "bookId",
        entityColumn = "authorId",
        associateBy = Junction(BookAuthor::class)
    )
    val authors: List<Author>
)

data class BookWithTags(
    @Embedded val book: Book,
    @Relation(
        parentColumn = "bookId",
        entityColumn = "tagId",
        associateBy = Junction(BookTag::class)
    )
    val tags: List<Tag>
)

data class BookWithFiles(
    @Embedded val book: Book,
    @Relation(
        parentColumn = "bookId",
        entityColumn = "bookId"
    )
    val files: List<BookFile>
)

data class BookFullInfo (
    @Embedded val book: Book,

    @Relation(
        parentColumn = "bookId",
        entityColumn = "fileId",
        entity = BookFile::class
    )
    val files: List<BookFile> = emptyList(),

    @Relation(
        parentColumn = "bookId",
        entityColumn = "authorId",
        associateBy = Junction(BookAuthor::class),
        entity = Author::class
    )
    val authors: List<Author> = emptyList(),

    @Relation(
        parentColumn = "bookId",
        entityColumn = "tagId",
        associateBy = Junction(BookTag::class),
        entity = Tag::class
    )
    val tags: List<Tag> = emptyList(),

    @Relation(
        parentColumn = "bookId",
        entityColumn = "collectionId",
        associateBy = Junction(BookCollection::class),
        entity = Collection::class
    )
    val collections: List<Collection> = emptyList(),

    @Relation(
        parentColumn = "bookId",
        entityColumn = "genreId",
        associateBy = Junction(BookGenre::class),
        entity = Genre::class
    )
    val genres: List<Genre> = emptyList(),

    @Relation(
        parentColumn = "bookId",
        entityColumn = "chapterId",
        entity = Chapter::class
    )
    val chapters: List<Chapter> = emptyList()
)