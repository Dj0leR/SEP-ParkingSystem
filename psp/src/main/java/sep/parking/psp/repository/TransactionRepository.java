package sep.parking.psp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.parking.psp.model.Transaction;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByStan(String stan);
    Optional<Transaction> findByBankPaymentId(String bankPaymentId);
}
