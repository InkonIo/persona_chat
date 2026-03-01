package kz.persona.personachat.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "chat_members")
@EqualsAndHashCode(callSuper = true)
public class ChatMember extends BaseModel {

    @ManyToOne
    @JoinColumn(name = "chat_id")
    private Chat chat;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "joined_at", updatable = false)
    private LocalDateTime joinedAt;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

}
