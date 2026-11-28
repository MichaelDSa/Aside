package com.github.michaeldsa.aside.FileTraversal;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.Set;

public abstract class Traverser {
    protected Path startingPoint;
    protected Set<FileVisitOption> options;
    protected int depth;

    // abstract method chaining setters:
    protected abstract Traverser setStartingPoint(MetaPath startingPoint);
    protected abstract Traverser setStartingPoint(ViewPath startingPoint);
    protected abstract Traverser setFileVisitOptions(Set<FileVisitOption> options);
    protected abstract Traverser setDepth(int depth);

    public FileVisitResult _preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
        return FileVisitResult.CONTINUE;
    }
    public FileVisitResult _visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        return FileVisitResult.CONTINUE;
    }
    public FileVisitResult _postVisitDirectory(Path dir, IOException ex) throws IOException {
        return FileVisitResult.CONTINUE;
    }
    public FileVisitResult _visitFileFailed(Path file, IOException ex)throws IOException {
        System.err.println(Traverser.class.getName() + " _visitFileFailed() \n" + "Path: " + ex.getMessage() + "\nStack Trace:");
        for (String s : Arrays.toString(ex.getStackTrace()).split(" ")) System.err.println(s);
        return FileVisitResult.CONTINUE;
    }

    public void traverse() throws IOException {

        Files.walkFileTree(startingPoint, options, depth, new SimpleFileVisitor<>(){
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                return _preVisitDirectory(dir, attrs);
            }
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                return _visitFile(file, attrs);
            }
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException ex) throws IOException {
                return _postVisitDirectory(dir, ex);
            }
            @Override
            public FileVisitResult visitFileFailed(Path file, IOException ex) throws IOException  {
                return _visitFileFailed(file, ex);
            }
        });
    }

}
