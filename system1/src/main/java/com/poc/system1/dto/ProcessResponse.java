package com.poc.system1.dto;
public class ProcessResponse {
  private String status;
  private String message;
  private Double new_balance;
  private Long txn_id;
  public String getStatus(){return status;}
  public void setStatus(String v){this.status=v;}
  public String getMessage(){return message;}
  public void setMessage(String v){this.message=v;}
  public Double getNew_balance(){return new_balance;}
  public void setNew_balance(Double v){this.new_balance=v;}
  public Long getTxn_id(){return txn_id;}
  public void setTxn_id(Long v){this.txn_id=v;}
}
