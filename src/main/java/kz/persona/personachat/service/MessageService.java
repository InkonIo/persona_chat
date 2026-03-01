package kz.persona.personachat.service;

import kz.persona.personachat.model.message.ChatMessageEvent;

public interface MessageService {

    void sendPush(ChatMessageEvent event);

}
