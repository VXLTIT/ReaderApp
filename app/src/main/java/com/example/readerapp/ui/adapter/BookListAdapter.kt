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
import com.example.readerapp.R.menu.book_item_menu
import com.example.readerapp.data.model.Book
import com.example.readerapp.domain.model.LibraryViewMode
import com.example.readerapp.domain.model.UiBookItem
import java.io.File

class BookListAdapter(
    private val onClick: (Book) -> Unit,
    private val onRename: (Book) -> Unit,
    private val onDelete: (Book) -> Unit,
    private val onOpenBookDetails: (Book) -> Unit
) : ListAdapter<UiBookItem, BookListAdapter.BookViewHolder>(BookDiffCallback()) {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = when (viewType) {
            0 -> inflater.inflate(R.layout.item_book, parent, false)
            1 -> inflater.inflate(R.layout.item_book_grid, parent, false)
            else -> inflater.inflate(R.layout.item_book, parent, false)
        }
        return BookViewHolder(view, viewType)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)

        holder.itemView.setOnLongClickListener {
            val popup = PopupMenu(holder.itemView.context, holder.itemView)
            popup.menuInflater.inflate(book_item_menu, popup.menu)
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
                    R.id.action_openBookDetails -> {
                        onOpenBookDetails(getItem(position).book)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
            true
        }
    }

    class BookViewHolder(itemView: View, private val itemType: Int) : RecyclerView.ViewHolder(itemView) {

        val titleTextView: TextView = itemView.findViewById(R.id.textTitle)
        val bookCover: ImageView = itemView.findViewById(R.id.book_cover)


        fun bind(item: UiBookItem, onBookClick: (Book) -> Unit) {

            val book = item.book
            titleTextView.text = book.title

            if (itemType == 0) {
                val authorTextView: TextView = itemView.findViewById(R.id.textAuthor)
                val descriptionTextView: TextView = itemView.findViewById(R.id.textDescription)

                if (item.authors.isEmpty()) {
                    authorTextView.text = "Автор: Неизвестно"
                } else {
                    authorTextView.text = item.authors
                }
                descriptionTextView.text = book.description
            }

            if (!book.coverPath.isNullOrEmpty()) {
                val coverFile = File(itemView.context.filesDir, "images/${book.coverPath}") // TODO REDO IT!!!  P.S. You need to use fileSystemManager in viewModel to get full path to image
                if (coverFile.exists()) {
                    val bitmap = BitmapFactory.decodeFile(coverFile.absolutePath) // TODO You need to use Glide here(probably)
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



    var viewMode: LibraryViewMode = LibraryViewMode.LIST
        set(value) {
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    override fun getItemViewType(position: Int): Int {
        return when (viewMode) {
            LibraryViewMode.LIST -> 0
            LibraryViewMode.GRID -> 1
        }
    }

}

class BookDiffCallback : DiffUtil.ItemCallback<UiBookItem>() {
    override fun areItemsTheSame(old: UiBookItem, new: UiBookItem) =
        old.book.bookId == new.book.bookId

    override fun areContentsTheSame(old: UiBookItem, new: UiBookItem) =
        old == new
}