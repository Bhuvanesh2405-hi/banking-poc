package com.poc.system2.repo;
import com.poc.system2.model.TxnLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TxnRepo extends JpaRepository<TxnLog,Long>{
  List<TxnLog> findByCardNumberOrderByCreatedAtDesc(String cardNumber);
}
