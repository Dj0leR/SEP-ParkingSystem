package sep.lab.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.lab.bank.model.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByOrderByIdAsc();

    Optional<Payment> findByReference(String reference);
}
