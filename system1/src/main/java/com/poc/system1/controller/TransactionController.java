package com.poc.system1.controller;

import com.poc.system1.dto.TransactionRequest;
import com.poc.system1.dto.ProcessResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@CrossOrigin
public class TransactionController {
  private final RestTemplate restTemplate = new RestTemplate();
  @Value("${system2.url}") private String system2Url;

  @PostMapping("/transaction")
  public ResponseEntity<?> handle(@Valid @RequestBody TransactionRequest req){
    // Routing: support only cards starting with '4'
    if(req.getCard_number()==null || !req.getCard_number().startsWith("4")){
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
        new ErrorMessage("DECLINED","Card range not supported"));
    }
    // Forward to System 2
    String url = system2Url + "/process";
    ResponseEntity<ProcessResponse> resp =
        restTemplate.postForEntity(url, req, ProcessResponse.class);
    return ResponseEntity.status(resp.getStatusCode()).body(resp.getBody());
  }

  static class ErrorMessage {
    public String status; public String message;
    ErrorMessage(String s, String m){this.status=s; this.message=m;}
    public String getStatus(){return status;}
    public String getMessage(){return message;}
  }
}
