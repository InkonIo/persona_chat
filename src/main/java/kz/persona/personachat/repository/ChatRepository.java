package kz.persona.personachat.repository;

import kz.persona.personachat.model.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {

    @Query(value = """
            select distinct c from Chat c
            join ChatMember cm1 on cm1.chat = c
            join ChatMember cm2 on cm2.chat = c
            where c.type = 'PRIVATE'
            and cm1.userId = :from
            and cm2.userId = :to
            """)
    Optional<Chat> getChatBetweenTwoUsers(@Param(value = "from") Long from, @Param(value = "to") Long to);

    @Query(value = """
            select c from Chat c
            join ChatMember cm on cm.chat = c
            where cm.userId = :userId and cm.isDeleted = false
            and exists (
                    select 1
                    from Message m
                    where m.chat = c
                    and m not in (
                          select ms.message
                          FROM MessageStatus ms
                          WHERE ms.userId = :userId AND ms.isVisible = false
                      )
                )
            order by (select max(m.createdAt)
                        from Message m
                        where m.chat = c
                        and m not in (
                              select ms.message
                              from MessageStatus ms
                              where ms.userId = :userId
                              and ms.isVisible = false
                          )
                    ) desc
            """)
    List<Chat> getUserChats(@Param(value = "userId") Long userId);

}
