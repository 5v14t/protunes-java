package com._5v14t.protunes.ui.components;

import com._5v14t.protunes.be.Song;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Builds a reusable right-click menu for a song.
 *
 * <p>The menu asks for the currently relevant song only when an action is
 * chosen, allowing the same menu to work for the song table and the player.</p>
 */
public class SongContextMenu {
    private final Supplier<Song> supplier;
    private final Consumer<Song> deleteAction;
    private final Consumer<Song> editAction;
    private final Consumer<Song> addToPlaylistAction;
    private final Consumer<Song> playNext;
    private final Consumer<Song> addToQueueAction;

    /**
     * Creates the actions used by a song's context menu.
     *
     * @param supplier supplies the song that is relevant when a menu item is chosen
     * @param deleteAction removes the supplied song
     * @param editAction opens editing for the supplied song
     * @param addToPlaylistAction adds the supplied song to a playlist
     * @param playNext places the supplied song next in the queue
     * @param addToQueueAction adds the supplied song to the end of the queue
     */
     public SongContextMenu(
             Supplier<Song> supplier,
             Consumer<Song> deleteAction,
             Consumer<Song> editAction,
             Consumer<Song> addToPlaylistAction,
             Consumer<Song> playNext,
             Consumer<Song> addToQueueAction
     ) {
         this.supplier = supplier;
         this.deleteAction = deleteAction;
         this.editAction = editAction;
         this.addToPlaylistAction = addToPlaylistAction;
         this.playNext = playNext;
         this.addToQueueAction = addToQueueAction;
     }

    /**
     * Creates the finished menu with all available song actions.
     *
     * @return a context menu ready to attach to a song-related control
     */
    public ContextMenu create() {
        return new ContextMenu(
                createItem("Delete Song", deleteAction),
                createItem("Edit Song", editAction),
                createItem("Add to Playlist", addToPlaylistAction),
                createItem("Play Next", playNext),
                createItem("Add to Queue", addToQueueAction)
        );
    }

    /**
     * Creates one menu item that safely acts on the current song.
     *
     * <p>If no song is currently available, choosing the item does nothing.</p>
     *
     * @param text the label to display for the menu item
     * @param action the action to run for the current song
     * @return the configured menu item
     */
    private MenuItem createItem(String text, Consumer<Song> action) {
        MenuItem item = new MenuItem(text);

        item.setOnAction(event -> {
            Song song = supplier.get();

            if (song != null) {
                action.accept(song);
            }
        });

        return item;
    }
}
