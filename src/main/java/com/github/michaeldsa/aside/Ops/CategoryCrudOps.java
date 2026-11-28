package com.github.michaeldsa.aside.Ops;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.BibliographyCategory;
import com.github.michaeldsa.aside.AsidePathElement.Category;
import com.github.michaeldsa.aside.AsidePathElement.DiscardedCategory;
import com.github.michaeldsa.aside.AsidePathElement.RestrictedLists;
import com.github.michaeldsa.aside.FileTraversal.Traversers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public enum CategoryCrudOps implements CrudOps<Category, Category>{

    CREATE (cat -> {
        Category c1 = new Category(cat);
        Path m_path = c1.getMetaPath().getPath();
        Path v_path = c1.getViewPath().getPath();

        if (Files.exists(m_path) && Files.exists(v_path)) {
            return c1;
        }

        // ensure permanent categories exist
        createPermanentCategories();

        // create category if not exists
        createCustomCategory(m_path, v_path, "CategoryCrudOps.CREATE failed. \narg:  " + cat);

        return c1;
    }),
    RETRIEVE (cat -> {
        // CategoryCrudOps.RETRIEVE should add contents of Category to nest. More to think about.
        return cat;
    }),
    UPDATE (cat -> {
        /* * * * *
         * 1) a CopyCategory Traverser must first be implemented
         * 2) A trasher that moves all non-aside files to a separate
         *    folder must first be implemented.
         * * * * */
        return cat;
    }),
    DELETE (cat -> {
        /* * * * *
         * 1) a way of recursively adding all nested directories and
         *    file elements to Category.nest must be implemented. This
         *    operation must be executed on the arg before this one executes.
         * 2) This logic must check the update status of cat.
         * * * */
        Category c1 = new Category(cat);
        Path startingPoint = c1.getMetaPath().getPath();
        Path defaultCategory = new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath();

        if (Files.notExists(startingPoint)) {
            System.err.println("CategoryCrudOps.DELETE: category does not exist: " + new ViewPath(new MetaPath(startingPoint)));
            return c1;
        }

        if (startingPoint.equals(defaultCategory)) {
            System.err.println("CategoryCrudOps.DELETE: use DELETE_DEFAULT to delete the DEFAULT category");
            return c1;
        }

        try {
            Traversers.deleteCategory(new MetaPath(startingPoint)).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("CategoryCrudOps.DELETE: FileTraversal.DeleteCategory failed: " + e.getMessage());
        }
        return cat;
    }),
    DELETE_SIBLINGS (cat -> {
        Category c1 = new Category(cat);
        Path m_startingPoint = c1.getMetaPath().getParent().getPath();

        if (Files.notExists(m_startingPoint)) {
            System.err.println("CategoryCrudOps.DELETE_SIBLINGS: Category does not exist: " + new ViewPath(new MetaPath(m_startingPoint)));
            return c1;
        }

        try {
            Traversers.deleteCategory(new MetaPath(m_startingPoint)).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("CategoryCrudOps.DELETE_SIBLINGS: FileTraversal.DeleteCategory failed: " + e.getMessage());
        }

        if (Files.notExists(m_startingPoint)) {
            Path v_startingPoint = new ViewPath(m_startingPoint).getPath();
            createCustomCategory(m_startingPoint, v_startingPoint, "CategoryCrudOps.DELETE_SIBLINGS failed to re-create parent: " + v_startingPoint + "\narg: " + cat);
        }

        return c1;
    }),
    DELETE_DEFAULT (cat -> {
        Category c1 = new Category(cat);
        Path startingPoint = c1.getMetaPath().getPath();
        Path defaultCategory = new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath();

        if (Files.notExists(startingPoint)) {
            System.err.println("CategoryCrudOps.DELETE_DEFAULT: category does not exist: " + new ViewPath(new MetaPath(startingPoint)));
            return c1;
        }

        if (!startingPoint.equals(defaultCategory)) {
            System.err.println("CategoryCrudOps.DELETE_DEFAULT: Category.metaPath must equal " + defaultCategory);
            return c1;
        }

        try {
            Traversers.deleteCategory(new MetaPath(startingPoint)).traverse_and_purgeViewPathOrphans();
        } catch (IOException e) {
            System.err.println("CategoryCrudOps.DELETE_DEFAULT: FileTraversal.DeleteCategory failed: " + e.getMessage());
            return c1;
        }
        return c1;
    });

    // class boilerplate:
    private final CrudOps<Category, Category> fops;

    // permanent categories
    private static final Category defaultCategory = RestrictedLists.getDefaultCategory();
    private static final DiscardedCategory discardedCategory = RestrictedLists.getDiscardedCategory();
    private static final BibliographyCategory bibliographyCategory = RestrictedLists.getBibliographyCategory();

    CategoryCrudOps(CrudOps<Category, Category> fops) {
        this.fops = fops;
    }

    public Category execute(Category cat) {
        return this.fops.execute(cat);
    }

    // methods for permanent categories,
    private static boolean bibliographyCategoryExists() {
        boolean mpisdir = Files.isDirectory(bibliographyCategory.getMetaPath().getPath());
        boolean vpisdir = Files.isDirectory(bibliographyCategory.getViewPath().getPath());
        return mpisdir && vpisdir;
    }
    private static boolean defaultCategoryExists() {
        boolean mpisdir = Files.isDirectory(defaultCategory.getMetaPath().getPath());
        boolean vpisdir = Files.isDirectory(defaultCategory.getViewPath().getPath());
        return mpisdir && vpisdir;
    }
    private static boolean discardedElementDirectoryExists() {
        boolean mpisdir = Files.isDirectory(discardedCategory.getMetaPath().getPath());
        boolean vpisdir = Files.isDirectory(discardedCategory.getViewPath().getPath());
        return mpisdir && vpisdir;
    }

    // These methods do not need to be public unless I find a better pace to call them.
    public static void createDefaultCategory() {
        if (!defaultCategoryExists()) {
            createCustomCategory(
                    defaultCategory.getMetaPath().getPath(),
                    defaultCategory.getViewPath().getPath(),
                    "IOException in Create.createDefaultCategory().\n" );
        }
    }
    public static void createDiscardedCategory() {
        if (!discardedElementDirectoryExists()) {
            createCustomCategory(
                    discardedCategory.getMetaPath().getPath(),
                    discardedCategory.getViewPath().getPath(),
                    "IOException in Create.createDiscardedCategory().\n" );
        }
    }
    public static void createBibliographyCategory() {
        if (!bibliographyCategoryExists()) {
            createCustomCategory(
                    bibliographyCategory.getMetaPath().getPath(),
                    bibliographyCategory.getViewPath().getPath(),
                    "IOException in Create.createBibliographyCategory().\n" );
        }
    }

    // utility for creating categories
    public static void createCustomCategory(Path mpath, Path vpath, String error_msg) {
        try {
            Files.createDirectories(mpath);
            Files.createDirectories(vpath);
        } catch (IOException e) {
            System.err.println(error_msg + e.getMessage());
        }
    }
    public static void createPermanentCategories() {
        createDefaultCategory();
        createDiscardedCategory();
        createBibliographyCategory();
    }
}
