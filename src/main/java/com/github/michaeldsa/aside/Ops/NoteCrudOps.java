package com.github.michaeldsa.aside.Ops;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.Note;
import com.github.michaeldsa.aside.FileTraversal.Traversers;
import com.github.michaeldsa.aside.PropertiesUtil.PropUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public enum NoteCrudOps implements CrudOps<Note, Note> {

    CREATE (note -> {
        Note n1 = new Note(note);
        Path m_path = n1.getMetaPath().getPath();
        if (Files.exists(m_path)) {
            System.err.println("NoteCrudOps.CREATE: note already exists: " + new ViewPath(new MetaPath(m_path)));
            return n1;
        }
        if (Files.notExists(m_path.getParent())) {
            System.err.println("NoteCrudOps.CREATE: parent category does not exist: " + new ViewPath(new MetaPath(m_path.getParent())));
            return n1;
        }
        PropUtils.writeNote(n1);
        return n1;
    }),
    RETRIEVE (note -> {
        Note n1 = new Note(note);

        if (Files.notExists(n1.getMetaPath().getPath())) {
            System.err.println("NoteCrudOps.RETRIEVE: note does not exist. " + n1.getViewPath());
            return n1;
        }

        PropUtils.retrieveNote(n1);

        return note;
    }),
    UPDATE (note -> {
        Note n1 = new Note(note);
        Note n2;
        boolean updatePath;
        boolean categoryExists;

        // fail if note not updated
        if (n1.getUpdateStatus()) {
            n2 = n1.getInstanceWithSwappedStates();
            updatePath = !n1.getMetaPath().getPath().equals(n2.getMetaPath().getPath());
            categoryExists = Files.isDirectory(n1.getParentCategory().getMetaPath().getPath());
        } else {
            System.err.println("NoteCrudOps.UPDATE: previous state not set.  " + n1.getViewPath());
            return n1;
        }

        // fail if previousState file does not exist
        if (Files.notExists(n2.getMetaPath().getPath())) {
            System.err.println("NoteCrudOps.UPDATE: Note does note exist: " + n2.getViewPath());
            return n1;
        }

        // fail if category to write to does not exist
        if (categoryExists) {
            PropUtils.writeNote(n1);
        } else {
            System.err.println("NoteCrudOps.UPDATE: parent category does not exist: " + n1.getViewPath());
            return n1;
        }

        // delete old directory if metaPath vars differ.
        if (updatePath) {
            try {
                Traversers.deleteCategory(n2.getMetaPath()).traverse_and_purgeViewPathOrphans();
            } catch (IOException e) {
                System.err.println("NoteCrudOps.UPDATE: IOException during DeleteCategory.traverse, or PurgeViewPathOrphans.traverse. \narg:  " + n2.getMetaPath());
                return n1;
            }
        }

        return note;
    }),
    DELETE (note -> {
        Note n1 = new Note(note);
        ViewPath startingPoint = n1.getViewPath();

        if (Files.notExists(startingPoint.getPath())) {
            System.err.println("NoteCrudOps.DELETE: file does not exist: " + startingPoint);
            return n1;
        }

        try {
            Traversers.deleteCategory(startingPoint).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("NoteCrudOps.DELETE: IOException. " + e.getMessage());
        }
        return n1;
    });


    // class boilerplate
    private final CrudOps<Note, Note> fops;

    NoteCrudOps(CrudOps<Note, Note> fops) {
        this.fops = fops;
    }

    public Note execute(Note note) {
        return this.fops.execute(note);
    }

}
