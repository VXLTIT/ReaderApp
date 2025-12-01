import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import java.io.File

class BookListAdapter(
    private val onBookClick: (Book) -> Unit
) : ListAdapter<Book, BookListAdapter.BookViewHolder>(BookDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position), onBookClick)
    }

    class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.textTitle)
        private val authorTextView: TextView = itemView.findViewById(R.id.textAuthor)
        private val bookCover: ImageView = itemView.findViewById(R.id.book_cover)

        private val descriptionTextView: TextView = itemView.findViewById(R.id.textDescription)

        fun bind(book: Book, onBookClick: (Book) -> Unit) {
            titleTextView.text = book.title
            // Пока авторы не подгружены — можно оставить как "Не указано"
            // Позже можно заменить на запрос авторов по bookId
            authorTextView.text = "Автор: неизвестен"
            descriptionTextView.text = book.description


            // TODO make better then

            if (!book.coverPath.isNullOrEmpty()) {
                val coverFile = File(itemView.context.filesDir, "images/${book.coverPath}")
                if (coverFile.exists()) {
                    val bitmap = BitmapFactory.decodeFile(coverFile.absolutePath)
                    bookCover.setImageBitmap(bitmap)
                } else {
                    bookCover.setImageResource(R.drawable.book)
                }
            } else {
                bookCover.setImageResource(R.drawable.book)
            }
            itemView.setOnClickListener { onBookClick(book) }
        }
    }
}

class BookDiffCallback : DiffUtil.ItemCallback<Book>() {
    override fun areItemsTheSame(oldItem: Book, newItem: Book): Boolean {
        return oldItem.bookId == newItem.bookId
    }

    override fun areContentsTheSame(oldItem: Book, newItem: Book): Boolean {
        return oldItem == newItem
    }
}