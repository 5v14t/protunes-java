package com._5v14t.protunes.ui.components;

import com._5v14t.protunes.be.Song;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class SongContextMenu {
    private final Supplier<Song> supplier;
    private final Consumer<Song> deleteAction;
    private final Consumer<Song> editAction;
    private final Consumer<Song> addToPlaylistAction;
    private final Consumer<Song> playNext;
    private final Consumer<Song> addToQueueAction;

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

    public ContextMenu create() {
        return new ContextMenu(
                createItem("Delete Song", deleteAction),
                createItem("Edit Song", editAction),
                createItem("Add to Playlist", addToPlaylistAction),
                createItem("Play Next", playNext),
                createItem("Add to Queue", addToQueueAction)
        );
    }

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
