package com.github.michaeldsa.aside.Ops;

import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.DiscardedBibliography;
import com.github.michaeldsa.aside.FileTraversal.Traversers;
import com.github.michaeldsa.aside.PropertiesUtil.PropUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public enum DiscardedBibliographyCrudOps implements CrudOps<DiscardedBibliography, DiscardedBibliography> {
    CREATE (d_bib -> {
        DiscardedBibliography db1 = new DiscardedBibliography(d_bib);

        CategoryCrudOps.createPermanentCategories();

        if (Files.exists(db1.getMetaPath().getPath())) {
            System.err.println("DiscardedBibliographyCrudOps.CREATE: file already exists");
            return db1;
        }

        PropUtils.writeDiscardedBibliography(db1);
        return db1;
    }),
    RETRIEVE (d_bib -> {
        DiscardedBibliography db1 = new DiscardedBibliography(d_bib);

        if (Files.notExists(db1.getMetaPath().getPath())) {
            System.err.println("DiscardedBibliographyCrudOps.RETRIEVE: discarded bibliography does not exist. " + db1.getViewPath());
            return db1;
        }

        PropUtils.retrieveDiscardedBibliography(db1);

        return d_bib;
    }),
    UPDATE (d_bib -> {
        return d_bib;
    }),
    DELETE (d_bib -> {
        DiscardedBibliography db1 = new DiscardedBibliography(d_bib);
        ViewPath startingPoint = db1.getViewPath();

        if (Files.notExists(startingPoint.getPath())) {
            System.err.println("DiscardedBibliographyCrudOps.DELETE: file does not exist. " + startingPoint);
            return db1;
        }

        try {
            Traversers.deleteDiscardedCategory(startingPoint).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("DiscardedBibliographyCrudOps.DELETE: IOException. " + e.getMessage());
        }
        return db1;
    });

    // class boilerplate
    private final CrudOps<DiscardedBibliography, DiscardedBibliography> fops;

    DiscardedBibliographyCrudOps(CrudOps<DiscardedBibliography, DiscardedBibliography> fops) {
        this.fops = fops;
    }

    public DiscardedBibliography execute(DiscardedBibliography d_bib) {
        return fops.execute(d_bib);
    }
}
