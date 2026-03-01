package kz.persona.personachat.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "message_status")
@EqualsAndHashCode(callSuper = true)
public class MessageStatus extends BaseModel {

    @OneToOne
    @JoinColumn(name = "message_id")
    private Message message;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "is_read")
    private Boolean isRead;

    @Column(name = "is_visible")
    private Boolean isVisible;

}
