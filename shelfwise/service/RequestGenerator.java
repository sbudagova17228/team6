package shelfwise.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import shelfwise.model.Book;
import shelfwise.model.BorrowRequest;
import shelfwise.model.CourseReadingPackRequest;
import shelfwise.model.LibraryRequest;
import shelfwise.model.ReservationRequest;
import shelfwise.model.ReturnRequest;

public class RequestGenerator implements Runnable {

    private static final int MIN_DELAY_MS = 3000;
    private static final int MAX_DELAY_MS = 5000;
    private static final int MAX_LATE_DAYS = 10;

    private static final List<String> MEMBER_NAMES = List.of(
            "Aysel M.", "Nigar A.", "Murad K.", "Leyla H.",
            "Elvin R.", "Gunel S.", "Kamran T.", "Rashad B.");

    private final LibraryEngine engine;
    private final Random random = new Random();
    private volatile boolean running = false;
    private Thread generatorThread;

    public RequestGenerator(LibraryEngine engine) {
        this.engine = Objects.requireNonNull(engine, "Engine cannot be null");
    }

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        generatorThread = new Thread(this, "RequestGenerator");
        generatorThread.setDaemon(true);
        generatorThread.start();
    }

    public void stop() {
        running = false;
        Thread thread = generatorThread;
        if (thread != null) {
            thread.interrupt();
            try {
                thread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public void run() {
        while (running) {
            try {
                int delay = MIN_DELAY_MS + random.nextInt(MAX_DELAY_MS - MIN_DELAY_MS + 1);
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            if (!running) {
                break;
            }
            LibraryRequest request = createRandomRequest();
            if (request != null) {
                engine.enqueueRequest(request);
            }
        }
    }

    public LibraryRequest createRandomRequest() {
        List<Book> catalog = engine.getCatalog();
        if (catalog.isEmpty()) {
            engine.log(LogLevel.WARNING, "Generator: catalog is empty, no request created");
            return null;
        }
        String id = engine.nextRequestId();
        String member = MEMBER_NAMES.get(random.nextInt(MEMBER_NAMES.size()));
        Book book = catalog.get(random.nextInt(catalog.size()));

        int type = random.nextInt(4);
        if (type == 3 && catalog.size() < 2) {
            type = 0;
        }

        return switch (type) {
            case 0 -> new BorrowRequest(id, member, book);
            case 1 -> new ReturnRequest(id, member, book, randomLateDays());
            case 2 -> new ReservationRequest(id, member, book);
            default -> new CourseReadingPackRequest(id, member, randomDistinctBooks(catalog));
        };
    }

    private int randomLateDays() {
        return random.nextBoolean() ? 0 : 1 + random.nextInt(MAX_LATE_DAYS);
    }

    private List<Book> randomDistinctBooks(List<Book> catalog) {
        List<Book> shuffled = new ArrayList<>(catalog);
        Collections.shuffle(shuffled, random);
        int count = Math.min(shuffled.size(), 2 + random.nextInt(2));
        return new ArrayList<>(shuffled.subList(0, count));
    }
}
