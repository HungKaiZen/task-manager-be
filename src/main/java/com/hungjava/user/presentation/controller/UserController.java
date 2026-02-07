package com.hungjava.user.presentation.controller;

import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.auth.security.current.CurrentUser;
import com.hungjava.common.dto.ApiResponse;
import com.hungjava.user.presentation.dto.request.ChangeEmailRequest;
import com.hungjava.user.presentation.dto.request.ChangePasswordRequest;
import com.hungjava.user.presentation.dto.request.ChangePhoneNumberRequest;
import com.hungjava.user.presentation.dto.request.UserCreationRequest;
import com.hungjava.user.presentation.dto.response.UserDetailResponse;
import com.hungjava.user.presentation.dto.response.UserResponse;
import com.hungjava.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/user")
@Slf4j(topic = "USER CONTROLLER")
public class UserController {
    private final UserService userService;
    private final CurrentUser currentUser;

    @Operation(
            summary = "Register new user",
            description = "Create a new user account and send an email verification before activation."
    )
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody UserCreationRequest userRequest, HttpServletRequest request)  {
        log.info("Add user request: {}", userRequest);
        RequestContext ctx = RequestContext.from(request);
        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.CREATED.value(),
                        "User created successfully, Please verify your email address.",
                        userService.register(userRequest, ctx))
        );
    }

    @Operation(
            summary = "Get current user profile",
            description = "Return profile information of the currently authenticated user based on the access token."
    )
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getUserDetails() {
        log.info("Get user details");
        Long userId = currentUser.getUserId();
        return ResponseEntity.ok().body(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Get user detail successfully",
                        userService.getUserDetails(userId)
                )
        );
    }

//    get list



    @Operation(
            summary = "Change email",
            description = "Request to change email. The new email must be verified before being applied."
    )
    @PutMapping("/me/change-email")
    public ResponseEntity<ApiResponse<Void>> changeEmail(@Valid @RequestBody ChangeEmailRequest request) {
        log.info("Change email, {}", request.getNewEmail());

        Long userId = currentUser.getUserId();
        userService.changeEmail(userId, request);

        return ResponseEntity.accepted()
                .body(new ApiResponse<>(
                        HttpStatus.ACCEPTED.value(),
                        "Please verify your new email address.",
                        null
                ));
    }


    @Operation(
            summary = "Change phone number",
            description = "Request to change phone number")
    @PutMapping("/me/change-phone-number")
    public ResponseEntity<ApiResponse<Void>> changePhoneNumber(@Valid @RequestBody ChangePhoneNumberRequest request) {
        log.info("Change phone number");
        Long userId = currentUser.getUserId();
        userService.changePhoneNumber(userId, request);

        return ResponseEntity.accepted()
                .body(new ApiResponse<>(
                        HttpStatus.ACCEPTED.value(),
                        "Change phone number successfully",
                        null
                ));
    }

    @Operation(
            summary = "Change password",
            description = "Request change password"
    )
    @PutMapping("/me/change-pwd")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        log.info("Change password");
        Long userId = currentUser.getUserId();
        userService.changePassword(userId, request);

        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.ACCEPTED.value(),
                        "Change password successfully",
                        null
                )
        );
    }








}
