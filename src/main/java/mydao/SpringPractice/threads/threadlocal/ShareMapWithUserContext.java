package mydao.SpringPractice.threads.threadlocal;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ShareMapWithUserContext implements Runnable{
    public static Map<Integer, UserContext> userContextPerUserId = new ConcurrentHashMap<>();
    private Integer userId;
    @Override
    public void run() {
        String userName = "username for "+ userId;
        userContextPerUserId.put(userId, new UserContext(userName));
    }

    public ShareMapWithUserContext(Integer userId){
        this.userId = userId;
    }
}
