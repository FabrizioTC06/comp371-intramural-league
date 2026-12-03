package comp371.intramural.service;

import java.util.UUID;

final class IdGenerator {
    private IdGenerator() { }

    static String newId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
