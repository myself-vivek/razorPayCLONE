package com.projectsByVivek.razorPayM.merchantService.repository;

import com.projectsByVivek.razorPayM.common.enums.BusinessType;
import com.projectsByVivek.razorPayM.common.enums.UserRole;
import com.projectsByVivek.razorPayM.config.TestContainerConfig;
import com.projectsByVivek.razorPayM.merchantService.entity.AppUser;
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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestContainerConfig.class)
@DataJpaTest
@Slf4j
class AppUserRepositoryTest {

    static {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Kolkata"));
    }

    @MockitoBean
    private MerchantContext merchantContext;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private MerchantRepository merchantRepository;

    private AppUser appUser;

    @BeforeEach
    void setup(TestInfo testInfo){
        log.info("Starting test: {}", testInfo.getDisplayName());

        Merchant merchant = merchantRepository.save(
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

        appUser = AppUser.builder()
                .merchant(merchant)
                .email("test2@test.com")
                .passwordHash("$2a$12$blGCd01//Veh7letvQ9vQ.IqRNVOzrUhMMLszH56v/PVRjVaskPG.")
                .userRole(UserRole.OWNER)
                .build();
    }

    @Test
    void testFindByEmail_whenEmailIsPresent_thenReturnAppUser() {
        appUserRepository.saveAndFlush(appUser);

        AppUser appUserTest = appUserRepository.findByEmail(appUser.getEmail()).orElseThrow();

        assertThat(appUserTest).isNotNull();
        assertThat(appUserTest.getEmail()).isEqualTo(appUser.getEmail());
        assertThat(appUserTest.getMerchant()).isEqualTo(appUser.getMerchant());
        assertThat(appUserTest.getPassword()).isEqualTo(appUser.getPassword());

    }

    @Test
    void testFindByEmail_whenEmailIsNotPresent_thenReturnEmpty(){
        Optional<AppUser> result = appUserRepository.findByEmail("nobody@test.com");

        assertThat(result).isEmpty();
    }
}