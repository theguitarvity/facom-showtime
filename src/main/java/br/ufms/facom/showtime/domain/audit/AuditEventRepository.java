package br.ufms.facom.showtime.domain.audit;

public interface AuditEventRepository {

    void save(AuditEvent event);
}
