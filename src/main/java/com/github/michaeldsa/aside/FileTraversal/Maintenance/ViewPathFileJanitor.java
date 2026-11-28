package com.github.michaeldsa.aside.FileTraversal.Maintenance;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.FileTraversal.Traverser;
import com.github.michaeldsa.aside.Initialization.RootPaths;

import java.util.Collections;

public class ViewPathFileJanitor extends AbstractFileJanitor {

    public ViewPathFileJanitor() {
        this.startingPoint = RootPaths.INSTANCE.getViewpath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public ViewPathFileJanitor(MetaPath startingPoint) {
        this.startingPoint = new ViewPath(startingPoint).getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    public ViewPathFileJanitor(ViewPath startingPoint) {
        this.startingPoint = startingPoint.getPath();
        this.options = Collections.emptySet();
        this.depth = Integer.MAX_VALUE;
    }
    @Override
    protected Traverser setStartingPoint(MetaPath startingPoint) {
        this.startingPoint = new ViewPath(startingPoint).getPath();
        return this;
    }

    @Override
    protected Traverser setStartingPoint(ViewPath startingPoint) {
        this.startingPoint = startingPoint.getPath();
        return this;
    }

}
