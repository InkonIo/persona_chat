package kz.persona.personachat.client;

import kz.persona.personachat.config.FeignConfig;
import kz.persona.personachat.model.response.UserInfoResponseDto;
import kz.persona.personachat.model.response.user.ProfileResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "persona-core-client", url = "${feign.persona.url}", configuration = FeignConfig.class)
public interface PersonaCoreClient {

    @GetMapping(value = "/api/users/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<UserInfoResponseDto> getMe();

    @GetMapping(value = "/api/docs/profile/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileResponseDto> getUserInfo(@PathVariable Long id);

    @GetMapping(value = "/api/users/{id}/push-token")
    ResponseEntity<List<String>> getUserPushTokens(@PathVariable Long id);
}
