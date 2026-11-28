package com.github.michaeldsa.aside.Ops;

import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.Bibliography;
import com.github.michaeldsa.aside.FileTraversal.Traversers;
import com.github.michaeldsa.aside.PropertiesUtil.PropUtils;

import java.io.IOException;
import java.nio.file.Files;

public enum BibliographyCrudOps implements CrudOps<Bibliography, Bibliography> {
    CREATE (bib -> {
        Bibliography b1 = new Bibliography(bib);
        CategoryCrudOps.createPermanentCategories();

        if (Files.exists(b1.getMetaPath().getPath())) {
            System.err.println("BibliographyCrudOps.CREATE: file already exists");
            return b1;
        }

        PropUtils.writeBibliography(b1);

        return b1;
    }),
    RETRIEVE (bib -> {
        Bibliography b1 = new Bibliography(bib);

        if (Files.notExists(b1.getMetaPath().getPath())) {
            System.err.println("BibliographyCrudOps.RETRIEVE: bibliography does not exist. " + b1.getViewPath());
            return b1;
        }

        PropUtils.retrieveBibliography(b1);

        return b1;
    }),
    UPDATE (bib -> {
        return bib;
    }),
    DELETE (bib -> {
        Bibliography b1 = new Bibliography(bib);
        ViewPath startingPoint = b1.getViewPath();

        if (Files.notExists(startingPoint.getPath())) {
            System.err.println("BibliographyCrudOps.DELETE: file does not exist: " + startingPoint);
            return b1;
        }

        try {
            Traversers.deleteBibligoraphyCategory(startingPoint).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("BibliographyCrudOps.DELETE: IOException. " + e.getMessage());
        }
        return b1;
    });

    // class boilerplate
    private final CrudOps<Bibliography, Bibliography> fops;

    BibliographyCrudOps(CrudOps<Bibliography, Bibliography> fops) {
        this.fops = fops;
    }

    public Bibliography execute(Bibliography bib) {
        return fops.execute(bib);
    }
}
