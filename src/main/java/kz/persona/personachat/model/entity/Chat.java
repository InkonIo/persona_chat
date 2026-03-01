package kz.persona.personachat.model.entity;

import jakarta.persistence.*;
import kz.persona.personachat.model.enumaration.ChatType;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "chats")
@EqualsAndHashCode(callSuper = true)
public class Chat extends BaseModel {

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ChatType type;

    @Column(name = "name")
    private String name;

    @Column(name = "created_by")
    private Long createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

}
