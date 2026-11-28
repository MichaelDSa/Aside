package com.github.michaeldsa.aside.Ops;

import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.DiscardedNote;
import com.github.michaeldsa.aside.FileTraversal.Traversers;
import com.github.michaeldsa.aside.PropertiesUtil.PropUtils;

import java.io.IOException;
import java.nio.file.Files;

public enum DiscardedNoteCrudOps implements CrudOps<DiscardedNote, DiscardedNote> {
    CREATE (d_note -> {
        DiscardedNote dn1 = new DiscardedNote(d_note);

        CategoryCrudOps.createPermanentCategories();

        if (Files.exists(dn1.getMetaPath().getPath())) {
            System.err.println("DiscardedNoteCrudOps.CREATE: file already exists");
            return dn1;
        }

        PropUtils.writeDiscardedNote(dn1);
        return dn1;
    }),
    RETRIEVE (d_note -> {
        DiscardedNote dn1 = new DiscardedNote(d_note);

        if (Files.notExists(dn1.getMetaPath().getPath())) {
            System.err.println("DiscardedNoteCrudOps.RETRIEVE: discarded note does not exist. " + dn1.getViewPath());
            return dn1;
        }

        PropUtils.retrieveDiscardedNote(dn1);

        return d_note;
    }),
    UPDATE (d_note -> {
        return d_note;
    }),
    DELETE (d_note -> {
        DiscardedNote dn1 = new DiscardedNote(d_note);
        ViewPath startingPoint = dn1.getViewPath();

        if (Files.notExists(startingPoint.getPath())) {
            System.err.println("DiscardedNoteCrudOps.DELETE: file does not exist " + startingPoint);
            return dn1;
        }

        try {
            Traversers.deleteDiscardedCategory(startingPoint).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("DiscardedNoteCrudOps.DELETE: IOException. " + e.getMessage());
        }

        return d_note;
    });

    // class boilerplate
    private final CrudOps<DiscardedNote, DiscardedNote> fops;

    DiscardedNoteCrudOps(CrudOps<DiscardedNote, DiscardedNote> fops) {
        this.fops = fops;
    }

    public DiscardedNote execute(DiscardedNote d_note) {
        return fops.execute(d_note);
    }
}
