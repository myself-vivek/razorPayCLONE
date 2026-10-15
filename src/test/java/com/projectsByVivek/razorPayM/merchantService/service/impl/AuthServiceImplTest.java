package com.projectsByVivek.razorPayM.merchantService.service.impl;

import com.projectsByVivek.razorPayM.common.enums.BusinessType;
import com.projectsByVivek.razorPayM.common.enums.MerchantStatus;
import com.projectsByVivek.razorPayM.common.enums.UserRole;
import com.projectsByVivek.razorPayM.common.exception.DuplicateResourceException;
import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantLoginRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantSignupRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantLoginResponse;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantSignupResponse;
import com.projectsByVivek.razorPayM.merchantService.entity.AppUser;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import com.projectsByVivek.razorPayM.merchantService.mapper.MerchantMapper;
import com.projectsByVivek.razorPayM.merchantService.repository.AppUserRepository;
import com.projectsByVivek.razorPayM.merchantService.repository.MerchantRepository;
import com.projectsByVivek.razorPayM.merchantService.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import static org.assertj.core.api.Assertions.assertThat;



@ExtendWith(MockitoExtension.class)
@Slf4j
class AuthServiceImplTest {

    @Mock
    private MerchantRepository merchantRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private MerchantMapper merchantMapper;

    @Mock
    private AuthenticationManager authenticationManager;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Spy
    private JwtUtil jwtUtil = new JwtUtil();

    @InjectMocks
    private AuthServiceImpl authService;

    private Merchant mockMerchant;

    private AppUser mockAppUser;

    @BeforeEach
    void setup(TestInfo testInfo){
        log.info("Starting test: {}", testInfo.getDisplayName());

        jwtUtil.key = "01234567890123456789012345678901";

         mockMerchant = Merchant.builder()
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

         mockAppUser = AppUser.builder()
                 .merchant(mockMerchant)
                 .email(mockMerchant.getEmail())
                 .passwordHash(passwordEncoder.encode("testPassword123"))
                 .userRole(UserRole.OWNER)
                 .build();
    }

    @Test
    void testSignup_whenEmailIsNew_thenCreateMerchantAndOwner() {
        MerchantSignupRequest request = mock(MerchantSignupRequest.class);
        MerchantSignupResponse response = mock(MerchantSignupResponse.class);

        when(request.email()).thenReturn("newmerchant@test.com");
        when(request.password()).thenReturn("plainPassword@123");

        when(merchantRepository.existsByEmail(request.email())).thenReturn(false);
        when(merchantMapper.toEntityFromSignupRequest(request)).thenReturn(mockMerchant);
        when(merchantRepository.save(mockMerchant)).thenReturn(mockMerchant);
        when(merchantMapper.toResponse(mockMerchant)).thenReturn(response);

        MerchantSignupResponse result = authService.signup(request);

        assertThat(result).isSameAs(response);
        assertThat(mockMerchant.getMerchantStatus()).isEqualTo(MerchantStatus.PENDING_KYC);

        verify(merchantRepository).existsByEmail(request.email());
        verify(merchantRepository).save(mockMerchant);


        // verify that the owner account was saved
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);

        verify(appUserRepository).save(captor.capture());

        AppUser savedUser = captor.getValue();

        assertThat(savedUser.getEmail()).isEqualTo(request.email());
        assertThat(savedUser.getMerchant()).isSameAs(mockMerchant);
        assertThat(savedUser.getUserRole()).isEqualTo(UserRole.OWNER);

        assertThat(savedUser.getPasswordHash()).isNotEqualTo(request.password());
        assertThat(passwordEncoder.matches(request.password(), savedUser.getPasswordHash()))
                .isTrue();

        verifyNoMoreInteractions(appUserRepository);
    }

    @Test
    void testSignup_whenEmailAlreadyExists_thenThrowException(){
        MerchantSignupRequest request = mock(MerchantSignupRequest.class);

        when(request.email()).thenReturn("existing@test.com");

        when(merchantRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(()-> authService.signup(request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(merchantRepository).existsByEmail(request.email());

        verify(merchantRepository, never()).save(any(Merchant.class));
        verifyNoInteractions(appUserRepository);
        verifyNoInteractions(merchantMapper);
    }

    @Test
    void testLogin_whenCredentialsAreValid_thenReturnJwtToken() {
        String email = "testEmail@gmail.com";
        String password = "testPassword@123";
        UUID merchantId = UUID.randomUUID();

        MerchantLoginRequest request = mock(MerchantLoginRequest.class);

        when(request.email()).thenReturn(email);
        when(request.password()).thenReturn(password);

        Merchant loginMerchant = mock(Merchant.class);
        when(loginMerchant.getId()).thenReturn(merchantId);

        AppUser loginUser = AppUser.builder()
                .merchant(loginMerchant)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .userRole(UserRole.OWNER)
                .build();

        when(appUserRepository.findByEmail(email)).thenReturn(Optional.of(loginUser));

        MerchantLoginResponse result = authService.login(request);

        assertThat(result).isNotNull();

        verify(authenticationManager).authenticate(
                argThat(auth ->
                        auth instanceof UsernamePasswordAuthenticationToken
                        && Objects.equals(auth.getPrincipal(), email)
                        && Objects.equals(auth.getCredentials(), password))
        );

        verify(appUserRepository).findByEmail(email);

        verify(jwtUtil).generateAccessToken(
                email, merchantId, UserRole.OWNER.name()
        );
    }

    @Test
    void testLogin_whenUserDoesNotExists_thenThrowException(){
        String email = "missing@test.com";
        String password = "testPassword@123";

        MerchantLoginRequest request = mock(MerchantLoginRequest.class);

        when(request.email()).thenReturn(email);
        when(request.password()).thenReturn(password);

        when(appUserRepository.findByEmail(email)).thenReturn(Optional.empty());


        assertThatThrownBy(()-> authService.login(request)).isInstanceOf(ResourceNotFoundException.class);

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verify(appUserRepository).findByEmail(email);

        verify(jwtUtil, never()).generateAccessToken(
                anyString(), any(UUID.class), anyString()
        );
    }

    @Test
    void login_whenAuthenticationFails_thenPropagateException(){
        MerchantLoginRequest request = mock(MerchantLoginRequest.class);

        when(request.email()).thenReturn("test@gmail.com");
        when(request.password()).thenReturn("testPassword@123");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(
                new BadCredentialsException("Invalid credentials")
        );

        assertThatThrownBy(()-> authService.login(request)).isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(appUserRepository);
        verifyNoInteractions(jwtUtil);
    }
}