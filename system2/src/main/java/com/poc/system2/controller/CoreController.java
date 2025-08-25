package com.poc.system2.controller;

import com.poc.system2.dto.*;
import com.poc.system2.model.TxnLog;
import com.poc.system2.repo.CardRepo;
import com.poc.system2.repo.TxnRepo;
import com.poc.system2.service.CoreService;
import com.poc.system2.service.Crypto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
public class CoreController {
  private final CoreService core;
  private final CardRepo cardRepo;
  private final TxnRepo txnRepo;
  public CoreController(CoreService c, CardRepo cr, TxnRepo tr){ this.core=c; this.cardRepo=cr; this.txnRepo=tr; }

  @PostMapping("/process")
  public ResponseEntity<ProcessResponse> process(@Valid @RequestBody ProcessRequest req){
    return ResponseEntity.ok(core.process(req));
  }

  @GetMapping("/transactions")
  public List<TxnLog> all(){ return txnRepo.findAll().stream().sorted((a,b)->b.getCreatedAt().compareTo(a.getCreatedAt())).toList(); }

  @PostMapping("/cards/balance")
  public ResponseEntity<?> balance(@Valid @RequestBody CardAuthRequest req){
    var card = cardRepo.findByCardNumber(req.getCard_number());
    if(card.isEmpty()) return ResponseEntity.badRequest().body(new Msg("DECLINED","Invalid card"));
    if(!Crypto.sha256(req.getPin()).equals(card.get().getPinHash())) return ResponseEntity.badRequest().body(new Msg("DECLINED","Invalid PIN"));
    return ResponseEntity.ok(new Balance(card.get().getBalance()));
  }

  @PostMapping("/cards/transactions")
  public ResponseEntity<?> cardTxns(@Valid @RequestBody CardAuthRequest req){
    var card = cardRepo.findByCardNumber(req.getCard_number());
    if(card.isEmpty()) return ResponseEntity.badRequest().body(new Msg("DECLINED","Invalid card"));
    if(!Crypto.sha256(req.getPin()).equals(card.get().getPinHash())) return ResponseEntity.badRequest().body(new Msg("DECLINED","Invalid PIN"));
    return ResponseEntity.ok(txnRepo.findByCardNumberOrderByCreatedAtDesc(req.getCard_number()));
  }

  static class Msg { public String status; public String message; Msg(String s,String m){status=s;message=m;} }
  static class Balance { public double balance; Balance(double b){balance=b;} }
}
