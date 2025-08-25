package com.poc.system2.repo;
import com.poc.system2.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CardRepo extends JpaRepository<Card,Long>{
  Optional<Card> findByCardNumber(String cardNumber);
}
