package shelfwise.ui;

import shelfwise.engine.LibraryEngine;
import shelfwise.io.CorruptedSaveFileException;
import shelfwise.io.StatePersistenceManager;
import shelfwise.model.InventoryManager;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        InventoryManager inventory = InventoryManager.createDefault();
        LibraryEngine engine = new LibraryEngine(inventory);
        engine.loadDefaultRequests();

        StatePersistenceManager persistence = new StatePersistenceManager();

        if (args.length > 0) {
            String saveFile = args[0].trim();
            try {
                persistence.load(saveFile, engine, inventory);
                System.out.println("Loaded save file: " + saveFile);
            } catch (CorruptedSaveFileException | IOException e) {
                System.out.println("Failed to load '" + saveFile + "': " + e.getMessage());
                System.out.println("Starting with default catalog and budget.");
            }
        } else {
            System.out.println("Starting with default catalog and budget.");
        }

        ConsoleMenu menu = new ConsoleMenu(engine, inventory, persistence);
        menu.start();
    }
}
