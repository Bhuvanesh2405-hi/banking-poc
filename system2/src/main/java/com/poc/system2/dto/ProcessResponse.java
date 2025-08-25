package com.poc.system2.dto;
public class ProcessResponse {
  private String status;
  private String message;
  private Double new_balance;
  private Long txn_id;
  public ProcessResponse(){}
  public ProcessResponse(String status,String message,Double new_balance,Long txn_id){
    this.status=status; this.message=message; this.new_balance=new_balance; this.txn_id=txn_id;
  }
  public String getStatus(){return status;}
  public String getMessage(){return message;}
  public Double getNew_balance(){return new_balance;}
  public Long getTxn_id(){return txn_id;}
}
