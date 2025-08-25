package com.poc.system2.model;
import jakarta.persistence.*;
@Entity
public class Card {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  @Column(unique=true, nullable=false)
  private String cardNumber;
  @Column(nullable=false)
  private String pinHash;
  private double balance;
  public Card(){}
  public Card(String cardNumber,String pinHash,double balance){
    this.cardNumber=cardNumber; this.pinHash=pinHash; this.balance=balance;
  }
  public Long getId(){return id;}
  public String getCardNumber(){return cardNumber;}
  public String getPinHash(){return pinHash;}
  public double getBalance(){return balance;}
  public void setBalance(double b){this.balance=b;}
}
