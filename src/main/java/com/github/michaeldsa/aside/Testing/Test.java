package com.github.michaeldsa.aside.Testing;
// I don't have time to learn unit testing,
// so I'm writing this class to test stuff.

import com.github.michaeldsa.aside.AsidePath.AsidePath;
import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.*;
import com.github.michaeldsa.aside.Command.TestUI4Invoker;
import com.github.michaeldsa.aside.FileTraversal.Move.MoveBibliographyCategory;
import com.github.michaeldsa.aside.FileTraversal.Move.MoveCategory;
import com.github.michaeldsa.aside.FileTraversal.Delete.DeleteBibliographyCategory;
import com.github.michaeldsa.aside.FileTraversal.Delete.DeleteDiscardedCategory;
import com.github.michaeldsa.aside.Initialization.CurrentCategory;
import com.github.michaeldsa.aside.FileTraversal.Traversers;
import com.github.michaeldsa.aside.Initialization.RootPaths;
import com.github.michaeldsa.aside.Ops.*;
import com.github.michaeldsa.aside.PathKeeper;
import com.github.michaeldsa.aside.Pretty;
import com.github.michaeldsa.aside.PropertiesUtil.PropUtils;
import com.github.michaeldsa.aside.Search.Search;
import com.github.michaeldsa.aside.Settings.Settings;
import com.github.michaeldsa.aside.Settings.TempSettings;
import com.github.michaeldsa.aside.Validation.ValidatePath;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Test {
    public static PathKeeper pk = PathKeeper.INSTANCE;
    public static CurrentCategory cc = CurrentCategory.INSTANCE;
    public static Path mpr = RootPaths.INSTANCE.getMetapath();
    public static Path vpr = RootPaths.INSTANCE.getViewpath();



    // print testing instead of using System.out.print.
    // Makes it easier to find and delete when done with print tests.
    public static void echo(String str) {
        System.out.println(str);
    }
    public static void echo(Path p) {
        System.out.println(p);
    }
    public static void echo(AsidePath ap) {
        System.out.println(ap);
    }
    public static void echo(AsidePathElement ape) {
        System.out.println(ape);
    }
    public static void echo(int i){
        System.out.println(i);
    }

    public static void numberOfPathElements(){
        System.out.printf("Number of elements in `home_directory`: %s %s%n", pk.getHome_directory().getNameCount(), pk.getHome_directory() );
        System.out.printf("Number of elements in      `meta_home`: %s %s%n", pk.getMeta_home().getNameCount(), pk.getMeta_home() );
    }

    public static void metaPathDefaultConstructor() {
        MetaPath home = new MetaPath();
        System.out.println(home);
    }

    public static void metaPathNonDefaultConstructor() {
        MetaPath noHome = new MetaPath(Paths.get(".one", ".two"));
        System.out.println(noHome);
    }

    public static void metaPathValidationNoDots() {
        metaPathValidationTryCatch(Paths.get("one", "two"), "element names have no dots");
    }

    public static void metaPathValidationRestrictedNames(String ...addString) {
        String[] array = {
                ".meta",
                ".META",
                ".view",
                ".VIEW",
                ".ASIDE_HOME",
                ".aside_home",
                ".Aside_home",
                ".aSide_home",
                ".trash",
                ".TRASH"
        };
        List<String> names = Arrays.asList(array);
        names.addAll(Arrays.asList(addString));
        for(String name : names){
            metaPathValidationTryCatch(Paths.get(name), "element may not be named " + name);
        }
    }

    public static void metaPathValidationSlashes() {
        Path fwdSl = Paths.get("/");
        Path doubleFw = Paths.get("//");
        Path bckSl =  Paths.get("\\");
        Path sysSl = Paths.get(File.separator);
        Path[] paths = {fwdSl, doubleFw, bckSl, sysSl};
        int num = 0;
        for(Path p : paths){
            metaPathValidationTryCatch(p, num++ + p.toString());
        }
    }

    public static void metaPathValidationPaths(Path ...paths) {
        for(int i = 0; i < paths.length; i++){
            metaPathValidationTryCatch(paths[i], i + " " + paths[i].toAbsolutePath().normalize());
        }
    }

    public static void metaPathValidationTryCatch(Path path, String msg) {
        try {
            MetaPath illegal = new MetaPath(path);
        } catch (IllegalArgumentException e) {
            System.err.println("Caught Exception: IllegalArgumentException. " + msg);
            return;
        }
        System.out.println("IllegalArgumentException not caught. " + msg);
    }

    public static boolean validatePath_ALL(Path path) {
        return ValidatePath.ALL_ELEMENTS.test(path);
    }
    public static boolean validatePath_C(Path path) {
        return ValidatePath.CATEGORY.test(path);
    }
    public static boolean validatePath_N(Path path) {
        return ValidatePath.NOTE.test(path);
    }

    public static void searchLambda() {
        String h = System.getProperty("user.home");
        Path home = Paths.get(h);
        String searchTerm = "documents";
        int depth = 5;
        Search lambda = (s) -> {
            try (Stream<Path> stream = Files.find(
                    home,
                    depth,
                    ((path, baf) ->
                            path.getFileName().toString().equalsIgnoreCase(s)))
                    ){

                return stream.collect(Collectors.toList());
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
            return new ArrayList<>();
        };
        ArrayList<Path> ls = new ArrayList<>();
        ls.addAll(lambda.search("documents"));
        ls.addAll(lambda.search("projects"));
        ls.addAll(lambda.search("pictures"));
        ArrayList<Path> lssearch = new ArrayList<>(ls.stream().sorted().toList());

        for(Path p : lssearch) {
            System.out.println(p);
        }
    }

    public static void getRootDirs() {
        Iterable<Path> paths = FileSystems.getDefault().getRootDirectories();
        for(Path path : paths) {
            System.err.println(path);
        }
    }

    // Traversers:
    public static void resolveViewPath() {
        MetaPath mr = new MetaPath(); // metapath root
        try {
            Traversers.resolveViewPath()
                    .setSource(mr) // not necessary as default is metaPath root.
//                    .setWidth(80) // removed from ResolveViewPath. Width can be set with Settings.getLineWidth().setFile(n) or .setStdout(n)
                    .traverse();
        } catch (IOException e) {
            System.out.println("Test.resolveViewPath() failed \n" + e.getMessage());
        }
    }

    public static void createDefaultCategory() {
        Create.createDefaultCategory();
    }

    public static void purgeViewPathOrphans() {
        try {
            Traversers.purgeViewPathOrphans()
                    .traverse();
        } catch (IOException e) {
            System.err.println("Test.purgeViewPathOrphans() failed \n" + e.getMessage());
        }
    }

    public static void createPermanentCategories(){
        Create.createPermanentCategories();
    }

    public static void createCategory() {
        Note in1 = new Note(new MetaPath(Paths.get(".Default", ".one", ".two")));
        Note in2 = new Note(new MetaPath(Paths.get(".zero",".one", ".two", ".three")));
        Category c1 = new Category(new MetaPath(Paths.get(".Discarded", ".one", ".two", ".three")));
        Category c2 = new Category(new MetaPath(Paths.get(".zero", ".one", ".two", ".three")));
        Note noCat = new Note(new MetaPath());
        AsidePathElement[] array = {in1, in2, c1, c2, noCat};
        for (AsidePathElement ape : array) {
            Create.CATEGORY.execute(ape);
        }
    }

    public static void createNote() {
        // define note
        Category fictionalCategory = new Category(new MetaPath(Paths.get(".FictionalCategory")));
        Note note1 = new Note(new MetaPath())
                .setTitle("Test Create.NOTE & Update.WRITE_NOTE_METADATA")
                .setContent(Pretty.format(
                        "This is a re-test of Create.NOTE. The strategy has been updated, and does not depend on Update.WRITE_NOTE_METADATA. A new package fulfills writing all Notes and DiscardedElements. It is called PropertiesUtil. Create.NOTE utilizes the factory method, ProUtils.writeNote().",
                        80 ))
                .setTo(new HashSet<>(Arrays.asList("to1", "toJ", "to3")))
                .setFrom(new HashSet<>(Arrays.asList("from1", "from2", "from3")))
                .setTags(new HashSet<>(Arrays.asList("tag1", "tag2", "tag3")));

        Note note2 = new Note(fictionalCategory) // should fail if .FictionalCategory does not exist.
                .setTitle("Test Create.NOTE & Update.WRITE_NOTE_METADATA")
                .setContent(Pretty.format(
                        "This is a re-test of Create.NOTE. The strategy has been updated, and does not depend on Update.WRITE_NOTE_METADATA. A new package fulfills writing all Notes and DiscardedElements. It is called PropertiesUtil. Create.NOTE utilizes the factory method, ProUtils.writeNote().",
                        80 ))
                .setTo(new HashSet<>(Arrays.asList("to1", "toJ", "to3")))
                .setFrom(new HashSet<>(Arrays.asList("from1", "from2", "from3")))
                .setTags(new HashSet<>(Arrays.asList("tag1", "tag2", "tag3")));
        // create note. Create.NOTE depends on Update.WRITE_NOTE_METADATA.
        Create.NOTE.execute(note2);
    }

    public static void discardedElement() {
        System.out.println("\nTest discardedElement:\n");
        // test that DiscardedElement instantiates with no parameters.
        System.out.println("DiscardedElement de = new DiscardedElement()");
        // update: default constructor no longer valid
//        DiscardedElement de = new DiscardedElement();
//        discardedElementHelper(de);

        // Constructor test: Category
        // update: Category no longer valid constructor parameter.
        System.out.println("\nDiscardedElement cat_discard = new DiscardedElement(new Category(new MetaPath(Paths.get(\"category1\", \"category2\"));");
//        discardedElementHelper(new DiscardedElement(new Category(new MetaPath(Paths.get(".category1", ".category2")))));

        // Constructor test: MetaPath
        System.out.println("\nDiscardedElement m_discard = new DiscardedElement(new MetaPath(Paths.get(\".cat1\", \".cat2\", \".260322_0100_00.txt\"));");
        discardedElementHelper(new DiscardedNote(new MetaPath(Paths.get(".cat1", ".cat2", ".260322_0100_00.txt"))));

        // Constructor test: ViewPath
        System.out.println("\nDiscardedElement m_discard = new DiscardedElement(new ViewPath(Pathsget(\"cat1\", \"cat2\", \"260322_0100_00.txt\"));");
        discardedElementHelper(new DiscardedNote(new ViewPath(Paths.get("cat1", "cat2", "260322_0100_00.txt"))));

        // Constructor test: MutableNote
        System.out.println("\nDiscardedElement mn = new DiscardedElement new MutableNote...");
        Note mn = new Note(new MetaPath(Paths.get(".cat1", ".cat2", ".260322_0100_00.txt")))
                .setTitle("DiscardedElement test MutableNote constructor")
                .setContent("some content")
                .setTo(new HashSet<>(Arrays.asList("to1", "to2", "to3")));
        discardedElementHelper(new DiscardedNote(mn));




    }
    private static void discardedElementHelper(DiscardedNote de) {
        // test booleans (should both be false)
        // these boolean methods have been removed
//        System.out.println("isCategory: " + de.isCategory());
//        System.out.println("isNote: " + de.isNote());
        // test getMetaPath() & getViewPath():
        System.out.println("getMetaPath(): " + de.getMetaPath());
        System.out.println("getViewPath(): " + de.getViewPath());
        // test getOriginalMetaPath() & getOriginalViewPath().
        // these methods have been removed.
//        System.out.println("origninal MetaPath: " + de.getNewLocationMetaPath());
//        System.out.println("origninal ViewPath: " + de.getNewLocationViewPath());
    }

    public static Note propUtils_mn = new Note(new MetaPath(Paths.get(".PropUtils", ".260426_1049_00.txt")))
        .setTitle("Test.propUtils_writeNote()")
        .setContent("This is the content of a MutableNote. The lenght of the comment must be long enough to simulate a real note. People who use Aside ntoes will be reasearching various disciplines and will be interested in the zettelkasten method of note taking and note organization. The software used must be reliable. It must made with care, and is to be used as a vehicle for the zettlekasten system of note taking")
        .setTo(new HashSet<>(Arrays.asList("260417_1723_00.txt", "260417_1724_00.txt", "260417_1725_00.txt", "260417_1726_00.txt", "260417_1727_00.txt", "260417_1728_00.txt", "260417_1729_00.txt")))
        .setFrom(new HashSet<>(Arrays.asList("260417_1725_00.txt", "260417_1726_00.txt", "260417_1727_00.txt", "260417_1728_00.txt","260417_1729_00.txt", "260417_1730_00.txt", "260417_1731_00.txt", "260417_1732_00.txt")))
        .setTags(new HashSet<>(Arrays.asList("tag1",  "tag2", "tag3")));

    public static void propUtils_writeNote() {
//        Category c = new Category(new MetaPath(Paths.get(".PropUtils")));
//        Create.CATEGORY.execute(c);
        PropUtils.writeNote(propUtils_mn);
    }
    public static DiscardedNote propUtils_de = new DiscardedNote(propUtils_mn).setMessage("this is a test of the DiscardedElement message");
    public static void propUtils_writeDiscardedElement() {
        PropUtils.writeDiscardedNote(propUtils_de);
    }

    public static void propUtils_writeNoteViewPath() {
        Note mn = new Note(new MetaPath(Paths.get(".PropUtils", ".260420_1059_01.txt")))
                .setTitle("Test.propUtils_writeNoteViewPath()")
                .setContent("This is a test of propUtils.writeNote_ViewPath(). The sonctent has to simulate the length a real user would write in the process of writing zettlekasten notes for a research paper or a thesis. Ideally a user would be using Aside while researching, and would not call this method, but a higher level abstraction in the form of a command-line UI system. I hope to provide an elegant yet evergreen and portable solution")
                .setTo(new HashSet<>(Arrays.asList("260417_1723_00.txt", "260417_1724_00.txt", "260417_1725_00.txt", "260417_1726_00.txt", "260417_1727_00.txt", "260417_1728_00.txt", "260417_1729_00.txt")))
                .setFrom(new HashSet<>(Arrays.asList("260417_1725_00.txt", "260417_1726_00.txt", "260417_1727_00.txt", "260417_1728_00.txt","260417_1729_00.txt", "260417_1730_00.txt", "260417_1731_00.txt", "260417_1732_00.txt")))
                .setTags(new HashSet<>(Arrays.asList("tag1",  "tag2", "tag3")));

        // mn should now be written to the the ViewPath, and not to the MetaPath.
        PropUtils.writeNote_ViewPath(mn);
        // successful.
    }

    public static void propUtils_writeDiscardedElementViewPath() {
        Note mn = new Note(new MetaPath(Paths.get(".PropUtils", ".260420_1059_02.txt")))
                .setTitle("Test.propUtils_writeNoteViewPath()")
                .setContent("This is a test of propUtils.writeNote_ViewPath(). The sonctent has to simulate the length a real user would write in the process of writing zettlekasten notes for a research paper or a thesis. Ideally a user would be using Aside while researching, and would not call this method, but a higher level abstraction in the form of a command-line UI system. I hope to provide an elegant yet evergreen and portable solution")
                .setTo(new HashSet<>(Arrays.asList("260417_1723_00.txt", "260417_1724_00.txt", "260417_1725_00.txt", "260417_1726_00.txt", "260417_1727_00.txt", "260417_1728_00.txt", "260417_1729_00.txt")))
                .setFrom(new HashSet<>(Arrays.asList("260417_1725_00.txt", "260417_1726_00.txt", "260417_1727_00.txt", "260417_1728_00.txt","260417_1729_00.txt", "260417_1730_00.txt", "260417_1731_00.txt", "260417_1732_00.txt")))
                .setTags(new HashSet<>(Arrays.asList("tag1",  "tag2", "tag3")));
        DiscardedNote de = new DiscardedNote(mn).setMessage("This is a test of propUtils.writeDiscardedNote_ViewPath(). The intention is to test this method to see if MutableNote propUtils_mn can be converted into a discarded element, and written to the ViewPath.");
        // write to ViewPath:
        PropUtils.writeDiscardedNote_ViewPath(de);
        // successful
    }

    public static void propUtils_readNote() {
        Note mn = new Note(new MetaPath(Paths.get(".PropUtils", ".260417_1722_20.txt")));
        // stdout before PropUtils.readNote(mn):
        System.out.println("BEFORE:\n" + mn);
        PropUtils.retrieveNote(mn);
        System.out.println("AFTER:\n" + mn);
    }

    public static void propUtils_readDiscardedElement() {
        Note mn = new Note(new MetaPath(Paths.get(".PropUtils", ".260417_1722_20.txt")));
        DiscardedNote de = new DiscardedNote(mn).setMessage("This is a test of propUtils_readDiscardedElement()");
        System.out.println("BEFORE:\n" + de);
        PropUtils.retrieveDiscardedNote(de);
        System.out.println("AFTER:\n" + de);
    }

    public static void abstractNote_anti_redundant_naming() {
        // create several notes at once to see if names are duplicated:
        System.out.println("ANTI-REDUNDANT FILE NAMING:");
        Category anti_redundant = new Category(new MetaPath(Paths.get(".anti_redundant")));
        Category anti_redundant2 = new Category(new MetaPath(Paths.get(".anti_redundant2")));
        Create.CATEGORY.execute(anti_redundant);
        Create.CATEGORY.execute(anti_redundant2);

        /* Write a note from the future. generateNewNoteName() should
        avoid duplicating these filenames: */
        Note mn0 = new Note(new MetaPath(Paths.get(".260426_1822_00.txt")))
                .setTitle("Note from future");
        PropUtils.writeNote(mn0);
        Note mn00 = new Note(new MetaPath(Paths.get(".260426_1822_04.txt")))
                .setTitle("Note from future");
        PropUtils.writeNote(mn00);
        Note mn1 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note1")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn1: " + mn1.getMetaPath());

        Note mn2 = new Note(anti_redundant2)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note2")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn2: " + mn2.getMetaPath());

        Note mn3 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note3")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn3: " + mn3.getMetaPath());

        Note mn4 = new Note(anti_redundant2)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note4")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn4: " + mn4.getMetaPath());

        Note mn5 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note5")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn5: " + mn5.getMetaPath());

        Note mn6 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note6")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn6: " + mn6.getMetaPath());

        Note mn7 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note7")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn7: " + mn7.getMetaPath());

        Note mn8 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note8")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn8: " + mn8.getMetaPath());

        Note mn9 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note9")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn9: " + mn9.getMetaPath());

        Note mn10 = new Note(anti_redundant)
                .setTitle("Test.abstractNote_anti_redundant_naming() Note10")
                .setContent("Testing AbstractNote.generateNoteName() redundancy");
        System.out.println("mn10: " + mn10.getMetaPath());
        // its not necessary to create them.
