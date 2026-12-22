package com.github.michaeldsa.aside.FileTraversal.Maintenance;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.FileTraversal.Traverser;
import com.github.michaeldsa.aside.Initialization.RootPaths;

import java.util.Collections;

public class MetaPathFileJanitor extends AbstractFileJanitor {

    public MetaPathFileJanitor() {
        this.source = RootPaths.INSTANCE.getMetapath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public MetaPathFileJanitor(MetaPath startingPoint) {
        this.source = startingPoint.getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public MetaPathFileJanitor(ViewPath startingPoint) {
        this.source = new MetaPath(startingPoint).getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    @Override
    protected Traverser setSource(MetaPath source) {
        this.source = source.getPath();
        return this;
    }

    @Override
    protected Traverser setSource(ViewPath source) {
        this.source = new MetaPath(source).getPath();
        return this;
    }

}
