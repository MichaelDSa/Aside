package com.github.michaeldsa.aside.Testing;

import com.github.michaeldsa.aside.AsidePath.MetaPath;
import com.github.michaeldsa.aside.AsidePath.ViewPath;
import com.github.michaeldsa.aside.AsidePathElement.Category;
import com.github.michaeldsa.aside.AsidePathElement.Note;
import com.github.michaeldsa.aside.Initialization.RootPaths;
import com.github.michaeldsa.aside.Validation.ValidatePath;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;

public class TestRunner {
    public static class MutableNoteTests {
        public static void run() {
            // run test methods here

            MetaPath mpRoot = new MetaPath(RootPaths.INSTANCE.getMetapath());
            ViewPath vpRoot = new ViewPath(RootPaths.INSTANCE.getViewpath());

            // testing for Validattion.ValidatePath
            boolean is_cat_or_note = false;
            boolean is_cat = false;
            boolean is_note = false;
            String category_name = ".default/.new_books/.Hobbes";
            String note_name = "default/260202_0800_43/new_books/Hobbes/260101_0759_42.txt";
            Path category = new MetaPath(Paths.get(category_name)).getPath();
            Path note = new ViewPath(Paths.get(note_name)).getPath();

            is_cat_or_note = Test.validatePath_ALL(category);
            is_cat = Test.validatePath_ALL(category);
            is_note = Test.validatePath_N(note);

            System.out.println("\nPath " + category_name + " has a valid category or note name: " + is_cat_or_note);
            System.out.println("Path " + category_name + " has a valid Category name: " + is_cat);
            System.out.println("Path " + note_name + " has a valid note name: " + is_note);

            // Path parent vs subclass:

            Path slasher = Paths.get("first/second/third/");
            Path axleizer = Paths.get("first/second/third");
            // the above values are the same.
            System.out.println(slasher);
            System.out.println(axleizer);

            // parents of both paths are the same.
            System.out.println(slasher.getParent());
            System.out.println(axleizer.getParent());

            // search lambda:
            Test.searchLambda();

            // getRootDirs():
            Test.getRootDirs();

            // TestTraverser:
            // now deleted. It worked. it returned an arrayList of all paths and dirs from a starting point.

            // ResolveViewPath
//            Test.resolveViewPath();

            // Create.createDefaultCategory()
//            Test.createDefaultCategory();

            //Traversers.purgeViewPathOrphans().traverse()
//            Test.purgeViewPathOrphans();

            // Create.NEW_CATEGORY
//            Test.createCategory();

            // Create.createPermanentCategories()
//            Test.createPermanentCategories();

            // Create.NOTE. This Ops strategy depends on Update.WRITE_NOTE_METADATA
//            Test.createNote();

            // DiscardedElement test:
//            Test.discardedElement();


            // Testing HashSet<String>
//            HashSet<String> hs = new HashSet<>(Arrays.asList("260328_0130_33.txt", "260328_0130_52.txt", "260328_0131_17.txt", "260328_0131_28.txt" ));
//            String hs_string = hs.toString();
//            hs_string = hs_string.substring(1, hs_string.length()-1);
//            String[ ] hs_array = hs_string.split(", ");
//            HashSet<String> hs1 = new HashSet<>(List.of(hs_array));
//
//            System.out.println();
//            System.out.println(hs);
//            System.out.println(hs1);
//
//            // Testing String.replace()
//            String faux_array = "[string1, string2, string3, string4]";
//            System.out.println("\n" + faux_array);
//            faux_array = faux_array.replace("]", "");
//            faux_array = faux_array.replace("[", "");
//            faux_array = faux_array.replace(",", "");
//            System.out.println(faux_array);

//            Test.propUtils_writeNote();
//            Test.propUtils_writeDiscardedElement();
//            Test.propUtils_writeNoteViewPath();
//            Test.propUtils_writeDiscardedElementViewPath();
//            Test.propUtils_readNote();
//            Test.propUtils_readDiscardedElement();

            // Test Create.NOTE... The strategy has been updated.
//            Test.createNote();
            // Create.NOTE works when creating a note in DEFAULT
            // Create.NOTE fails when parent Category does not exist.
            // Success.

            // AbstractNote.generateNewNoteName()
//            Test.abstractNote_anti_redundant_naming();
            // [x] Success: stage 1 - current session anti-redundant naming
            // [x] Success: stage 2 - persistent anti-redundant naming
            //                        - Whole sandbox is checked for duplicate file name.

            // Test Config.getConfigDirectory()
//            System.out.println("\n" + Config.INSTANCE.getConfigDirectory());
            // Success.

            // Test Settings.getLineWidth()
//            Test.settings_LineWidth();

            // Test TempSettings
//            Test.setting_TempSettings();
            // Success

            // DiscardedElement: with metapathroot.
//            MetaPath today = new MetaPath(Paths.get(".DISCARDED/.d260505_1600_02.txt"));
//            DiscardedNote tesde = new DiscardedNote(today);
//            System.out.println(tesde);
//
//
//            DiscardedBibliography db = new DiscardedBibliography(new Bibliography(new MetaPath())
//                    .setTitle("Dune by F.Herbert")
//                    .setYearPublished(1975)
//                    .setAuthors("Frank Herbert")
//                    .addReferences(".260524_2338_07.txt")
//            );
//
//            System.out.println("\n" + db);
            // ABOVE SUCCESSFUL.

            // Quick Test NotePropsRetriever:
//            NotePropsRetriever npr = new NotePropsRetriever();
//            Note npr_note = new Note(new MetaPath(Paths.get(".PropUtils", ".260417_1722_20.txt")));
//            npr.retrieve(npr_note);
//            System.out.println(Pretty.formatNote4ViewPath(npr_note, 80));

            // NotePropsWriter Test:
//            Test.notePropsWriterTest();
            // SUCCESS

            // NotePropsRetriever Test:
//            Test.notePropsRetrieverTest();
            // SUCCESS

            // Author test
//            Test.authorTest();
            // SUCCESS

            // null values written to properties test:
//            Test.nullValuePropsWriterTest();
            // SUCCESS/UNDERSTOOD

            // Test Pretty.formatBibliography4ViewPath
//            Test.bibliography_PropUtils_writeBibliography_ViewPath();
            // SUCCESS

            // Test PropUtils.writeBibliography
//            Test.bibliography_PropUtils_writeBibliography();
            // SUCCESS

            // Test PropUtils.retrieveBibliography
//            Test.bibliography_PropUtils_readBibliography();
            // SUCCESS

            // Test PropUtils.writeDiscardedBibliography
//            Test.discardedBibliography_PropUtils_writeDiscardedBibliograhy();
            // SUCCESS

            // Test PropUtils.writeDiscardedNote
//            Test.propUtils_writeDiscardedNote();
            // SUCCESS

            // Test AbstractDiscardedElement restore methods:
//            Test.abstractDiscardedElement_restore();
            // SUCCESS

            // Test filenameIsUnique with Test.areFileNamesUnique()
//            Test.areFileNamesUnique();
            // SUCCESS

            // Test are files overwritten?
//            Test.areFilesOverwritten();
            // SUCCESS: files are overwritten
            // also testing: PropertiesUtil.writeViewPath(), which now uses BufferedWriter. ViewPath of .260530_0957_44.txt should show unusual utf-8 characters.
            // SUCCESS.


            // Test stringMatcher: can we filter category names?
//            Test.stringMatcher("michael", "default");
//            Test.stringMatcher("michael%", "default");
//            Test.stringMatcher("michael");
//            Test.stringMatcher("catego%#ry");
//            Test.stringMatcher("mich.ael");
//            Test.stringMatcher("mich(a)el");
//            Test.stringMatcher("MIChael");
//            Test.stringMatcher("MICh_ael");
//            Test.stringMatcher("MICh-ael");

            // Test category name after update:
//            String str = "category/260930_0102_12.txt";
//            System.out.println("test: "+str);
//            System.out.println("validate string as category: " + ValidateString.CATEGORY_NAME.test(str));
//            System.out.println("validate all: " + Test.validatePath_CN(Paths.get(str)));
//            System.out.println("validate category path: " + Test.validatePath_C(Paths.get(str)));
//            System.out.println("validate note path: "+ Test.validatePath_N(Paths.get(str)));

            // Test ValidatePath.CATEGORY_NAME with paths that contain restricted directories:
//            Path testPath = Paths.get("DEFAULT");
//            System.out.println("test ValidatePath.CATEGORY_NAME with paths that contain restricted directories:");
//            System.out.println("path: 'DEFAULT': " + Test.validatePath_C(Paths.get("DEFAULT")));
//            System.out.println("path: 'DEFAULT/260930_0102_12.txt': " + Test.validatePath_C(Paths.get("DEFAULT/260930_0102_12.txt")));
//            System.out.println("path: 'category1/category2: " + Test.validatePath_C(Paths.get("category1/category2")));
//            System.out.println("path: 'category1/.category2: " + Test.validatePath_C(Paths.get("category1/.category2"))); // concern.

            // Test ValidatePath.ALL_ELEMENTS:
//            Path path = mpRoot.getPath().resolve(Paths.get(".Frank_Herbert", ".Dune", ".Chapter1"));
//            System.out.println("test path that starts with MPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//
//            path = vpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//
//            path = Paths.get("Frank_Herbert", "Dune", "chapter1");
//            System.out.println("Test path that does not start with MPR or VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = Paths.get("Frank_Herbert", ".Dune", "chapter1");
//            System.out.println("Test path that does not start with MPR or VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = Paths.get("Frank_Herbert", "Du.ne", "chapter1");
//            System.out.println("Test path that does not start with MPR or VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//
//            path = vpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1", "261015_1242_01.txt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = vpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1", "261015_1242_01.tpt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = vpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1", "d261015_1242_01.txt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = vpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1", "b261015_1242_01.txt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = vpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1", "db261015_1242_01.txt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = vpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1", "bd261015_1242_01.txt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = mpRoot.getPath().resolve(Paths.get("Frank_Herbert", "Dune", "chapter1", "d261015_1242_01.txt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));
//            path = mpRoot.getPath().resolve(Paths.get(".Frank_Herbert", ".Dune", ".chapter1", ".d261015_1242_01.txt"));
//            System.out.println("Test path that starts with VPR: " + path + "  :  " + ValidatePath.ALL_ELEMENTS.test(path));

            // Test Create.CATEGORY.execute()
//            Category cat = new Category(new ViewPath(Paths.get("BennyHill", "Yakety_sax")));
//            Test.create_category(cat);
//            Note nt = new Note(cat)
//                    .setContent("This is the user submitted content of the test note")
//                    .setTo(new HashSet<>(Arrays.asList("261015_1709_30")))
//                    .setTitle("This is the user sumitted title of the test note");
//            System.out.println(nt);
//            if (ValidatePath.CATEGORY_NAME.test(cat.getMetaPath().getPath())) {
//                Test.create_category(nt);
//            } else {
//                System.out.println("ValidatePath.CATEGORY_NAME failed: " + cat.getMetaPath().getPath());
//            }


            // Miscellaneous tests performed on 261019.d
//            Test.tests_261019(); // forgotten, abandonded
//            Test.tests_261031(); // satisfied.
//            Test.tests_261101();
//            Test.tests_261103();
//            Test.tests_261104();
//            Test.tests_261107();
//            Test.tests_261108();

//            try {
////                Test.tests_261110();
//                Test.tests_261111();
//
//            } catch (IOException e) {
//                System.err.println("tests_261110() failed. " + e.getMessage());
//            }
//            Test.tests_261111();
//            Test.tests_261112();
//            Test.tests_261114();
//            Test.tests_261116();
//            Test.tests_261118();
//            Test.tests_261119();
//            Test.tests_261126();

//            Test.tests_261208();

//            Test.tests_261219();

//            Test.tests_261221();











        }
    }
}
