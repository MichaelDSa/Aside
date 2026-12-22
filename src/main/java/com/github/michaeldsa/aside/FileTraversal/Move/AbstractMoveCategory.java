package com.github.michaeldsa.aside.FileTraversal.Move;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.FileTraversal.Traverser;
import com.github.michaeldsa.aside.FileTraversal.Traversers;
import com.github.michaeldsa.aside.Initialization.RootPaths;
import com.github.michaeldsa.aside.Testing.Test;

import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.function.BiPredicate;

public abstract class AbstractMoveCategory extends Traverser {
    protected Path target;
    protected LinkedHashMap<BiPredicate<Path,Path>,String> fieldsTestMap;
    protected boolean sourceEqualsTarget;
    protected boolean targetArgExists;


    // inherited methods:
    // inherited methods that are unused or disabled:
    @Override
    protected Traverser setSource(MetaPath source) {
        return this;
    }

    @Override
    protected Traverser setSource(ViewPath source) {
        return this;
    }

    // inherited setters:
    @Override
    protected Traverser setFileVisitOptions(Set<FileVisitOption> options) {
        this.options = options;
        return this;
    }

    @Override
    protected Traverser setDepth(int depth) {
        this.depth = Integer.MAX_VALUE;
        return this;
    }

    // inherited traversal methods:
    @Override
    public void traverse() throws IOException {
        if (!testFields()) {
            return;
        }
        Test.echo("TEST traverse_resolve_purge:\nsource:  " + source + "\ntarget:  " + target);
        Files.move(source, target);
    }



    // this class' field methods:
    public MetaPath getSource() {
        return new MetaPath(source);
    }

    public MetaPath getTarget() {
        return new MetaPath(target);
    }

    public void swapFieldVals() {
        Path s = source;
        source = target;
        target = s.getParent().resolve(source.getFileName());
    }

    // this class' traversal methods:
    public void traverse_resolve_purge() throws IOException{
        this.traverse();
        // resolve view path
        Traversers.resolveViewPath(new MetaPath(target)).traverse();
        // purge viewPath orphans
        Traversers.purgeViewPathOrphans(new MetaPath(source)).traverse();
    }

    // this class' test methods:
    public boolean testFields() {
        for (BiPredicate<Path, Path> p : fieldsTestMap.keySet()) {
            if (!p.test(source, target)) {
                return false;
            }
        }
        return true;
    }

    public ArrayList<String> getTestOutput(boolean getAllMessages) {
        ArrayList<String> messages = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        for (BiPredicate<Path, Path> p : fieldsTestMap.keySet()) {
            sb.append(fieldsTestMap.get(p)).append("\n").append("Test passed:  ").append(p.test(source,target)).append("\n");
            if (getAllMessages) {
                messages.add(sb.toString());
            } else if (!p.test(source,target)) {
                messages.add(sb.toString());
            }
            sb.delete(0, sb.length());
        }
        return messages;
    }

    // this class' abstract methods
    abstract void setTestMap();
    abstract boolean targetArgExists();
    abstract boolean sourceAndTargetArgsAreEqual();

}
