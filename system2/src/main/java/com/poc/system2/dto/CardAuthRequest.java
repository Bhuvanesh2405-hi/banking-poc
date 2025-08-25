package com.poc.system2.dto;
import jakarta.validation.constraints.NotBlank;
public class CardAuthRequest {
  @NotBlank private String card_number;
  @NotBlank private String pin;
  public String getCard_number(){return card_number;}
  public void setCard_number(String v){this.card_number=v;}
  public String getPin(){return pin;}
  public void setPin(String v){this.pin=v;}
}
