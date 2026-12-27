package com.example.AIOpen.Krikbuzz.match.websocket;


import com.example.AIOpen.Krikbuzz.chat.dto.ChatResponse;
import com.example.AIOpen.Krikbuzz.match.dto.BallResponse;
import com.example.AIOpen.Krikbuzz.match.repository.BallRepository;
import com.example.AIOpen.Krikbuzz.match.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class BallWebSocketHandler extends TextWebSocketHandler {
    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final ObjectMapper objectMapper;

    private final Map<String, Set<Client>> clientsByMatch = new ConcurrentHashMap<>();
    private final Map<String, Client> clientBySession = new ConcurrentHashMap<>();

    private static class Client {
        final WebSocketSession session;
        final String matchId;
        final ObjectMapper mapper;
        long lastSentSeq;
        boolean replaying = true;
        final List<BallResponse> buffer = new ArrayList<>();

        Client(WebSocketSession s, String matchId, long since, ObjectMapper mapper) {
            this.session = s;
            this.matchId = matchId;
            this.lastSentSeq = since;
            this.mapper = mapper;
        }

        // called by the simulator thread for every new ball
        synchronized void offer(BallResponse b) {
            if (replaying) {
                buffer.add(b);
                return;
            }
            sendIfNew(b);
        }

        synchronized void finishReplay(List<BallResponse> missed) {
            for (BallResponse b : missed) sendIfNew(b);
            for (BallResponse b : buffer) sendIfNew(b);
            buffer.clear();
            replaying = false;
        }

        private void sendIfNew(BallResponse b) {
            if (b.seq() <= lastSentSeq) return;        // gap 1: skip what's already sent
            try {
                session.sendMessage(new TextMessage(mapper.writeValueAsString(b)));
                lastSentSeq = b.seq();
            } catch (Exception e) {
                System.err.println("WS send failed for seq " + b.seq() + ": " + e);
                try {
                    session.close(CloseStatus.SERVER_ERROR);
                } catch (IOException ignored) {
                }
            }
        }
        synchronized void sendRaw(String json) {
            try {
                session.sendMessage(new TextMessage(json));
            } catch (Exception e) {
                try { session.close(CloseStatus.SERVER_ERROR); } catch (IOException ignored) {}
            }
        }
    }
    public void broadcastChat(String matchId, ChatResponse msg) {
        String json;
        try {
            json = objectMapper.writeValueAsString(msg);
        } catch (Exception e) {
            return;
        }
        for (Client c : clientsByMatch.getOrDefault(matchId, Set.of())) {
            c.sendRaw(json);
        }
    }
    public void broadcastCommentary(String matchId, long seq, String text) {
        String json;
        try {
            json = objectMapper.writeValueAsString(
                    Map.of("type", "commentary", "ballSeq", seq, "commentary", text));
        } catch (Exception e) {
            return;
        }
        for (Client c : clientsByMatch.getOrDefault(matchId, Set.of())) {
            c.sendRaw(json);
        }
    }
        @Override
        public void afterConnectionEstablished(WebSocketSession raw) throws Exception {
            System.out.println("WS connected: " + raw.getUri());
            Map<String, String> q = UriComponentsBuilder.fromUri(raw.getUri())
                    .build().getQueryParams().toSingleValueMap();
            String matchId = q.get("matchId");
            long since;
            try {
                since = Long.parseLong(q.getOrDefault("since", "0"));
            } catch (NumberFormatException e) {
                raw.close(CloseStatus.BAD_DATA);
                return;
            }

            if (matchId == null || !matchRepository.existsById(matchId)) {
                raw.close(CloseStatus.POLICY_VIOLATION);
                return;
            }
            WebSocketSession session = new ConcurrentWebSocketSessionDecorator(raw, 5000, 512 * 1024);
            Client client = new Client(session, matchId, since, objectMapper);
            clientsByMatch.computeIfAbsent(matchId, k -> ConcurrentHashMap.newKeySet()).add(client);
            clientBySession.put(raw.getId(), client);

// (b) then read what the fan missed
            List<BallResponse> missed = ballRepository
                    .findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, since)
                    .stream()
                    .map(BallResponse::from)
                    .toList();


            client.finishReplay(missed);
        }
    // simulator calls this after saving each ball
    public void broadcast(String matchId, BallResponse b) {
        for (Client c : clientsByMatch.getOrDefault(matchId, Set.of())) {
            c.offer(b);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession s, CloseStatus status) {
        Client c = clientBySession.remove(s.getId());
        if (c != null) clientsByMatch.get(c.matchId).remove(c);
    }
}

