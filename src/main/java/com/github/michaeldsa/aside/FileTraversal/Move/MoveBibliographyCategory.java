package com.github.michaeldsa.aside.FileTraversal.Move;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePathElement.Bibliography;
import com.github.michaeldsa.aside.AsidePathElement.BibliographyCategory;
import com.github.michaeldsa.aside.AsidePathElement.RestrictedLists;
import com.github.michaeldsa.aside.Validation.ValidatePath;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.function.BiPredicate;

public class MoveBibliographyCategory extends AbstractMoveCategory {

    public MoveBibliographyCategory(BibliographyCategory source, BibliographyCategory target) {
        options = Collections.emptySet();
        sourceEqualsTarget = source.getMetaPath().getPath().equals(target.getMetaPath().getPath());
        targetArgExists = Files.exists(target.getMetaPath().getPath());
        this.source = source.getMetaPath().getPath();
        this.target = target.getMetaPath().getPath().resolve(source.getMetaPath().getPath().getFileName());
        setTestMap();

    }

    public MoveBibliographyCategory(Bibliography source,BibliographyCategory target) {
        options = Collections.emptySet();
        sourceEqualsTarget = source.getParentCategory().getMetaPath().getPath().equals(target.getMetaPath().getPath());
        targetArgExists = Files.exists(target.getMetaPath().getPath());
        this.source = source.getMetaPath().getPath();
        this.target = target.getMetaPath().getPath().resolve(source.getMetaPath().getPath().getFileName());
        setTestMap();

    }

    // move source to .BIBLIOGRAPHY
    public MoveBibliographyCategory(BibliographyCategory source) {
        Path target = new BibliographyCategory().getMetaPath().getPath();
        options = Collections.emptySet();
        this.source = source.getMetaPath().getPath();
        this.target = target.resolve(this.source.getFileName());
        targetArgExists = Files.exists(target);
        sourceEqualsTarget = source.getMetaPath().getPath().equals(target);
        setTestMap();

    }

    // move source to .BIBLIOGRAPHY
    public MoveBibliographyCategory(Bibliography source) {
        Path target = new BibliographyCategory().getMetaPath().getPath();
        options = Collections.emptySet();
        this.source = source.getMetaPath().getPath();
        this.target = target.resolve(this.source.getFileName());
        targetArgExists = Files.exists(target);
        sourceEqualsTarget = source.getParentCategory().getMetaPath().getPath().equals(target);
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

    @Override
    void setTestMap() {

        final LinkedHashMap<BiPredicate<Path, Path>, String> map = new LinkedHashMap<>();
        Path mBIBLIOGRAPHY = new MetaPath(RestrictedLists.getMetaPathBibliographyDirectoryName()).getPath();

        // source and unmodified target must be existing files or directories
        map.put((source, _) -> Files.exists(source) && targetArgExists(),
                "source and unmodified target must be existing files or directories");

        // source and target must start with .BIBLIOGRAPHY
        map.put((source, target) -> source.startsWith(mBIBLIOGRAPHY) && target.startsWith(mBIBLIOGRAPHY),
                "source and target must each start with .BIBLIOGRAPHY");

        // source and unmodified target must not be identical
        map.put((source, target) -> !(sourceAndTargetArgsAreEqual() || source.equals(target)),
                "source and target must be different paths");

        // source may not be .BIBLIOGRAPHY, but may be a child element thereof
        map.put((source, _) -> !source.equals(mBIBLIOGRAPHY),
                "source may not be .BIBLIOGRAPHY, but may be a child element thereof");

        fieldsTestMap = map;

    }

    // traversal methods
    // see superclass

}
