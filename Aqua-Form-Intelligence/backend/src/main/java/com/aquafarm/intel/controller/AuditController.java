package com.aquafarm.intel.controller;
import com.aquafarm.intel.domain.AuditLog; import com.aquafarm.intel.repo.AuditLogRepository; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/audit")
public class AuditController {
  private final AuditLogRepository repo; public AuditController(AuditLogRepository repo){this.repo=repo;}
  @GetMapping public List<AuditLog> all(){ return repo.findTop200ByOrderByCreatedAtDesc(); }
}
