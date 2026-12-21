package local.inventory;

import java.util.logging.Logger;

public class LoggingAuditSink implements AuditSink {
    private static final Logger LOG = Logger.getLogger(LoggingAuditSink.class.getName());

    @Override
    public void record(String event) {
        LOG.info(event);
    }
}
