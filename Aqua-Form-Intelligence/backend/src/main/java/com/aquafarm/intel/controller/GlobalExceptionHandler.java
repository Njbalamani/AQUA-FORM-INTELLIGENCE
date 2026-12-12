package com.aquafarm.intel.controller;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<Map<String,Object>> notFound(NoSuchElementException e){ return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Not found","detail",e.getMessage())); }
  @ExceptionHandler(SecurityException.class) public ResponseEntity<Map<String,Object>> sec(SecurityException e){ return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","Forbidden","detail",e.getMessage())); }
  @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,Object>> bad(IllegalArgumentException e){ return ResponseEntity.badRequest().body(Map.of("error","Bad request","detail",e.getMessage())); }
  @ExceptionHandler(Exception.class) public ResponseEntity<Map<String,Object>> other(Exception e){ return ResponseEntity.status(500).body(Map.of("error","Internal error","detail",e.getMessage())); }
}
