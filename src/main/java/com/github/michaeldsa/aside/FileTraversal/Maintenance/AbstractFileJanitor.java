package com.github.michaeldsa.aside.FileTraversal.Maintenance;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.FileTraversal.Traverser;
import com.github.michaeldsa.aside.Initialization.RootPaths;
import com.github.michaeldsa.aside.Validation.ValidateName;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Set;

/* AbstractJanitor subclasses are simple maintenance traversers that traverse
 * a tree from startingPoint, searching for non-aside filenames.  If a
 * non-aside filename is found, it is moved to AsidePathHome/purged_files.
 * Subclasses MetaPathJanitor and ViewPathJanitor are meant for traversing
 * and maintaning MetaPath and ViewPath directories with respect to their
 * named designations.
 */

public abstract class AbstractFileJanitor extends Traverser {

    private final Path purged_files = RootPaths.INSTANCE.getAside().resolve(Paths.get("purged_files"));

    @Override
    abstract protected Traverser setSource(MetaPath source);

    @Override
    abstract protected Traverser setSource(ViewPath source);


    @Override
    protected Traverser setFileVisitOptions(Set<FileVisitOption> options) {
        this.options = options;
        return this;
    }

    @Override
    protected Traverser setDepth(int depth) {
        this.depth = depth;
        return this;
    }

    // traversal methods
    @Override
    public FileVisitResult _visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        String fileName = file.getFileName().toString();
        /* agreement
         * 1) file must not be a Valid Note
         * 2) file must not be a Valid DiscardedNote
         * 3) file must not be a Valid Bibliography
         * 4) file must not be a Valid DiscardedBibliography
         * 5) file must not be a symbolic link (test first)
         */
        boolean agreement
                =  !Files.isSymbolicLink(file)
                && !ValidateName.NOTE.test(fileName)
                && !ValidateName.DISCARDED_NOTE.test(fileName)
                && !ValidateName.BIBLIOGRAPHY.test(fileName)
                && !ValidateName.DISCARDED_BIBLIOGRAPHY.test(fileName);

        if(agreement) {
            // create AsidePathRoot/purged_files directory
            Files.createDirectories(purged_files);

            // get filename, and append/insert integer if identical name exists in purged_files
            String destName = file.getFileName().toString();
            String resetName = destName;
            int i = 2;
            while (Files.exists(purged_files.resolve(destName))) {
                destName = resetName;

                // alter destName depending on extension or lack thereof
                String num = "(" + i++ + ")";
                String extension = "";
                if (destName.contains(".")) {
                    // avoid altering hidden files that have no extension
                    int dotIndex = destName.lastIndexOf(".");
                    if (dotIndex > 0) {
                        extension = destName.substring(dotIndex);
                        destName = destName.substring(0, dotIndex);
                    }
                }
                destName += num + extension;
            }
            Files.move(file, purged_files.resolve(destName));
        }
        return FileVisitResult.CONTINUE;
    }
}
