package com.github.michaeldsa.aside.FileTraversal.Maintenance;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.FileTraversal.Traverser;
import com.github.michaeldsa.aside.Initialization.RootPaths;

import java.util.Collections;

public class MetaPathFileJanitor extends AbstractFileJanitor {

    public MetaPathFileJanitor() {
        this.startingPoint = RootPaths.INSTANCE.getMetapath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public MetaPathFileJanitor(MetaPath startingPoint) {
        this.startingPoint = startingPoint.getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public MetaPathFileJanitor(ViewPath startingPoint) {
        this.startingPoint = new MetaPath(startingPoint).getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    @Override
    protected Traverser setStartingPoint(MetaPath startingPoint) {
        this.startingPoint = startingPoint.getPath();
        return this;
    }

    @Override
    protected Traverser setStartingPoint(ViewPath startingPoint) {
        this.startingPoint = new MetaPath(startingPoint).getPath();
        return this;
    }

}
