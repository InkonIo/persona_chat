package kz.persona.personachat.repository;

import kz.persona.personachat.model.entity.Chat;
import kz.persona.personachat.model.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query(value = """
            select m from Message m
            where m.chat = :chat
            order by m.createdAt desc
            limit 1
            """)
    Optional<Message> findLastMessageOfChat(@Param(value = "chat") Chat chat);

    @Query(value = """
            select count(m) from Message m join MessageStatus ms on ms.message = m
            where m.chat = :chat
            and ms.userId = :userId
            and ms.isRead = false
            and ms.isVisible = true
            """)
    Long countUnreadCount(@Param(value = "chat") Chat chat, @Param(value = "userId") Long userId);

    @Query(value = """
            select m from Message m join MessageStatus ms on ms.message = m
            where m.chat = :chat
            and ms.userId = :userId
            and ms.isVisible = true
            order by m.createdAt desc
            """)
    Page<Message> getChatMessages(@Param(value = "chat") Chat chat, @Param(value = "userId") Long userId, Pageable pageable);

}
