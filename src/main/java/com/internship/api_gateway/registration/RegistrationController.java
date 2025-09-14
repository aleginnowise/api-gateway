package com.internship.api_gateway.registration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/auth")
public class RegistrationController {
    private final WebClient webClient;
    private final String userServiceBaseUrl;
    private final String authServiceBaseUrl;

    public RegistrationController(WebClient webClient,
                                  @Value("${user.service.base-url}") String userServiceBaseUrl,
                                  @Value("${auth.service.base-url}") String authServiceBaseUrl) {
        this.webClient = webClient;
        this.userServiceBaseUrl = userServiceBaseUrl;
        this.authServiceBaseUrl = authServiceBaseUrl;
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<Void>> register(@Valid @RequestBody RegistrationRequest req) {
        UserCreate user = new UserCreate(null, req.name(), req.surname(), req.birthDate(), req.email());
        return webClient.post()
                .uri(userServiceBaseUrl + "/101FM/users")
                .bodyValue(user)
                .retrieve()
                .bodyToMono(UserId.class)
                .flatMap(created -> webClient.post()
                        .uri(authServiceBaseUrl + "/auth/register")
                        .bodyValue(Map.of("username", req.email(), "password", req.password()))
                        .retrieve()
                        .toBodilessEntity()
                        .then(Mono.defer(() -> Mono.<ResponseEntity<Void>>just(ResponseEntity.status(HttpStatus.CREATED).build())))
                        .onErrorResume(e -> webClient.delete()
                                .uri(userServiceBaseUrl + "/101FM/users/{id}", created.id())
                                .retrieve()
                                .toBodilessEntity()
                                .onErrorResume(e2 -> Mono.empty())
                                .then(Mono.error(e))
                        )
                );
    }

    public record RegistrationRequest(@NotBlank String name,
                                      @NotBlank String surname,
                                      @NotNull LocalDate birthDate,
                                      @NotBlank @Email String email,
                                      @NotBlank String password) {}

    public record UserCreate(UUID id, String name, String surname, LocalDate birthDate, String email) {}
    public record UserId(UUID id) {}
}