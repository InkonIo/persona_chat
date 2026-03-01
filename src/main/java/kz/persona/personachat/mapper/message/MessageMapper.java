package kz.persona.personachat.mapper.message;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import kz.persona.personachat.client.PersonaCoreClient;
import kz.persona.personachat.exception.PersonaChatException;
import kz.persona.personachat.model.entity.Message;
import kz.persona.personachat.model.response.message.MessageInfoResponseDto;
import kz.persona.personachat.model.response.user.ProfileResponseDto;

import java.util.Optional;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public abstract class MessageMapper {

    @Autowired
    private PersonaCoreClient personaCoreClient;

    @Mapping(target = "text", source = "messageText")
    @Mapping(target = "sender", expression = "java(mapUser(message.getSenderId()))")
    @Mapping(target = "receiver", expression = "java(mapUser(message.getReceiverId()))")
    public abstract MessageInfoResponseDto map(Message message);

    public ProfileResponseDto mapUser(Long id) {
        return Optional.ofNullable(personaCoreClient.getUserInfo(id))
                .filter(resp -> resp.getStatusCode().is2xxSuccessful())
                .map(HttpEntity::getBody)
                .orElseThrow(() -> new PersonaChatException("Не найден пользователь или запрос неуспешный"));
    }

}
