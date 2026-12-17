package com.projectsByVivek.razorPayM.operationsService.settlement;

import com.projectsByVivek.razorPayM.common.dto.SettlementBankDetails;
import com.projectsByVivek.razorPayM.common.entity.Money;
import com.projectsByVivek.razorPayM.common.enums.EventAggregateType;
import com.projectsByVivek.razorPayM.common.enums.SettlementStatus;
import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.merchantService.api.MerchantLookupService;
import com.projectsByVivek.razorPayM.operationsService.entity.Settlement;
import com.projectsByVivek.razorPayM.operationsService.entity.SettlementPayment;
import com.projectsByVivek.razorPayM.operationsService.entity.SettlementPaymentId;
import com.projectsByVivek.razorPayM.operationsService.repository.SettlementPaymentRepository;
import com.projectsByVivek.razorPayM.operationsService.repository.SettlementRepository;
import com.projectsByVivek.razorPayM.operationsService.settlement.dto.BankTransferResult;
import com.projectsByVivek.razorPayM.paymentService.api.PaymentLookupService;
import com.projectsByVivek.razorPayM.paymentService.entity.Payment;
import com.projectsByVivek.razorPayM.paymentService.outbox.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SettlementTransactionExecutor {

    private final PaymentLookupService paymentLookupService;
    private final SettlementRepository settlementRepository;
    private final SettlementPaymentRepository settlementPaymentRepository;
    private final MerchantLookupService merchantLookupService;
    private final BankTransferProcess bankTransferProcess;
    // TODO: Publisher inside it's own db
    private final EventPublisher eventPublisher;

    private static final double FEE_RATE = 0.02;
    private static final double GST_RATE = 0.18;

    @Transactional
    public void processForMerchant(UUID merchantId, LocalDate settlementDate){


        List<Payment> unsettlePayment = paymentLookupService.findUnsettledCapturedPayments(merchantId);

        if (unsettlePayment.isEmpty()) return;

        log.info("Processing {} unsettled payment for merchantId: {} on {} date",
                unsettlePayment.size(), merchantId, settlementDate);

        Money gross = unsettlePayment.stream()
                .map(Payment::getAmount)
                .reduce(Money::add)
                .orElseThrow();

        long fee = Math.round(gross.getAmountUnits() * FEE_RATE);
        long gst = Math.round(fee * GST_RATE);

        Money feeAmount = Money.of(fee, gross.getCurrency());
        Money gstAmount = Money.of(gst, gross.getCurrency());
        Money netAmount = gross.subtract(feeAmount).subtract(gstAmount);

        Settlement settlement = Settlement.builder()
                .merchantId(merchantId)
                .grossAmount(gross)
                .feeAmount(feeAmount)
                .gstAmount(gstAmount)
                .netAmount(netAmount)
                .settlementStatus(SettlementStatus.INITIATED)
                .build();

        settlementRepository.save(settlement);

        try {
            List<SettlementPayment> links = new ArrayList<>();
            for (Payment p : unsettlePayment) {
                links.add(SettlementPayment.builder()
                        .id(new SettlementPaymentId(settlement.getId(), p.getId()))
                        .settlement(settlement)
                        .build());

            }

            settlementPaymentRepository.saveAll(links);

            SettlementBankDetails settlementBankDetails = merchantLookupService
                    .getSettlementBankDetails(merchantId);

            BankTransferResult bankTransferResult = bankTransferProcess.initiate(settlement.getId(), merchantId, netAmount,
                    settlementBankDetails.accountHolderName(), settlementBankDetails.ifsc());

            settlement.setSettlementStatus(SettlementStatus.TRANSFER_PENDING);
            settlement.setBankReference(bankTransferResult.registrationRef());

            settlementRepository.save(settlement);

        } catch (Exception e) {
            log.error("Settlement failed for settlement with id: {} on date {}", settlement.getId(),
                    settlementDate, e);
            settlement.setSettlementStatus(SettlementStatus.FAILED);
            settlementRepository.save(settlement);
        }
    }

    @Transactional
    public void resolveTransfer(UUID settlementId,
                                String errorCode, String errorDescription){

        Settlement settlement = settlementRepository.findById(settlementId).orElseThrow(
                ()-> new ResourceNotFoundException("Settlement", settlementId)
                );

        if(settlement.getSettlementStatus() != SettlementStatus.TRANSFER_PENDING){
            log.info("Settlement resolved, skipping for id: {}", settlement.getId());
            return;
        }

        if(errorCode == null){
            settlement.setSettlementStatus(SettlementStatus.PROCESSED);
            settlement.setProcessAt(LocalDateTime.now());
            settlementRepository.save(settlement);
            log.info("Settlement processed successfully, settlement id: {}", settlement.getId());
            eventPublisher.publish(EventAggregateType.SETTLEMENT,
                    settlementId,
                    "SETTLEMENT_PROCESSED",
                    Map.of(
                            "settlementId", settlement,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getSettlementStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        } else{
            settlement.setSettlementStatus(SettlementStatus.FAILED);
            settlement.setFailureReason(errorCode + " : "+errorDescription);
            settlementRepository.save(settlement);
            log.warn("Settlement processed failed, settlement id: {}", settlement.getId());
            eventPublisher.publish(EventAggregateType.SETTLEMENT,
                    settlementId,
                    "SETTLEMENT_FAILED",
                    Map.of(
                            "settlementId", settlement,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getSettlementStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        }
    }
}
