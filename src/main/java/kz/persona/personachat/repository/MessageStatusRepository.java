package kz.persona.personachat.repository;

import kz.persona.personachat.model.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import kz.persona.personachat.model.entity.MessageStatus;

import java.util.List;

@Repository
public interface MessageStatusRepository extends JpaRepository<MessageStatus, Long> {

    List<MessageStatus> findAllByMessageChatAndUserIdAndIsVisibleIsTrue(Chat chat, Long userId);

    List<MessageStatus> findAllByMessageChatAndUserIdAndIsVisibleIsTrueAndIsReadIsFalse(Chat chat, Long userId);

}
