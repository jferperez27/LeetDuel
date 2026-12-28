package dev.jferperez.duel_server.config;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

@Component
public class TopicSendGuard implements ChannelInterceptor {

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var headers = message.getHeaders();
        if (SimpMessageHeaderAccessor.getMessageType(headers) == SimpMessageType.MESSAGE) {
            String destination = SimpMessageHeaderAccessor.getDestination(headers);
            if (destination == null || !destination.startsWith("/app/")) {
                throw new MessageDeliveryException(message, "Clients may only send to /app");
            }
        }

        // only subscribe to one exact match id.
        if (SimpMessageHeaderAccessor.getMessageType(headers) == SimpMessageType.SUBSCRIBE) {
            String destination = SimpMessageHeaderAccessor.getDestination(headers);
            if (destination == null || !destination.matches("/topic/match/[0-9a-f-]{36}")) {
                throw new MessageDeliveryException(message, "Invalid subscription");
            }
        }

        return message;
    }
}
