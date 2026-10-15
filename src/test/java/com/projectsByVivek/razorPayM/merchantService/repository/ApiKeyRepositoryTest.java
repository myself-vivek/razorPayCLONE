package com.projectsByVivek.razorPayM.merchantService.repository;

import com.projectsByVivek.razorPayM.common.enums.BusinessType;
import com.projectsByVivek.razorPayM.common.enums.EnvironmentType;
import com.projectsByVivek.razorPayM.config.TestContainerConfig;
import com.projectsByVivek.razorPayM.merchantService.entity.ApiKey;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import com.projectsByVivek.razorPayM.merchantService.security.MerchantContext;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Import(TestContainerConfig.class)
@DataJpaTest
@Slf4j
class ApiKeyRepositoryTest {

    static {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @MockitoBean
    private MerchantContext merchantContext;

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    @Autowired
    private MerchantRepository merchantRepository;

    private Merchant merchant;
    private ApiKey apiKey;

    @BeforeEach
    void setup(TestInfo testInfo){
        log.info("Starting test: {}", testInfo.getDisplayName());

        merchant = merchantRepository.save(
                Merchant.builder()
                        .name("testName")
                        .email("testEmail@gmail.com")
                        .contactNumber("1234567890")
                        .businessName("testBuisnessName")
                        .businessType(BusinessType.valueOf("PRIVATE_LIMITED"))
                        .websiteUrl("www.test.com")
                        .gstId("123456789012345678901234")
                        .panId("ROSPS123N")
                        .settlementBankAccount("1234567890123456")
                        .settlementBankIfsc("RTPD1234567")
                        .settlementBankAccountHolderName("testName")
                        .build());

        apiKey = ApiKey.builder()
                .merchant(merchant)
                .keyId("randomTestKeyId010101010101010")
                .keySecretHash("$2a$12$UpNdeSShr.40woip3.aFG.Oru9t43VDKGAnNVvQ5xKIjlhfPpBCX.")
                .previousKeySecretHash(null)
                .environmentType(EnvironmentType.TEST)
                .lastUsedAt(LocalDateTime.now())
                .rotatedAt(null)
                .gracePeriodExpiresAt(null)
                .build();
    }


    @Test
    void testFindByMerchant_Id_whenMerchantHasApiKey_thenReturnApiKeys() {
        apiKeyRepository.saveAndFlush(apiKey);

        List<ApiKey> result = apiKeyRepository.findByMerchant_Id(merchant.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getKeyId()).isEqualTo(apiKey.getKeyId());
        assertThat(result.get(0).getMerchant().getId()).isEqualTo(merchant.getId());
    }

    @Test
    void testFindByMerchant_Id_whenMerchantHasNoApiKeys_thenReturnEmptyList(){
        UUID merchantId = UUID.randomUUID();

        List<ApiKey> result = apiKeyRepository.findByMerchant_Id(merchantId);

        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    void testFindByKeyId_whenKeyIdExists_thenReturnApiKey() {
        apiKeyRepository.saveAndFlush(apiKey);

        Optional<ApiKey> result = apiKeyRepository.findByKeyId(apiKey.getKeyId());

        assertThat(result).isPresent();
        assertThat(result.orElseThrow().getKeyId()).isEqualTo(apiKey.getKeyId());
        assertThat(result.orElseThrow().getMerchant().getId()).isEqualTo(merchant.getId());
    }

    @Test
    void testFindByKeyId_whenKeyIdDoesNotExist_thenReturnEmpty(){
        Optional<ApiKey> result = apiKeyRepository.findByKeyId("nonexistentKeyId");

        assertThat(result).isEmpty();
    }
}