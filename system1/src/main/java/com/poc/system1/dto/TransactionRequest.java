package com.poc.system1.dto;
import jakarta.validation.constraints.*;
public class TransactionRequest {
  @NotBlank private String card_number;
  @NotBlank private String pin;
  @Positive private double amount;
  @NotBlank @Pattern(regexp="withdraw|topup") private String type;
  public String getCard_number(){return card_number;}
  public void setCard_number(String v){this.card_number=v;}
  public String getPin(){return pin;}
  public void setPin(String v){this.pin=v;}
  public double getAmount(){return amount;}
  public void setAmount(double v){this.amount=v;}
  public String getType(){return type;}
  public void setType(String v){this.type=v;}
}
