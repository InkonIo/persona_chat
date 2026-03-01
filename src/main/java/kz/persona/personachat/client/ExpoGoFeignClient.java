package kz.persona.personachat.client;

import kz.persona.personachat.model.request.NotificationRequestDto;
import kz.persona.personachat.model.response.ExpoGoSendPushResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "expo-go-client", url = "https://exp.host/--/api/v2")
public interface ExpoGoFeignClient {

    @PostMapping(value = "/push/send", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ExpoGoSendPushResponseDto> sendPush(@RequestBody NotificationRequestDto requestDto);

}
