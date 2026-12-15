package sep.lab.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.lab.bank.model.RegisteredMerchant;

import java.util.Optional;

public interface RegisteredMerchantRepository extends JpaRepository<RegisteredMerchant, Long> {
    Optional<RegisteredMerchant> findByMerchantIdAndActiveTrue(String merchantId);
}