//        Create.NOTE.execute(mn1);
//        Create.NOTE.execute(mn2);
//        Create.NOTE.execute(mn3);
//        Create.NOTE.execute(mn4);
    }

    public static void settings_LineWidth() {
        System.out.print("\nDefault Settings.getLineWidth().stdout(): ");
        System.out.println(Settings.lineWidths().getStdoutLW());
        System.out.print("Default Settings.getLineWidth().file(): ");
        System.out.println(Settings.lineWidths().getFileLW());
        System.out.println("Does the settings File exists? " + Settings.lineWidths().settingsFileExists());
        System.out.println("\nChanging settings...");
        Settings.lineWidths().setStdoutLW(80);
        System.out.println("new Settings.getLineWidth().stdout(): " + Settings.lineWidths().getStdoutLW());
        System.out.println("Settings file exists: " + Settings.lineWidths().settingsFileExists());
        Settings.lineWidths().setFileLW(80);
        System.out.println("new Settings.getLineWidth().file(): " + Settings.lineWidths().getFileLW());
        System.out.println("Settings file exists: " + Settings.lineWidths().settingsFileExists());
    }

    public static void setting_TempSettings() {
        System.out.println("\nTempSettings Tests:");
        System.out.println("create and set any property:");
        TempSettings.set("favorite.note", "260503_2114_12.txt");
        System.out.println("Set favorite.note to 260503_2114_12.txt " + TempSettings.get("favorite.note", null));
        System.out.println("use .setInt()...");
        TempSettings.setInt("linewidth", 81);
        System.out.println("linewidth=" + TempSettings.get("linewidth"));
        System.out.println("getInt(linewidth): " + TempSettings.getInt("linewidth"));
//        TempSettings.setPersist("newkey", "miney");
        TempSettings.persist();
    }

    public static void notePropsWriterTest() {
        // test the new class, NotePropsWriter
        Note n = new Note(new MetaPath(Paths.get(".PropUtils")))
                .setTitle("test noteProprsWriterTest. May 26, 2026")
                .setContent("This is supposed to be a test for the new note writer, called 'NotePropsWriter', which will be changed to 'NoteWriter', The old NoteWriter will be deleted.")
                .addTo(".260526_1830_26.txt",".260526_1830_27.txt",".260526_1830_28.txt",".260526_1830_29.txt",".260526_1830_30.txt",".260526_1830_31.txt",".260526_1830_32.txt",".260526_1830_33.txt",".260526_1830_34.txt")
                .addFrom(".260526_1830_33.txt",".260526_1830_34.txt",".260526_1830_35.txt",".260526_1830_26.txt",".260526_1830_27.txt",".260526_1830_28.txt")
                .addTags("Dune", "Harry Potter", "Fux.25")
                .addBibliographies(".b260526_1830_39.txt");
//        NoteWriter npr = new NoteWriter();
        /* update: PropsUtils now uses NotePropsWriter;
        NotePropsWriter has been renamed to NoteWriter. */
        PropUtils.writeNote(n);
    }

    public static void notePropsRetrieverTest() {
        // Test the new class, NotePropsRetriever
        Note n = new Note(new MetaPath(Paths.get(".PropUtils", ".260528_0009_26.txt")));
//        NoteRetriever npr = new NoteRetriever();
        /* updated: PropUtils now uses NotePropsRetriever;
        NotePropsRetriever has been renamed to NoteRetriever. */
        PropUtils.retrieveNote(n);
        System.out.println(Pretty.formatNote4ViewPath(n, Settings.lineWidths().getFileLW()));
        System.out.println(n);
    }

    public static void utfTest() {
        // testing how \u220e and \u001f look:
        System.out.println("\nUTF CHARACTERS: ");
        System.out.println("\\u220e: ∎");
        System.out.println("\\u001f: \u001f");
        System.out.println("\\u2591: \u2591"); // ░
        System.out.println("\\u2592: \u2592"); // ▒
        System.out.println("\\u2593: \u2593"); // ▓
        System.out.println("\\u2588: \u2588"); // █
        System.out.println("\\u2584: \u2584"); // ▄
        System.out.println("\\u2580: \u2580"); // ▀
        System.out.println("\\u25A0: \u25A0"); // ■
        System.out.println("\\u2AD8: \u2AD8"); // ⫘
        System.out.println("\\u25FC: \u25FC"); // ◼
        System.out.println("\\u2663: \u2663"); // ♣
        System.out.println("\\u2580: \u2580"); // ▀

    }

    public static void authorTest() {
        Author author1 = new Author("lastName", "prefix", "firstName", "middlename1 middlename2", "initials", "postNominals");
        System.out.println("Author1: " + author1.getDisplayName());
        System.out.println("Author1, propertiesFormattedString: " + author1.getConfigFormattedString());

        Author author2 = new Author("Osho", "", "", "", "", "");
        System.out.println("Author2: " + author2.getDisplayName());
        System.out.println("Author2, propertiesFormattedString: " + author2.getConfigFormattedString());

        Author author3 = new Author("Barathian", "King", "Geoffery", "", "", "The Cruel");
        System.out.println("Author3: " + author3.getDisplayName());
        System.out.println("Author3, propertiesFormattedString: " + author3.getConfigFormattedString());

        Author kingGeoffery = new Author(author3.getConfigFormattedString() + "\u2591");
        System.out.println("kingGeoffery: " + kingGeoffery.getDisplayName());
        System.out.println("kingGeoffery, propertiesFormattedString: " + kingGeoffery.getConfigFormattedString());

        Author tombstone = new Author("tombstone");
        System.out.println("tombstone: " + tombstone.getDisplayName());
        System.out.println("tombstone, propertiesFormattedString: " + tombstone.getConfigFormattedString());

    }

    public static void nullValuePropsWriterTest() {
        Note n = new Note(new MetaPath()).setTitle("only one non null value");
        PropUtils.writeNote(n);
    }

    public static void bibliography_PropUtils_writeBibliography() {
        Create.createPermanentCategories();
        Bibliography bib = new Bibliography(new MetaPath())
                .setTitle("1984")
                .addNewAuthor("Orwell", "George")
                .addNewAuthor("Jackson", "Michael")
                .addNewAuthor("Sting", "")
                .addNewAuthor("Hemmingway", "ernest", "F. O.")
                .addNewAuthor("gurdjieff", "Georges", "I.")
                .setComment("forgot to add `publishedBy` field")
                .addNewPublisher("Secker & Warburg", "Harcourt, Brace & Company")
                .addYearPublished(1944, 1950, 1977, 1984, 2000)
                .addIsbn("978-0-7334-2609-4", "9780151660346", "9780198829195", "9783886191055")
                .addUrl("George-Orwell.com");
        PropUtils.writeBibliography(bib);
    }

    public static void bibliography_PropUtils_writeBibliography_ViewPath() {
        Bibliography bib = new Bibliography(new MetaPath())
                .setTitle("1984")
                .addNewAuthor("Orwell", "George")
                .addNewAuthor("Jackson", "Michael")
                .addNewAuthor("Sting", "")
                .addNewAuthor("Hemmingway", "ernest", "F. O.")
                .addNewAuthor("gurdjieff", "Georges", "I.")
                .setComment("forgot to add `publishedBy` field")
                .addNewPublisher("Secker & Warburg", "Harcourt, Brace & Company")
                .addYearPublished(1944, 1950, 1977, 1984, 2000)
                .addIsbn("978-0-7334-2609-4", "9780151660346", "9780198829195", "9783886191055")
                .addUrl("George-Orwell.com");
        System.out.println(Pretty.formatBibliography4ViewPath(bib, Settings.lineWidths().getFileLW()));
    }

    public static void bibliography_PropUtils_readBibliography() {
        Bibliography bib = new Bibliography(new MetaPath(Paths.get(".BIBLIOGRAPHY", ".b260530_1727_25.txt")));
        PropUtils.retrieveBibliography(bib);
        System.out.println(Pretty.formatBibliography4ViewPath(bib, Settings.lineWidths().getFileLW()));
    }

    public static void discardedBibliography_PropUtils_writeDiscardedBibliograhy() {
        Bibliography bib = new Bibliography(new MetaPath())
                .setTitle("1984")
                .addNewAuthor("Orwell", "George")
                .addNewAuthor("Jackson", "Michael")
                .addNewAuthor("Sting", "")
                .addNewAuthor("Hemmingway", "ernest", "F. O.")
                .addNewAuthor("gurdjieff", "Georges", "I.")
                .setComment("forgot to add `publishedBy` field")
                .addNewPublisher("Secker & Warburg", "Harcourt, Brace & Company")
                .addYearPublished(1944, 1950, 1977, 1984, 2000)
                .addIsbn("978-0-7334-2609-4", "9780151660346", "9780198829195", "9783886191055")
                .addUrl("George-Orwell.com");
        DiscardedBibliography db = new DiscardedBibliography(bib)
                .setMessage("This bibliography was discarded because it has the wrong authors, it also may be a duplicate.");
        PropUtils.writeDiscardedBibliography(db);
    }

    public static void propUtils_writeDiscardedNote() {
        Note n = new Note(new MetaPath())
                .setTitle("Green Eggs and Ham")
                .setContent("This is the content I'm supposed to write about Green eggs and Ham. Don't give a damn, I am.")
                .addTags("eggs", "ham", "Dr. Seuss");
        DiscardedNote dn = new DiscardedNote(n);
        PropUtils.writeDiscardedNote(dn);
    }

    public static void abstractDiscardedElement_restore() {
        Note n1 = new Note(new MetaPath())
                .setTitle("What I think about Lady Chatterly")
                .setContent("Lady Chatterly talks too much. She can't stop babbling. Just get on with it, lady!")
                .addTo(".260526_1830_26.txt",".260526_1830_27.txt",".260526_1830_28.txt",".260526_1830_29.txt",".260526_1830_30.txt",".260526_1830_31.txt",".260526_1830_32.txt",".260526_1830_33.txt",".260526_1830_34.txt")
                .addFrom(".260526_1830_33.txt",".260526_1830_34.txt",".260526_1830_35.txt",".260526_1830_26.txt",".260526_1830_27.txt",".260526_1830_28.txt")
                .addTags("Dune", "Harry Potter", "Fux.25")
                .addBibliographies(".b260526_1830_39.txt");
        DiscardedNote dn = new DiscardedNote(n1);
        Note n2 = dn.restore();
        System.out.println(Pretty.formatNote4ViewPath(n1, Settings.lineWidths().getStdoutLW()));
        System.out.println(Pretty.formatNote4ViewPath(n2, Settings.lineWidths().getStdoutLW()));

        System.out.println("n1 == n2 = " + n1.equals(n2));

        Bibliography b1 = new Bibliography(new MetaPath())
                .setTitle("Fifty Shades of Gray")
                .addNewAuthor("Orwell", "George")
                .addNewAuthor("Jackson", "Michael")
                .addNewAuthor("Sting", "")
                .addNewAuthor("Hemmingway", "ernest", "F. O.")
                .addNewAuthor("gurdjieff", "Georges", "I.")
                .setComment("forgot to add `publishedBy` field")
                .addNewPublisher("Secker & Warburg", "Harcourt, Brace & Company")
                .addYearPublished(1944, 1950, 1977, 1984, 2000)
                .addIsbn("978-0-7334-2609-4", "9780151660346", "9780198829195", "9783886191055")
                .addUrl("George-Orwell.com");
        DiscardedBibliography db = new DiscardedBibliography(b1);
        Bibliography b2 = db.restore();
        System.out.println(Pretty.formatBibliography4ViewPath(b1, Settings.lineWidths().getStdoutLW()));
        System.out.println(Pretty.formatBibliography4ViewPath(b2, Settings.lineWidths().getStdoutLW()));
        System.out.println("b1 == b2 = " + b1.equals(b2));

    }

    public static void areFileNamesUnique() {
        /* write one of each: note, DiscardedNote, Bibliography,
        DiscardedBibliography, and then print the anti-redundant-set
        to see if filenames are properly being parsed by
        AsidePathElement.filenamesAreUnique(). */
        Note n1 = new Note(new MetaPath()).setTitle("areFileNamesUnique()").setContent("testing if file names are unique");
        DiscardedNote dn = new DiscardedNote(n1);
        Bibliography b1 = new Bibliography(new MetaPath()).setTitle("areFileNamesUnique() bib");
        DiscardedBibliography db = new DiscardedBibliography(b1);
//        AsidePathElement.print_anti_redundant_set(); // method deleted after use

        System.out.println("n1: " + n1.getMetaPath().getPath().getFileName());
        System.out.println("dn: " +  dn.getMetaPath().getPath().getFileName());
        System.out.println("b1: " + b1.getMetaPath().getPath().getFileName());
        System.out.println("db: " + db.getMetaPath().getPath().getFileName());
    }

    public static void areFilesOverwritten() {
        Note n = new Note(new MetaPath(Paths.get(".260530_0957_44.txt")));
        n.setTitle("overwritten note \u2663\u2ad8\u2663")
                        .setContent("testing if file names and date are overwritten \n \u2663\u2ad8\u2663\u2663\u2ad8\u2663\u2663\u2ad8\u2663");
        PropUtils.writeNote(n);
//        System.out.println("\\u220e: ∎");
//        System.out.println("\\u001f: \u001f");
//        System.out.println("\\u2591: \u2591"); // ░
//        System.out.println("\\u2592: \u2592"); // ▒
//        System.out.println("\\u2593: \u2593"); // ▓
//        System.out.println("\\u2588: \u2588"); // █
//        System.out.println("\\u2584: \u2584"); // ▄
//        System.out.println("\\u2580: \u2580"); // ▀
//        System.out.println("\\u25A0: \u25A0"); // ■
//        System.out.println("\\u2AD8: \u2AD8"); // ⫘
//        System.out.println("\\u25FC: \u25FC"); // ◼
//        System.out.println("\\u2663: \u2663"); // ♣
//        System.out.println("\\u2580: \u2580"); // ▀
    }
    public static void stringMatcher(String sample) {
        String pattern = "\\w+";
        if (sample.matches(pattern)) {
            System.out.println(sample + " pattern matches!");
        } else {
            System.out.println(sample + " pattern does not match.");
        }

    }

    public static void create_category(AsidePathElement ape) {
        Create.CATEGORY.execute(ape);
    }

    public static void tests_261019() {
        // test each concrete AsidePathElement with AsidePathRoot:

        System.out.println("\nTESTS: 261019");

        // test each concrete element with mpr/vpr:
        System.out.println("\n1) test each concrete AsidePathElement with mpr/vpr");
        // Category
//        System.out.println(new Category(new MetaPath(mpr)));
//        System.out.println(new Category(new ViewPath(vpr)));
        // Note
//        System.out.println(new Note(new MetaPath(mpr)));
//        System.out.println(new Note(new ViewPath(vpr)));
//        System.out.println(new Note(new Category(new MetaPath(mpr))));
//        System.out.println(new Note(new Note(new Category(new MetaPath(mpr)))));
        // immutableNote
//        System.out.println(new ImmutableNote(new Note(new MetaPath(mpr))));
        // Bibliography
//        System.out.println(new Bibliography(new MetaPath(mpr)));
//        System.out.println(new Bibliography(new ViewPath(vpr)));
//        System.out.println(new Bibliography(new BibliographyCategory(new MetaPath(mpr))));
        // ImmutableBibliography
//        System.out.println(new ImmutableBibliography(new Bibliography(new MetaPath(mpr))));
//        System.out.println(new ImmutableBibliography(new Bibliography(new ViewPath(vpr))));
        // DiscardedCategory
//        System.out.println(DiscardedCategory.getInstance());
        // DiscardedNote
//        System.out.println(new DiscardedNote(new MetaPath(mpr))); // fails as expected.
//        System.out.println(new DiscardedNote(new ViewPath(vpr))); // fails as expected.
//        System.out.println(new DiscardedNote(new Note(new MetaPath(mpr))));
//        System.out.println(new DiscardedNote(new Note(new ViewPath(vpr))));

        // test each concrete element with Paths.get("[.]000000_0000_00.txt")
        System.out.println("2) test each concrete AsidePathELement with '[.]000000_0000_00.txt'");
        String mn = ".000000_0000_00.txt";
        String vn = "000000_0000_00.txt";
        MetaPath mname = new MetaPath(Paths.get(mn));
        ViewPath vname = new ViewPath(Paths.get(vn));
        // Category
        System.out.println(new Category(mname));
        System.out.println(new Category(vname));
        // Note
//        System.out.println(new Note(mname));
//        System.out.println(new Note(vname));
//        System.out.println(new Note(new Category(mname)));
//        System.out.println(new Note(new Category(vname)));
//        System.out.println(new Note(new Note(mname)));
        // ImmutableNote
//        System.out.println(new ImmutableNote(new Note(mname)));
//        System.out.println(new ImmutableNote(new Note(vname)));
        // BibliographyCategory
//        System.out.println(new BibliographyCategory(mname)); // should fail
//        System.out.println(new BibliographyCategory(vname)); // should fail
        // Bibliography
//        System.out.println(new Bibliography(mname)); // should fail
//        System.out.println(new Bibliography(vname)); // should fail
        MetaPath bmname = new BibliographyCategory(new MetaPath(mpr)).getMetaPath().resolve(new MetaPath(Paths.get(".b" + mn.substring(1))));
        ViewPath bvname = new BibliographyCategory(new ViewPath(vpr)).getViewPath().resolve(new ViewPath(Paths.get("b" + vn)));
        MetaPath bmcatname = new BibliographyCategory(new MetaPath(mpr)).getMetaPath().resolve(new MetaPath(Paths.get(".Dostoyevsky", ".The_Idiot", ".b" + mn.substring(1))));
        ViewPath bvcatname = new BibliographyCategory(new ViewPath(vpr)).getViewPath().resolve(new ViewPath(Paths.get("Davies_Robertson", "Tempest_tossed", "b" + vn)));
        System.out.println(bmname);
        System.out.println(bvname);
        System.out.println(bmcatname);
        System.out.println(bvcatname);
        System.out.println(new Bibliography(bmname));
        System.out.println(new Bibliography(bvname));
        System.out.println(new Bibliography(bmcatname));
        System.out.println(new Bibliography(bvcatname));
        // ImmutableBibliography
//        System.out.println(new ImmutableBibliography(new Bibliography(bmname))); // 261107: class now package-private
//        System.out.println(new ImmutableBibliography(new Bibliography(bvname))); // 261107: class nwo pachage-private
        // DiscardedNote
//        System.out.println(new DiscardedNote(new Note(mname)));
//        System.out.println(new DiscardedNote(new Note(vname)));
        String dmn = ".d" + mn.substring(1);
        String dvn = "d" + vn;
        MetaPath dmname = DiscardedCategory.getInstance().getMetaPath().resolve(new MetaPath(Paths.get(dmn)));
        ViewPath dvname = DiscardedCategory.getInstance().getViewPath().resolve(new ViewPath(Paths.get(dvn)));
//        System.out.println(new DiscardedNote(dmname));
//        System.out.println(new DiscardedNote(dvname));
        System.out.println("test BIBLIOGRAPHY arg in:  " + new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY"))));
        System.out.println("test BIBLIOGRAPHY arg in:  " + new Bibliography(new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY")))));
//        System.out.println("test extra permanent dir element arg in:  " + new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY", "Some_Author", "Novel", "BIBLIOGRAPHY", "Novel_name")))); // should fail
//        System.out.println("test extra permanent dir element arg in:  " + new Bibliography(new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY", "Some_Author", "Novel", "BIBLIOGRAPHY", "Novel_name"))))); // should fail
//        System.out.println("test extra permanent dir element arg in:  " + new Bibliography(new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY", "Some_Author", "Novel", "DISCARDED", "Novel_name"))))); // should fail
//        System.out.println("test extra permanent dir element arg in:  " + new Bibliography(new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY", "Some_Author", "Novel", "DEFAULT", "Novel_name"))))); // should fail
        System.out.println("test extra BIBLIOGRAPHY element arg in:  " + new Bibliography(new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY", "Some_Author", "Novel", "_DEFAULT", "Novel_name"))))); // passes, because '_DEFAULT'
        System.out.println("test mpr:  " + new BibliographyCategory(new MetaPath(mpr)));
        System.out.println("test vpr:  " + new BibliographyCategory(new ViewPath(vpr)));
        // test CATEGORY:
        System.out.println("test Category.getParent() on mpr/test:  " + new Category(new MetaPath(mpr).resolve(new MetaPath(Paths.get(".test")))).getParentCategory());
        MetaPath m_default = new MetaPath().resolve(new MetaPath(Paths.get(RestrictedLists.getMetaPathDefaultDirectoryName())));
        MetaPath m_discarded = new MetaPath().resolve(new MetaPath(Paths.get(RestrictedLists.getMetaPathDiscardedDirectoryName())));
        MetaPath m_bibliography = new MetaPath().resolve(new MetaPath(Paths.get(RestrictedLists.getMetaPathBibliographyDirectoryName())));
        ViewPath v_default = new ViewPath().resolve(new ViewPath(Paths.get(RestrictedLists.getViewPathDefaultDirectoryName())));
        ViewPath v_discarded = new ViewPath().resolve(new ViewPath(Paths.get(RestrictedLists.getViewPathDiscardedDirectoryName())));
        ViewPath v_bibliography = new ViewPath().resolve(new ViewPath(Paths.get(RestrictedLists.getViewPathBibliographyDirectoryName())));
//        System.out.println("Category test default:  " + new Category(m_default)); // should pass. passed
//        System.out.println("Category test default:  " + new Category(v_default)); // should pass. passed
//        System.out.println("Category test discarded:  " + new Category(m_discarded)); // should fail. failed
//        System.out.println("Category test view discarded:  " + new Category(v_discarded)); // should fail. failed
//        System.out.println("Category test meta bibliography:  " + new Category(m_bibliography)); // should fail. failed
//        System.out.println("Category test view bibliography:  " + new Category(v_bibliography)); // should fail. failed
        System.out.println("test subpath:  " + m_default.getPath().subpath(0, m_default.getPath().getNameCount() - 1));
//        System.out.println("test Note with second perm category:  " + new Note(v_default.resolve(new ViewPath(Paths.get("Note", "DISCARDED", "Novel_name"))))); // should fail. failed
    }
    public static void tests_261031() {

        // title:
        System.out.println("\n\nTESTS MADE ON 261031: OCTOBER 31st, 2026:\n" + "-".repeat(41) + "\n" + "-".repeat(41) + "\n" );

        Path mpr = RootPaths.INSTANCE.getMetapath();
        Path vpr = RootPaths.INSTANCE.getViewpath();

        // Test most basic instance of Category:
        Test.echo(new Category(new MetaPath())); // success

        // Test most basic instance of BibliographyCategory:
        Test.echo(new BibliographyCategory(new MetaPath())); // success

        // Test most basic instance of DiscardedCategory:
        Test.echo(DiscardedCategory.getInstance()); // success

        // Test Category with more complicated constructor uses:
        Test.echo(new Category(new MetaPath(Paths.get(".BennyHill"))));
        Test.echo(new Category(new ViewPath(Paths.get("BennyHill"))));

        // Test Category for correct failures:
//        Test.echo(new Category(new MetaPath(Paths.get(".BennyHill/.DEFAULT")))); // should fail. Failed.
//        Test.echo(new Category(new MetaPath(Paths.get(".BennyHill/.DISCARDED")))); // should fail. Failed.
//        Test.echo(new Category(new MetaPath(Paths.get(".BennyHill/.BIBLIOGRAPHY")))); // should fail. Failed.
//        Test.echo(new Category(new ViewPath(Paths.get("BennyHill/DEFAULT")))); // should fail. Failed.
//        Test.echo(new Category(new ViewPath(Paths.get("BennyHill/DISCARDED")))); // should fail. Failed.
//        Test.echo(new Category(new ViewPath(Paths.get("BennyHill/BIBLIOGRAPHY")))); // should fail. Failed.
        Test.echo(new Category(new ViewPath(Paths.get("BIBLIOGRAPHY/1BennyHill/YaketySax")))); // Should self correct. After changes, worked as expected.
        Test.echo(new Category(new ViewPath(Paths.get("DEFAULT/2BennyHill/YaketySax")))); // should self correct. worked as expected
        Test.echo(new Category(new ViewPath(Paths.get("BIBLIOGRAPHY/3BennyHill/YaketySax")))); // should self correct. worked as expected.

        // Test BibliographyCategory more deeply
        Path mbibCat = RestrictedLists.getBibliographyCategory().getMetaPath().getPath();
        Path vbibCat = RestrictedLists.getBibliographyCategory().getViewPath().getPath();

        Test.echo("mbibCat: " + new BibliographyCategory(new MetaPath(mbibCat.resolve(Paths.get(".b261031_1932_55.txt")))));
        Test.echo("mbibCat: " + new BibliographyCategory(new MetaPath(mbibCat.resolve(Paths.get(".BennyHill", ".YaketySax", ".b261031_1932_55.txt")))));
        Test.echo("vibCat: " + new BibliographyCategory(new ViewPath(vbibCat.resolve(Paths.get("BennyHill", "YaketySax", "b261031_1932_55.txt")))));
//        Test.echo("vibCat: " + new BibliographyCategory(new ViewPath(vbibCat.resolve(Paths.get("BennyHill", "YaketySax", "d261031_1932_55.txt"))))); // should fail. failed.
//        Test.echo("vibCat: " + new BibliographyCategory(new ViewPath(vbibCat.resolve(Paths.get("BennyHill", "YaketySax", "db261031_1932_55.txt"))))); // should fail. failed.
//        Test.echo("vibCat: " + new BibliographyCategory(new ViewPath(vbibCat.resolve(Paths.get("BennyHill", "YaketySax", "261031_1932_55.txt"))))); // should fail. failed.

        // should be able to omit BIBLIOGRAPHY permanent dir... Wrong! The constructor specifies that BIBLIOGRAPHY dir must be part of the arg. I don't see a problem with that.
//        Test.echo("no BIBLIOGRAPHY: " + new BibliographyCategory(new MetaPath(Paths.get(".MikeMyers", ".AustinPowers", ".b261031_1952_06.txt"))));// should fail. arg must have full path, starting with BIBLIOGRAPHY dir.
        Test.echo("CORRECTED: " + new BibliographyCategory(new MetaPath(mbibCat.resolve(Paths.get(".MikeMyers", ".AustinPowers", ".b261031_1952_06.txt"))))); // This is the corrected instance.

        // Test Note
        Test.echo("New Note, MetaPathRoot: " + new Note(new MetaPath())); // should have DEFAULT dir as parent.
        Test.echo("New Note, ViewPathRoot: " + new Note(new ViewPath())); // should have DEFAULT dir as parent.
        Test.echo("Note, in DEFAULT: " + new Note(new MetaPath(Paths.get(".261031_2224_55.txt"))));
        Test.echo("Note, in DEFAULT: " + new Note(new MetaPath(Paths.get(".261031_2224_56.txt"))));

        // Test Bibliography
        Test.echo("Bibliography: " + new Bibliography(new MetaPath()));
        Test.echo("Bibliography: " + new Bibliography(new ViewPath()));
        Test.echo("Bibliography: " + new Bibliography(new MetaPath(mbibCat.resolve(Paths.get(".BoogieNights", ".DirkDiggler", ".HeatherGrahm", ".b269999_9999_99.txt")))));
        Test.echo("Bibliography: " + new Bibliography(new MetaPath(mbibCat.resolve(Paths.get(".BoogieNights", ".DirkDiggler", ".HeatherGrahm", ".RollerGirl")))));

        // Test DiscardedNote
        Test.echo("DiscardedNote: " + new DiscardedNote(new Note(new MetaPath())));
        Test.echo("DiscardedNote: " + new DiscardedNote(new Note(new ViewPath(Paths.get("990101_0000_00.txt")))));

        // Test DiscardedBiliography
        Test.echo("DiscardedBibliography: "+ new DiscardedBibliography(new Bibliography(new MetaPath())));
    }
    public static void tests_261101() {
        Create.CATEGORY.execute(new Category(new ViewPath(Paths.get("Homer", "Oddesius", "TheSimpsons")))); // works
        Create.CATEGORY.execute(new Category(new ViewPath(Paths.get("BIBLIOGRAPHY", "Shakespear", "RomeoJuliet", "Capulets")))); // works. Also: does not allow use of '&' in filename

        // Test Create.NOTE.execute:
        Note testNote1 = new Note(new ViewPath(Paths.get("Homer")));
        testNote1
            .setTitle("Homer Simpson's list of amazing Donuts")
            .setContent("Hi This is Homer Simpson. Here is my list of amazing Donuts. french cruller.. mmmmm french.");


//        Create.NOTE.execute(testNote1);  // worked

        // test Create.Category.andThen...
        Note testNote2 = new Note(new ViewPath(Paths.get("TheSimpsons", "Homer")));
        Category testCat1 = new Category(new ViewPath(Paths.get("TheSimpsons", "Homer")));
//        Create.CATEGORY.andThen(Create.NOTE).execute(testNote2); // worked
//        ImmutableNote immutableNote1 = new ImmutableNote(testNote1); // 261107: package now has restricted access
//        Create.CATEGORY.andThen(Create.NOTE).execute(immutableNote1); // worked

    }
    public static void tests_261103() {
        // test getPreviousState in Note when instantiated with Note arg
        Note n1 = new Note(new ViewPath(Paths.get("HolidayInn", "PorkSuite", "999999_9999_99.txt")))
                .setTitle("Holiday Inn PorkSuite")
                .setContent("I'm at the Holiday Inn, It's the Berkshire festival. I've booked the famous PorkSuite. It's not what it sounds like. They serve ham and maple syrup mustard all day");
        n1.setPreviousState();
        n1.setTitle("Corrected Holiday Inn DinoSuite")
                .setContent("Correction. I'm still at the Holiday Inn, but I'm in the DinoSuite, where they feed you to a tyrannosaurus rex!")
                        .setParentCategory(new Category(new MetaPath()));
        Note n2 = new Note(n1);

        // print old data:
//        System.out.println("OLD n1 DATA: " + n1.getPreviousState()); // should be in AsidePathHome/HolidayInn/PorkSuite   CONFIRMED! // 261107: method made private
        System.out.println("CURRENT N1 DATA: " + n1); // should be in AsidePathHome/DEFAULT   CONFIRMED!
        System.out.println("n1 equals n2:  " + n1.equals(n2)); // should be true, (and it is) but it depends on how .equals is implemented.
//        System.out.println("OLD n2 DATA: " + n2.getPreviousState()); // should be in AsidePathHome/HolidayInn/PorkSuite   CONFIRMED! stdout is exactly the same. // 261107: method made private
        System.out.println("CURRENT N2 DATA: " + n2); // should be in AsidePathHome/DEFAULT   CONFIRMED! stdout is exactly the same.
    }
    public static void tests_261104() {
        Test.echo("// TEST SWAPPED STATES METHOD:");
        // TEST NOTE SWAPPED STATES
        Note n1 = new Note(new ViewPath(Paths.get("HolidayInn", "PorkSuite", "999999_9999_99.txt")))
                .setTitle("Holiday Inn PorkSuite")
                .setContent("I'm at the Holiday Inn, It's the Berkshire festival. I've booked the famous PorkSuite. It's not what it sounds like. They serve ham and maple syrup mustard all day");
        n1.setPreviousState();
        n1.setTitle("Corrected Holiday Inn DinoSuite")
                .setContent("Correction. I'm still at the Holiday Inn, but I'm in the DinoSuite, where they feed you to a tyrannosaurus rex!")
                .setParentCategory(new Category(new MetaPath()));
        Note n2 = n1.getInstanceWithSwappedStates();
        Test.echo("n1 DATA: " + n1);
        Test.echo("n2 DATA: " + n2);
        // TEST CATEGORY SWAPPED STATES:
        Category c1 = new Category(new ViewPath(Paths.get("Bernie_Sanders", "Midterm_elections")));
        c1.setPreviousState();
        c1.setParentCategory(new Category(new MetaPath()));
        Category c2 = c1.getInstanceWithSwappedStates();
        Test.echo("c1 DATA: " + c1);
        Test.echo("c2 DATA: " + c2);
        // TEST BIBLIOGRAPHY SWAPPED STATES:
        Bibliography b1 = new Bibliography(new ViewPath(Paths.get("BIBLIOGRAPHY", "Frank_Herbert", "Dune")))
                .setTitle("Dune is a Really Good Book")
                .setComment("I think Dune is rly good, but it's too short")
                .addNewAuthor("Herbert", "Frank");
        b1.setPreviousState();
        b1.setParentCategory(new BibliographyCategory(new MetaPath()))
                .setTitle("Dune is a Pretty Good Book")
                .setComment("I think Dune is  really, really good book, but it's too long");
        Bibliography b2 = b1.getInstanceWithSwappedStates();
        Test.echo("b1 DATA: " + b1);
        Test.echo("b2 DATA: " + b2);
        // TEST BIBLIOGRAPHYCATEGORY SWAPPED STATES:
        BibliographyCategory bc1 = new BibliographyCategory(new MetaPath(Paths.get(".BIBLIOGRAPHY", ".Stupid_Books")));
        bc1.setPreviousState();
        bc1.setParentCategory(new BibliographyCategory(new ViewPath(Paths.get("BIBLIOGRAPHY", "Gordon_Corman")))); // should fail silently
        BibliographyCategory bc2 = bc1.getInstanceWithSwappedStates(); // since above line failed, should be identical.
        Test.echo("bc1 DATA: " + bc1);
        Test.echo("bc2 DATA: " + bc2);

        // test new MetaPath constructor:
        MetaPath mp1 = new MetaPath(".table", ".couch", ".ottoman");
        Test.echo("mp1 DATA: " + mp1);
        ViewPath vp1 = new ViewPath("floor", "fan", "Vornado660");
        Test.echo("vp1 DATA: " + vp1);


    }
    public static void tests_261107() {
        Note testNote1 = new Note(new ViewPath(Paths.get("Homer")));
        testNote1
                .setTitle("Homer Simpson's list of amazing Donuts")
                .setContent("Hi This is Homer Simpson. Here is my list of amazing Donuts. french cruller.. mmmmm french.");
        PropUtils.writeNote(testNote1);

        // PropertiesUtil subclasses now set to package-private (default access)
//        NoteWriter nw = new NoteWriter(); // should fail. failed.

        // Immutable classes now set to package-private (default access)
        testNote1.setPreviousState(); // success
        Test.echo(testNote1);
//        Test.echo(testNote1.getPreviousState());// success // 261107: method made private
//        ImmutableNote in = testNote1.getPreviousState(); // should fail. failed.
//        AbstractNote immutable = testNote1.getPreviousState();// should succeed. succeeded // 261107 method made private
//        Test.echo(immutable); // succeeded. // ImmutableX classes no longer accessible from outside package
        // time to change access of getPreviousState() to private

        // System.arraycopy
        String[] sa0 = {"second", "third", "fourth", "fifth"};
        String[] sa2 = {};
        String[] sa1 = new String[1 + sa2.length];
        sa1[0] = "first";
        System.arraycopy(sa2, 0, sa1, 1, sa2.length);
        System.out.println(Arrays.toString(sa1));

        System.out.println("\n");
//        test_arraycopy("Michael", "Alfred", "James", "Steven", "Joseph", "Rosita", "John", "Julie", "Desmond", "Patrick");


        // Category: test new constructors;
        Category c1 = new Category("David_Rocco", "Made_in_Italy");
        echo(c1);
        String[] args = {"Financial_books", "Mary_Buffett", "Buffettology"};
        Category c2 = new Category(args);
        echo(c2);

        // BibliographyCategory: test new constructors:
        BibliographyCategory bc1 = new BibliographyCategory("BIBLIOGRAPHY", "Beaver", "Cleaver");
        echo(bc1);
//        BibliographyCategory bc2 = new BibliographyCategory("Wally", "June", "Ward");// should fail. Failed.

        // Note test: new constructors:
        Note n1 = new Note("261107_2212_00.txt");
        echo(n1);
        echo(new Note()); // added default constructor
        echo(new Category()); // added default constructor
        echo(new Note(new ViewPath("James_Bond", "Roger_Moore")));
        echo(new Note(new MetaPath(".James_Bond", ".Sean_Connery")));
        echo(new Note("James_Bond", "A_view_To_a_Kill"));
//        echo(new Note("James Bond", "A view To a Kill")); // spaces are not allowed. Failed.
        // Should I allow spaces?

        // Bibliography test: new constructors:
        echo(new Bibliography());
        echo(new Bibliography("BIBLIOGRAPHY", "william_shakespeare"));
        echo(new Bibliography(new MetaPath(".BIBLIOGRAPHY", ".Buddhism", ".Zen", ".Zen_and_the_art_of_Motorcycle_Maintenance" )));
        echo(new Bibliography(new ViewPath("BIBLIOGRAPHY", "Buddhism", "American_authors", "Zen", "Zen_and_the_art_of_Motorcycle_Maintenance" )));

        // DiscardedNote test: new constructors:
        echo(new DiscardedNote("d261107_0000_00.txt"));
        echo(new DiscardedNote(".d261107_0000_00.txt"));
    }
    public static void tests_261108() {
        // test DiscardedBibliography: new constructors
        DiscardedBibliography db = new DiscardedBibliography(".db000000_0000_00.txt"); // success
        echo(db); // success
        DiscardedBibliography db1 = new DiscardedBibliography("db000000_0000_00.txt"); // success
        echo(db1); // success

        // test Bibliography constructor
        Bibliography b1 = new Bibliography("Human", "Anatomy", "western");
        echo(b1);

        String[] array1 = {"Counterpoint", "Warren_Buffett", "History", "Yoga", "light"};
        Bibliography b2 = new Bibliography(array1); // success
        echo(b2); // success
    }
    public static void tests_261110() throws IOException {
        // test DeleteBibliographyCategory & DeleteDiscardedCategory
        DeleteBibliographyCategory dbc = new DeleteBibliographyCategory();
        DeleteDiscardedCategory ddc = new DeleteDiscardedCategory();

        // test creating a BibliographyCategory:
        BibliographyCategory bc = new BibliographyCategory("SCTV", "Earl_Camenbert");
//        Create.BIBLIOGRAPHY_CATEGORY.execute(bc); // result: success. repeated use yeilds error output
        Bibliography b1 = new Bibliography(bc)
                .setTitle("Live from Edmonton! It's Thursday Night")
                .setComment("Earl spoofs Steve Martin's weird King Tut video, and the crowd laughs at and overreacts for every small thing.");
//        Create.BIBLIOGRAPHY.execute(b1); // result: success. Now commenting out
        // test deleting a single element: the above Bibliography:
//        DeleteBibliographyCategory dbc1 = new DeleteBibliographyCategory(b1.getMetaPath());
        Bibliography b2 = new Bibliography("SCTV", "Earl_Camenbert", "b261110_1733_48.txt")
                .setTitle("Live from Edmonton! It's Thursday Night")
                .setComment("Earl spoofs Steve Martin's weird King Tut video, and the crowd laughs at and overreacts for every small thing.");
        dbc.setSource(b2.getMetaPath());
//        Create.BIBLIOGRAPHY.execute(b2);
        /* test:
                1) traverse(),
                2) traverse_and_purgeViewPathOrphans() */
//        dbc.traverse(); // failed. Not sure why. testing DeleteCategory... it worked. So why doesn't this one work?... It worked now. wrong filename, because I kept using b1, which creates a new unique filename.
        /*
        * 1) Overidden methods are set to default access. I now made them public.made all Overridden methods public
        * */
//        dbc.traverse_and_purgeViewPathOrphans(); // test result: success. commenting out.

        // test DeleteCategory by deleting a single file.
//        DeleteCategory dc1 = new DeleteCategory(new Note(".command1", ".250818_1157_07.txt").getMetaPath());
//        dc1.traverse(); // does it work? yes. commenting out.

        // testing recursive deletion
//        dbc.setStartingPoint(new BibliographyCategory("SCTV").getMetaPath());
//        dbc.traverse_and_purgeViewPathOrphans(); // success
//        ddc.setStartingPoint(new MetaPath(RestrictedLists.getMetaPathDiscardedDirectoryName(), ".db260531_1621_22.txt"));
        ddc.setSource(new MetaPath(".command1", ".250818_0353_00.txt" ));
//        ddc.traverse_and_purgeViewPathOrphans(); // success
        ddc.traverse(); // startingPoint should be null, and cause termination.

        // both DeleteBibliographyCategory and DelteDiscardedCategory work as expected.
    }
    public static void tests_261111() {
//        Delete.CATEGORY1.execute(new Category("PropUtils")); // success
//        Delete.CATEGORY.execute(new Category()); // DEFAULT category. should fail. FAILED SUCCESSFULLY. it worked as expected
//        Delete.CATEGORY.execute(new Note("cat4")); // should fail.
//        Delete.DEFAULT_CATEGORY.execute(new Note("cat4")); // should fail. success.
//        Delete.DEFAULT_CATEGORY.execute(new Category("Dune")); // should fail. success.
//        Delete.DEFAULT_CATEGORY.execute(new Category()); // should delete all elements in DEFAULT and .DEFAULT, except for parents. success
    }
    public static void tests_261112() {
        /*
        * Tests to complete:
        *                   1) BIBLIOGRAPHY_CATEGORY
        *                   2) ALL_CATEGORIES
        *                   3) try casting a Category as Note, then print to stdout
        *                   4) DISCARDED_CATEGORY
        *                   5) NOTE
        *                   6) BIBLIOGRAPHY*/

        // test stdout of category cast to Note:
        Category c1 = new Category("command1");
        // 3) casting Category as Note
//        System.out.println("(Note) Category:  " + (Note) c1); // incompatible types. Category cannot be converted to Note.

        // 2) ALL_CATEGORIES failures:
//        Delete.ALL_CATEGORIES.execute(c1); // should fail because startingPoint is not DEFAULT. Success.
//        Delete.ALL_CATEGORIES.execute(new Note()); // wrong subtype. should fail. Success.

        // 2) ALL_CATEGORIES delete all:
//        Delete.ALL_CATEGORIES.execute(new Category()); // should delete all categories, including DEFAULT contents, but not DEFAULT, or any permanent categories. success

        // these are tests from tests_261111(). They should work as expected with the DeleteCategory changes.
//        Delete.CATEGORY.execute(new Category("PropUtils")); // success
//        Delete.CATEGORY.execute(new Category()); // DEFAULT category. should fail. FAILED SUCCESSFULLY. it worked as expected
//        Delete.CATEGORY.execute(new Note("cat4")); // should fail.
//        Delete.DEFAULT_CATEGORY.execute(new Note("cat4")); // should fail. success.
//        Delete.DEFAULT_CATEGORY.execute(new Category("Dune")); // should fail. success.
//        Delete.DEFAULT_CATEGORY.execute(new Category()); // should delete all elements in DEFAULT and .DEFAULT, except for parents. success
        // ALL ABOVE TESTS WORKED AS EXPECTED

        // 1) BIBLIOGRAPHY_CATEGORY failures:
        // cast category to BibliographyCategory:
//        Delete.BIBLIOGRAPHY_CATEGORY.execute((BibliographyCategory) new Category()); // should fail. success. inconvertible types

        // try to use different type:
//        Delete.BIBLIOGRAPHY_CATEGORY.execute(new Note()); // should fail. success.

        // try for success:
//        Delete.BIBLIOGRAPHY_CATEGORY.execute(new BibliographyCategory()); // should delete all elements in BIBLIOGRAPHY, but not the parent. success.

        // 4) DISCARDED_CATEGORY: test for failures:
//        Delete.DISCARDED_CATEGORY.execute((DiscardedCategory) new Category()); // should fail. success. incovertible types.
//        Delete.DISCARDED_CATEGORY.execute(new Category("PropUtils")); // should fail. success
//        Delete.DISCARDED_CATEGORY.execute(DiscardedCategory.getInstance()); // should succeed in deleteing all DISCARDED elements, but not the parent dir. success.

        // 5) NOTE: test for failures:
//        Delete.NOTE.execute(new Note()); // file does not exist. Should fail. failed.
//        Delete.NOTE.execute(new Bibliography()); // wrong type. failed
//        Delete.NOTE.execute((Note) new Bibliography()); // Inconvertible types. failed

        // try for success:
//        Delete.NOTE.execute(new Note("command1", "250814_0909_22.txt")); // should delete specified note. success.

        // 6) BIBLIOGRAPHY: test for success:
//        Delete.BIBLIOGRAPHY.execute(new Bibliography("b260530_1611_11.txt")); // should delete specified Bibliography file. success.

//        Delete.DISCARDED_ELEMENT.execute(new DiscardedNote("d260531_1544_22.txt")); // should work. success.
//        Delete.DISCARDED_ELEMENT.execute(new DiscardedBibliography("db260531_0902_29.txt")); // should work. success.
    }
    public static void tests_261114() {
        /*
        * Tests to be completed:
        *                        1) Retrieve.BIBLIOGRAPHY
        *                        2) Retrieve.DISCARDED_BIBLIOGRAPHY
        *                        3) Retrieve.DISCARDED_NOTE
        *                        4) Retrieve.Note*/

        // 1) Retrieve.BIBLIOGRAPHY: Works as expected.
//        Bibliography b1 = new Bibliography("b260530_1727_25.txt");
//        b1.setPreviousState();
//        Test.echo("before Retrieve.BIBLIOGRAPHY: " + b1);
//        Bibliography b2 = (Bibliography) Retrieve.BIBLIOGRAPHY.execute(b1);
//        Test.echo("after Retrieve.BIBLIOGRAPHY: " + Pretty.formatBibliography4ViewPath(b2, 80));
//        Test.echo("test Pretty:  " + Pretty.formatDiscardedBibliography4ViewPath(new DiscardedBibliography(b2), 80));

        // 2) Retrieve.DISCARDED_BIBLIOGRAPHY: Works as expected.
        // write new DiscardedBibliography:
//        Create.DISCARDED_BIBLIOGRAPHY.execute(new DiscardedBibliography(b2));
        /*
        * Problem:
        * originalMetaPath & originalViewPath have values that start with DISCARDED permanent category. The original paths should start with BIBLIOGRAPHY!!
        * FIXED. problem was with DiscardedBibliographyPropertiesUtil
        * */
//        DiscardedBibliography db1 = new DiscardedBibliography("db261115_1138_26.txt");
//        Test.echo("before Retrieve.DISCARDEDBIBLIOGRAPHY:  " + db1);
//        DiscardedBibliography db2 = (DiscardedBibliography) Retrieve.DISCARDED_BIBLIOGRAPHY.execute(db1);
//        Test.echo("after: " + Pretty.formatDiscardedBibliography4ViewPath(db2, 80));


        // 4) Retrieve.NOTE: Worked as expected.
//        Note n1 = new Note("BennyHill", "Yakety_sax")
//                .setTitle("Benny Hill's Yakety Sax was the Greatest Sax Song of All Time!")
//                .setContent("Well, actually, no it wasn't. I just wanted the title to sound like clickbait. But it does have great sax playing.")
//                .addTags("YaketySax", "BennyHill", "Saxophone")
//                .addTo("000000_0000_00.txt", "111111_1111_11.txt", "222222_2222_22.txt")
//                .addFrom("333333_3333_33.txt", "444444_4444_44.txt")
//                .addBibliographies("b999999_9999_99.txt");
//        Create.NOTE.execute(n1);

//        Note n2 = (Note) Retrieve.NOTE.execute(new Note("BennyHill", "Yakety_sax", "261115_1211_38.txt"));
//        Test.echo("retrieved note, n2: " + n2);
//        Test.echo("\n" + Pretty.formatNote4ViewPath(n2, 80));

        // 3) Retrieve.DISCARDED_NOTE: Works as expected.
//        DiscardedNote dn1 = new DiscardedNote(n2);
//        Create.DISCARDED_NOTE.execute(dn1); // created DISCARDED/d261115_1224_12.txt
//        DiscardedNote dn2 = (DiscardedNote) Retrieve.DISCARDED_NOTE.execute(new DiscardedNote("d261115_1224_12.txt"));
//        Test.echo("dn2:  " + dn2);
//
//        Test.echo(Pretty.formatDiscardedNote4ViewPath(dn2, 80));

        // ALL ABOVE TESTS PASS
    }
    public static void tests_261116() {
//        List<Path> s1 = SearchFor.categoryFromRoot().search(".Yakety_sax"); // should find directory. success
//        s1.addAll(SearchFor.categoryFromRoot().search(".261115_1211_38.txt")); // should do nothing. success
//        Test.echo(s1.toString()); // success

        // test Update.NOTE:
//        Note n1 = new Note("BennyHill", "Yakety_sax", "261115_1211_38.txt");
//        Create.NOTE.execute(n1.setTitle("Benny Hill was a wayyy better sax player than Bill Klingon").setContent("Both of them were lady chasers, just one of them was more straightforward about it"));
//        n1 = (Note) Retrieve.NOTE.execute(n1);
//        Test.echo(Pretty.formatNote4ViewPath(n1, 80));
//        n1.setPreviousState().setTitle("updated").setContent("updated content").setParentCategory(new Category("Homer", "Oddesius"));
//        Test.echo("\n"+Pretty.formatNote4ViewPath(n1, 80));
//        Test.echo("n1.getMetaPath():  " + n1.getMetaPath());
//        Update.NOTE.execute(n1);

        // original
        Note n1  = (Note) Retrieve.NOTE.execute(new Note("Homer", "Oddesius", "261115_1211_38.txt"));
        Test.echo("Note n1 (" + n1.getMetaPath() + ")" + " " + n1 + "\n" + Pretty.formatNote4ViewPath(n1, 80));

        n1.setPreviousState()
                .setParentCategory(new Category("BennyHill", "Yakety_sax"))
                .setTitle("Yakety Sax is a great saxophone song, and it should be included in Royal Conservatory testing repertoire")
                .setContent("The playing is very nuanced, and conveys humor more effectvely than any other song on TV. It should be played as an advanced band song")
                .addTo("111111_1111_11.txt", "222222_2222_22.txt")
                .addFrom("333333_3333_33.txt");

        // updated
        Note n2 = (Note) Update.NOTE.execute(n1);
        Test.echo("Note n2 (" + n2.getMetaPath() + ")" + " " + n2 + "\n" + Pretty.formatNote4ViewPath(n2, 80));

        // swapped states
        Note n3 = (Note) Update.NOTE.execute(n1.getInstanceWithSwappedStates());
        Test.echo("Note n3 (" + n3.getMetaPath() + ")" + " " + n3 + "\n" + Pretty.formatNote4ViewPath(n3, 80));

        // swap states again. File should move to 'BennyHill/Yakety_sax'
        Note n4 = (Note) Update.NOTE.execute(n3.getInstanceWithSwappedStates());



        /* Tests:
        * 1) previous state is not set. should fail. success
        * 2) see if note is moved, to 'Homer/Oddesius' and previous location at 'BennyHill/Yakety_sax' is deleted: success
        * 3) reverse test 2): Success.
        * */
    }
    public static void tests_261118() {
        Test.echo("reaches tests_261118()");
//        Command cmd1 = knew Command();
//        cmd1.exec(Create.NOTE, new Note());
    }
    public static void tests_261119() {
//        Commands cmd = new Commands();
//        Note n1 = new Note();
//        echo("cmd is instance of Undoable: " + (cmd.createNote(n1) instanceof Undoable));
//        echo("cmd is instance of Command: " + (cmd.createNote(n1) instanceof Command));
        // Above commands were successful

        TestUI4Invoker ui = new TestUI4Invoker();
        ui.start();
    }
    public static void tests_261126() {
//        MetaPathJanitor mpj = new MetaPathJanitor(new MetaPath(".command1")); // traversal worked as expected
//        ViewPathJanitor vpj = new ViewPathJanitor(new ViewPath("command1")); // traversal worked as expected
//        try {
////            vpj.traverse();
//            mpj.traverse();
//        } catch (Exception e) {
//            System.err.println("mpj caught exception " + e.getMessage());
//        }

//        String tfn = "someFile.txt"; // testFileName
//        int dot = tfn.lastIndexOf('.');
//        echo(dot);
//        echo("substring(dot): " + tfn.substring(dot));
//        echo("substring(0, dot): " + tfn.substring(0, dot));
//        echo("contains('.'): " + tfn.contains(";"));
//        echo(new MetaPath(".DEFAULT").getPath());
//        echo(new MetaPath(".subdir").getPath());
//        echo(new MetaPath(".DEFAULT").getPath().resolve(new MetaPath(".subdir").getPath()));
//        echo(new MetaPath(".DEFAULT").getPath().resolve(new MetaPath(".subdir").getPath().getFileName()));
//        echo(new MetaPath(".DEFAULT").getPath().resolve(new MetaPath(".DEFAULT", ".subdir").getPath()));
//        echo("apr path is absolute:  " + (new MetaPath().getPath().isAbsolute()));
//        echo("apr name count of " + new MetaPath().getPath() + ":  " + new MetaPath().getPath().getNameCount());
//        echo("5th name:  " + new MetaPath().getPath().getName(4));
//        Path p7 = new MetaPath(".path5", ".path6", ".path7").getPath();
//        echo("subpath after 5th name (inclusive):  " + p7.subpath(4, p7.getNameCount()));
//        echo(p7);
//        Path pd = new MetaPath(".DEFAULT").getPath();
//        echo(pd);
//        echo(pd.resolve(p7));
//        echo(pd.resolveSibling(p7));
//
//        echo("relativize:  " + pd.resolve(new MetaPath().getPath().relativize(p7)));
//        echo(pd.resolve(p7.subpath(4, p7.getNameCount())));

        // test relativize
//        Path source = new MetaPath(".Stallone").getPath();
//        Path target = new MetaPath(".Action_Movies", ".Boxing_Movies").getPath();
//
//        echo("source:  " + source);
//        echo("target:  " + target);
//
//        Path sourceSub = source.resolve(Paths.get(".Adrienne"));
//
//        echo("sourceSub:  " + sourceSub);
//        echo("source.relativize(sourceSub): " + source.relativize(sourceSub));
//        echo("target.resolve(source.relativize(sourceSub)): " + target.resolve(source.relativize(sourceSub)));
//        int joinIndex = source.getNameCount() - 1;
//        echo("target.resolve(sourceSub.subpath(joinIndex, sourceSub.getNameCount():  " + target.resolve(sourceSub.subpath(joinIndex, sourceSub.getNameCount())));
//        echo("target.resolve(source.relativize(sourceSub.getParent())): " + target.resolve(source.relativize(sourceSub.getParent())));
//        echo("source.relativize(sourceSub.getParent()):  " + source.relativize(sourceSub.getParent()));
//        echo("target.resolve(source.getFileName()).resolve(source.relativize(sourceSub)):  " + target.resolve(source.getFileName()).resolve(source.relativize(sourceSub)));
//        Path targetUpdate = target.resolve(source.getFileName());
//        echo("targetUpdate.resolve(source.relativize(sourceSub)):  " + targetUpdate.resolve(source.relativize(sourceSub)));
//        echo("source.getParent().relativize(sourceSub):  " + source.getParent().relativize(sourceSub));
//        echo("target.resolve(source.getParent().relatvivize(sourceSub):  " + target.resolve(source.getParent().relativize(sourceSub)));
        // HashMap<string, boolean> test
    }

    public static void tests_261208() {

        // args:
        Path mpr = RootPaths.INSTANCE.getMetapath();
        Path def = new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath();
        Path bib = new MetaPath(RestrictedLists.getMetaPathBibliographyDirectoryName()).getPath();
        Path dis = new MetaPath(RestrictedLists.getMetaPathDiscardedDirectoryName()).getPath();
        Path cat = new Category(".command1").getMetaPath().getPath();
        Path fil = new MetaPath(".command1", ".250818_1157_07.txt").getPath();

        HashMap<BiPredicate<Path, Path>, String> permission = new HashMap<>();

        BiPredicate<Path, Path> isNotRoot
                = (s, t) -> !(s.equals(RootPaths.INSTANCE.getMetapath()) || t.equals(RootPaths.INSTANCE.getMetapath()));
        BiPredicate<Path, Path> pathsAreNotEqual
                = (s, t) -> !s.equals(t);
        BiPredicate<Path, Path> noCategoriesInDefault
                = (s, t) -> !(Files.isDirectory(s) && (t.equals(new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath())) || t.startsWith(new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath()));
        BiPredicate<Path, Path> noFilesInMPR
                = (s, t) -> !(Files.isRegularFile(s) && t.equals(new MetaPath(RestrictedLists.getMetaPathDefaultDirectoryName()).getPath()));

        String isNotRootMessage = "Failure: source/target must not equal " + RootPaths.INSTANCE.getMetapath() + ".  \n\tsource: %s\n\ttarget: %s\n";
        String general = "failure message: \n\t%s, \n\t%s\n";

        permission.put(isNotRoot, isNotRootMessage);
        permission.put(pathsAreNotEqual, general);
        permission.put(noCategoriesInDefault, general);
        permission.put(noFilesInMPR, general);

        for (BiPredicate<Path, Path> p : permission.keySet()) {
            if (!p.test(mpr, def)) {
                System.out.printf(permission.get(p), mpr.toString(), def.toString());
                break;
            }
        }

        System.out.println("\nMoveCategoryPermission map:\n");
        MoveCategory mc = new MoveCategory(
                new Category(".BennyHill", ".command1")
        );

        /*
        * 1) .command1 -> .BennyHill*/


        echo("\n.getTestOutput(true)\n");

        for (String s : mc.getTestOutput(true)) {
            echo(s);
        }

        echo("testFields():  " + mc.testFields());

        try {
            mc.traverse();
//            Files.move(new Category(".BennyHill").getMetaPath().getPath(), new MetaPath(".command1", ".BennyHill").getPath());
//            Files.move( new MetaPath(".command1", ".BennyHill").getPath(), new Category(".BennyHill").getMetaPath().getPath());
        } catch (IOException e ) {
            echo("IOException:  " + e.getMessage());
            for (String s : Arrays.toString(e.getStackTrace()).split(" ")) System.err.println(s);
        }

        echo("\nSOURCE AND TARGET:");
        echo("source:  " + mc.getSource());
        echo("target:  " + mc.getTarget());

    }
    public static void tests_261219() {
        // move .command1/ to .Homer/.command1/
        MoveCategory mc1 = new MoveCategory(
                new Category(".command1"),
                new Category(".Homer")
        );

        // move .Home/.command1/ to .command1/
        MoveCategory mc2 = new MoveCategory(
                new Category(".Homer", ".command1")
        );

        MoveCategory mc3 = new MoveCategory(
                new Note(".DEFAULT",".260320_2243_27.txt"),
                new Category(".cat2")
        );

        MoveCategory mc4 = new MoveCategory(
                new Note(".cat2", ".260320_2243_27.txt"),
                new Category()
        );




//        MoveCategory mc = mc3;
        MoveCategory mc = mc3;
        mc.swapFieldVals();

        for (String s : mc.getTestOutput(true)) {
            echo(s);
        }
        try {
            mc.traverse_resolve_purge();
//            mc.traverse();
//            Files.move(
//                    new Note(".DEFAULT", ".260320_2243_27.txt").getMetaPath().getPath(),
//                    new Category(".cat2").getMetaPath().getPath().resolve(Paths.get(".260320_2243_27.txt"))
//                    );
        } catch (IOException e) {
            echo("IOException:  " + e.getMessage());
            for (String s : Arrays.toString(e.getStackTrace()).split(" ")) System.err.println(s);
        }
    }

    public static void tests_261221() {
        // create some bibliography categories:

//        for (int i = 1; i <= 5; i++) BibliographyCategoryCrudOps.CREATE.execute(new BibliographyCategory("bibcat" + i));

//        for (int i = 1; i <= 5; i++) {
//            BibliographyCategory bc = new BibliographyCategory("bibcat" + i);
//            for (int j = 0; j <= 4; j++) {
//                Bibliography bib = new Bibliography(bc)
//                        .setTitle("Test title 2612212043")
//                        .addNewAuthor("Heraldo", "Riviera")
//                        .addNewAuthor("Earl", "Cammenbert")
//                        .addYearPublished(1975)
//                        .addIsbn("1982413-93292-32-4")
//                        .setComment("this is a test Bibliography");
//                BibliographyCrudOps.CREATE.execute(bib);
//            }
//        }
        // move bibcat5/ to bibcat1/
        MoveBibliographyCategory mbc1 = new MoveBibliographyCategory(new BibliographyCategory("bibcat5"), new BibliographyCategory("bibcat1"));
        // move bibcat1/bibcat5/b261221_2055_01.txt to .BIBLIOGRAPHY/
        MoveBibliographyCategory mbc2 = new MoveBibliographyCategory(new Bibliography("bibcat1", "bibcat5", "b261221_2055_01.txt"));
        // move bibcat4 to bibcat1/bibcat5/
        MoveBibliographyCategory mbc3 = new MoveBibliographyCategory(new BibliographyCategory("bibcat4"), new BibliographyCategory("bibcat1", "bibcat5"));
        // move bibcat1/bibcat5/bibcat4/b261221_2054_02.txt to bibcat2
        MoveBibliographyCategory mbc4 = new MoveBibliographyCategory(new Bibliography("bibcat1", "bibcat5", "bibcat4", "b261221_2054_02.txt"), new BibliographyCategory("bibcat2"));

        MoveBibliographyCategory mbc = mbc4;
        mbc.swapFieldVals();

        for (String s : mbc.getTestOutput(true)) {
            echo(s);
        }

        try {
            mbc.traverse_resolve_purge();
        } catch(IOException e) {
            System.err.println("IOException:  " + e.getMessage());
            for (String s : Arrays.toString(e.getStackTrace()).split(" ")) System.err.println(s);
        }





    }













}