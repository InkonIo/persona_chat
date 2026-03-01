package kz.persona.personachat.repository;

import kz.persona.personachat.model.entity.Chat;
import kz.persona.personachat.model.entity.ChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatMemberRepository extends JpaRepository<ChatMember, Long> {

    Optional<ChatMember> findByChatAndUserId(Chat chat, Long userId);

}
