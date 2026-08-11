package com.projectsByVivek.razorPayM.merchantService.service.impl;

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
import com.projectsByVivek.razorPayM.merchantService.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final MerchantRepository merchantRepository;
    private final AppUserRepository appUserRepository;
    private final MerchantMapper merchantMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    private boolean merchantExitsById(UUID id){
        return merchantRepository.existsById(id);
    }

    @Override
    @Transactional
    public MerchantSignupResponse signup(MerchantSignupRequest request) {
        if(merchantRepository.existsByEmail(request.email())){
            throw new DuplicateResourceException
                    ("DUPLICATE_MERCHANT_EMAIL","Merchant with email already exist"+request.email());
        }

        Merchant merchant = merchantMapper.toEntityFromSignupRequest(request);
        merchant.setMerchantStatus(MerchantStatus.PENDING_KYC);

        merchant = merchantRepository.save(merchant);
        AppUser appUser = AppUser.builder()
                .merchant(merchant)
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .userRole(UserRole.OWNER)
                .build();
        appUserRepository.save(appUser);

        return merchantMapper.toResponse(merchant);
    }

    @Override
    public MerchantLoginResponse login(MerchantLoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(),request.password())
        );

        AppUser appUser = appUserRepository.findByEmail(request.email())
                .orElseThrow(()-> new ResourceNotFoundException("User",request.email()));
        String token = jwtUtil.generateAccessToken(
                request.email(),appUser.getMerchant().getId(),appUser.getUserRole().name());

        return new MerchantLoginResponse(token);
    }
}
