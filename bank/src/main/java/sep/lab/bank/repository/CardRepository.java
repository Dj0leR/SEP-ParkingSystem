package sep.lab.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.lab.bank.model.Card;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByPan(String pan);
}
