package sep.lab.bank.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import sep.lab.bank.dto.PaymentDto;
import sep.lab.bank.dto.PaymentListDto;
import sep.lab.bank.dto.PaymentRequest;
import sep.lab.bank.dto.PaymentResult;
import sep.lab.bank.model.Payment;
import sep.lab.bank.repository.PaymentRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository payments;
    private final Duration payDelay;

    public PaymentService(PaymentRepository payments, @Value("${lab.pay-delay:10s}") Duration payDelay) {
        this.payments = payments;
        this.payDelay = payDelay;
    }

    /**
     * Idempotentno: referenca (transfer-{id}) je jedinstvena. Ponovljen zahtev sa istom referencom
     * ne pravi novu isplatu, već vraća postojeću.
     */
    public PaymentResult pay(PaymentRequest request) {
        Optional<Payment> existing = payments.findByReference(request.reference());
        if (existing.isPresent()) {
            return alreadyPaid(existing.get());
        }
        Payment payment;
        try {
            payment = payments.saveAndFlush(new Payment(request.reference(), request.toAccount(), request.amount()));
        } catch (DataIntegrityViolationException e) {
            return alreadyPaid(payments.findByReference(request.reference()).orElseThrow());
        }
        log.info("[bank] ISPLATA #{}: {} -> {} ({})", payment.getId(), payment.getAmount(),
                payment.getToAccount(), payment.getReference());
        log.info("[bank] čekam {} s pre odgovora (sada možeš da ugasiš payout)", payDelay.toSeconds());
        try {
            Thread.sleep(payDelay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return new PaymentResult(PaymentDto.from(payment), true);
    }

    private PaymentResult alreadyPaid(Payment payment) {
        log.info("[bank] PONOVLJEN ZAHTEV za {}: isplata #{} već postoji, ne isplaćujem ponovo",
                payment.getReference(), payment.getId());
        return new PaymentResult(PaymentDto.from(payment), false);
    }

    public PaymentListDto list() {
        List<PaymentDto> all = payments.findAllByOrderByIdAsc().stream().map(PaymentDto::from).toList();
        BigDecimal total = all.stream().map(PaymentDto::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PaymentListDto(all.size(), total, all);
    }
}
