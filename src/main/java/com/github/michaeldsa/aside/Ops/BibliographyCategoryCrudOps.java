package com.github.michaeldsa.aside.Ops;

import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.BibliographyCategory;
import com.github.michaeldsa.aside.FileTraversal.Traversers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public enum BibliographyCategoryCrudOps implements CrudOps<BibliographyCategory, BibliographyCategory> {
    CREATE (bibcat -> {
        BibliographyCategory bc1 = new BibliographyCategory(bibcat);
        Path m_bcPath = bc1.getMetaPath().getPath();
        Path v_bcPath = bc1.getViewPath().getPath();

        CategoryCrudOps.createPermanentCategories();

        if (Files.exists(m_bcPath)) {
            System.err.println("BibliographyCategoryCrudOps.CREATE: category already exists");
            return bc1;
        }
        CategoryCrudOps.createCustomCategory(m_bcPath, v_bcPath, "ibliographyCategoryCrudOps.CREATE failed\narg: " + bibcat);
        return bc1;
    }),
    RETRIEVE (bibcat -> {
        // BographyCategoryCrudOps.RETRIEVE might retrieve category contents, adding them to nest. More to think about.
        return bibcat;
    }),
    UPDATE (bibcat -> {
        return bibcat;
    }),
    DELETE (bibcat -> {
        BibliographyCategory bc1 = new BibliographyCategory(bibcat);
        ViewPath startingPoint = bc1.getViewPath();

        if (Files.notExists(startingPoint.getPath())) {
            System.err.println("BibliographyCategoryCrudOps.DELETE: file does not exist: " + startingPoint);
            return bc1;
        }

        try {
            Traversers.deleteBibligoraphyCategory(startingPoint).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("BibliographyCategoryCrudOps.DELETE: IOException. " + e.getMessage());
        }

        return bc1;
    });

    // class boilerplate
    private final CrudOps<BibliographyCategory, BibliographyCategory> fops;

    BibliographyCategoryCrudOps(CrudOps<BibliographyCategory, BibliographyCategory> fops) {
        this.fops = fops;
    }

    public BibliographyCategory execute(BibliographyCategory bibcat) {
        return fops.execute(bibcat);
    }

}
