package kz.persona.personachat.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Slf4j
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor // Добавь эту аннотацию для инъекции декодера
public class WebSocketBrokerConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtDecoder jwtDecoder; // Spring сам подставит его сюда

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                
                if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String authorizationHeader = accessor.getFirstNativeHeader("Authorization");
                    
                    if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                        String token = authorizationHeader.substring(7);
                        try {
                            // Декодируем токен (проверяем подпись и срок действия)
                            Jwt jwt = jwtDecoder.decode(token);
                            
                            // Создаем полноценный объект аутентификации
                            JwtAuthenticationToken auth = new JwtAuthenticationToken(jwt);
                            
                            // Устанавливаем пользователя в сессию WebSocket
                            accessor.setUser(auth);
                            
                            log.info("WebSocket: Пользователь {} успешно авторизован", jwt.getClaimAsString("preferred_username"));
                        } catch (Exception e) {
                            log.error("WebSocket: Ошибка валидации токена: {}", e.getMessage());
                            // Если токен плохой, можно либо оставить user = null, либо кинуть ошибку
                        }
                    }
                }
                return message;
            }
        });
    }
}
