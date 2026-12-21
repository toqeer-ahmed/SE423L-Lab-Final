package local.inventory;

public interface AuditSink {
    void record(String event);
}
