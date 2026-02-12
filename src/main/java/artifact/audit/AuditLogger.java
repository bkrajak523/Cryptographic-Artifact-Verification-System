package artifact.audit;

public interface AuditLogger {

    /**
     * Appends a tamper-evident audit entry.
     */
    void append(String canonicalHash);
}
