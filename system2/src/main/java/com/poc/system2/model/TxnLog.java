package com.poc.system2.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class TxnLog {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  private String cardNumber;
  private String type; // withdraw | topup
  private double amount;
  private String status; // APPROVED | DECLINED
  private String message;
  private Instant createdAt = Instant.now();
  public TxnLog(){}
  public TxnLog(String cardNumber,String type,double amount,String status,String message){
    this.cardNumber=cardNumber; this.type=type; this.amount=amount; this.status=status; this.message=message;
  }
  public Long getId(){return id;}
  public String getCardNumber(){return cardNumber;}
  public String getType(){return type;}
  public double getAmount(){return amount;}
  public String getStatus(){return status;}
  public String getMessage(){return message;}
  public Instant getCreatedAt(){return createdAt;}
}
