package boardgamelibrary.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Stores the board-game collection in a plain Java properties file.
 * A new file starts empty. Writes replace the file atomically where supported.
 * This class implements the same interface as InMemoryItemRepository.
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public class PersistentItemRepository implements ItemRepository {
    private final Path dataPath;
    private List<Item> games = new ArrayList<>();
    private int nextId = 1;

    public PersistentItemRepository() {
        this(Paths.get(System.getProperty(
                "boardgamelibrary.data", "data/boardgames.properties")));
    }

    public PersistentItemRepository(Path dataPath) {
        if (dataPath == null) {
            throw new IllegalArgumentException("A data-file path is required.");
        }
        this.dataPath = dataPath.toAbsolutePath().normalize();
        try {
            Path parent = this.dataPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            if (Files.notExists(this.dataPath)) {
                writeFile(new ArrayList<Item>(), 1);
            } else {
                readFile();
            }
        } catch (IOException | SecurityException ex) {
            throw new IllegalStateException(
                    "Cannot open the board-game data file at " + this.dataPath
                    + ". Check that the path is readable and writable. Details: " + ex.getMessage(), ex);
        }
    }

    @Override
    public synchronized List<Item> findAll() {
        return deepCopy(games);
    }

    @Override
    public synchronized Item findById(int id) {
        for (Item game : games) {
            if (game.getId() == id) {
                return new Item(game);
            }
        }
        return null;
    }

    @Override
    public synchronized Item save(Item game) {
        if (game == null) {
            throw new IllegalArgumentException("Cannot save a null game.");
        }
        List<Item> candidate = deepCopy(games);
        Item saved = new Item(game);
        int candidateNextId = nextId;
        if (saved.getId() == 0) {
            saved.setId(candidateNextId++);
            candidate.add(new Item(saved));
        } else {
            boolean replaced = false;
            for (int i = 0; i < candidate.size(); i++) {
                if (candidate.get(i).getId() == saved.getId()) {
                    candidate.set(i, new Item(saved));
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                throw new IllegalArgumentException(
                        "Cannot update: game ID " + saved.getId() + " does not exist.");
            }
        }
        commit(candidate, candidateNextId);
        return new Item(saved);
    }

    @Override
    public synchronized void deleteById(int id) {
        List<Item> candidate = deepCopy(games);
        boolean removed = candidate.removeIf(game -> game.getId() == id);
        if (!removed) {
            throw new IllegalArgumentException("Cannot delete: game ID " + id + " does not exist.");
        }
        commit(candidate, nextId);
    }

    private void commit(List<Item> candidate, int candidateNextId) {
        try {
            writeFile(candidate, candidateNextId);
            games = candidate;
            nextId = candidateNextId;
        } catch (IOException | SecurityException ex) {
            throw new IllegalStateException(
                    "Could not save changes to " + dataPath
                    + ". Check disk space and write permission. Details: " + ex.getMessage(), ex);
        }
    }

    private void readFile() throws IOException {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(dataPath)) {
            props.load(in);
        }
        // An empty, existing file represents a new empty collection.
        if (props.isEmpty()) {
            games = new ArrayList<>();
            nextId = 1;
            return;
        }
        try {
            String rawIds = required(props, "ids");
            int parsedNextId = Integer.parseInt(required(props, "nextId"));
            List<Item> loaded = new ArrayList<>();
            int maxId = 0;
            if (!rawIds.trim().isEmpty()) {
                String[] ids = rawIds.split(",", -1);
                for (String rawId : ids) {
                    int id = Integer.parseInt(rawId.trim());
                    if (id <= 0 || id <= maxId) {
                        throw new IllegalArgumentException("IDs must be unique positive integers in ascending order.");
                    }
                    String title = required(props, "item." + id + ".title");
                    String publisher = required(props, "item." + id + ".publisher");
                    double price = Double.parseDouble(required(props, "item." + id + ".price"));
                    String expansionText = required(props, "item." + id + ".expansion");
                    if (!"true".equals(expansionText) && !"false".equals(expansionText)) {
                        throw new IllegalArgumentException("Invalid expansion flag for ID " + id);
                    }
                    loaded.add(new Item(id, title, publisher, price,
                            Boolean.parseBoolean(expansionText)));
                    maxId = id;
                }
            }
            if (parsedNextId <= maxId || parsedNextId <= 0) {
                throw new IllegalArgumentException("nextId must be greater than stored IDs.");
            }
            games = loaded;
            nextId = parsedNextId;
        } catch (IllegalArgumentException ex) {
            throw new IOException("The data file is malformed: " + ex.getMessage(), ex);
        }
    }

    private static String required(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing property " + key);
        }
        return value;
    }

    private void writeFile(List<Item> records, int candidateNextId) throws IOException {
        Properties props = new Properties();
        props.setProperty("nextId", Integer.toString(candidateNextId));
        StringBuilder ids = new StringBuilder();
        for (Item item : records) {
            int id = item.getId();
            if (ids.length() > 0) {
                ids.append(',');
            }
            ids.append(id);
            String key = "item." + id + ".";
            props.setProperty(key + "title", item.getTitle());
            props.setProperty(key + "publisher", item.getPublisher());
            props.setProperty(key + "price", Double.toString(item.getPrice()));
            props.setProperty(key + "expansion", Boolean.toString(item.isExpansion()));
        }
        props.setProperty("ids", ids.toString());
        Path tmp = Files.createTempFile(dataPath.getParent(), "boardgames-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(tmp)) {
                props.store(out, "Board Game Library persistent data");
            }
            try {
                Files.move(tmp, dataPath, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, dataPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    private static List<Item> deepCopy(List<Item> source) {
        List<Item> copy = new ArrayList<>();
        for (Item item : source) {
            copy.add(new Item(item));
        }
        return copy;
    }
}
