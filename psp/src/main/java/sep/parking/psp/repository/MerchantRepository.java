package sep.parking.psp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.parking.psp.model.Merchant;

import java.util.Optional;

public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    Optional<Merchant> findByMerchantIdAndActiveTrue(String merchantId);
    Optional<Merchant> findByMerchantIdAndMerchantPasswordAndActiveTrue(String merchantId, String merchantPassword);
}
