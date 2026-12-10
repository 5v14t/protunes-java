package com._5v14t.protunes.ui.components;

import com._5v14t.protunes.be.Song;
import javafx.css.PseudoClass;
import javafx.scene.control.ListCell;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

/**
 * Displays one song in a playlist list and lets the user drag it to a new position.
 *
 * <p>Each cell uses a {@link SongItem} for its artwork and text. When a song
 * is dropped in a new position, the supplied action is called so the playlist
 * can save the new order.</p>
 */
public class SongCell extends ListCell<Song> {
    private final SongItem songItem = new SongItem();
    private final Runnable onReordered;
    private static final PseudoClass DROP_ABOVE =
            PseudoClass.getPseudoClass("drop-above");
    private static final PseudoClass DROP_BELOW =
            PseudoClass.getPseudoClass("drop-below");

    /**
     * Creates a reorderable song cell.
     *
     * @param onReordered the action to run after a song has been moved
     */
    public SongCell(Runnable onReordered) {
        this.onReordered = onReordered;
        setOnDragDetected(event -> {
            if (isEmpty()) return;

            Dragboard db = startDragAndDrop(TransferMode.MOVE);

            ClipboardContent content = new ClipboardContent();
            content.putString(String.valueOf(getIndex()));
            db.setContent(content);

            event.consume();
        });

        setOnDragDropped(event -> {
            if (isEmpty()
                    || !(event.getGestureSource() instanceof ListCell<?> source)
                    || source.getListView() != getListView()
                    || source == this) {
                return;
            }

            int from = Integer.parseInt(event.getDragboard().getString());
            int to = getIndex();

            if (event.getY() >= getHeight() / 2) {
                to++;
            }

            if (from < to) {
                to--;
            }

            var items = getListView().getItems();
            var item = items.remove(from);
            items.add(to, item);
            onReordered.run();

            getListView().getSelectionModel().clearAndSelect(to);
            pseudoClassStateChanged(DROP_ABOVE, false);
            pseudoClassStateChanged(DROP_BELOW, false);

            event.setDropCompleted(true);
            event.consume();
            setStyle("");
        });

        setOnDragOver(event -> {
            if (!isEmpty()
                    && event.getGestureSource() instanceof ListCell<?> source
                    && source != this
                    && source.getListView() == getListView()) {

                event.acceptTransferModes(TransferMode.MOVE);

                boolean above = event.getY() < getHeight() / 2;

                setStyle(above
                        ? "-fx-border-width: 2 0 0 0; -fx-border-color: #0e2538;"
                        : "-fx-border-width: 0 0 2 0; -fx-border-color: #0e2538;"
                );
            }

            event.consume();
        });

        setOnDragExited(event -> {
            pseudoClassStateChanged(DROP_ABOVE, false);
            pseudoClassStateChanged(DROP_BELOW, false);
            setStyle("");
        });
    }

    /**
     * Refreshes this cell to show the supplied song or clears it when empty.
     *
     * @param song the song to display in this cell
     * @param empty {@code true} when the cell should display no song
     */
    @Override
    protected void updateItem(Song song, boolean empty) {
        super.updateItem(song, empty);
        setText(null);


        if (empty || song == null) {
            setGraphic(null);
        } else  {
            songItem.setTitle(song.getTitle());
            songItem.setArtist(song.getArtist());
            songItem.setCover(song.getArtwork());
            setGraphic(songItem);
        }
    }
}
