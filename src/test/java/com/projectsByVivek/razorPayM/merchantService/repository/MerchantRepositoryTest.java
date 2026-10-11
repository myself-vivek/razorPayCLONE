package com.projectsByVivek.razorPayM.merchantService.repository;

import com.projectsByVivek.razorPayM.common.enums.BusinessType;
import com.projectsByVivek.razorPayM.config.TestContainerConfig;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import com.projectsByVivek.razorPayM.merchantService.security.MerchantContext;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.junit.jupiter.api.TestInfo;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestContainerConfig.class)
@DataJpaTest
@Slf4j
class MerchantRepositoryTest {

    @MockitoBean
    private MerchantContext merchantContext;

    @BeforeAll
    static void beforeAll() {
        log.info("---------- Merchant SERVICE UNIT TESTS START ----------");
    }

    static {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @Autowired
    private MerchantRepository merchantRepository;

    private Merchant merchant;

    @BeforeEach
    void setup(TestInfo testInfo){
            log.info("Starting test: {}", testInfo.getDisplayName());

        merchant = Merchant.builder()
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
                .build();

    }

    @Test
    void testExistsByEmail_whenEmailIsPresent_thenReturnTrue() {
        merchantRepository.saveAndFlush(merchant);
        boolean merchantIsPresent = merchantRepository.existsByEmail(merchant.getEmail());

        assertThat(merchantIsPresent).isTrue();
    }

    @Test
    void testExistsByEmail_whenEmailIsNotPresent_thenReturnFalse(){

        assertThat(merchantRepository.existsByEmail("nobody@gmail.com")).isFalse();
    }

    @AfterAll
    static void afterAll(){
        log.info("Merchant repository tests finished");
    }
}