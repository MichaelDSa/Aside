package com.github.michaeldsa.aside.FileTraversal.Maintenance;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.FileTraversal.Traverser;
import com.github.michaeldsa.aside.Initialization.RootPaths;

import java.util.Collections;

public class ViewPathFileJanitor extends AbstractFileJanitor {

    public ViewPathFileJanitor() {
        this.source = RootPaths.INSTANCE.getViewpath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public ViewPathFileJanitor(MetaPath startingPoint) {
        this.source = new ViewPath(startingPoint).getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public ViewPathFileJanitor(ViewPath startingPoint) {
        this.source = startingPoint.getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    @Override
    protected Traverser setSource(MetaPath source) {
        this.source = new ViewPath(source).getPath();
        return this;
    }

    @Override
    protected Traverser setSource(ViewPath source) {
        this.source = source.getPath();
        return this;
    }

}
