import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** Demonstrates assignment submission and grade validation rules from the DAES SRS. */
public final class DaesPrototype {
    private DaesPrototype() {}

    public record AssignmentRules(
            Instant dueAt,
            boolean open,
            boolean allowLate,
            Set<String> allowedExtensions,
            long maxBytes) {

        public AssignmentRules {
            Objects.requireNonNull(dueAt, "A deadline is required.");
            allowedExtensions = Set.copyOf(allowedExtensions);
            if (allowedExtensions.isEmpty() || maxBytes <= 0) {
                throw new IllegalArgumentException(
                        "Configure allowed extensions and a positive size limit.");
            }
        }
    }

    public enum SubmissionStatus {
        SUBMITTED("Submitted"),
        LATE("Late");

        private final String label;

        SubmissionStatus(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Returns the status an upload qualifies for after checking submission rules. */
    public static SubmissionStatus classifyUpload(
            AssignmentRules rules, boolean enrolled, String filename,
            long fileSize, Instant receivedAt) {
        if (!enrolled) {
            throw new IllegalArgumentException("The student is not enrolled for this assignment.");
        }
        if (!rules.open()) {
            throw new IllegalArgumentException("This assignment is closed.");
        }
        Objects.requireNonNull(receivedAt, "A receipt timestamp is required.");
        if (filename == null || !rules.allowedExtensions().contains(extensionOf(filename))) {
            throw new IllegalArgumentException("This file extension is not allowed.");
        }
        if (fileSize <= 0 || fileSize > rules.maxBytes()) {
            throw new IllegalArgumentException("The file is empty or exceeds the configured size limit.");
        }

        if (!receivedAt.isAfter(rules.dueAt())) {
            return SubmissionStatus.SUBMITTED;
        }
        if (rules.allowLate()) {
            return SubmissionStatus.LATE;
        }
        throw new IllegalArgumentException("The deadline has passed and late submissions are disabled.");
    }

    private static String extensionOf(String filename) {
        int filenameStart = Math.max(filename.lastIndexOf('/'), filename.lastIndexOf('\\')) + 1;
        int dot = filename.lastIndexOf('.');
        if (dot <= filenameStart || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }

    /** Validates a numeric mark between zero and the assignment maximum, inclusive. */
    public static BigDecimal validateMarks(String enteredMarks, int maximumMarks) {
        if (maximumMarks < 0) {
            throw new IllegalArgumentException("Maximum marks cannot be negative.");
        }
        if (enteredMarks == null || enteredMarks.isBlank()) {
            throw new IllegalArgumentException("Marks must be numeric.");
        }

        BigDecimal marks;
        try {
            marks = new BigDecimal(enteredMarks.strip());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Marks must be numeric.", exception);
        }
        if (marks.signum() < 0 || marks.compareTo(BigDecimal.valueOf(maximumMarks)) > 0) {
            throw new IllegalArgumentException("Marks must be between 0 and " + maximumMarks + ".");
        }
        return marks;
    }

    public static void main(String[] args) {
        Instant deadline = Instant.parse("2026-12-06T12:30:00Z");
        Instant oneMinuteLate = deadline.plusSeconds(60);
        Set<String> extensions = Set.of(".pdf", ".docx");
        long maxBytes = 5L * 1024 * 1024;
        AssignmentRules lateAllowed = new AssignmentRules(deadline, true, true, extensions, maxBytes);
        AssignmentRules lateDisabled = new AssignmentRules(deadline, true, false, extensions, maxBytes);

        System.out.println("DAES prototype demo");
        showUpload("Exactly at the deadline", lateAllowed, deadline);
        showUpload("One minute late", lateAllowed, oneMinuteLate);
        showUpload("Late with late submissions disabled", lateDisabled, oneMinuteLate);

        for (String enteredMarks : new String[] {"21", "18"}) {
            try {
                BigDecimal marks = validateMarks(enteredMarks, 20);
                System.out.println("Marks entered: " + enteredMarks + ". Valid draft score of " + marks + "/20");
            } catch (IllegalArgumentException exception) {
                System.out.println("Marks entered: " + enteredMarks + ". Rejected (" + exception.getMessage() + ")");
            }
        }
    }

    private static void showUpload(String label, AssignmentRules rules, Instant receivedAt) {
        try {
            SubmissionStatus status = classifyUpload(rules, true, "assignment.pdf", 4096, receivedAt);
            System.out.println(label + ": " + status);
        } catch (IllegalArgumentException exception) {
            System.out.println(label + ": Rejected (" + exception.getMessage() + ")");
        }
    }
}
