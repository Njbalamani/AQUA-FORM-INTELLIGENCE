package com.aquafarm.intel.service;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.*; import org.springframework.stereotype.Service; import org.springframework.web.client.RestTemplate;
import java.util.Map;
@Service
public class AiClient {
  private final RestTemplate rest = new RestTemplate();
  private final String baseUrl;
  public AiClient(@Value("${app.ai.base-url}") String baseUrl){ this.baseUrl = baseUrl; }
  public Map post(String path, Object body){
    try {
      HttpHeaders h=new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON);
      ResponseEntity<Map> resp = rest.postForEntity(baseUrl + path, new HttpEntity<>(body,h), Map.class);
      return resp.getBody();
    } catch (Exception e) {
      return Map.of("error","AI service unavailable","detail", e.getMessage());
    }
  }
}
