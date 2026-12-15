package sep.lab.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.lab.bank.model.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
