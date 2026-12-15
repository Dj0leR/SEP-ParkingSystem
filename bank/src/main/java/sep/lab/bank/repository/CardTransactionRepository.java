package sep.lab.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.lab.bank.model.CardTransaction;

import java.util.Optional;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    Optional<CardTransaction> findByPaymentId(String paymentId);
    Optional<CardTransaction> findByStan(String stan);
}
