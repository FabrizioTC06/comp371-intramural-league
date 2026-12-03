package comp371.intramural.domain;

import java.util.Objects;

public final class Player {
    private final String studentId;
    private final String name;

    public Player(String studentId, String name) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name is required.");
        }
        this.studentId = studentId.trim();
        this.name = name.trim();
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object other) {
        return other instanceof Player player && studentId.equalsIgnoreCase(player.studentId);
    }

    @Override
    public int hashCode() { return Objects.hash(studentId.toLowerCase()); }

    @Override
    public String toString() { return name + " (" + studentId + ")"; }
}
