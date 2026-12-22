package com.github.michaeldsa.aside.FileTraversal.Move;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePathElement.Category;
import com.github.michaeldsa.aside.AsidePathElement.Note;
import com.github.michaeldsa.aside.AsidePathElement.RestrictedLists;
import com.github.michaeldsa.aside.Initialization.RootPaths;
import com.github.michaeldsa.aside.Validation.ValidatePath;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.function.BiPredicate;

public class MoveCategory extends AbstractMoveCategory {

    public MoveCategory(Category source, Category target) {
        options = Collections.emptySet();
        sourceEqualsTarget = source.getMetaPath().getPath().equals(target.getMetaPath().getPath());
        targetArgExists = Files.exists(target.getMetaPath().getPath());
        this.source = source.getMetaPath().getPath();
        this.target = target.getMetaPath().getPath().resolve(this.source.getFileName());
        setTestMap();
    }

    public MoveCategory(Note source, Category target) {
        options = Collections.emptySet();
        sourceEqualsTarget = source.getParentCategory().getMetaPath().getPath().equals(target.getMetaPath().getPath()); // parent category of note must not equal target.
        targetArgExists = Files.exists(target.getMetaPath().getPath());
        this.source = source.getMetaPath().getPath();
        this.target = target.getMetaPath().getPath().resolve(this.source.getFileName());
        setTestMap();
    }

    // sets target to metapath root.
    public MoveCategory(Category source) {
        Path target = RootPaths.INSTANCE.getMetapath(); // default target arg
        options = Collections.emptySet();
        this.source = source.getMetaPath().getPath();
        this.target = target.resolve(this.source.getFileName());
        sourceEqualsTarget = source.getMetaPath().getPath().equals(target);
        targetArgExists = Files.exists(target); // will be Metapath root depending on source
        setTestMap();
    }


    @Override
    protected boolean targetArgExists() {
        return targetArgExists;
    }

    @Override
    protected boolean sourceAndTargetArgsAreEqual() {
        return sourceEqualsTarget;
    }

    protected void setTestMap() {
        final LinkedHashMap<BiPredicate<Path, Path>, String> map = new LinkedHashMap<>();

        Path mDEFAULT = new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath();

        map.put(
                // source and unmodified target must be existing files or directories
                (source, _) -> Files.exists(source) && targetArgExists(),
                "source and unmodified target must be existing files or directories");
        map.put(
                // source and target must be either Category or Note
                (source, _) -> (ValidatePath.CATEGORY.test(source) || ValidatePath.NOTE.test(source))
                        && ValidatePath.CATEGORY.test(target) || ValidatePath.NOTE.test(target),
                "source and target must be either Category or Note");
        map.put(
                // source and un/modified target must not be identical
                (source, target) -> !(sourceAndTargetArgsAreEqual() || source.equals(target)),
                "source and target must be different paths");
        map.put(
                // source may not be .DEFAULT
                (source, _) -> !source.equals(new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath()),
                "source may not be .DEFAULT");
        map.put(
                // neither source nor target may be a child category of DEFAULT
                (_, target) -> !( (target.startsWith(mDEFAULT) && target.getNameCount() > mDEFAULT.getNameCount()) && Files.isDirectory(target)
                        || (source.startsWith(mDEFAULT) && source.getNameCount() > mDEFAULT.getNameCount()) && Files.isDirectory(source) ),
                "neither source nor target may not be a child category (directory) of DEFAULT.");
        map.put(
                // if source is a category, target must not be DEFAULT
                (source, target) -> !(Files.isDirectory(source) && (target.equals(mDEFAULT) || target.startsWith(mDEFAULT))),
                "source may not be Category if target is DEFAULT");
        map.put(
                // if source is file, target must not be .meta/
                (source, target) -> !((Files.isRegularFile(source) || ValidatePath.NOTE.test(source)) && target.equals(RootPaths.INSTANCE.getMetapath())),
                "source may not be file if target is .meta/"
        );
        fieldsTestMap = map;
    }

    // traversal methods:
    // see superclass


}
