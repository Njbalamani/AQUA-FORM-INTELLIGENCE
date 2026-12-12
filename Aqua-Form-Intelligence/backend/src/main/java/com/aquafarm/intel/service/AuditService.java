package com.aquafarm.intel.service;
import com.aquafarm.intel.domain.AuditLog; import com.aquafarm.intel.repo.AuditLogRepository;
import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Service;
@Service
public class AuditService {
  private final AuditLogRepository repo; public AuditService(AuditLogRepository repo){this.repo=repo;}
  public void log(String action, String entityType, String entityId, String details){
    AuditLog a = new AuditLog(); a.setAction(action); a.setEntityType(entityType); a.setEntityId(entityId); a.setDetails(details);
    var auth = SecurityContextHolder.getContext().getAuthentication();
    a.setUsername(auth!=null?auth.getName():"system"); repo.save(a);
  }
}
