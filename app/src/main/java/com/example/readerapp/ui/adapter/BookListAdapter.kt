import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import com.example.readerapp.domain.model.UiBookItem
import java.io.File

class BookListAdapter(
    private val onClick: (Book) -> Unit,
    private val onRename: (Book) -> Unit,
    private val onDelete: (Book) -> Unit
) : ListAdapter<UiBookItem, BookListAdapter.BookViewHolder>(BookDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)

        holder.itemView.setOnLongClickListener {
            val popup = PopupMenu(holder.itemView.context, holder.itemView)
            popup.menuInflater.inflate(R.menu.book_item_menu, popup.menu)
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_rename -> {
                        onRename(getItem(position).book)
                        true
                    }
                    R.id.action_delete -> {
                        onDelete(getItem(position).book)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
            true
        }
    }

    class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.textTitle)
        private val authorTextView: TextView = itemView.findViewById(R.id.textAuthor)
        private val bookCover: ImageView = itemView.findViewById(R.id.book_cover)

        private val descriptionTextView: TextView = itemView.findViewById(R.id.textDescription)

        fun bind(item: UiBookItem, onBookClick: (Book) -> Unit) {
            val book = item.book
            titleTextView.text = book.title

            if (item.authors.isEmpty()) {
                authorTextView.text = "Автор: Неизвестно"
            } else {
                authorTextView.text = item.authors
            }
            descriptionTextView.text = book.description


            // TODO make better then(don't use File Here)

            if (!book.coverPath.isNullOrEmpty()) {
                val coverFile = File(itemView.context.filesDir, "images/${book.coverPath}") // TODO REDO IT!!!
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

class BookDiffCallback : DiffUtil.ItemCallback<UiBookItem>() {
    override fun areItemsTheSame(old: UiBookItem, new: UiBookItem) =
        old.book.bookId == new.book.bookId

    override fun areContentsTheSame(old: UiBookItem, new: UiBookItem) =
        old == new
}