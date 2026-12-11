package com.zhixu;

import java.util.*;
import java.util.concurrent.*;
import org.springframework.stereotype.Service;

@Service
class SessionService {
    record Session(String csrf, long expires, ApplicationStore store) {}
    private static final long SESSION_MS = 8 * 60 * 60 * 1000L;
    private final Map<String,Session> sessions = new ConcurrentHashMap<>();
    private final Map<String,List<Long>> attempts = new ConcurrentHashMap<>();
    void successfulLogin(WebContext ex) { attempts.remove(ex.ip()); }
    void logout(WebContext ex) {
        sessions.remove(cookie(ex));
        ex.response().setHeader("Set-Cookie", "paper_session=; HttpOnly; SameSite=Strict; Path=/; Max-Age=0");
    }
    ApplicationStore requireStore(WebContext ex) {
        Session session = session(ex);
        if (session == null) throw new ApiException(401,"登录已失效，请重新登录");
        return session.store();
    }
    void throttle(WebContext ex) {
        String ip = ex.ip();
        synchronized (attempts) {
            long now = System.currentTimeMillis();
            List<Long> list = attempts.computeIfAbsent(ip, k -> new ArrayList<>());
            list.removeIf(t -> t < now - 60_000);
            if (list.size() >= 5) throw new ApiException(429, "尝试次数过多，请一分钟后重试");
            list.add(now);
        }
    }

    void invalidateSessions(ApplicationStore store) {
        sessions.entrySet().removeIf(entry -> entry.getValue().store().username().equals(store.username()));
    }

    String newSession(WebContext ex, ApplicationStore store) {
        long now = System.currentTimeMillis();
        sessions.entrySet().removeIf(entry -> entry.getValue().expires < now);
        String token = Vault.token(), csrf = Vault.token();
        sessions.remove(cookie(ex));
        sessions.put(token, new Session(csrf, now + SESSION_MS, store));
        ex.response().setHeader("Set-Cookie", "paper_session=" + token + "; HttpOnly; SameSite=Strict; Path=/; Max-Age=28800");
        return csrf;
    }

    Session session(WebContext ex) {
        String token = cookie(ex);
        Session session = sessions.get(token);
        if (session != null && session.expires < System.currentTimeMillis()) { sessions.remove(token); return null; }
        return session;
    }

    String cookie(WebContext ex) {
        String cookie = ex.header("Cookie");
        if (cookie != null) for (String item : cookie.split(";")) {
            String[] pair = item.trim().split("=", 2);
            if (pair.length == 2 && pair[0].equals("paper_session")) return pair[1];
        }
        return "";
    }


}
