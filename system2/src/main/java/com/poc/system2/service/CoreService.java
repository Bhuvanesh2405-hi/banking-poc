package com.poc.system2.service;

import com.poc.system2.dto.ProcessRequest;
import com.poc.system2.dto.ProcessResponse;
import com.poc.system2.model.Card;
import com.poc.system2.model.TxnLog;
import com.poc.system2.repo.CardRepo;
import com.poc.system2.repo.TxnRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CoreService {
  private final CardRepo cardRepo;
  private final TxnRepo txnRepo;
  public CoreService(CardRepo c, TxnRepo t){ this.cardRepo=c; this.txnRepo=t; }

  @Transactional
  public ProcessResponse process(ProcessRequest req){
    var cardOpt = cardRepo.findByCardNumber(req.getCard_number());
    if(cardOpt.isEmpty()){
      var log = txnRepo.save(new TxnLog(req.getCard_number(), req.getType(), req.getAmount(), "DECLINED", "Invalid card"));
      return new ProcessResponse("DECLINED","Invalid card",null,log.getId());
    }
    Card card = cardOpt.get();
    // Validate PIN with SHA-256
    String incomingHash = Crypto.sha256(req.getPin());
    if(!incomingHash.equals(card.getPinHash())){
      var log = txnRepo.save(new TxnLog(req.getCard_number(), req.getType(), req.getAmount(), "DECLINED", "Invalid PIN"));
      return new ProcessResponse("DECLINED","Invalid PIN",null,log.getId());
    }
    if("withdraw".equals(req.getType())){
      if(card.getBalance() < req.getAmount()){
        var log = txnRepo.save(new TxnLog(req.getCard_number(), req.getType(), req.getAmount(), "DECLINED", "Insufficient balance"));
        return new ProcessResponse("DECLINED","Insufficient balance",card.getBalance(),log.getId());
      }
      card.setBalance(card.getBalance() - req.getAmount());
    }else{ // topup
      card.setBalance(card.getBalance() + req.getAmount());
    }
    cardRepo.save(card);
    var log = txnRepo.save(new TxnLog(req.getCard_number(), req.getType(), req.getAmount(), "APPROVED", "Success"));
    return new ProcessResponse("APPROVED","Success",card.getBalance(),log.getId());
  }
}
