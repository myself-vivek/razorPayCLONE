package com.projectsByVivek.razorPayM.merchantService.controller;

import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantLoginRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantSignupRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantLoginResponse;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantSignupResponse;
import com.projectsByVivek.razorPayM.merchantService.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<MerchantSignupResponse> signup(@RequestBody @Valid MerchantSignupRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(
                authService.signup(request)
        );
    }
    @PostMapping("/login")
    public ResponseEntity<MerchantLoginResponse> login(@RequestBody @Valid MerchantLoginRequest request){
        return ResponseEntity.status(HttpStatus.OK).body(
                authService.login(request)
        );
    }

}
